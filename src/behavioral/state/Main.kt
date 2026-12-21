package behavioral.state

fun main() {
    val human = Human()
    repeat(4) {
        human.justDoIt()
        human.changeActivity()
    }
}
