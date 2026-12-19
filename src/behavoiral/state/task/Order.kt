package behavoiral.state.task

import behavoiral.state.task.states.Created
import behavoiral.state.task.states.OrderState

class Order {
    private var state: OrderState = Created()

    fun printStatus() {
        state.printStatus()
    }

    fun nextState() {
        state = state.next()
    }
}