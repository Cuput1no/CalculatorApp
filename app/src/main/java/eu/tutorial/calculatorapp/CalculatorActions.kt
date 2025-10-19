package eu.tutorial.calculatorapp

sealed class CalculatorActions {
    data class Number( val number: Int) : CalculatorActions()
    object clear: CalculatorActions()
    object del: CalculatorActions()
    object decimal: CalculatorActions()
    object calculate: CalculatorActions()

    data class Operation(val operation: CalculatorOperation) : CalculatorActions()
}