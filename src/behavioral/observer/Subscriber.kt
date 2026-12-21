package behavioral.observer

class Subscriber(private val name: String) : Observer {
    override fun handleEvent(vacancies: List<String>) {
        println("Dear $name, we have some changes in vacancies: \n $vacancies \n ===============================")
    }

}