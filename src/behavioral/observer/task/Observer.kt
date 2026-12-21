package behavioral.observer.task

interface Observer {
    fun update(product:String, price: Int)
}