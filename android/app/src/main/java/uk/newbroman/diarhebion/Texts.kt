package uk.newbroman.diarhebion

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList
import org.json.JSONArray
import org.json.JSONObject
import java.text.Normalizer
import java.util.Locale

/** A proverb: the Welsh and its sound guide for English readers. The order is that of the sound files (assets/audio/01.mp3 and so on). */
class Proverb(val cy: String, val say: String)

/** What a proverb means, in the language of the app, and how to say it for its readers; English and Welsh have no [say] here. */
class Meaning(val t: String, val lit: String, val mean: String, val say: String?)

/** The texts of one language, from assets/lang/<code>.json. */
class Texts(val code: String, private val ui: JSONObject, val meanings: List<Meaning>) {
    operator fun get(key: String): String = ui.getString(key)
    fun list(key: String): List<String> = ui.getJSONArray(key).let { a -> List(a.length()) { a.getString(it) } }

    /** Fills {name} places in a text. */
    fun fill(key: String, vararg values: Pair<String, Any>): String =
        values.fold(get(key)) { text, (name, value) -> text.replace("{$name}", value.toString()) }

    fun quote(s: String) = fill("quote", "s" to s)
    fun outOf(a: Int, b: Int) = fill("of", "a" to a, "b" to b)

    companion object {
        /** The languages, by the name each has for itself. */
        val NAMES = linkedMapOf(
            "bg" to "Български", "cy" to "Cymraeg", "de" to "Deutsch", "en" to "English", "es" to "Español",
            "fr" to "Français", "it" to "Italiano", "nb" to "Norsk bokmål", "nn" to "Norsk nynorsk", "pl" to "Polski",
            "pt-BR" to "Português (Brasil)", "vi" to "Tiếng Việt", "ja" to "日本語", "zh-Hans" to "简体中文"
        )

        private fun read(context: Context, path: String) = context.assets.open(path).bufferedReader().use { it.readText() }

        fun proverbs(context: Context): List<Proverb> = JSONArray(read(context, "proverbs.json")).let { a ->
            List(a.length()) { i -> a.getJSONObject(i).let { Proverb(it.getString("cy"), it.getString("say")) } }
        }

        fun load(context: Context, code: String): Texts {
            val all = JSONObject(read(context, "lang/$code.json"))
            val p = all.getJSONArray("proverbs")
            return Texts(code, all.getJSONObject("ui"), List(p.length()) { i ->
                p.getJSONObject(i).let { Meaning(it.getString("t"), it.getString("lit"), it.getString("mean"), it.optString("say").ifEmpty { null }) }
            })
        }

        /** The app's language for a list of wanted ones: the first it has, or English. */
        fun best(wanted: List<Locale>): String {
            for (l in wanted) {
                val code = when (l.language) { "zh" -> "zh-Hans"; "pt" -> "pt-BR"; "no" -> "nb"; else -> l.language }
                if (code in NAMES) return code
            }
            return "en"
        }

        /** The language chosen in the app or in the phone's settings for the app, or else the phone's. */
        fun language(context: Context): String {
            if (Build.VERSION.SDK_INT < 33) context.store.getString("lang", null)?.let { if (it in NAMES) return it }
            // with a language chosen for the app, Android puts it first in this list
            val list = context.resources.configuration.locales
            return best(List(list.size()) { list[it] })
        }

        fun choose(context: Context, code: String) {
            if (Build.VERSION.SDK_INT >= 33) {
                context.getSystemService(LocaleManager::class.java).applicationLocales = LocaleList.forLanguageTags(code)
            } else context.store.edit().putString("lang", code).apply()
        }
    }
}

/** What the app remembers: its own small file, which Android's backup may include. */
val Context.store get() = getSharedPreferences("diarhebion", Context.MODE_PRIVATE)!!

private val marks = Regex("\\p{Mn}+")

/** For searching: small letters without accents. */
fun plain(s: String): String =
    Normalizer.normalize(s.lowercase(Locale.ROOT), Normalizer.Form.NFD).replace(marks, "").replace('ł', 'l').replace('đ', 'd').replace('’', '\'')
