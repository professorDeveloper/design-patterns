package behavioral.command.cart_example

fun main(args: Array<String>) {
    val cartReceiver = CartReceiver()
    val addToCartCommand = AddToCartCommand(cartReceiver)
    val removeFromCartCommand = RemoveFromCartCommand(cartReceiver)

    val addButton = ButtonInvoker(addToCartCommand)
    val removeButton = ButtonInvoker(removeFromCartCommand)

    addButton.click()
    removeButton.click()
}
