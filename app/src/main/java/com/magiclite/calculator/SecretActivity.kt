package com.magiclite.calculator

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.CompoundButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.magiclite.calculator.core.logic.SettingsManager
import com.magiclite.calculator.core.ui.ProPromoHelper
import com.magiclite.calculator.databinding.ActivitySecretBinding
import com.magiclite.calculator.di.AppContainer
import kotlin.math.sqrt

/**
 * SecretActivity — the backstage switchboard.
 *
 * Digital Flip, Lucky Number and Phone Number Force are fully wired. Everything else the
 * original app offered (advanced effects, launcher disguises, dialer and gallery identities)
 * is kept on screen as a reference: the cards open their performance guide and the switches
 * snap back, but no other code runs.
 */
class SecretActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var binding: ActivitySecretBinding

    private val appContainer: AppContainer get() = (application as MagicApplication).appContainer
    private val settingsManager: SettingsManager by lazy { appContainer.settingsManager }

    private lateinit var sensorManager: SensorManager
    private val sensorValues = mutableMapOf<String, TextView>()
    private var volumeUpCount = 0
    private var volumeDownCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySecretBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager

        populateValues()
        setupMagicSwitches()
        setupMagicCardGuides()
        setupAdvancedMagicGuides()
        setupSensorTriggers()
        setupEditTab()
        setupIdentityMode()
        setupInstagramLink()
        setupProBanners()
        setupPrivacyLink()
        setupSystemSliders()
        setupAppIconTab()
        setupTopBar()
        setupNavigation()
        setupSensorLab()

        showTab(R.id.nav_magic)
        updateSimpleMagicUIColors()
    }

    // ── Values ──────────────────────────────────────────────────────────────

    private fun populateValues() {
        binding.etForcedPhone.setText(settingsManager.forcedPhoneNumber)
        binding.etLuckyNumber.setText(settingsManager.forcedLuckyNumber)
        binding.etFlipTrigger.setText(settingsManager.customFlipTrigger)
        binding.etFlipResult.setText(settingsManager.customFlipResult)
    }

    private fun setupEditTab() {
        binding.btnSavePhone.setOnClickListener {
            val phone = binding.etForcedPhone.text.toString().trim()
            if (phone.isEmpty()) return@setOnClickListener
            settingsManager.forcedPhoneNumber = phone
        }

        binding.btnSaveLucky.setOnClickListener {
            val lucky = binding.etLuckyNumber.text.toString().trim()
            if (lucky.isEmpty()) return@setOnClickListener
            settingsManager.forcedLuckyNumber = lucky
        }

        binding.btnSaveFlip.setOnClickListener {
            settingsManager.customFlipTrigger = binding.etFlipTrigger.text.toString().ifEmpty { "66" }
            settingsManager.customFlipResult = binding.etFlipResult.text.toString().ifEmpty { "99" }
        }
    }

    // ── The three working effects ────────────────────────────────────────────

    private fun setupMagicSwitches() {
        val switches = listOf(
            binding.swFlip to "DIGIT_FLIP",
            binding.swLucky to "LUCKY",
            binding.swPhone to "PHONE_NUMBER_FORCE"
        )
        for ((sw, key) in switches) {
            sw.setOnCheckedChangeListener { _, isChecked ->
                activateMagic(if (isChecked) key else "NONE")
            }
        }
        syncMagicSwitches()
    }

    /**
     * Show what the engine is actually armed with. Without this the switches come back as OFF
     * after a panic reset or a re-open, while a trick is still live on the calculator.
     */
    private fun syncMagicSwitches() {
        val active = settingsManager.activeMagic
        listOf(
            binding.swFlip to "DIGIT_FLIP",
            binding.swLucky to "LUCKY",
            binding.swPhone to "PHONE_NUMBER_FORCE"
        ).forEach { (sw, key) ->
            sw.setOnCheckedChangeListener(null)
            sw.isChecked = active == key
            sw.setOnCheckedChangeListener { _, isChecked ->
                activateMagic(if (isChecked) key else "NONE")
            }
        }
    }

    private fun activateMagic(key: String) {
        settingsManager.activeMagic = key
        syncMagicSwitches()
        updateSimpleMagicUIColors()
        if (key != "NONE") revealTriggerSection()
    }

    /** Selecting an effect scrolls the backstage down to the gestures that reveal it. */
    private fun revealTriggerSection() {
        val headerOffset = (28 * resources.displayMetrics.density).toInt()
        binding.tabMagic.post {
            val target = (binding.layoutSensorTriggerSection.top - headerOffset).coerceAtLeast(0)
            binding.tabMagic.smoothScrollTo(0, target)
        }
    }

    private fun updateSimpleMagicUIColors() {
        val active = settingsManager.activeMagic
        val activeColors = mapOf(
            "DIGIT_FLIP" to "#00E5FF",
            "LUCKY" to "#FF2D55",
            "PHONE_NUMBER_FORCE" to "#00FF66"
        )
        val simpleMagics = listOf(
            Triple("DIGIT_FLIP", binding.imgFlipIconLeft, binding.txtFlipTitleLeft),
            Triple("LUCKY", binding.imgLuckyIconLeft, binding.txtLuckyTitleLeft),
            Triple("PHONE_NUMBER_FORCE", binding.imgPhoneIconLeft, binding.txtPhoneTitleLeft)
        )
        for ((magicKey, icon, title) in simpleMagics) {
            val color = Color.parseColor(
                if (active == magicKey) activeColors[magicKey] ?: "#88FFFFFF" else "#88FFFFFF"
            )
            icon.setColorFilter(color)
            title.setTextColor(color)
        }
    }

    private fun setupMagicCardGuides() {
        binding.cardFlip.setOnClickListener {
            showGuide(
                "Digital Flip", "#00E5FF",
                listOf(
                    "1. Set your Trigger (e.g. 66) and Result (e.g. 99) under Edit Parameters.",
                    "2. Enter the Trigger number on the calculator and press '='.",
                    "3. Wave your hand over the proximity sensor.",
                    "4. The display flips to your forced Result."
                ),
                practiceLabel = "Practice Digital Flip",
                onPractice = {
                    activateMagic("DIGIT_FLIP")
                    returnToCalculator()
                }
            )
        }

        binding.cardLucky.setOnClickListener {
            showGuide(
                "Lucky Number Force", "#FF2D55",
                listOf(
                    "1. Type '777' on the calculator and press '=' to arm Lucky Force.",
                    "2. Force a number 1-6 secretly:\n   1: Proximity wave   2: Face down   3: Volume UP\n   4: Volume DOWN   5: Shadow over light sensor   6: Shake",
                    "3. Let the spectator name any calculation.",
                    "4. Pressing '=' forces your lucky number instead of the real result."
                ),
                practiceLabel = "Practice Lucky Force",
                onPractice = {
                    activateMagic("LUCKY")
                    returnToCalculator()
                }
            )
        }

        binding.cardPhone.setOnClickListener {
            showGuide(
                "Phone Number Force", "#00FF66",
                listOf(
                    "1. Save the forced phone number under Edit Parameters.",
                    "2. Type any 10-digit number in front of the spectator.",
                    "3. Press '=' — the display lands on your forced number."
                ),
                practiceLabel = "Practice Phone Force",
                onPractice = {
                    activateMagic("PHONE_NUMBER_FORCE")
                    returnToCalculator()
                }
            )
        }

        binding.btnPhoneInfo.setOnClickListener {
            showGuide("Phone Number Force", "#00FF66", listOf("Enter any 10 digits and press '='."))
        }
    }

    private fun showGuide(title: String, colorHex: String, steps: List<String>,
                          practiceLabel: String? = null, onPractice: (() -> Unit)? = null,
                          isProOnly: Boolean = false) {
        val content = LayoutInflater.from(this).inflate(R.layout.dialog_performance_guide, null)
        val dialog = dialogFor(content)

        content.findViewById<TextView>(R.id.guideTitle).apply {
            text = title
            setTextColor(Color.parseColor(colorHex))
        }
        val container = content.findViewById<LinearLayout>(R.id.guideStepsContainer)
        container.removeAllViews()
        val size = resources.displayMetrics.density
        steps.forEach { step ->
            container.addView(TextView(this).apply {
                text = step
                setTextColor(Color.parseColor("#DDFFFFFF"))
                textSize = 14f
                setBackgroundColor(Color.parseColor("#22000000"))
                setPadding((14 * size).toInt(), (12 * size).toInt(), (14 * size).toInt(), (12 * size).toInt())
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = (8 * size).toInt() }
            })
        }

        val practiceButton = content.findViewById<Button>(R.id.btnGuideStartPractice)
        if (practiceLabel != null && onPractice != null) {
            practiceButton.visibility = View.VISIBLE
            practiceButton.text = practiceLabel
            practiceButton.setOnClickListener {
                dialog.dismiss()
                onPractice()
            }
        } else {
            practiceButton.visibility = View.GONE
        }

        val proButton = content.findViewById<Button>(R.id.btnGuideGetPro)
        if (isProOnly) {
            proButton.visibility = View.VISIBLE
            proButton.setOnClickListener {
                dialog.dismiss()
                ProPromoHelper.confirmAndOpenPro(
                    this,
                    title = "Unlock $title in Pro",
                    message = "$title is part of the full Magic Calculator Pro app.\n\nOpen magiccalcs.in in your browser to get the Pro version?"
                )
            }
        } else {
            proButton.visibility = View.GONE
        }

        content.findViewById<View>(R.id.guideBtnClose).setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun dialogFor(content: View): Dialog = Dialog(this).apply {
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setContentView(content)
        window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(Color.TRANSPARENT))
        window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.94).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    // ── Reference-only effects: guide, nothing else ──────────────────────────

    private fun setupAdvancedMagicGuides() {
        val guides = listOf(
            binding.cardDialerSetting to Guide(
                "Dialer Force", "#00FF66",
                listOf(
                    "1. Dialer Mode turns the calculator into a working phone dialler.",
                    "2. Save the target number under Edit Parameters.",
                    "3. Dial any sequence in front of the spectator and press Call.",
                    "4. The dialler lands on your saved number instead."
                )
            ),
            binding.cardGallerySetting to Guide(
                "Gallery Vault", "#A855F7",
                listOf(
                    "1. Gallery Vault disguises the app as an ordinary photo gallery.",
                    "2. Hidden albums open only on your secret digit gesture.",
                    "3. Every other photo stays visible so the disguise holds up."
                )
            ),
            binding.cardP2PLinkSetting to Guide(
                "Online Magic Link", "#00E5FF",
                listOf(
                    "1. Generate a room code and send the link to a remote spectator.",
                    "2. Run any force on your own phone.",
                    "3. The linked phone reveals the same forced result at the same moment."
                )
            ),
            binding.cardStepRevealSetting to Guide(
                "Step-by-Step Reveal", "#FFD700",
                listOf(
                    "1. Pre-select the digits the spectator will 'choose'.",
                    "2. Each sensor gesture reveals exactly one more digit.",
                    "3. The last digit closes the prediction while the spectator watches."
                )
            ),
            binding.cardMoiLockSetting to Guide(
                "MoiLock Security Screen", "#B388FF",
                listOf(
                    "1. Enable MoiLock and set a magic unlock digit plus a master PIN.",
                    "2. Hand the phone over — it looks completely locked.",
                    "3. Your secret digit releases the screen instantly, mid-performance."
                )
            ),
            binding.cardExplosionSetting to Guide(
                "Button Explosion Trigger", "#FF5722",
                listOf(
                    "1. Turn the explosion trigger on and keep the effect armed.",
                    "2. The spectator names the digit that fires it.",
                    "3. The keypad buttons burst apart as the forced result appears."
                )
            ),
            binding.cardToxicSetting to Guide(
                "Toxic Time Force", "#FF2D55",
                listOf(
                    "1. Set the forced clock time in the configuration screen.",
                    "2. Ask the spectator to name any time of day.",
                    "3. The status bar clock and the calculator both land on your time."
                )
            ),
            binding.cardGhostSetting to Guide(
                "Ghost Typing Reveal", "#00E5FF",
                listOf(
                    "1. Arm Ghost Typing and lock the keypad.",
                    "2. Digits begin typing themselves on the display.",
                    "3. The finished number matches the spectator's secret choice."
                )
            ),
            binding.cardRecoverySetting to Guide(
                "Ghost Recovery", "#FF9800",
                listOf(
                    "1. Turn on Ghost Recovery switch in Select Active Magic Effect.",
                    "2. Perform any calculation with the spectator and press '='.",
                    "3. Tap backspace to delete the result digits down to 1 digit.",
                    "4. Wave over the sensor or press '=' again to magically restore the full result!"
                )
            ),
            binding.cardWallpaperMagicSetting to Guide(
                "Wallpaper & Voice Force", "#00FF66",
                listOf(
                    "1. Set the wallpaper target and enable the voice trigger.",
                    "2. Speak the trigger word or perform the wallpaper gesture.",
                    "3. The forced number appears on the home screen wallpaper."
                )
            ),
            binding.cardSubmitIdeaSetting to Guide(
                "Magic Idea & Query Hub", "#FFD700",
                listOf(
                    "1. Open the hub to send a new trick idea or a question to the developer.",
                    "2. Ideas submitted here shape the next Magic Calculator update."
                )
            )
        )

        for ((card, guide) in guides) {
            card.setOnClickListener { showGuide(guide.title, guide.color, guide.steps, isProOnly = true) }
        }
    }

    private data class Guide(val title: String, val color: String, val steps: List<String>)

    // ── Sensor triggers ──────────────────────────────────────────────────────

    private fun setupSensorTriggers() {
        binding.layoutSensorTriggerSection.visibility = View.VISIBLE

        val armed = settingsManager.enabledTriggers
        val triggers = listOf(
            binding.swTrigProximity to "PROXIMITY",
            binding.swTrigLight to "LIGHT",
            binding.swTrigMagnetic to "MAGNETIC",
            binding.swTrigShake to "SHAKE",
            binding.swTrigTilt to "TILT",
            binding.swTrigFaceDown to "FACE_DOWN",
            binding.swTrigGyro to "GYRO",
            binding.swTrigVolUp to "VOL_UP",
            binding.swTrigVolDown to "VOL_DOWN",
            binding.swTrigRotate5 to "ROTATE_FLIPS"
        )
        triggers.forEach { (sw, key) ->
            sw.isChecked = key in armed
            sw.setOnCheckedChangeListener { _, isChecked ->
                settingsManager.setTriggerEnabled(key, isChecked)
            }
        }

        // Clap and fingerprint would need microphone / biometric access, which this build has neither.
        listOf(
            binding.swTrigClap to ("Clap / Snap Trigger" to "Trigger magic effects hands-free with a clap or finger snap."),
            binding.swTrigFingerprint to ("Fingerprint Trigger" to "Secretly trigger revelations using the fingerprint sensor.")
        ).forEach { (sw, info) ->
            sw.setOnCheckedChangeListener(null)
            sw.isChecked = false
            sw.setOnClickListener {
                sw.isChecked = false
                ProPromoHelper.showProLockedDialog(this, info.first, info.second)
            }
        }
    }

    private fun setupProBanners() {
        val openPro: (View) -> Unit = { ProPromoHelper.confirmAndOpenPro(this) }
        binding.cardProBannerMagic.setOnClickListener(openPro)
        binding.btnGetProMagicBanner.setOnClickListener(openPro)
        binding.cardProBannerIcons.setOnClickListener(openPro)
        binding.cardProBannerTheme.setOnClickListener(openPro)
    }

    // ── Identity mode, sliders, icons ────────────────────────────────────────

    private fun setupInstagramLink() {
        binding.cardInstagram.setOnClickListener {
            confirmExternalLink(
                title = "Open Instagram?",
                message = "This leaves the calculator and opens instagram.com/calculator.magic " +
                    "in your Instagram app or browser.",
                url = INSTAGRAM_URL
            )
        }
    }

    /** Pressing a link is a visible break out of the calculator disguise, so it asks first. */
    private fun confirmExternalLink(title: String, message: String, url: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setNegativeButton("Stay", null)
            .setPositiveButton("Open") { _, _ -> openUrl(url) }
            .show()
    }

    /**
     * Every external link in the app goes through here. The app holds no INTERNET permission, so
     * the only way anything leaves the device is the user handing a URL to another app.
     */
    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
            // No browser / handler on this device — nothing to do, and no toast in this build.
        }
    }

    /** Stores require the privacy policy to be reachable from inside the app. */
    private fun setupPrivacyLink() {
        binding.tvAppVersion.text = "Version " + currentVersionName()
        binding.cardPrivacyPolicy.setOnClickListener {
            confirmExternalLink(
                title = "Open Privacy Policy?",
                message = "This leaves the calculator and opens github.com in your browser to " +
                    "show the Magic Calculator privacy policy.",
                url = PRIVACY_POLICY_URL
            )
        }
    }

    private fun currentVersionName(): String = try {
        @Suppress("DEPRECATION")
        packageManager.getPackageInfo(packageName, 0).versionName ?: "1.0.0"
    } catch (_: Exception) {
        "1.0.0"
    }

    private fun setupIdentityMode() {
        binding.rbMagicCalc.isChecked = true

        // Dialer and Gallery identities are Pro-only features — snap back and prompt upgrade.
        listOf(
            binding.rbDialerMode to ("Dialer Mode" to "Disguise the app as a working phone dialer with secret number forces."),
            binding.rbGalleryMode to ("Gallery Vault Mode" to "Disguise the app as an ordinary photo gallery with hidden predictions.")
        ).forEach { (radio, info) ->
            radio.setOnClickListener {
                radio.isChecked = false
                binding.rbMagicCalc.isChecked = true
                ProPromoHelper.showProLockedDialog(this, info.first, info.second)
            }
        }
    }

    private fun setupSystemSliders() {
        binding.sbSensitivity.progress = settingsManager.shakeSensitivity.toInt()
        binding.sbVolume.progress = settingsManager.soundVolume
        binding.sbHaptic.progress = settingsManager.hapticIntensity
    }

    private fun saveSystemSettings() {
        settingsManager.shakeSensitivity = binding.sbSensitivity.progress.toFloat()
        settingsManager.soundVolume = binding.sbVolume.progress
        settingsManager.hapticIntensity = binding.sbHaptic.progress
    }

    private fun setupAppIconTab() {
        val cards = listOf(
            binding.cardIconCalculator to binding.imgIconCalculatorCheck,
            binding.cardIconCalendar to binding.imgIconCalendarCheck,
            binding.cardIconNotes to binding.imgIconNotesCheck,
            binding.cardIconSettings to binding.imgIconSettingsCheck,
            binding.cardIconMessages to binding.imgIconMessagesCheck
        )
        val proIcons = listOf(
            binding.cardIconCalendar to "Calendar Icon Disguise",
            binding.cardIconNotes to "Notes Icon Disguise",
            binding.cardIconSettings to "Settings Icon Disguise",
            binding.cardIconMessages to "Messages Icon Disguise"
        )
        binding.cardIconCalculator.setOnClickListener {
            cards.forEach { (_, other) ->
                other.setImageResource(R.drawable.ic_dot_empty)
                other.imageTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#55FFFFFF"))
            }
            binding.imgIconCalculatorCheck.setImageResource(R.drawable.ic_dot_filled)
            binding.imgIconCalculatorCheck.imageTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#00E5FF"))
        }
        proIcons.forEach { (card, name) ->
            card.setOnClickListener {
                ProPromoHelper.showProLockedDialog(
                    this,
                    name,
                    "Switch the home screen launcher icon to hide Magic Calculator in plain sight."
                )
            }
        }
    }

    // ── Tabs ─────────────────────────────────────────────────────────────────

    private fun setupTopBar() {
        binding.btnEditParams.setOnClickListener {
            hideAllTabs()
            binding.tabEdit.visibility = View.VISIBLE
            binding.tvTabTitle.text = "Edit Parameters"
        }
        binding.btnSettings.setOnClickListener {
            hideAllTabs()
            binding.tabSettingsOverlay.visibility = View.VISIBLE
            binding.tvTabTitle.text = "System Settings"
        }
        binding.btnCloseSettings.setOnClickListener {
            hideAllTabs()
            binding.tabMagic.visibility = View.VISIBLE
            binding.tvTabTitle.text = "Magic List"
        }
    }

    private fun setupNavigation() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_back -> {
                    saveSystemSettings()
                    returnToCalculator()
                    return@setOnItemSelectedListener false
                }
                else -> showTab(item.itemId)
            }
            true
        }
    }

    private fun showTab(itemId: Int) {
        hideAllTabs()
        when (itemId) {
            R.id.nav_magic -> {
                binding.tabMagic.visibility = View.VISIBLE
                binding.tvTabTitle.text = "Magic List"
            }
            R.id.nav_icons -> {
                binding.tabIcons.visibility = View.VISIBLE
                binding.tvTabTitle.text = "App Icons"
            }
            R.id.nav_theme -> {
                binding.tabTheme.visibility = View.VISIBLE
                binding.tvTabTitle.text = "Theme"
            }
        }
    }

    private fun hideAllTabs() {
        binding.tabMagic.visibility = View.GONE
        binding.tabEdit.visibility = View.GONE
        binding.tabIcons.visibility = View.GONE
        binding.tabTheme.visibility = View.GONE
        binding.tabSettingsOverlay.visibility = View.GONE
    }

    private fun returnToCalculator() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
        finish()
    }

    // ── Sensor Lab (live diagnostics) ────────────────────────────────────────

    private fun setupSensorLab() {
        val tested = listOf(
            Sensor.TYPE_PROXIMITY to "Proximity (Wave Trick)",
            Sensor.TYPE_LIGHT to "Light (Shadow Trick)",
            Sensor.TYPE_MAGNETIC_FIELD to "Magnetometer (Magnetic Ring)",
            Sensor.TYPE_ACCELEROMETER to "Accelerometer (Shake/Tilt/Flip)",
            Sensor.TYPE_GYROSCOPE to "Gyroscope (Spin Trick)",
            Sensor.TYPE_PRESSURE to "Barometer (Blow Trick)"
        )
        for ((type, name) in tested) {
            val sensor = sensorManager.getDefaultSensor(type)
            addSensorRow(type.toString(), name, available = sensor != null)
            if (sensor != null) {
                sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
            }
        }

        listOf(
            "VOL_UP" to "Volume UP Button",
            "VOL_DOWN" to "Volume DOWN Button",
            "FACE_DOWN" to "Orientation (Face Down)",
            "CLAP" to "Microphone (Clap/Snap)",
            "FINGERPRINT" to "Fingerprint Sensor"
        ).forEach { (id, name) -> addSensorRow(id, name, available = true, status = "READY") }
    }

    private fun addSensorRow(id: String, name: String, available: Boolean, status: String = "ONLINE") {
        val row = LayoutInflater.from(this).inflate(R.layout.item_sensor_test, binding.sensorListContainer, false)
        val tvName = row.findViewById<TextView>(R.id.tvSensorName)
        val tvStatus = row.findViewById<TextView>(R.id.tvSensorStatus)
        val tvValue = row.findViewById<TextView>(R.id.tvSensorValue)

        tvName.text = name
        if (available) {
            tvStatus.text = status
            tvStatus.setTextColor(if (status == "READY") Color.CYAN else Color.parseColor("#00FF66"))
            sensorValues[id] = tvValue
        } else {
            tvStatus.text = "NOT FOUND"
            tvStatus.setTextColor(Color.RED)
            tvValue.text = "Missing"
        }
        binding.sensorListContainer.addView(row)
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_PROXIMITY ->
                sensorValues["${Sensor.TYPE_PROXIMITY}"]?.text =
                    if (event.values[0] < event.sensor.maximumRange) "NEAR (Hand detected!)" else "FAR"

            Sensor.TYPE_LIGHT ->
                sensorValues["${Sensor.TYPE_LIGHT}"]?.text = "Light Level: ${event.values[0]} lux"

            Sensor.TYPE_MAGNETIC_FIELD -> {
                val strength = sqrt(
                    (event.values[0] * event.values[0] +
                        event.values[1] * event.values[1] +
                        event.values[2] * event.values[2]).toDouble()
                )
                sensorValues["${Sensor.TYPE_MAGNETIC_FIELD}"]?.text =
                    "Mag Field: ${String.format("%.1f", strength)} uT"
            }

            Sensor.TYPE_ACCELEROMETER -> {
                val z = event.values[2]
                sensorValues["${Sensor.TYPE_ACCELEROMETER}"]?.text =
                    "X: ${String.format("%.1f", event.values[0])}, " +
                        "Y: ${String.format("%.1f", event.values[1])}, Z: ${String.format("%.1f", z)}"

                val faceDown = sensorValues["FACE_DOWN"] ?: return
                if (z < -8.5) {
                    faceDown.text = "FACE DOWN"
                    faceDown.setTextColor(Color.YELLOW)
                } else {
                    faceDown.text = "Normal"
                    faceDown.setTextColor(Color.GRAY)
                }
            }

            else ->
                sensorValues["${event.sensor.type}"]?.text = "Val: ${event.values[0]}"
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP -> {
                volumeUpCount++
                sensorValues["VOL_UP"]?.text = "Pressed: $volumeUpCount times"
                return true
            }
            KeyEvent.KEYCODE_VOLUME_DOWN -> {
                volumeDownCount++
                sensorValues["VOL_DOWN"]?.text = "Pressed: $volumeDownCount times"
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    // ── Lifecycle ────────────────────────────────────────────────────────────

    override fun onResume() {
        super.onResume()
        syncMagicSwitches()
        updateSimpleMagicUIColors()
    }

    override fun onPause() {
        super.onPause()
        saveSystemSettings()
    }

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
    }

    companion object {
        const val INSTAGRAM_URL = "https://www.instagram.com/calculator.magic/"

        /**
         * Must be byte-for-byte the same URL that is entered in the store console's
         * "Privacy Policy" field, and must render as readable text, not source code.
         * GitHub's blob view formats `.md` files; it does not format `.html`.
         * The content is `privacy-policy/privacy.md` in this repo.
         */
        const val PRIVACY_POLICY_URL = "https://github.com/AbhishekTha-551024/repo/blob/main/privacy.md"
    }
}
