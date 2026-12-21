package behavioral.mediator.ui_components.mediator.impl

import behavioral.mediator.ui_components.mediator.Mediator

class Button(mediator: Mediator) : Component(mediator) {
    fun click() {
        mediator.notify(this, "click")
    }
}