package com.play.calculator.go.domain.usecase

import com.play.calculator.go.domain.repository.CalculatorRepository
import javax.inject.Inject

class EvaluateExpressionUseCase @Inject constructor(
    private val repository: CalculatorRepository
) {
    suspend operator fun invoke(expression: String): String {
        if (expression.isBlank() || expression == "0") return "0"
        return repository.evaluate(expression)
    }
}
