package dsatify.qbank.io

import kotlinx.serialization.json.*
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

object ImageDownloader {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    fun downloadAllAndUpdateJson() {
        val outDir = File("output")
        val questionsDir = File(outDir, "questions")
        val questionsAllFile = File(outDir, "questions_all.json")
        val imagesDir = File(outDir, "images")
        imagesDir.mkdirs()

        println("→ Rasmlar tahlil qilinmoqda...")
        val imageUrls = mutableSetOf<String>()

        fun extractUrls(node: JsonElement) {
            when (node) {
                is JsonObject -> node.values.forEach { extractUrls(it) }
                is JsonArray -> node.forEach { extractUrls(it) }
                is JsonPrimitive -> {
                    if (node.isString) {
                        val str = node.content
                        if (str.startsWith("https://") && str.contains("question-images") && str.matches(Regex(".*\\.(png|jpg|jpeg|gif|svg|webp)(\\?.*)?", RegexOption.IGNORE_CASE))) {
                            imageUrls.add(str)
                        }
                    }
                }
                else -> Unit
            }
        }

        if (questionsAllFile.exists()) extractUrls(JsonStore.readElement(questionsAllFile))
        questionsDir.listFiles()?.filter { it.name.endsWith(".json") }?.forEach {
            extractUrls(JsonStore.readElement(it))
        }

        println("  Topilgan rasm havolalari: ${imageUrls.size} ta")
        if (imageUrls.isEmpty()) {
            println("  Rasm topilmadi.")
            return
        }

        val executor = Executors.newFixedThreadPool(15)
        val downloadedCount = AtomicInteger(0)
        val failedUrls = mutableListOf<String>()
        val urlToFileName = mutableMapOf<String, String>()

        println("→ Rasmlar yuklanmoqda (tekshiruv bilan)...")

        for (url in imageUrls) {
            executor.submit {
                try {
                    val fileName = getFileNameFromUrl(url)
                    val file = File(imagesDir, fileName)

                    synchronized(urlToFileName) {
                        urlToFileName[url] = "images/$fileName"
                    }

                    if (file.exists() && file.length() > 0) {
                        downloadedCount.incrementAndGet()
                        return@submit
                    }

                    val request = Request.Builder()
                        .url(url)
                        .header("User-Agent", "Mozilla/5.0")
                        .build()

                    client.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) throw Exception("HTTP ${response.code}")
                        val contentType = response.body?.contentType()?.toString() ?: ""
                        if (!contentType.startsWith("image/")) throw Exception("Rasm formati emas: $contentType")

                        val body = response.body ?: throw Exception("Bo'sh javob")
                        val bytes = body.bytes()
                        if (bytes.isEmpty()) throw Exception("Rasm hajmi 0")

                        file.writeBytes(bytes)
                        val count = downloadedCount.incrementAndGet()
                        if (count % 100 == 0) println("  ... $count ta rasm yuklandi")
                    }
                } catch (e: Exception) {
                    synchronized(failedUrls) { failedUrls.add(url) }
                }
            }
        }

        executor.shutdown()
        executor.awaitTermination(2, TimeUnit.HOURS)

        println("  ✅ Yuklandi va tekshirildi: ${downloadedCount.get()} / ${imageUrls.size}")
        if (failedUrls.isNotEmpty()) {
            println("  ⚠️ Xato bo'lgan rasmlar: ${failedUrls.size} ta (failed_images.txt ga yozildi)")
            File(outDir, "failed_images.txt").writeText(failedUrls.joinToString("\n"))
        }

        println("→ JSON fayllar mahalliy yo'llarga yangilanmoqda...")

        fun replaceUrls(node: JsonElement): JsonElement {
            return when (node) {
                is JsonObject -> {
                    val newObj = mutableMapOf<String, JsonElement>()
                    node.forEach { (k, v) -> newObj[k] = replaceUrls(v) }
                    JsonObject(newObj)
                }
                is JsonArray -> JsonArray(node.map { replaceUrls(it) })
                is JsonPrimitive -> {
                    if (node.isString && urlToFileName.containsKey(node.content)) {
                        JsonPrimitive(urlToFileName[node.content])
                    } else {
                        node
                    }
                }
                else -> node
            }
        }

        if (questionsAllFile.exists()) {
            JsonStore.writeElement(questionsAllFile, replaceUrls(JsonStore.readElement(questionsAllFile)))
        }

        questionsDir.listFiles()?.filter { it.name.endsWith(".json") }?.forEach { file ->
            JsonStore.writeElement(file, replaceUrls(JsonStore.readElement(file)))
        }

        println("✅ Barcha JSON fayllar rasmlarga ulandi! Rasmlar: 'output/images/'")
    }

    private fun getFileNameFromUrl(url: String): String {
        val cleanUrl = url.substringBefore('?')
        val originalName = cleanUrl.substringAfterLast('/')

        if (originalName.length < 5 || !originalName.contains('.')) {
            val md5 = MessageDigest.getInstance("MD5")
                .digest(url.toByteArray())
                .joinToString("") { "%02x".format(it) }
            val ext = cleanUrl.substringAfterLast('.', "png").take(4)
            return "$md5.$ext"
        }
        return originalName
    }
}