package com.example.ui.calculator

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.VaultPreferencesRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.DecimalFormat

sealed class CalculatorEvent {
    object UnlockVault : CalculatorEvent()
    data class ShowToast(val message: String) : CalculatorEvent()
}

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepository = VaultPreferencesRepository(application)

    private val _displayExpression = MutableStateFlow("")
    val displayExpression: StateFlow<String> = _displayExpression.asStateFlow()

    private val _currentInput = MutableStateFlow("0")
    val currentInput: StateFlow<String> = _currentInput.asStateFlow()

    private val _lastResult = MutableStateFlow<String?>(null)
    val lastResult: StateFlow<String?> = _lastResult.asStateFlow()

    private val _events = MutableSharedFlow<CalculatorEvent>()
    val events: SharedFlow<CalculatorEvent> = _events.asSharedFlow()

    private var pendingOperator: String? = null
    private var previousValue: Double? = null
    private var isNewInput = true
    private var secretBuffer = StringBuilder()

    private val numberFormatter = DecimalFormat("#,##0.######")

    fun onNumberClick(digit: String) {
        secretBuffer.append(digit)
        if (secretBuffer.length > 10) {
            secretBuffer.deleteAt(0)
        }

        if (isNewInput || _currentInput.value == "0") {
            _currentInput.value = digit
            isNewInput = false
        } else {
            if (_currentInput.value.length < 12) {
                _currentInput.value += digit
            }
        }
    }

    fun onDecimalClick() {
        if (isNewInput) {
            _currentInput.value = "0."
            isNewInput = false
        } else if (!_currentInput.value.contains(".")) {
            _currentInput.value += "."
        }
    }

    fun onOperatorClick(op: String) {
        secretBuffer.clear()
        val currentValue = _currentInput.value.toDoubleOrNull() ?: 0.0

        if (previousValue != null && pendingOperator != null && !isNewInput) {
            val result = calculateResult(previousValue!!, currentValue, pendingOperator!!)
            previousValue = result
            _currentInput.value = formatResult(result)
        } else {
            previousValue = currentValue
        }

        pendingOperator = op
        _displayExpression.value = "${formatResult(previousValue!!)} $op"
        isNewInput = true
    }

    fun onEqualsClick() {
        val inputCandidate = secretBuffer.toString().trim()
        val currentInputVal = _currentInput.value.trim()

        // Check secret PIN match
        if (prefsRepository.verifyPin(inputCandidate) || prefsRepository.verifyPin(currentInputVal)) {
            secretBuffer.clear()
            _currentInput.value = "0"
            _displayExpression.value = ""
            isNewInput = true
            viewModelScope.launch {
                _events.emit(CalculatorEvent.UnlockVault)
            }
            return
        }

        secretBuffer.clear()

        // Standard calculator evaluation
        val secondValue = _currentInput.value.toDoubleOrNull()
        if (previousValue != null && pendingOperator != null && secondValue != null) {
            val result = calculateResult(previousValue!!, secondValue, pendingOperator!!)
            val formattedResult = formatResult(result)
            
            _displayExpression.value = "${formatResult(previousValue!!)} $pendingOperator ${formatResult(secondValue)} ="
            _currentInput.value = formattedResult
            _lastResult.value = formattedResult
            
            previousValue = null
            pendingOperator = null
            isNewInput = true
        }
    }

    fun onClearClick() {
        secretBuffer.clear()
        _currentInput.value = "0"
        isNewInput = true
    }

    fun onAllClearClick() {
        secretBuffer.clear()
        _currentInput.value = "0"
        _displayExpression.value = ""
        previousValue = null
        pendingOperator = null
        _lastResult.value = null
        isNewInput = true
    }

    fun onBackspaceClick() {
        if (secretBuffer.isNotEmpty()) {
            secretBuffer.deleteCharAt(secretBuffer.length - 1)
        }
        if (_currentInput.value.isNotEmpty() && _currentInput.value != "0") {
            _currentInput.value = _currentInput.value.dropLast(1)
            if (_currentInput.value.isEmpty() || _currentInput.value == "-") {
                _currentInput.value = "0"
                isNewInput = true
            }
        }
    }

    fun onToggleSignClick() {
        val valDouble = _currentInput.value.toDoubleOrNull() ?: return
        if (valDouble != 0.0) {
            val inverted = -valDouble
            _currentInput.value = formatResult(inverted)
        }
    }

    fun onPercentageClick() {
        val valDouble = _currentInput.value.toDoubleOrNull() ?: return
        val percent = valDouble / 100.0
        _currentInput.value = formatResult(percent)
        isNewInput = true
    }

    private fun calculateResult(val1: Double, val2: Double, op: String): Double {
        return when (op) {
            "+" -> val1 + val2
            "−", "-" -> val1 - val2
            "×", "*" -> val1 * val2
            "÷", "/" -> if (val2 != 0.0) val1 / val2 else Double.NaN
            else -> val2
        }
    }

    private fun formatResult(num: Double): String {
        if (num.isNaN()) return "Error"
        if (num.isInfinite()) return "Error"
        return if (num % 1.0 == 0.0) {
            num.toLong().toString()
        } else {
            numberFormatter.format(num)
        }
    }

    fun getCurrentPin(): String = prefsRepository.getPin()

    fun updatePin(newPin: String) {
        prefsRepository.setPin(newPin)
    }
}
