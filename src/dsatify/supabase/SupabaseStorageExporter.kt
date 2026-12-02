package dsatify.supabase

import dsatify.qbank.io.JsonStore
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

object SupabaseStorageExporter {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    fun exportAllBuckets(client: SupabaseClient) {
        println("→ Storage bucket'lari aniqlanmoqda...")
        val bucketsDir = File("output/supabase/storage").apply { mkdirs() }
        
        try {
            val bucketsRaw = client.get("/storage/v1/bucket")
            val bucketsArr = JsonStore.json.parseToJsonElement(bucketsRaw) as? JsonArray ?: return
            val buckets = bucketsArr.mapNotNull { (it as? JsonObject)?.get("name")?.jsonPrimitive?.content }
            
            println("  ${buckets.size} ta bucket topildi: $buckets")
            
            for (bucket in buckets) {
                downloadBucket(client, bucket, bucketsDir)
            }
        } catch (e: Exception) {
            println("  ❌ Bucket'larni olishda xato: ${e.message}")
        }
    }

    private fun downloadBucket(client: SupabaseClient, bucketName: String, parentDir: File) {
        println("  ↓ [$bucketName] bucket ichidagi fayllar olinmoqda...")
        val bucketDir = File(parentDir, bucketName).apply { mkdirs() }
        
        try {
            // List files (Limit 1000 for now, can be paginated if needed)
            val listPayload = """{"prefix":"","limit":1000,"offset":0}"""
            val raw = client.post("/storage/v1/object/list/$bucketName", listPayload)
            val listArr = JsonStore.json.parseToJsonElement(raw) as? JsonArray ?: return
            
            val files = listArr.mapNotNull { 
                val obj = it as? JsonObject
                val name = obj?.get("name")?.jsonPrimitive?.contentOrNull
                if (name != null && obj?.get("id") != null) name else null 
            }
            
            println("    ${files.size} ta fayl topildi. Yuklanmoqda...")
            
            val executor = Executors.newFixedThreadPool(10)
            val counter = AtomicInteger(0)
            
            for (fileName in files) {
                executor.submit {
                    try {
                        val file = File(bucketDir, fileName)
                        if (file.exists()) {
                            counter.incrementAndGet()
                            return@submit
                        }
                        
                        val req = Request.Builder()
                            .url("${SupabaseConfig.BASE_URL}/storage/v1/object/public/$bucketName/$fileName")
                            .build()
                            
                        httpClient.newCall(req).execute().use { resp ->
                            if (resp.isSuccessful) {
                                resp.body?.bytes()?.let { file.writeBytes(it) }
                                val c = counter.incrementAndGet()
                                if (c % 50 == 0) println("      ... $c / ${files.size}")
                            }
                        }
                    } catch (_: Exception) {}
                }
            }
            
            executor.shutdown()
            executor.awaitTermination(1, TimeUnit.HOURS)
            println("    ✅ [$bucketName] yuklandi: ${counter.get()} / ${files.size}")
            
        } catch (e: Exception) {
            println("    ❌ [$bucketName] xato: ${e.message?.take(100)}")
        }
    }
}