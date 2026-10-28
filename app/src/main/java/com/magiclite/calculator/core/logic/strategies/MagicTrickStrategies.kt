package com.magiclite.calculator.core.logic.strategies

import com.magiclite.calculator.core.logic.MagicEngine

/**
 * 1. Digit Flip Strategy
 */
class DigitFlipStrategy : MagicTrickStrategy {
    override val id: String = "DIGIT_FLIP"
    override val displayName: String = "Digital Flip"

    override fun execute(input: String, context: MagicExecutionContext): MagicExecutionResult {
        return MagicExecutionResult(
            trickType = MagicEngine.TrickType.DIGIT_FLIP,
            displayValue = context.customFlipResult,
            trickName = displayName,
            description = "Magic has flipped the digits!"
        )
    }
}

/**
 * 2. Lucky Number Strategy
 */
class LuckyNumberStrategy : MagicTrickStrategy {
    override val id: String = "LUCKY"
    override val displayName: String = "Lucky Number"

    override fun execute(input: String, context: MagicExecutionContext): MagicExecutionResult {
        return MagicExecutionResult(
            trickType = MagicEngine.TrickType.LUCKY,
            displayValue = context.forcedLuckyNumber,
            trickName = displayName,
            description = "The universe chose ${context.forcedLuckyNumber} for you!"
        )
    }
}

/**
 * 3. Phone Number Force Strategy
 */
class PhoneNumberForceStrategy : MagicTrickStrategy {
    override val id: String = "PHONE_NUMBER_FORCE"
    override val displayName: String = "Phone Number Force"

    override fun execute(input: String, context: MagicExecutionContext): MagicExecutionResult {
        return MagicExecutionResult(
            trickType = MagicEngine.TrickType.PHONE_NUMBER_FORCE,
            displayValue = context.forcedPhoneNumber,
            trickName = displayName,
            description = "Magic has forced the phone number!"
        )
    }
}
