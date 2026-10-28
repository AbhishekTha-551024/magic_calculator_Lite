package com.magiclite.calculator.feature.calculator.data.repository

import com.magiclite.calculator.feature.calculator.domain.repository.CalculatorRepository
import com.magiclite.calculator.core.logic.MagicEngine

class CalculatorRepositoryImpl(
    private val magicEngine: MagicEngine = MagicEngine()
) : CalculatorRepository {

    override fun identifyTrick(input: String, customTrigger: String): MagicEngine.TrickType {
        return magicEngine.identifyTrick(input, customTrigger)
    }

    override fun performMagic(
        input: String,
        type: MagicEngine.TrickType,
        forcedPhone: String,
        forcedLucky: String,
        flipResult: String
    ): MagicEngine.TrickResult {
        return magicEngine.performMagic(input, type, forcedPhone, forcedLucky, flipResult)
    }
}
