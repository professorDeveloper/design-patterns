package dsatify.qbank.config

import java.io.File
import java.util.Properties

object Config {
    private val properties = Properties().apply {
        val file = File("local.properties")
        if (file.isFile) file.inputStream().use(::load)
    }

    val BASE_URL: String = stringProperty("base.url", "https://dsatify.com")
    val OUTPUT_DIR: String = stringProperty("output.dir", "output")

    val HTTP_TIMEOUT_SECONDS: Long = longProperty("http.timeout.seconds", 60L)
    val MAX_RETRIES: Int = intProperty("max.retries", 5)
    val INITIAL_RETRY_DELAY_MS: Long = longProperty("initial.retry.delay.ms", 2_000L)
    val MAX_RETRY_DELAY_MS: Long = longProperty("max.retry.delay.ms", 30_000L)

    val INDEX_PAGE_SIZE: Int = intProperty("index.page.size", 500)
    val QUESTION_BATCH_SIZE: Int = intProperty("question.batch.size", 50)
    val REQUEST_DELAY_MS: Long = longProperty("request.delay.ms", 250L)

    private val COOKIE_NAMES = listOf(
        "sp_anon_id",
        "sb-afgmvlclaqqhopegrpgz-auth-token-flow-91f6260d6236453b07f1b1fe38a7ecd0-code-verifier",
        "sb-afgmvlclaqqhopegrpgz-auth-token-flows-code-verifier",
        "sb-afgmvlclaqqhopegrpgz-auth-token.0",
        "sb-afgmvlclaqqhopegrpgz-auth-token.1"
    )

    val COOKIES: Map<String, String> = COOKIE_NAMES.associateWith { name ->
        properties.getProperty("cookie.$name")
            ?.takeIf(String::isNotBlank)
            ?: error("Missing required property 'cookie.$name' in local.properties")
    }

    private fun stringProperty(name: String, default: String): String =
        properties.getProperty(name)?.takeIf(String::isNotBlank) ?: default

    private fun intProperty(name: String, default: Int): Int =
        properties.getProperty(name)?.toIntOrNull()
            ?: if (properties.containsKey(name)) error("Property '$name' must be an integer") else default

    private fun longProperty(name: String, default: Long): Long =
        properties.getProperty(name)?.toLongOrNull()
            ?: if (properties.containsKey(name)) error("Property '$name' must be a long integer") else default
}
