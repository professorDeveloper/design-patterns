package behavioral.interpret.vacancy.expression

import behavioral.interpret.vacancy.data.model.Vacancy

class LocationExpression(private val location: String) : Expression {
    override fun interpret(vacancy: Vacancy): Boolean {
        return vacancy.location.equals(location, ignoreCase = true)
    }
}