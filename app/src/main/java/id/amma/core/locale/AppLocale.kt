package id.amma.core.locale

import android.content.Context
import org.json.JSONObject

/** All UI strings and meanings are bundled; no network is needed to change language. */
object AppLocale {
    val languages = linkedMapOf("id" to "Indonesia", "zh" to "简体中文", "en" to "English", "ar" to "العربية")
    var code: String = "id"
        private set
    var hasSelection: Boolean = false
        private set
    private var dictionary: Map<String, List<String>> = emptyMap()

    fun initialize(context: Context) {
        val prefs = context.getSharedPreferences("amma_locale", Context.MODE_PRIVATE)
        hasSelection = prefs.contains("language")
        code = prefs.getString("language", "id")?.takeIf { it in languages } ?: "id"
        val root = JSONObject(context.assets.open("ui_languages.json").bufferedReader().use { it.readText() })
        dictionary = root.keys().asSequence().associateWith { key ->
            val translations = root.getJSONArray(key)
            List(translations.length()) { translations.getString(it) }
        }
    }

    fun save(context: Context, language: String): Boolean {
        if (language !in languages) return false
        val changed = language != code
        context.getSharedPreferences("amma_locale", Context.MODE_PRIVATE)
            .edit().putString("language", language).apply()
        hasSelection = true
        return changed
    }

    fun translate(key: String, arguments: Array<out Any?>): String {
        val index = when (code) { "en" -> 0; "zh" -> 1; "ar" -> 2; else -> -1 }
        val template = dictionary[key]?.getOrNull(index) ?: key
        return arguments.foldIndexed(template) { i, text, arg -> text.replace("{$i}", arg.toString()) }.replace("\\n", "\n")
    }
}

fun tr(key: String, vararg arguments: Any?): String = AppLocale.translate(key, arguments)
