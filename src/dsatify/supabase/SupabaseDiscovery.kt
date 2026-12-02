package dsatify.supabase

import dsatify.qbank.io.JsonStore
import kotlinx.serialization.json.*
import java.io.File

object SupabaseDiscovery {
    fun getAvailableTables(): List<String> {
        return listOf(
            "questions",
            "question_options",
            "answers",
            "explanations",
            "assessments",
            "test_domains",
            "test_skills",
            "sources",
            "users",
            "user_progress"
        )
    }

    fun runDiscoveryReport(client: SupabaseClient) {
        val tables = getAvailableTables()
        val outDir = File("output/supabase").apply { mkdirs() }

        println("  ${tables.size} ta jadval topildi. Ruxsatlar tekshirilmoqda...")

        val report = buildJsonObject {
            for (t in tables) {
                try {
                    val body = client.get("/rest/v1/$t?select=*&limit=1")
                    val arr = JsonStore.json.parseToJsonElement(body) as? JsonArray
                    put(t, buildJsonObject {
                        put("accessible", true)
                        put("sample", arr?.firstOrNull() ?: JsonNull)
                    })
                    println("    ✅ $t (ochiq)")
                } catch (e: Exception) {
                    put(t, buildJsonObject {
                        put("accessible", false)
                        put("error", e.message?.take(100) ?: "unknown")
                    })
                    println("    ❌ $t (yopiq/RLS)")
                }
            }
        }

        JsonStore.writeElement(File(outDir, "discovery_report.json"), report)
    }
}