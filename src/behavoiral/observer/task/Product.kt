package behavoiral.observer.task

class Product : Observed {
    private val subscribers = arrayListOf<Observer>()
    private val products = hashMapOf<String, Int>()
    override fun addObserver(observer: Observer) {
        subscribers.add(observer)
    }

    fun addProduct(product: String, price: Int) {
        products[product] = price
        notifyObservers()
    }

    fun removeProduct(product: String) {
        products.remove(product)
        notifyObservers()
    }


    override fun removeObserver(observer: Observer) {
        subscribers.remove(observer)
    }

    override fun notifyObservers() {
        for (subscriber in subscribers) {
            subscriber.update(products.keys.first(), products.values.first())
        }
    }
}