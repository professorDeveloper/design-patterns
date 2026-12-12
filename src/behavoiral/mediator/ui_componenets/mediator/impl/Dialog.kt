package behavoiral.mediator.ui_componenets.mediator.impl

import behavoiral.mediator.ui_componenets.mediator.Mediator

open class Dialog(mediator: Mediator) : Mediator {
    private val okButton = Button(this)
    private val cancelButton = Button(this)
    private val checkBox = CheckBox(this)

    fun clickOk() {
        okButton.click()
    }

    fun clickCancel() {
        cancelButton.click()
    }

    fun toggleCheckBox() {
        checkBox.toggle()
    }

    override fun notify(sender: Component, event: String) {
        when (event) {
            "click" -> {
                if (sender == okButton) {
                    println("OK button clicked")
                } else if (sender == cancelButton) {
                    println("Cancel button clicked")
                }
            }

            "check" -> {
                println("Checkbox toggled: ${checkBox.checked}")
            }
        }
    }
}