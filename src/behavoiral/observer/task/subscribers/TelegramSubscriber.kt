package behavoiral.observer.task.subscribers

import behavoiral.observer.task.Observer

class TelegramSubscriber : Observer {
    override fun update(product: String, price: Int) {
        println("Telegram message: $product is now available for $$price")
    }
}