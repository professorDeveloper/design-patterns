package structural.adapter.with_database

open class JavaApplication {
    private val storage = mutableListOf<Any>()

    fun insertObject(obj: Any) {
        storage.add(obj)
        println("JavaApplication: object saved -> $obj")
    }

    fun updateObject(old: Any, new: Any) {
        val index = storage.indexOf(old)
        if (index >= 0) storage[index] = new
        println("JavaApplication: object updated -> $new")
    }

    fun deleteObject(obj: Any) {
        storage.remove(obj)
        println("JavaApplication: object deleted -> $obj")
    }

    fun findObject(obj: Any): Any? {
        return storage.find { it == obj }
    }
}
