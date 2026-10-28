package com.magiclite.calculator

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.GestureDetector
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.magiclite.calculator.core.audio.SoundManager
import com.magiclite.calculator.core.haptic.HapticManager
import com.magiclite.calculator.core.logic.MagicEngine
import com.magiclite.calculator.core.logic.SettingsManager
import com.magiclite.calculator.core.sensor.MagicSensors
import com.magiclite.calculator.core.ui.calculator.CalculatorKeypadController
import com.magiclite.calculator.core.ui.dialogs.InteractiveOnboardingDialog
import com.magiclite.calculator.databinding.ActivityMainBinding
import com.magiclite.calculator.di.AppContainer
import com.magiclite.calculator.feature.calculator.presentation.viewmodel.MagicViewModel
import kotlin.math.abs

/**
 * MainActivity — the lite calculator screen.
 *
 * Supports one selected magic effect at a time: Digital Flip, Lucky Number or
 * Phone Number Force. Sensor gestures are delegated to [MagicSensors],
 * keypad clicks to [CalculatorKeypadController].
 */
class MainActivity : AppCompatActivity(), MagicSensors.Callback {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MagicViewModel by viewModels()

    private val appContainer: AppContainer get() = (application as MagicApplication).appContainer
    private val settingsManager: SettingsManager by lazy { appContainer.settingsManager }
    private val soundManager: SoundManager by lazy { appContainer.soundManager }
    private val hapticManager: HapticManager by lazy { appContainer.hapticManager }

    private lateinit var sensors: MagicSensors
    private lateinit var keypadController: CalculatorKeypadController

    private var lastLuckyActionTime = 0L
    private val LUCKY_COOLDOWN = 300L

    private var haloPulse: ObjectAnimator? = null
    private var keyPulse: ValueAnimator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setupEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sensors = MagicSensors(this, settingsManager, this)

        setupControllers()
        setupObservers()
        setupOnboarding()

        runIntroSequence()
        applyTheme()
    }

    private fun setupEdgeToEdge() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
    }

    private fun setupControllers() {
        keypadController = CalculatorKeypadController(
            binding = binding,
            viewModel = viewModel,
            soundManager = soundManager,
            hapticManager = hapticManager,
            onEqualClicked = { handleEqualClick() },
            onEqualLongClicked = { false },
            onPanicReset = { performPanicReset() },
            onClearClicked = { handleClearClick() },
            onBackspaceClicked = { handleBackspaceClick() },
            onPercentLongPressed = { openBackstage() }
        )
        keypadController.init()
        setupSwipeToDelete()
    }

    private fun setupObservers() {
        viewModel.displayText.observe(this) { text ->
            binding.tvDisplay.text = text

            val trigger = settingsManager.customFlipTrigger
            val result = settingsManager.customFlipResult
            if (text != trigger && text != result && (text == "0" || text.isEmpty())) {
                sensors.flipAlreadyPerformed = false
            }
        }
        viewModel.formulaText.observe(this) { formula ->
            binding.tvFormula.text = formula
        }
        viewModel.magicTriggered.observe(this) { trick ->
            if (trick != MagicEngine.TrickType.NONE) {
                hapticManager.magicVibrate()
                soundManager.playMagicSwoosh()
                viewModel.onMagicConsumed()
            }
        }
    }

    // ── MagicSensors callbacks ───────────────────────────────────────────────

    override fun onMagicTrigger(triggerType: String) {
        triggerHardwareMagic()
    }

    override fun onLuckyTrigger(value: Int) {
        setLuckyDisplay(value)
    }

    override fun onShakeCount(count: Int) {
        if (sensors.isLuckyActive && count >= 1) {
            setLuckyDisplay(6)
        }
    }

    private fun triggerHardwareMagic() {
        when (settingsManager.activeMagic) {
            "DIGIT_FLIP" -> {
                val currentDisplay = viewModel.displayText.value ?: ""
                if (currentDisplay == settingsManager.customFlipTrigger && !sensors.flipAlreadyPerformed) {
                    sensors.flipAlreadyPerformed = true
                    viewModel.onHardwareTrigger()
                }
            }
            "LUCKY", "PHONE_NUMBER_FORCE" -> viewModel.onHardwareTrigger()
        }
    }

    // ── Keypad handlers ──────────────────────────────────────────────────────

    private fun handleEqualClick() {
        val calcDisplay = viewModel.displayText.value ?: ""

        if (settingsManager.activeMagic == "LUCKY" && calcDisplay == "777") {
            startLuckyMagic()
        } else {
            viewModel.onEqualClick()
        }
        soundManager.playButtonTick()
        hapticManager.buttonTick()
    }

    private fun handleClearClick() {
        viewModel.onClearClick()
        if (sensors.isLuckyActive) exitLuckyMode()
        soundManager.playButtonTick()
        hapticManager.buttonTick()
    }

    private fun handleBackspaceClick() {
        viewModel.onBackspaceClick()
        if (sensors.isLuckyActive) exitLuckyMode()
        soundManager.playButtonTick()
        hapticManager.buttonTick()
    }

    private fun performPanicReset() {
        settingsManager.activeMagic = "NONE"
        viewModel.wipeMagicMemory()
        if (sensors.isLuckyActive) exitLuckyMode()
        sensors.flipAlreadyPerformed = false
        hapticManager.magicVibrate()
    }

    // ── Backstage entry ──────────────────────────────────────────────────────

    /** Long-press on `%` — the covert way into the backstage panel. */
    private fun openBackstage() {
        hidePercentHint()
        soundManager.playMagicSwoosh()
        hapticManager.magicVibrate()
        viewModel.onClearClick()
        startActivity(Intent(this, SecretActivity::class.java))
    }

    private fun setupOnboarding() {
        if (settingsManager.onboardingSeen) {
            // Tour done but the magician never actually held the key — keep teaching it.
            showPercentHintIfNeeded()
            return
        }
        InteractiveOnboardingDialog.show(this, settingsManager) { showPercentHintIfNeeded() }
    }

    // ── First-run % spotlight ────────────────────────────────────────────────

    private fun showPercentHintIfNeeded() {
        if (!settingsManager.percentHintDone) showPercentHint()
    }

    /**
     * Rings a pulsing halo around the `%` key and floats a bubble above it until the
     * magician actually long-presses the key. Both overlays are non-clickable, so the
     * gesture still lands on the real button.
     */
    private fun showPercentHint() {
        val key = binding.btnPercent
        val halo = binding.viewPercentHalo
        val bubble = binding.tvPercentHint
        if (halo.visibility == View.VISIBLE) return

        halo.visibility = View.VISIBLE
        bubble.visibility = View.VISIBLE

        halo.post { positionPercentHint(key, halo, bubble) }
        startPercentHintPulse(key)
    }

    private fun positionPercentHint(key: View, halo: View, bubble: View) {
        val root = binding.mainLayout
        val density = resources.displayMetrics.density
        val ringPad = 16f * density
        val gap = 18f * density

        val keyPos = IntArray(2).also { key.getLocationInWindow(it) }
        val rootPos = IntArray(2).also { root.getLocationInWindow(it) }
        // Margins are counted from the root's padding box, not its window origin.
        val keyLeft = keyPos[0] - rootPos[0] - root.paddingLeft
        val keyTop = keyPos[1] - rootPos[1] - root.paddingTop

        place(halo, keyLeft - ringPad, keyTop - ringPad, key.width + 2 * ringPad, key.height + 2 * ringPad)

        bubble.measure(
            View.MeasureSpec.makeMeasureSpec(root.width - root.paddingLeft - root.paddingRight,
                View.MeasureSpec.AT_MOST),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        val bubbleWidth = bubble.measuredWidth.toFloat()
        val contentWidth = (root.width - root.paddingLeft - root.paddingRight).toFloat()
        val bubbleLeft = ((contentWidth - bubbleWidth) / 2f + root.paddingLeft).coerceAtLeast(0f)
        val bubbleTop = (keyTop - bubble.measuredHeight - gap).coerceAtLeast(0f)
        place(bubble, bubbleLeft, bubbleTop, bubbleWidth, bubble.measuredHeight.toFloat())
    }

    private fun place(view: View, left: Float, top: Float, width: Float, height: Float) {
        val lp = view.layoutParams as ViewGroup.MarginLayoutParams
        lp.width = width.toInt().coerceAtLeast(0)
        lp.height = height.toInt().coerceAtLeast(0)
        lp.leftMargin = left.toInt().coerceAtLeast(0)
        lp.topMargin = top.toInt().coerceAtLeast(0)
        view.layoutParams = lp
    }

    private fun startPercentHintPulse(key: View) {
        stopPercentHintPulse()
        haloPulse = ObjectAnimator.ofFloat(binding.viewPercentHalo, View.ALPHA, 0.35f, 1f).apply {
            duration = 750L
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            start()
        }
        keyPulse = ValueAnimator.ofFloat(1f, 1.15f).apply {
            duration = 750L
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            addUpdateListener {
                val scale = it.animatedValue as Float
                key.scaleX = scale
                key.scaleY = scale
            }
            start()
        }
    }

    private fun stopPercentHintPulse() {
        haloPulse?.cancel()
        haloPulse = null
        keyPulse?.cancel()
        keyPulse = null
    }

    /** The lesson worked — forget it forever. */
    private fun hidePercentHint() {
        if (binding.viewPercentHalo.visibility != View.VISIBLE) return
        settingsManager.percentHintDone = true
        stopPercentHintPulse()
        binding.btnPercent.scaleX = 1f
        binding.btnPercent.scaleY = 1f
        binding.viewPercentHalo.visibility = View.GONE
        binding.tvPercentHint.visibility = View.GONE
    }

    // ── Lucky Number magic ───────────────────────────────────────────────────

    private fun startLuckyMagic() {
        sensors.isLuckyActive = true
        forceLuckyDisplay("0")
        hapticManager.magicVibrate()
        soundManager.playMagicSwoosh()
    }

    private fun exitLuckyMode() {
        sensors.isLuckyActive = false
        forceLuckyDisplay("0")
    }

    private fun setLuckyDisplay(value: Int) {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastLuckyActionTime < LUCKY_COOLDOWN) return
        lastLuckyActionTime = currentTime
        runOnUiThread {
            forceLuckyDisplay(value.toString())
            hapticManager.buttonTick()
            soundManager.playMagicSwoosh()
        }
    }

    private fun forceLuckyDisplay(text: String) {
        binding.tvDisplay.text = text
        viewModel.forceDisplay(text)
    }

    // ── Volume key input while Lucky magic is running ────────────────────────

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (!sensors.isLuckyActive && event?.repeatCount == 0) {
            val trigger = when (keyCode) {
                KeyEvent.KEYCODE_VOLUME_UP -> "VOL_UP"
                KeyEvent.KEYCODE_VOLUME_DOWN -> "VOL_DOWN"
                else -> null
            }
            if (trigger != null && settingsManager.isTriggerEnabled(trigger)) {
                triggerHardwareMagic()
                return true
            }
        }
        if (sensors.isLuckyActive) {
            if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
                setLuckyDisplay(3)
                return true
            }
            if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
                setLuckyDisplay(4)
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        if (sensors.isLuckyActive &&
            (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN)
        ) {
            return true
        }
        return super.onKeyUp(keyCode, event)
    }

    // ── Display gestures ─────────────────────────────────────────────────────

    private fun setupSwipeToDelete() {
        val gestureDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent): Boolean = true

            override fun onFling(e1: MotionEvent?, e2: MotionEvent, vX: Float, vY: Float): Boolean {
                if (abs(vX) > abs(vY) && abs(vX) > 200) {
                    val display = binding.tvDisplay.text
                    if (display != "0" && display.isNotEmpty()) {
                        viewModel.onBackspaceClick()
                        hapticManager.buttonTick()
                        soundManager.playButtonTick()
                    }
                    return true
                }
                return false
            }
        })

        binding.tvDisplay.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            true
        }
    }

    // ── Lifecycle ────────────────────────────────────────────────────────────

    private fun applyTheme() {
        window.statusBarColor = Color.BLACK
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = false
    }

    private fun applySettings() {
        soundManager.setVolume(settingsManager.soundVolume)
        hapticManager.intensityScale = settingsManager.hapticIntensity / 100f
    }

    private fun runIntroSequence() {
        binding.root.alpha = 0f
        binding.root.animate().alpha(1f).setDuration(500).start()
    }

    override fun onResume() {
        super.onResume()
        applySettings()
        applyTheme()
        sensors.resume()
        if (binding.viewPercentHalo.visibility == View.VISIBLE) startPercentHintPulse(binding.btnPercent)
    }

    override fun onPause() {
        super.onPause()
        sensors.pause()
        stopPercentHintPulse()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopPercentHintPulse()
        sensors.destroy()
    }
}
