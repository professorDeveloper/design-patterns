package dsatify.supabase

import dsatify.qbank.io.JsonStore
import kotlinx.serialization.json.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class SupabaseClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .build()

    private val jsonMedia = "application/json".toMediaType()

    private fun baseBuilder(path: String): Request.Builder {
        return Request.Builder()
            .url("${SupabaseConfig.BASE_URL}$path")
            .header("apikey", SupabaseConfig.API_KEY)
            .header("Authorization", "Bearer ${SupabaseConfig.BEARER_TOKEN}")
            .header("Accept", "application/json")
    }

    fun get(path: String, rangeStart: Int? = null, rangeEnd: Int? = null): String {
        val builder = baseBuilder(path).get()
        if (rangeStart != null && rangeEnd != null) {
            builder.header("Range", "$rangeStart-$rangeEnd")
            builder.header("Range-Unit", "items")
        }

        client.newCall(builder.build()).execute().use { resp ->
            val body = resp.body?.string() ?: ""
            if (!resp.isSuccessful) throw Exception("HTTP ${resp.code}: $body")
            return body
        }
    }

    fun post(path: String, jsonBody: String): String {
        val req = baseBuilder(path)
            .post(jsonBody.toRequestBody(jsonMedia))
            .build()

        client.newCall(req).execute().use { resp ->
            val body = resp.body?.string() ?: ""
            if (!resp.isSuccessful) throw Exception("HTTP ${resp.code}: $body")
            return body
        }
    }

    fun fetchAllRows(tableName: String, pageSize: Int = 1000): JsonArray {
        val allRows = mutableListOf<JsonElement>()
        var offset = 0

        while (true) {
            val body = get("/rest/v1/$tableName?select=*", offset, offset + pageSize - 1)
            val arr = JsonStore.json.parseToJsonElement(body) as? JsonArray ?: break

            if (arr.isEmpty()) break
            allRows.addAll(arr)
            if (arr.size < pageSize) break
            offset += pageSize
        }

        return JsonArray(allRows)
    }
}