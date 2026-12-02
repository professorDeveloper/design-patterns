package dsatify.qbank.net

import dsatify.qbank.io.JsonStore
import dsatify.qbank.model.Taxonomy
import kotlinx.serialization.json.*

class DsatifyApi(private val http: HttpClient) {

    fun fetchTaxonomy(): Taxonomy {
        val raw = http.get("/api/qbank/taxonomy")
        return JsonStore.json.decodeFromString(Taxonomy.serializer(), raw)
    }

    fun fetchIndex(): IndexResult {
        val body = """{"filters":null}"""
        val raw = http.postJson("/api/qbank/index", body)
        val root = JsonStore.json.parseToJsonElement(raw)
        return IndexResult(raw = root, questionIds = extractIdsRecursively(root))
    }

    fun fetchQuestions(ids: List<String>): String {
        val payload = buildJsonObject {
            putJsonArray("ids") { ids.forEach { add(it) } }
        }
        return http.postJson("/api/qbank/questions", payload.toString())
    }

    private fun extractIdsRecursively(root: JsonElement): List<String> {
        val out = LinkedHashSet<String>()
        fun walk(node: JsonElement) {
            when (node) {
                is JsonObject -> {
                    val id = listOf("id", "question_id", "questionId", "uuid", "qid")
                        .firstNotNullOfOrNull { (node[it] as? JsonPrimitive)?.contentOrNull }
                    if (id != null) out += id
                    node.values.forEach { walk(it) }
                }
                is JsonArray -> node.forEach { walk(it) }
                else -> Unit
            }
        }
        walk(root)
        return out.toList()
    }

    data class IndexResult(val raw: JsonElement, val questionIds: List<String>)
}