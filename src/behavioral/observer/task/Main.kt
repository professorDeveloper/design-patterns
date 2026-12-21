package behavioral.observer.task

import behavioral.observer.task.subscribers.EmailSubscriber
import behavioral.observer.task.subscribers.TelegramSubscriber

fun main(args: Array<String>) {
    val product = Product()
    val telegramSubscriber = TelegramSubscriber()
    val emailSubscriber = EmailSubscriber()
    product.addObserver(telegramSubscriber)
    product.addObserver(emailSubscriber)
    product.addProduct("Laptop", 1500)
    product.addProduct("Phone", 900)

    product.removeObserver(emailSubscriber)
    product.addProduct("Headphones", 120)
}
