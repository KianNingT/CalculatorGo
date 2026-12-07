package com.play.calculator.go.domain.model

data class CalculatorUiState(
    val expression: String = "0",
    val result: String = "",
    val isResultDisplayed: Boolean = false
)
