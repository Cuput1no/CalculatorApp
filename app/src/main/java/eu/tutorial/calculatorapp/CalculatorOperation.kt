package eu.tutorial.calculatorapp

sealed class CalculatorOperation(val symbol: String) {
    object add: CalculatorOperation("+")
    object sub: CalculatorOperation("-")
    object mult: CalculatorOperation("*")
    object divide: CalculatorOperation("/")


}