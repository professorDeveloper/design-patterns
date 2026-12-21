package behavioral.interpret.vacancy

import behavioral.interpret.vacancy.data.model.Vacancy
import behavioral.interpret.vacancy.data.storage.LocalDatabase
import behavioral.interpret.vacancy.expression.AndExpression
import behavioral.interpret.vacancy.expression.CategoryExpression
import behavioral.interpret.vacancy.expression.Expression
import behavioral.interpret.vacancy.expression.LocationExpression
import behavioral.interpret.vacancy.expression.MinSalaryExpression
import behavioral.interpret.vacancy.expression.OrExpression

fun main(args: Array<String>) {
    val category = CategoryExpression("IT")
    val minSalary = MinSalaryExpression(100000)
    val location = LocationExpression("Remote")
    val bestTrio = AndExpression(AndExpression(category, minSalary), location)
    printVacancies("IT AND salary >= 100000 AND Remote", bestTrio)

    val designOrAnalytics = OrExpression(CategoryExpression("Design"), CategoryExpression("Analytics"))
    val remoteCreative = AndExpression(designOrAnalytics, location)
    printVacancies("(Design OR Analytics) AND Remote", remoteCreative)
}

private fun printVacancies(title: String, rule: Expression) {
    val result: List<Vacancy> = LocalDatabase.vacancies.filter { rule.interpret(it) }
    println("============ $title ============")
    result.forEach {
        println("Vacancy:${it.title} | ${it.company} | Salary:${it.salary} | ${it.location}")
    }
}
