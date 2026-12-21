package behavioral.observer.task

class Product : Observed {
    private val subscribers = arrayListOf<Observer>()
    private val products = hashMapOf<String, Int>()
    private var lastAdded: Pair<String, Int>? = null

    override fun addObserver(observer: Observer) {
        subscribers.add(observer)
    }

    fun addProduct(product: String, price: Int) {
        products[product] = price
        lastAdded = product to price
        notifyObservers()
    }

    fun removeProduct(product: String) {
        products.remove(product)
        if (lastAdded?.first == product) {
            lastAdded = null
        }
    }

    override fun removeObserver(observer: Observer) {
        subscribers.remove(observer)
    }

    override fun notifyObservers() {
        val (product, price) = lastAdded ?: return
        for (subscriber in subscribers) {
            subscriber.update(product, price)
        }
    }
}
