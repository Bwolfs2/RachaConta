package dev.bwolf.rachaconta

import dev.bwolf.rachaconta.data.ExpenseModel
import dev.bwolf.rachaconta.data.SplitCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SplitCalculatorTest {

    private val delta = 0.001

    @Test
    fun calculate_exemploDoEnunciado_retornaVinteTrintaEVinte() {
        // Arrange: jantar 45 + bebida compartilhada 15 + bebida individual de José 10
        val inputPeople = listOf("Maria da Silva", "José Pereira", "Pedro Lima")
        val inputExpenses = listOf(
            ExpenseModel(valor = 45.0, isCompartilhada = true),
            ExpenseModel(valor = 15.0, isCompartilhada = true),
            ExpenseModel(valor = 10.0, isCompartilhada = false, quemPaga = "José Pereira")
        )

        // Act
        val actualResults = SplitCalculator.calculate(inputPeople, inputExpenses)

        // Assert
        assertEquals(20.0, actualResults[0].totalAmount, delta)
        assertEquals(30.0, actualResults[1].totalAmount, delta)
        assertEquals(20.0, actualResults[2].totalAmount, delta)
        assertEquals(10.0, actualResults[1].individualAmount, delta)
    }

    @Test
    fun calculate_apenasDespesasCompartilhadas_dividePorIgual() {
        // Arrange
        val inputPeople = listOf("Ana", "Bia", "Caio")
        val inputExpenses = listOf(ExpenseModel(valor = 90.0, isCompartilhada = true))

        // Act
        val actualResults = SplitCalculator.calculate(inputPeople, inputExpenses)

        // Assert
        assertTrue(actualResults.all { kotlin.math.abs(it.totalAmount - 30.0) < delta })
    }

    @Test
    fun calculate_semPessoas_retornaListaVazia() {
        // Arrange
        val inputExpenses = listOf(ExpenseModel(valor = 50.0, isCompartilhada = true))

        // Act
        val actualResults = SplitCalculator.calculate(emptyList(), inputExpenses)

        // Assert
        assertTrue(actualResults.isEmpty())
    }

    @Test
    fun calculate_semDespesas_todosPagamZero() {
        // Arrange
        val inputPeople = listOf("Ana", "Bia")

        // Act
        val actualResults = SplitCalculator.calculate(inputPeople, emptyList())

        // Assert
        assertTrue(actualResults.all { it.totalAmount == 0.0 })
    }

    @Test
    fun calculate_despesaIndividualDePessoaForaDoRateio_eIgnorada() {
        // Arrange
        val inputPeople = listOf("Ana")
        val inputExpenses = listOf(
            ExpenseModel(valor = 12.0, isCompartilhada = false, quemPaga = "Fulano")
        )

        // Act
        val actualResults = SplitCalculator.calculate(inputPeople, inputExpenses)

        // Assert
        assertEquals(0.0, actualResults.single().totalAmount, delta)
    }
}
