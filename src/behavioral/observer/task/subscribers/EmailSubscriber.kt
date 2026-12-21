package behavioral.observer.task.subscribers

import behavioral.observer.task.Observer

class EmailSubscriber : Observer {
    override fun update(product: String, price: Int) {
        println("Email message: $product is now available for $$price")
    }
}