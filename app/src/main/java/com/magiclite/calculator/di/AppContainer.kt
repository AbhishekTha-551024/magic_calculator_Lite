package com.magiclite.calculator.di

import android.content.Context
import com.magiclite.calculator.MagicApplication
import com.magiclite.calculator.core.audio.SoundManager
import com.magiclite.calculator.core.haptic.HapticManager
import com.magiclite.calculator.core.logic.MagicEngine
import com.magiclite.calculator.core.logic.SettingsManager
import com.magiclite.calculator.core.logic.strategies.MagicRegistry
import com.magiclite.calculator.feature.calculator.data.repository.CalculatorRepositoryImpl
import com.magiclite.calculator.feature.calculator.domain.repository.CalculatorRepository

/**
 * Dependency Injection Container / Service Locator.
 * Centralizes lifecycle management and singleton injection across the app.
 */
class AppContainer(private val context: Context) {

    val settingsManager: SettingsManager by lazy {
        SettingsManager(context)
    }

    val soundManager: SoundManager by lazy {
        SoundManager(context)
    }

    val hapticManager: HapticManager by lazy {
        HapticManager(context)
    }

    val magicRegistry: MagicRegistry by lazy {
        MagicRegistry.getInstance()
    }

    val magicEngine: MagicEngine by lazy {
        MagicEngine(magicRegistry)
    }

    val calculatorRepository: CalculatorRepository by lazy {
        CalculatorRepositoryImpl(magicEngine)
    }
}

// ── Convenient Extensions for Android Components ───────────────────────────

val Context.appContainer: AppContainer
    get() = (applicationContext as MagicApplication).appContainer
