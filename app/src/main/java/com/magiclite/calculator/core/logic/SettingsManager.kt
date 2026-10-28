package com.magiclite.calculator.core.logic

import android.content.Context
import android.content.SharedPreferences

/**
 * Persists user preferences for the lite Magic Calculator.
 */
class SettingsManager(private val context: Context) {

    private val prefs: SharedPreferences
        get() = context.getSharedPreferences("magic_calculator_settings", Context.MODE_PRIVATE)

    companion object {
        const val DEFAULT_SENSITIVITY = 15f
        const val DEFAULT_VOLUME = 80
        const val DEFAULT_HAPTIC = 80
        private const val DEFAULT_TRIGGERS = "PROXIMITY,SHAKE"
    }

    var shakeSensitivity: Float
        get() = prefs.getFloat("shake_sensitivity", DEFAULT_SENSITIVITY)
        set(value) = prefs.edit().putFloat("shake_sensitivity", value).apply()

    var soundVolume: Int
        get() = prefs.getInt("sound_volume", DEFAULT_VOLUME)
        set(value) = prefs.edit().putInt("sound_volume", value).apply()

    var hapticIntensity: Int
        get() = prefs.getInt("haptic_intensity", DEFAULT_HAPTIC)
        set(value) = prefs.edit().putInt("haptic_intensity", value).apply()

    /** DIGIT_FLIP, LUCKY, PHONE_NUMBER_FORCE or NONE */
    var activeMagic: String
        get() = prefs.getString("active_magic", "NONE") ?: "NONE"
        set(value) = prefs.edit().putString("active_magic", value).apply()

    /** Names of the reveal gestures the magician has armed. */
    var enabledTriggers: Set<String>
        get() = (prefs.getString("enabled_triggers", DEFAULT_TRIGGERS) ?: DEFAULT_TRIGGERS)
            .split(',')
            .filter { it.isNotEmpty() }
            .toSet()
        set(value) = prefs.edit().putString("enabled_triggers", value.joinToString(",")).apply()

    fun isTriggerEnabled(name: String): Boolean = name in enabledTriggers

    fun setTriggerEnabled(name: String, enabled: Boolean) {
        val current = enabledTriggers.toMutableSet()
        if (enabled) current.add(name) else current.remove(name)
        enabledTriggers = current
    }

    var forcedPhoneNumber: String
        get() = prefs.getString("forced_phone", "8815114272") ?: "8815114272"
        set(value) = prefs.edit().putString("forced_phone", value).apply()

    var forcedLuckyNumber: String
        get() = prefs.getString("forced_lucky", "777") ?: "777"
        set(value) = prefs.edit().putString("forced_lucky", value).apply()

    var customFlipTrigger: String
        get() = prefs.getString("flip_trigger", "66") ?: "66"
        set(value) = prefs.edit().putString("flip_trigger", value).apply()

    var customFlipResult: String
        get() = prefs.getString("flip_result", "99") ?: "99"
        set(value) = prefs.edit().putString("flip_result", value).apply()

    /** Gates the first-run magician tour. */
    var onboardingSeen: Boolean
        get() = prefs.getBoolean("onboarding_seen", false)
        set(value) = prefs.edit().putBoolean("onboarding_seen", value).apply()

    /** True once the magician has long-pressed `%` — stops the spotlight lesson for good. */
    var percentHintDone: Boolean
        get() = prefs.getBoolean("percent_hint_done", false)
        set(value) = prefs.edit().putBoolean("percent_hint_done", value).apply()
}
