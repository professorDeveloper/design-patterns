package behavoiral.mediator.ui_componenets.mediator.impl

import behavoiral.mediator.ui_componenets.mediator.Mediator

class AuthDialog : Mediator {
    val checkbox = CheckBox(this)

    override fun notify(sender: Component, event: String) {
        if (sender== checkbox && event == "check") {
            if (checkbox.checked) {
                println("Checkbox is checked. Enabling OK button.")
            } else {
                println("Checkbox is unchecked. Disabling OK button.")
            }
        }
    }
}