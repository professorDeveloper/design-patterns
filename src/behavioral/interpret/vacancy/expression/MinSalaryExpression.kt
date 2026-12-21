package behavioral.interpret.vacancy.expression

import behavioral.interpret.vacancy.data.model.Vacancy

class MinSalaryExpression(private val minSalary: Int) : Expression {
    override fun interpret(vacancy: Vacancy): Boolean {
        return vacancy.salary >= minSalary
    }
}