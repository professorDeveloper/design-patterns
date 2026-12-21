package behavioral.state.task

fun main() {
    val order = Order()
    order.printStatus()
    repeat(4) {
        order.nextState()
        order.printStatus()
    }
}
