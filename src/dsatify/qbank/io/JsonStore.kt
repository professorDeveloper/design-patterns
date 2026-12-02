package dsatify.qbank.io

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import java.io.File

object JsonStore {
    val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
        isLenient = true
    }

    fun ensureDir(path: String): File {
        val dir = File(path)
        if (!dir.exists() && !dir.mkdirs()) error("Papka yaratib bo'lmadi: $path")
        return dir
    }

    fun writeString(file: File, content: String) {
        file.parentFile?.mkdirs()
        file.writeText(content)
    }

    fun writeElement(file: File, element: JsonElement) {
        file.parentFile?.mkdirs()
        file.writeText(json.encodeToString(JsonElement.serializer(), element))
    }

    fun readTextOrNull(file: File): String? =
        if (file.exists() && file.length() > 0) file.readText() else null

    fun readElement(file: File): JsonElement =
        json.parseToJsonElement(file.readText())
}