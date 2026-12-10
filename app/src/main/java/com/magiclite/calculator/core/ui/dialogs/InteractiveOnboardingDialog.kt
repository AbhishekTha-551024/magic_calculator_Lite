package com.magiclite.calculator.core.ui.dialogs

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.magiclite.calculator.R
import com.magiclite.calculator.core.logic.SettingsManager

/**
 * InteractiveOnboardingDialog
 *
 * Step-by-step interactive onboarding masterclass for new magicians — five core steps covering the
 * disguise, the covert backstage entry, the number forces and the sensor triggers. The tour ends by
 * handing the magician back to the calculator, where the `%` key is spotlighted until they hold it.
 */
object InteractiveOnboardingDialog {

    private enum class TryAction { Dismiss, Backstage }

    private data class OnboardingStep(
        val title: String,
        val description: String,
        val iconRes: Int,
        val accentColor: String,
        val badgeText: String,
        val hintHeader: String,
        val hintBody: String,
        val tryButtonText: String? = null,
        val tryAction: TryAction? = null
    )

    fun show(
        activity: Activity,
        settingsManager: SettingsManager,
        onDismiss: (() -> Unit)? = null
    ) {
        if (activity.isFinishing || activity.isDestroyed) return

        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_interactive_onboarding)

        dialog.window?.apply {
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setDimAmount(0.88f)
        }

        val steps = getFreeSteps()
        var currentStepIndex = 0

        val tvBadge = dialog.findViewById<TextView>(R.id.tvTourBadge)
        val btnSkip = dialog.findViewById<TextView>(R.id.btnTourSkip)
        val imgHeroIcon = dialog.findViewById<ImageView>(R.id.imgTourHeroIcon)
        val tvTitle = dialog.findViewById<TextView>(R.id.tvTourTitle)
        val tvDesc = dialog.findViewById<TextView>(R.id.tvTourDescription)
        val tvHintHeader = dialog.findViewById<TextView>(R.id.tvTourHintHeader)
        val tvHintBody = dialog.findViewById<TextView>(R.id.tvTourHintBody)
        val btnTry = dialog.findViewById<Button>(R.id.btnTourTryAction)
        val layoutDots = dialog.findViewById<LinearLayout>(R.id.layoutTourDots)
        val btnPrevious = dialog.findViewById<Button>(R.id.btnTourPrevious)
        val btnNext = dialog.findViewById<Button>(R.id.btnTourNext)

        fun setupDots() {
            layoutDots.removeAllViews()
            for (i in steps.indices) {
                val dot = ImageView(activity).apply {
                    val size = if (i == currentStepIndex) 24 else 18
                    layoutParams = LinearLayout.LayoutParams(size, 8).apply {
                        setMargins(6, 0, 6, 0)
                    }
                    setImageResource(if (i == currentStepIndex) R.drawable.dot_active else R.drawable.dot_inactive)
                }
                layoutDots.addView(dot)
            }
        }

        fun completeTour() {
            settingsManager.onboardingSeen = true
            dialog.dismiss()
            onDismiss?.invoke()
        }

        fun updateUI() {
            val step = steps[currentStepIndex]
            val accent = Color.parseColor(step.accentColor)

            tvBadge.text = step.badgeText
            imgHeroIcon.setImageResource(step.iconRes)
            imgHeroIcon.setColorFilter(accent)
            tvTitle.text = step.title
            tvDesc.text = step.description
            tvHintHeader.text = step.hintHeader
            tvHintHeader.setTextColor(accent)
            tvHintBody.text = step.hintBody

            if (step.tryButtonText != null && step.tryAction != null) {
                btnTry.visibility = View.VISIBLE
                btnTry.text = step.tryButtonText
                btnTry.backgroundTintList = android.content.res.ColorStateList.valueOf(accent)
                btnTry.setOnClickListener {
                    completeTour()
                    if (step.tryAction == TryAction.Backstage) {
                        activity.startActivity(
                            android.content.Intent(activity, com.magiclite.calculator.SecretActivity::class.java)
                        )
                    }
                }
            } else {
                btnTry.visibility = View.GONE
            }

            btnPrevious.visibility = if (currentStepIndex > 0) View.VISIBLE else View.INVISIBLE
            btnNext.text = if (currentStepIndex == steps.size - 1) {
                "Finish & Start Performing 🪄"
            } else {
                "Next Step →"
            }
            btnNext.backgroundTintList = android.content.res.ColorStateList.valueOf(accent)

            setupDots()
        }

        btnNext.setOnClickListener {
            if (currentStepIndex < steps.size - 1) {
                currentStepIndex++
                updateUI()
            } else {
                completeTour()
            }
        }

        btnPrevious.setOnClickListener {
            if (currentStepIndex > 0) {
                currentStepIndex--
                updateUI()
            }
        }

        btnSkip.visibility = View.GONE
        btnSkip.setOnClickListener { completeTour() }

        dialog.setCancelable(false)
        updateUI()
        dialog.show()
    }

    private fun getFreeSteps(): List<OnboardingStep> {
        return listOf(
            OnboardingStep(
                title = "The Invisible Disguise",
                description = "To any spectator, this app appears as a completely innocent standard " +
                    "calculator that accurately computes everyday math.",
                iconRes = R.drawable.ic_magic,
                accentColor = "#00E5FF",
                badgeText = "LITE DEMO TOUR • 1 / 5",
                hintHeader = "💡 INNOCENT CALCULATOR LOOK (LITE DEMO)",
                hintBody = "This Lite edition is a free demo with 3 core tricks. Let spectators type " +
                    "25 + 25 = 50 to establish 100% credibility.",
                tryButtonText = "✨ Test Display Feedback",
                tryAction = TryAction.Dismiss
            ),
            OnboardingStep(
                title = "Secret Master Backdoor (Hold %)",
                description = "Press and HOLD the '%' key on the calculator for a moment to unlock your " +
                    "secret backstage control panel. No code to remember.",
                iconRes = R.drawable.ic_lock,
                accentColor = "#FFD700",
                badgeText = "MAGICIAN TOUR • 2 / 5",
                hintHeader = "🔐 COVERT BACKDOOR ENTRY",
                hintBody = "The backdoor gesture is 100% invisible to spectators — nothing ever changes " +
                    "on the display.",
                tryButtonText = "🔑 Hold The % Key",
                tryAction = TryAction.Dismiss
            ),
            OnboardingStep(
                title = "Core Number Forces",
                description = "Easily force numbers with Digital Flip (66 flips to 99), Lucky Number (777) " +
                    "or Phone Number Force.",
                iconRes = R.drawable.ic_theme,
                accentColor = "#FF2D55",
                badgeText = "MAGICIAN TOUR • 3 / 5",
                hintHeader = "🎲 MENTALISM NUMBER FORCES",
                hintBody = "Customize your forced phone number and trigger values under the " +
                    "'Edit Parameters' tab.",
                tryButtonText = "📱 Open Backstage",
                tryAction = TryAction.Backstage
            ),
            OnboardingStep(
                title = "Invisible Sensor Triggers",
                description = "Trigger revelations hands-free using Proximity, Light Shadow, Magnet, Shake, " +
                    "Tilt, Face Down, Gyro Spin or the Volume keys.",
                iconRes = R.drawable.ic_settings,
                accentColor = "#00FF66",
                badgeText = "MAGICIAN TOUR • 4 / 5",
                hintHeader = "📡 SENSOR DIAGNOSTICS",
                hintBody = "Arm your gestures under 'Select Trigger Sensor' in the backstage, then perform " +
                    "the move to secretly morph the calculated result.",
                tryButtonText = "🌊 Arm A Trigger",
                tryAction = TryAction.Backstage
            ),
            OnboardingStep(
                title = "Your Turn: Hold The % Key",
                description = "Close this tour and look at the calculator: the '%' key starts glowing. " +
                    "Press and HOLD it — the backstage panel is on the other side.",
                iconRes = R.drawable.ic_hold,
                accentColor = "#FFD700",
                badgeText = "LITE DEMO TOUR • 5 / 5",
                hintHeader = "🔑 DO IT NOW — HOLD % (PRO AT MAGICCALCS.IN)",
                hintBody = "Keep your finger on the glowing '%' key until it vibrates. Want all 12+ " +
                    "tricks, Dialer/Gallery disguises & icon stealth? Get Pro at magiccalcs.in!",
                tryButtonText = "🔑 Show Me The Glowing Key",
                tryAction = TryAction.Dismiss
            )
        )
    }
}
