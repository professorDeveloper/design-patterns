package behavoiral.iterator.music_player

import behavoiral.iterator.music_player.iterator.Iterator
import behavoiral.iterator.music_player.iterator.SongIterator
import behavoiral.iterator.music_player.model.Song

class Playlist(private val songs: List<Song>) : Collection<Song> {
    override fun getIterator(): Iterator<Song> {
        return SongIterator(songs)
    }
}