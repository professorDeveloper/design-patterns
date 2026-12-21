package behavioral.observer

interface Observer {
    fun handleEvent(vacancies: List<String>)
}