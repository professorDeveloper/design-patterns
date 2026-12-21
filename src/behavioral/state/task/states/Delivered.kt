package behavioral.state.task.states

class Delivered: OrderState {
    override fun printStatus() {
        println("Order is delivered")
    }

    override fun next(): OrderState {
        println("Order is already delivered")
        return this
    }
}