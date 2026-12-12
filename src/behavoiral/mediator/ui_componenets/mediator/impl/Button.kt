package behavoiral.mediator.ui_componenets.mediator.impl

import behavoiral.mediator.ui_componenets.mediator.Mediator

class Button(mediator: Mediator) : Component(mediator) {
    fun click() {
        mediator.notify(this, "click")
    }
}