package behavoiral.mediator.chat.util

import java.nio.file.FileSystems
import java.nio.file.Path
import java.nio.file.StandardWatchEventKinds
import kotlin.concurrent.thread

fun watchFile(dir: Path, fileName: String, onChanged: () -> Unit) {
    thread(isDaemon = true) {
        val watchService = FileSystems.getDefault().newWatchService()
        dir.register(watchService, StandardWatchEventKinds.ENTRY_MODIFY)

        while (true) {
            val key = watchService.take()
            for (event in key.pollEvents()) {
                if (event.context().toString() == fileName) {
                    onChanged()
                }
            }
            if (!key.reset()) break
        }
    }
}