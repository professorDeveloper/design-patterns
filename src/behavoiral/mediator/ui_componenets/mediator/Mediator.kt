package behavoiral.mediator.ui_componenets.mediator

import behavoiral.mediator.ui_componenets.mediator.impl.Component

interface Mediator {
    fun notify(sender: Component, event: String)
}