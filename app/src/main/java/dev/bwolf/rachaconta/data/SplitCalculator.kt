package dev.bwolf.rachaconta.data

/**
 * Calcula o rateio da conta: despesas compartilhadas são divididas igualmente entre
 * todas as pessoas e despesas individuais são cobradas apenas de quem as consumiu.
 */
object SplitCalculator {

    fun calculate(people: List<String>, expenses: List<ExpenseModel>): List<SplitResultModel> {
        val sharedTotal = expenses.filter { it.isCompartilhada }.sumOf { it.valor }
        val sharedPerPerson = if (people.isNotEmpty()) sharedTotal / people.size else 0.0

        return people.map { person ->
            val individualTotal = expenses
                .filter { !it.isCompartilhada && it.quemPaga == person }
                .sumOf { it.valor }
            SplitResultModel(
                name = person,
                sharedAmount = sharedPerPerson,
                individualAmount = individualTotal,
                totalAmount = sharedPerPerson + individualTotal
            )
        }
    }
}
