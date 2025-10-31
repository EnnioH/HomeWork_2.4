package com.example.homework_24

object CalculationHistory {
    private val calculations = mutableListOf<String>()

    fun addCalculation(calculation: String) {
        calculations.add(calculation)
        if (calculations.size > 10) {
            calculations.removeAt(0)
        }
    }

    fun getCalculations(): List<String> {
        return calculations.reversed()
    }

    fun clearHistory() {
        calculations.clear()
    }
}