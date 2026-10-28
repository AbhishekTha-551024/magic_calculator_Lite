package com.magiclite.calculator.core.logic.strategies

import com.magiclite.calculator.core.logic.MagicEngine

/**
 * Central registry managing all extensible magic trick strategies.
 * Adding or modifying tricks in future updates requires registering them here.
 */
class MagicRegistry {

    private val strategies = mutableMapOf<String, MagicTrickStrategy>()

    init {
        registerDefaultStrategies()
    }

    private fun registerDefaultStrategies() {
        register(DigitFlipStrategy())
        register(LuckyNumberStrategy())
        register(PhoneNumberForceStrategy())
    }

    fun register(strategy: MagicTrickStrategy) {
        strategies[strategy.id] = strategy
    }

    fun getStrategy(id: String): MagicTrickStrategy? {
        return strategies[id]
    }

    fun getAllStrategies(): List<MagicTrickStrategy> {
        return strategies.values.toList()
    }



    /**
     * Executes the strategy by key, or falls back to no-op.
     */
    fun executeTrick(id: String, input: String, context: MagicExecutionContext): MagicExecutionResult? {
        return strategies[id]?.execute(input, context)
    }

    companion object {
        @Volatile
        private var instance: MagicRegistry? = null

        fun getInstance(): MagicRegistry {
            return instance ?: synchronized(this) {
                instance ?: MagicRegistry().also { instance = it }
            }
        }
    }
}
