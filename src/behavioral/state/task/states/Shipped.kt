package behavioral.state.task.states

class Shipped: OrderState {
    override fun printStatus() {
        println("Order is shipped")
    }

    override fun next(): OrderState {
        return Delivered()
    }
}