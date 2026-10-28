package com.magiclite.calculator.feature.calculator.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.magiclite.calculator.core.logic.MagicEngine
import com.magiclite.calculator.core.logic.SettingsManager
import com.magiclite.calculator.di.appContainer
import com.magiclite.calculator.feature.calculator.domain.repository.CalculatorRepository

/**
 * State manager for the Magic Calculator.
 */
class MagicViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CalculatorRepository = application.appContainer.calculatorRepository
    private val settingsManager: SettingsManager = application.appContainer.settingsManager

    private val _displayText = MutableLiveData("0")
    val displayText: LiveData<String> = _displayText

    private val _formulaText = MutableLiveData("")
    val formulaText: LiveData<String> = _formulaText

    private val _magicTriggered = MutableLiveData<MagicEngine.TrickType>()
    val magicTriggered: LiveData<MagicEngine.TrickType> = _magicTriggered

    private var currentInput = ""
    private var firstOperand = 0.0
    private var currentOperator = ""
    private var isNewInput = true
    private var hasOperatorPending = false

    fun onNumberClick(number: String) {
        if (number == "." && currentInput.contains(".")) return
        if (number == "0" && currentInput == "0") return

        if (isNewInput) {
            currentInput = if (number == ".") "0." else number
            isNewInput = false
        } else {
            if (currentInput == "0" && number != ".") {
                currentInput = number
            } else {
                currentInput += number
            }
        }
        _displayText.value = currentInput
    }

    fun onOperatorClick(op: String) {
        if (currentInput.isNotEmpty() && hasOperatorPending && !isNewInput) {
            evaluateExpression()
        }

        if (currentInput.isNotEmpty()) {
            firstOperand = currentInput.toDoubleOrNull() ?: 0.0
        }
        currentOperator = op
        hasOperatorPending = true
        _formulaText.value = "${formatNumber(firstOperand)} $op"
        isNewInput = true
    }

    fun onEqualClick() {
        if (!hasOperatorPending || currentOperator.isEmpty()) return
        if (currentInput.isEmpty() || isNewInput) return

        val secondNum = currentInput.toDoubleOrNull() ?: 0.0
        _formulaText.value = "${formatNumber(firstOperand)} $currentOperator ${formatNumber(secondNum)} ="

        val result = when (currentOperator) {
            "+" -> firstOperand + secondNum
            "-" -> firstOperand - secondNum
            "*", "×" -> firstOperand * secondNum
            "/", "÷" -> {
                if (secondNum == 0.0) {
                    _displayText.value = "Error"
                    resetState()
                    return
                }
                firstOperand / secondNum
            }
            else -> secondNum
        }

        applyResult(result)
    }

    private fun resetState() {
        currentInput = ""
        currentOperator = ""
        hasOperatorPending = false
        isNewInput = true
    }

    private fun applyResult(result: Double) {
        val resultStr = formatNumber(result)

        if (magicIsEnabled() &&
            settingsManager.activeMagic == "PHONE_NUMBER_FORCE" &&
            settingsManager.forcedPhoneNumber.isNotEmpty()
        ) {
            currentInput = settingsManager.forcedPhoneNumber
            _displayText.value = currentInput
            _formulaText.value = ""
            _magicTriggered.value = MagicEngine.TrickType.PHONE_NUMBER_FORCE
            isNewInput = true
            hasOperatorPending = false
            return
        }

        _displayText.value = resultStr
        currentInput = resultStr
        currentOperator = ""
        hasOperatorPending = false
        isNewInput = true
    }

    fun onClearClick() {
        currentInput = ""
        firstOperand = 0.0
        currentOperator = ""
        hasOperatorPending = false
        isNewInput = true

        _displayText.value = "0"
        _formulaText.value = ""
    }

    fun wipeMagicMemory() = onClearClick()

    fun onPlusMinusClick() {
        if (currentInput.isEmpty() || currentInput == "0" || currentInput == "Error") return
        currentInput = if (currentInput.startsWith("-")) {
            currentInput.substring(1)
        } else {
            "-$currentInput"
        }
        _displayText.value = currentInput
    }

    fun onPercentClick() {
        if (currentInput.isEmpty() || currentInput == "Error") return
        val value = currentInput.toDoubleOrNull() ?: return
        applyResult(value / 100.0)
    }

    fun onBackspaceClick() {
        if (currentInput.isNotEmpty() && currentInput != "0") {
            currentInput = currentInput.dropLast(1)
            if (currentInput.isEmpty() || currentInput == "-") {
                currentInput = "0"
                isNewInput = true
            } else {
                isNewInput = false
            }
            _displayText.value = currentInput
        }
    }

    fun forceDisplay(text: String) {
        currentInput = text
        _displayText.value = text
        isNewInput = true
    }

    /** Applies the selected magic effect to whatever is currently on the display. */
    fun onHardwareTrigger(forcedValue: String? = null) {
        val currentDisplay = _displayText.value ?: return
        if (!magicIsEnabled()) return

        val trick = when (settingsManager.activeMagic) {
            "DIGIT_FLIP" -> MagicEngine.TrickType.DIGIT_FLIP
            "LUCKY" -> MagicEngine.TrickType.LUCKY
            "PHONE_NUMBER_FORCE" -> MagicEngine.TrickType.PHONE_NUMBER_FORCE
            else -> return
        }

        val result = repository.performMagic(
            input = currentDisplay,
            type = trick,
            forcedPhone = settingsManager.forcedPhoneNumber,
            forcedLucky = forcedValue ?: settingsManager.forcedLuckyNumber,
            flipResult = settingsManager.customFlipResult
        )

        _displayText.value = result.displayValue
        currentInput = result.displayValue
        _magicTriggered.value = trick
        isNewInput = true
    }

    fun onMagicConsumed() {
        _magicTriggered.value = MagicEngine.TrickType.NONE
    }

    private fun magicIsEnabled(): Boolean = settingsManager.activeMagic != "NONE"

    private fun evaluateExpression() {
        val secondNum = currentInput.toDoubleOrNull() ?: 0.0
        val result = when (currentOperator) {
            "+" -> firstOperand + secondNum
            "-" -> firstOperand - secondNum
            "*", "×" -> firstOperand * secondNum
            "/", "÷" -> {
                if (secondNum == 0.0) 0.0 else firstOperand / secondNum
            }
            else -> secondNum
        }
        val resultStr = formatNumber(result)
        _displayText.value = resultStr
        currentInput = resultStr
        firstOperand = result
    }

    private fun formatNumber(value: Double): String {
        return if (value % 1 == 0.0 && !value.isInfinite() && !value.isNaN() && value <= Long.MAX_VALUE && value >= Long.MIN_VALUE) {
            value.toLong().toString()
        } else {
            value.toString()
        }
    }
}
