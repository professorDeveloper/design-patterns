package behavioral.iterator.music_player.iterator

interface Iterator <out T> {
    fun hasNext(): Boolean
    fun next(): T
}