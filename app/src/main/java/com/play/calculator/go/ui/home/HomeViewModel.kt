package com.play.calculator.go.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.play.calculator.go.domain.model.CalculatorUiState
import com.play.calculator.go.domain.usecase.EvaluateExpressionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val evaluateExpressionUseCase: EvaluateExpressionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent: SharedFlow<UiEvent> = _uiEvent.asSharedFlow()

    private var lastStreakButton: String? = null
    private var streakCount = 0

    private fun handleStreak(buttonName: String, toastMessage: String) {
        if (lastStreakButton == buttonName) {
            streakCount++
        } else {
            lastStreakButton = buttonName
            streakCount = 1
        }

        if (streakCount == 3) {
            viewModelScope.launch {
                _uiEvent.emit(UiEvent.ShowToast(toastMessage))
            }
            streakCount = 0
            lastStreakButton = null
        }
    }

    private fun resetStreak() {
        lastStreakButton = null
        streakCount = 0
    }

    fun onAction(action: CalculatorAction) {
        when (action) {
            is CalculatorAction.Clear -> {
                resetStreak()
                _uiState.update { CalculatorUiState(expression = "0", result = "", isResultDisplayed = false) }
            }
            is CalculatorAction.Delete -> {
                resetStreak()
                _uiState.update { state ->
                    if (state.isResultDisplayed) {
                        CalculatorUiState(expression = "0", result = "", isResultDisplayed = false)
                    } else {
                        val expr = state.expression
                        if (expr.length <= 1 || expr == "Error") {
                            state.copy(expression = "0", result = "")
                        } else {
                            state.copy(expression = expr.dropLast(1))
                        }
                    }
                }
            }
            is CalculatorAction.Number -> {
                resetStreak()
                _uiState.update { state ->
                    if (state.isResultDisplayed) {
                        CalculatorUiState(expression = action.number, result = "", isResultDisplayed = false)
                    } else {
                        val expr = state.expression
                        val newExpr = if (expr == "0" || expr == "Error") action.number else expr + action.number
                        state.copy(expression = newExpr)
                    }
                }
            }
            is CalculatorAction.Operator -> {
                if (action.operator == "÷") {
                    handleStreak("÷", "Divide streak")
                } else if (action.operator == "×") {
                    handleStreak("×", "Multiply streak")
                } else {
                    resetStreak()
                }

                _uiState.update { state ->
                    val baseExpr = if (state.isResultDisplayed && state.result.isNotEmpty() && state.result != "Error") {
                        state.result
                    } else {
                        state.expression
                    }
                    val lastChar = baseExpr.lastOrNull()?.toString()
                    val newExpr = if (lastChar in listOf("+", "-", "×", "÷")) {
                        baseExpr.dropLast(1) + action.operator
                    } else {
                        baseExpr + action.operator
                    }
                    CalculatorUiState(expression = newExpr, result = "", isResultDisplayed = false)
                }
            }
            is CalculatorAction.Decimal -> {
                resetStreak()
                _uiState.update { state ->
                    if (state.isResultDisplayed) {
                        CalculatorUiState(expression = "0.", result = "", isResultDisplayed = false)
                    } else {
                        val expr = state.expression
                        val lastNumber = expr.split("+", "-", "×", "÷", "(", ")").lastOrNull() ?: ""
                        if (!lastNumber.contains(".")) {
                            state.copy(expression = expr + ".")
                        } else {
                            state
                        }
                    }
                }
            }
            is CalculatorAction.Parenthesis -> {
                resetStreak()
                _uiState.update { state ->
                    if (state.isResultDisplayed) {
                        CalculatorUiState(expression = action.parenthesis, result = "", isResultDisplayed = false)
                    } else {
                        val expr = state.expression
                        val newExpr = if (expr == "0") action.parenthesis else expr + action.parenthesis
                        state.copy(expression = newExpr)
                    }
                }
            }
            is CalculatorAction.ToggleSign -> {
                resetStreak()
                _uiState.update { state ->
                    val expr = if (state.isResultDisplayed && state.result.isNotEmpty()) state.result else state.expression
                    if (expr == "0" || expr == "Error") return@update state
                    val newExpr = if (expr.startsWith("-")) {
                        expr.removePrefix("-")
                    } else {
                        "-$expr"
                    }
                    state.copy(expression = newExpr, isResultDisplayed = false)
                }
            }
            is CalculatorAction.Percentage -> {
                resetStreak()
                _uiState.update { state ->
                    val expr = if (state.isResultDisplayed && state.result.isNotEmpty()) state.result else state.expression
                    if (expr == "Error") return@update state
                    state.copy(expression = "$expr%", isResultDisplayed = false)
                }
            }
            is CalculatorAction.Calculate -> {
                handleStreak("=", "Equal streak")
                viewModelScope.launch {
                    val currentExpr = _uiState.value.expression
                    val computedResult = evaluateExpressionUseCase(currentExpr)
                    _uiState.update {
                        it.copy(result = computedResult, isResultDisplayed = true)
                    }
                }
            }
        }
    }
}
