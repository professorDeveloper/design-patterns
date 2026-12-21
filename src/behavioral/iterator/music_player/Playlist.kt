package behavioral.iterator.music_player

import behavioral.iterator.music_player.iterator.Iterator
import behavioral.iterator.music_player.iterator.SongIterator
import behavioral.iterator.music_player.model.Song

class Playlist(private val songs: List<Song>) : Collection<Song> {
    override fun getIterator(): Iterator<Song> {
        return SongIterator(songs)
    }
}