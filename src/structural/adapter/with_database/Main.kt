package structural.adapter.with_database

fun main(args: Array<String>) {
    val database: Database = DatabaseAdapter()

    println("insert: ${database.insert("user:1")}")
    println("get: ${database.get("user:1")}")
    println("update: ${database.update("user:1")}")
    println("delete: ${database.delete("user:1")}")
    println("delete again: ${database.delete("user:1")}")
}
