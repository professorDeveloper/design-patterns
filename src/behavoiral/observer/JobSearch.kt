package behavoiral.observer

fun main(args: Array<String>) {
    val pyDevJobSite = PythonDevJobSite()
    pyDevJobSite.addVacancy("Python Developer Strong Junior")
    pyDevJobSite.addVacancy("Python Developer Middle")
    pyDevJobSite.addVacancy("Python Developer Senior")

    val subscriber = Subscriber("Azamov")
    pyDevJobSite.addObserver(subscriber)
    pyDevJobSite.addVacancy("Python Developer Strong Junior")

}