package behavioral.mediator.chat.util

import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import java.io.File

val gson = GsonBuilder().setPrettyPrinting().create()

inline fun <reified T> saveList(data: List<T>, fileName: String, replace: Boolean = false) {
    val file = File(fileName)
    val result = if (file.exists() && !replace) {
        readList<T>(fileName) + data
    } else {
        data
    }
    file.writeText(gson.toJson(result))
}

inline fun <reified T> readList(fileName: String): List<T> {
    val file = File(fileName)
    if (!file.exists() || file.readText().isBlank()) return emptyList()
    val type = TypeToken.getParameterized(List::class.java, T::class.java).type
    return gson.fromJson(file.readText(), type) ?: emptyList()
}

inline fun <reified T> saveObject(data: T, fileName: String) {
    File(fileName).writeText(gson.toJson(data))
}

inline fun <reified T> readObject(fileName: String, defaultValue: T): T {
    val file = File(fileName)
    if (!file.exists() || file.readText().isBlank()) return defaultValue
    return gson.fromJson(file.readText(), T::class.java) ?: defaultValue
}