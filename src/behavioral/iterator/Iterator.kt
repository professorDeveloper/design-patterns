package behavioral.iterator

interface Iterator {
    fun hasNext(): Boolean
    fun next(): Any
}


fun main(args: Array<String>) {
    val iterator = listOf(1, 2, 23).iterator()
    iterator.forEachRemaining {
        println(it)
    }
}