package behavioral.observer

class PythonDevJobSite : Observed {
    private val vacancies = arrayListOf<String>()
   private val subscribers = arrayListOf<Observer>()

    fun addVacancy(vacancy: String) {
        vacancies.add(vacancy)
        notifyObservers()
    }

    fun removeVacancy(vacancy: String) {
        vacancies.remove(vacancy)
        notifyObservers()
    }

    override fun addObserver(observer: Observer) {
        subscribers.add(observer)
    }

    override fun removeObserver(observer: Observer) {
        subscribers.remove(observer)
    }

    override fun notifyObservers() {
        subscribers.forEach { it.handleEvent(vacancies) }
    }

}