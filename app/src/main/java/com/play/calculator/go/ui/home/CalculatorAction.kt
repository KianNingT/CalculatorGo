package com.play.calculator.go.ui.home

sealed interface CalculatorAction {
    data class Number(val number: String) : CalculatorAction
    data class Operator(val operator: String) : CalculatorAction
    data object Clear : CalculatorAction
    data object Delete : CalculatorAction
    data object Decimal : CalculatorAction
    data object Calculate : CalculatorAction
    data class Parenthesis(val parenthesis: String) : CalculatorAction
    data object ToggleSign : CalculatorAction
    data object Percentage : CalculatorAction
}
