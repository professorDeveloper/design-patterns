package behavoiral.iterator.music_player.iterator

import behavoiral.iterator.music_player.Collection
import behavoiral.iterator.music_player.model.Song

class SongIterator(
    private val songs: List<Song>
) : Iterator<Song> {
    private var position = 0

    override fun hasNext(): Boolean {
        return position < songs.size
    }

    override fun next(): Song {
        return songs[position++]
    }

}