package `in`.krishibondhu.app

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object TranslationCache {
    private val values = androidx.compose.runtime.mutableStateMapOf<String, Map<String, String>>()

    fun get(languageCode: String, key: String): String? = values[languageCode]?.get(key)

    fun load(context: Context) {
        appLanguages.forEach { language ->
            val raw = context.getSharedPreferences("krishibondhu_preferences", Context.MODE_PRIVATE)
                .getString("translation_cache_${language.code}", null) ?: return@forEach
            runCatching {
                val json = JSONObject(raw)
                val map = mutableMapOf<String, String>()
                json.keys().forEach { key -> map[key] = json.optString(key) }
                values[language.code] = map
            }
        }
    }

    fun save(context: Context, languageCode: String, translations: Map<String, String>) {
        val merged = values[languageCode].orEmpty() + translations
        values[languageCode] = merged
        val json = JSONObject()
        merged.forEach { (key, value) -> json.put(key, value) }
        context.getSharedPreferences("krishibondhu_preferences", Context.MODE_PRIVATE)
            .edit().putString("translation_cache_$languageCode", json.toString()).apply()
    }
}

/** Fetches translations in batches of at most 150 strings. */
suspend fun syncTranslationPack(context: Context, languageCode: String) = withContext(Dispatchers.IO) {
    if (languageCode == "en") return@withContext

    val baseUrl = BuildConfig.TRANSLATION_API_BASE_URL.trim().trimEnd('/')
    if (baseUrl.isBlank()) return@withContext

    val sarvamCode = when (languageCode) {
        "or" -> "od-IN"
        "as", "bn", "brx", "doi", "gu", "hi", "kn", "ks", "kok", "mai", "ml", "mni", "mr", "ne", "pa", "sa", "sat", "sd", "ta", "te", "ur" -> "$languageCode-IN"
        else -> return@withContext
    }

    val allItems = (englishUiStrings + varietyEnglishStrings).entries.toList()
    val missingItems = allItems.filter { (key, _) ->
        TranslationCache.get(languageCode, key) == null &&
            bundledTranslations[languageCode]?.containsKey(key) != true
    }

    if (missingItems.isEmpty()) return@withContext

    missingItems.chunked(150).forEach { batch ->
        val payload = JSONObject().apply {
            put("target_language_code", sarvamCode)
            val items = JSONObject()
            batch.forEach { (key, value) -> items.put(key, value) }
            put("items", items)
        }

        val connection = (URL("$baseUrl/api/translate/ui").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15000
            readTimeout = 240000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
        }

        try {
            connection.outputStream.use {
                it.write(payload.toString().toByteArray(Charsets.UTF_8))
            }

            val status = connection.responseCode
            val response = (if (status in 200..299) connection.inputStream else connection.errorStream)
                ?.bufferedReader()?.use { it.readText() }.orEmpty()

            if (status !in 200..299) {
                error("Translation service returned HTTP $status: $response")
            }

            val translated = JSONObject(response).optJSONObject("translations")
                ?: error("Translation response has no translations object")

            val result = mutableMapOf<String, String>()
            translated.keys().forEach { key ->
                val value = translated.optString(key)
                if (value.isNotBlank()) result[key] = value
            }

            if (result.isNotEmpty()) {
                withContext(Dispatchers.Main) {
                    TranslationCache.save(context, languageCode, result)
                }
            }
        } finally {
            connection.disconnect()
        }
    }
}
// Fetches only the five bilingual Language Selection Screen labels.
suspend fun syncLanguagePickerTranslations(context: Context, languageCode: String) = withContext(Dispatchers.IO) {
    if (languageCode.isBlank() || languageCode == "en") return@withContext

    val baseUrl = BuildConfig.TRANSLATION_API_BASE_URL.trim().trimEnd('/')
    if (baseUrl.isBlank()) return@withContext

    val sarvamCode = when (languageCode) {
        "or" -> "od-IN"
        "as", "bn", "brx", "doi", "gu", "hi", "kn", "ks", "kok", "mai", "ml", "mni", "mr", "ne", "pa", "sa", "sat", "sd", "ta", "te", "ur" -> "$languageCode-IN"
        else -> return@withContext
    }

    val keys = listOf(
        "language_picker_tagline",
        "choose_language",
        "language_picker_instruction",
        "search_language",
        "languages_available"
    )

    val missingItems = keys.mapNotNull { key ->
        val cached = TranslationCache.get(languageCode, key)
        val bundled = bundledTranslations[languageCode]?.get(key)
        if (!cached.isNullOrBlank() || !bundled.isNullOrBlank()) {
            null
        } else {
            englishUiStrings[key]?.let { key to it }
        }
    }

    if (missingItems.isEmpty()) return@withContext

    val payload = JSONObject().apply {
        put("target_language_code", sarvamCode)
        val items = JSONObject()
        missingItems.forEach { (key, value) -> items.put(key, value) }
        put("items", items)
    }

    val connection = (URL("$baseUrl/api/translate/ui").openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"
        connectTimeout = 15000
        readTimeout = 240000
        doOutput = true
        setRequestProperty("Content-Type", "application/json; charset=utf-8")
    }

    try {
        connection.outputStream.use {
            it.write(payload.toString().toByteArray(Charsets.UTF_8))
        }

        val status = connection.responseCode
        val response = (if (status in 200..299) connection.inputStream else connection.errorStream)
            ?.bufferedReader()?.use { it.readText() }.orEmpty()

        if (status !in 200..299) {
            error("Language picker translation failed: HTTP $status: $response")
        }

        val translated = JSONObject(response).optJSONObject("translations")
            ?: error("Translation response has no translations object")

        val result = mutableMapOf<String, String>()
        translated.keys().forEach { key ->
            val value = translated.optString(key)
            if (value.isNotBlank()) result[key] = value
        }

        if (result.isNotEmpty()) {
            withContext(Dispatchers.Main) {
                TranslationCache.save(context, languageCode, result)
            }
        }
    } finally {
        connection.disconnect()
    }
}