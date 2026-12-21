package structural.adapter.with_database

class DatabaseAdapter : JavaApplication(), Database {
    override fun insert(obj: Any): Boolean {
        insertObject(obj)
        return true
    }

    override fun update(obj: Any): Boolean {
        val existing = findObject(obj) ?: return false
        updateObject(existing, obj)
        return true
    }

    override fun delete(obj: Any): Boolean {
        findObject(obj) ?: return false
        deleteObject(obj)
        return true
    }

    override fun get(obj: Any): Any? {
        return findObject(obj)
    }
}
