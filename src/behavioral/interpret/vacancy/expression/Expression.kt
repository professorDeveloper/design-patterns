package behavioral.interpret.vacancy.expression

import behavioral.interpret.vacancy.data.model.Vacancy

interface Expression {
    fun interpret(vacancy: Vacancy): Boolean
}