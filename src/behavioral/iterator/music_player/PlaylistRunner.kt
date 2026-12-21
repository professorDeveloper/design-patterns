package behavioral.iterator.music_player

import behavioral.iterator.music_player.model.Song

fun main(args: Array<String>) {
    val songs = listOf(
        Song("Bohemian Rhapsody", "Queen", 354),
        Song("Hotel California", "Eagles", 391),
        Song("Imagine", "John Lennon", 183),
        Song("Billie Jean", "Michael Jackson", 294),
        Song("Smells Like Teen Spirit", "Nirvana", 301)
    )

    val playlist = Playlist(songs)
    val iterator = playlist.getIterator()

    while (iterator.hasNext()) {
        val song = iterator.next()
        println("Playing: ${song.title} by ${song.artist} (${song.duration} seconds)")
    }
    println("Has next song: ${iterator.hasNext()}")
}
