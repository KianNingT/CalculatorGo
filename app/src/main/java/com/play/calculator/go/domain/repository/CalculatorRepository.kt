package com.play.calculator.go.domain.repository

interface CalculatorRepository {
    suspend fun evaluate(expression: String): String
}
