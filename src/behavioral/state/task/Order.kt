package behavioral.state.task

import behavioral.state.task.states.Created
import behavioral.state.task.states.OrderState

class Order {
    private var state: OrderState = Created()

    fun printStatus() {
        state.printStatus()
    }

    fun nextState() {
        state = state.next()
    }
}