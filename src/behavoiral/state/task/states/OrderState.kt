package behavoiral.state.task.states

interface OrderState {
    fun printStatus()
    fun next(): OrderState
}