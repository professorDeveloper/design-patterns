package behavioral.iterator.music_player

import behavioral.iterator.music_player.iterator.Iterator

interface Collection<out T> {
    fun getIterator(): Iterator<T>

}