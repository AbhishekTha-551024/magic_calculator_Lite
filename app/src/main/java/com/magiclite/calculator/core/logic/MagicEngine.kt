package com.magiclite.calculator.core.logic

import com.magiclite.calculator.core.logic.strategies.MagicExecutionContext
import com.magiclite.calculator.core.logic.strategies.MagicRegistry

/**
 * The Brain of the Magic Calculator.
 * Identifies and performs magical transformations on numbers using [MagicRegistry] strategies.
 */
class MagicEngine(private val registry: MagicRegistry = MagicRegistry.getInstance()) {

    enum class TrickType {
        DIGIT_FLIP,         // custom trigger → custom result
        LUCKY,              // Any → forced lucky number
        PHONE_NUMBER_FORCE, // 10 digits → forced phone number
        NONE
    }

    data class TrickResult(
        val type: TrickType,
        val displayValue: String,
        val trickName: String,
        val description: String
    )

    /**
     * Identifies the best trick for the given input.
     */
    fun identifyTrick(input: String, customTrigger: String = "66"): TrickType {
        val cleaned = input.trim()
        return when {
            cleaned == customTrigger -> TrickType.DIGIT_FLIP
            cleaned == "7" || cleaned == "77" || cleaned == "777" -> TrickType.LUCKY
            cleaned.length == 10 && cleaned.all { it.isDigit() } -> TrickType.PHONE_NUMBER_FORCE
            else -> TrickType.NONE
        }
    }

    /**
     * Performs the magic transformation and returns a full TrickResult.
     */
    fun performMagic(
        input: String,
        type: TrickType,
        forcedPhone: String = "8815114272",
        forcedLucky: String = "777",
        flipResult: String = "699"
    ): TrickResult {
        val cleaned = input.trim()

        val strategyKey = when (type) {
            TrickType.DIGIT_FLIP -> "DIGIT_FLIP"
            TrickType.LUCKY -> "LUCKY"
            TrickType.PHONE_NUMBER_FORCE -> "PHONE_NUMBER_FORCE"
            else -> null
        }

        if (strategyKey != null) {
            val context = MagicExecutionContext(
                forcedPhoneNumber = forcedPhone,
                forcedLuckyNumber = forcedLucky,
                customFlipResult = flipResult
            )
            val res = registry.executeTrick(strategyKey, cleaned, context)
            if (res != null) {
                return TrickResult(
                    type = type,
                    displayValue = res.displayValue,
                    trickName = res.trickName,
                    description = res.description
                )
            }
        }

        return TrickResult(
            type = type,
            displayValue = cleaned,
            trickName = "No Trick",
            description = ""
        )
    }
}
