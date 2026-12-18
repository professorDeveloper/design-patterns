package behavoiral.observer.task.subscribers

import behavoiral.observer.task.Observer

class EmailSubscriber : Observer {
    override fun update(product: String, price: Int) {
        println("Email message: $product is now available for $$price")
    }
}