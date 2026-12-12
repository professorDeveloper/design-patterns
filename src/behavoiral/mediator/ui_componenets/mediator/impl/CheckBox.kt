package behavoiral.mediator.ui_componenets.mediator.impl

import behavoiral.mediator.ui_componenets.mediator.Mediator

class CheckBox(mediator: Mediator) : Component(mediator) {
    var checked = false
    fun toggle() {
        checked = !checked
        mediator.notify(this, "check")
    }
}