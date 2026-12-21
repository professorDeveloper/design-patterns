package behavioral.state.task.states

class Paid: OrderState {
    override fun printStatus() {
        println("Order is paid")
    }

    override fun next(): OrderState {
        return Shipped()
    }
}