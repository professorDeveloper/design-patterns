package behavioral.observer.task.subscribers

import behavioral.observer.task.Observer

class TelegramSubscriber : Observer {
    override fun update(product: String, price: Int) {
        println("Telegram message: $product is now available for $$price")
    }
}