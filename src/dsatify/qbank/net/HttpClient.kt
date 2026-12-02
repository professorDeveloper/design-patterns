package dsatify.qbank.net

import dsatify.qbank.config.Config
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.math.min

class HttpClient {
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()
    private val cookieHeader = Config.COOKIES.entries.joinToString("; ") { "${it.key}=${it.value}" }

    private val client = OkHttpClient.Builder()
        .connectTimeout(Config.HTTP_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(Config.HTTP_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(Config.HTTP_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .callTimeout(Config.HTTP_TIMEOUT_SECONDS * 2, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    fun get(path: String): String = withRetry(path) {
        execute(baseRequest(path).get().build(), path)
    }

    fun postJson(path: String, body: String): String = withRetry(path) {
        execute(baseRequest(path).post(body.toRequestBody(jsonMedia)).build(), path)
    }

    private fun execute(req: Request, path: String): String {
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                val err = resp.body?.string()?.take(600).orEmpty()
                throw IOException("HTTP ${resp.code} $path :: $err")
            }
            return resp.body?.string() ?: throw IOException("Empty body $path")
        }
    }

    private fun baseRequest(path: String): Request.Builder =
        Request.Builder()
            .url("${Config.BASE_URL}$path")
            .header("accept", "*/*")
            .header("accept-language", "en-US,en;q=0.9,uz-UZ;q=0.8,uz;q=0.7")
            .header("content-type", "application/json")
            .header("origin", Config.BASE_URL)
            .header("referer", "${Config.BASE_URL}/question-bank?sources=primary")
            .header("user-agent", "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36")
            .header("cookie", cookieHeader)

    private fun <T> withRetry(path: String, block: () -> T): T {
        var attempt = 0
        var delay = Config.INITIAL_RETRY_DELAY_MS
        while (true) {
            try {
                return block()
            } catch (e: Exception) {
                attempt++
                if (attempt > Config.MAX_RETRIES) throw e
                Thread.sleep(delay)
                delay = min(delay * 2, Config.MAX_RETRY_DELAY_MS)
            }
        }
    }
}