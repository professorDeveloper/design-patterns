package behavoiral.iterator.music_player

import behavoiral.iterator.music_player.model.Song

fun main(args: Array<String>) {
    val songs = listOf(
        Song("Song 1", "Artist 1", 180),
        Song("Song 2", "Artist 2", 200),
        Song("Song 3", "Artist 3", 240)
    )

    val playlist = Playlist(songs)
    val iterator = playlist.getIterator()

    while (iterator.hasNext()) {
        val song = iterator.next() as Song
        println("Playing: ${song.title} by ${song.artist} (${song.duration} seconds)")
    }
    println(iterator.hasNext())
    println(iterator.next())
}