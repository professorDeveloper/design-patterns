package dsatify.qbank

import dsatify.qbank.config.Config
import dsatify.qbank.io.ImageDownloader
import dsatify.qbank.io.JsonStore
import dsatify.qbank.net.DsatifyApi
import dsatify.qbank.net.HttpClient
import dsatify.qbank.model.Taxonomy
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import java.io.File

class QbankExporter(
    private val api: DsatifyApi = DsatifyApi(HttpClient())
) {
    fun exportAll() {
        val outDir = JsonStore.ensureDir(Config.OUTPUT_DIR)
        val questionsDir = JsonStore.ensureDir("${outDir.path}/questions")

        println("→ Fetching taxonomy...")
        val taxonomy = api.fetchTaxonomy()
        val taxonomyFile = File(outDir, "taxonomy.json")
        JsonStore.writeString(taxonomyFile, JsonStore.json.encodeToString(
            Taxonomy.serializer(), taxonomy
        ))
        println("  saved ${taxonomyFile.path}")

        println("→ Fetching question index...")
        val index = api.fetchIndex()
        val indexFile = File(outDir, "index.json")
        JsonStore.writeElement(indexFile, index.raw)
        val ids = index.questionIds
        println("  saved ${indexFile.path} (question ids=${ids.size})")

        if (ids.isEmpty()) return

        val batches = ids.chunked(Config.QUESTION_BATCH_SIZE)
        println("→ Downloading ${ids.size} questions in ${batches.size} batches...")

        var downloaded = 0
        for ((i, batch) in batches.withIndex()) {
            val fileName = "batch_%04d.json".format(i + 1)
            val file = File(questionsDir, fileName)

            val cached = JsonStore.readTextOrNull(file)
            if (cached != null) {
                downloaded += batch.size
                continue
            }

            println("  [${i + 1}/${batches.size}] fetching ${batch.size} questions...")
            val raw = api.fetchQuestions(batch)
            JsonStore.writeString(file, raw)
            downloaded += batch.size

            if (i < batches.size - 1) Thread.sleep(Config.REQUEST_DELAY_MS)
        }

        println("→ Merging batches...")
        val merged = buildJsonArray {
            for (file in questionsDir.listFiles()?.filter { it.name.endsWith(".json") }?.sortedBy { it.name } ?: emptyList()) {
                val root = JsonStore.json.parseToJsonElement(file.readText())
                val arr = when (root) {
                    is JsonArray -> root
                    is JsonObject ->
                        (root["data"] ?: root["questions"] ?: root["items"]) as? JsonArray
                    else -> null
                }
                if (arr != null) addAll(arr)
            }
        }
        val mergedFile = File(outDir, "questions_all.json")
        JsonStore.writeElement(mergedFile, merged)
        println("  saved ${mergedFile.path} (${merged.size} questions)")

        println("✅ Done. Downloaded $downloaded / ${ids.size} questions.")

        ImageDownloader.downloadAllAndUpdateJson()
    }
}