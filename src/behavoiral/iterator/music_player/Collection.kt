package behavoiral.iterator.music_player

import behavoiral.iterator.music_player.iterator.Iterator

interface Collection<out T> {
    fun getIterator(): Iterator<T>

}