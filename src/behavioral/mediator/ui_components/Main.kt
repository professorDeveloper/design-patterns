package behavioral.mediator.ui_components

import behavioral.mediator.ui_components.mediator.impl.AuthDialog
import behavioral.mediator.ui_components.mediator.impl.Dialog

fun main(args: Array<String>) {
    val authDialog = AuthDialog()
    authDialog.checkbox.toggle()
    authDialog.checkbox.toggle()

    println("---------------------")

    val dialog = Dialog()
    dialog.toggleCheckBox()
    dialog.clickOk()
    dialog.clickCancel()
}
