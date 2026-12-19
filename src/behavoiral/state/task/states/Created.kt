package behavoiral.state.task.states

class Created: OrderState {
    override fun printStatus() {
        println("Order created")
    }

    override fun next(): OrderState {
        return Paid()
    }
}