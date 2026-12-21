package behavioral.mediator.ui_components.mediator.impl

import behavioral.mediator.ui_components.mediator.Mediator

class CheckBox(mediator: Mediator) : Component(mediator) {
    var checked = false
    fun toggle() {
        checked = !checked
        mediator.notify(this, "check")
    }
}