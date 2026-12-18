package behavoiral.observer.task

import behavoiral.observer.task.subscribers.EmailSubscriber
import behavoiral.observer.task.subscribers.TelegramSubscriber

fun main(args: Array<String>) {
    val product = Product()
    val telegramSubscriber = TelegramSubscriber()
    val emailSubscriber = EmailSubscriber()
    product.addObserver(telegramSubscriber)
    product.addObserver(emailSubscriber)
    product.addProduct("Laptop", 1500)
}