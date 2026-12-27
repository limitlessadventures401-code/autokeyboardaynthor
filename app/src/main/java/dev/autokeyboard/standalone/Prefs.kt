package dev.autokeyboard.standalone

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object Prefs {
    private const val FILE = "autokeyboard_settings"
    fun store(c: Context) = c.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    private fun flag(c: Context, key: String, default: Boolean) = store(c).getBoolean(key, default)
    fun setFlag(c: Context, key: String, value: Boolean) { store(c).edit().putBoolean(key, value).apply() }

    fun gamepad(c: Context) = flag(c, "gamepad", true)
    fun sound(c: Context) = flag(c, "sound", false)
    fun roomy(c: Context) = flag(c, "roomy", true)
    fun animated(c: Context) = flag(c, "animated", true)
    fun haptics(c: Context) = flag(c, "haptics", true)
    fun bubble(c: Context) = flag(c, "bubble", false)
    fun numberRow(c: Context) = flag(c, "numberRow", false)
    fun gameKeys(c: Context) = flag(c, "gameKeys", false)

    fun height(c: Context) = store(c).getInt("height", 48).coerceIn(36, 68)
    fun setHeight(c: Context, v: Int) { store(c).edit().putInt("height", v.coerceIn(36, 68)).apply() }

    fun profile(c: Context) = store(c).getString("profile", Profiles.DEFAULT) ?: Profiles.DEFAULT
    fun setProfile(c: Context, v: String) { store(c).edit().putString("profile", v).apply() }
    fun autoSwitch(c: Context) = flag(c, "autoSwitch", true)
    fun autoOpen(c: Context) = flag(c, "autoOpen", false)
    fun appProfile(c: Context, pkg: String) = store(c).getString("app_$pkg", null)
    fun setAppProfile(c: Context, pkg: String, v: String) { store(c).edit().putString("app_$pkg", v).apply() }
    fun readTitles(c: Context) = flag(c, "readTitles", false)
    // The last game known to have been started in an app such as GameHub.
    fun lastGame(c: Context, pkg: String) = store(c).getString("last_$pkg", null)
    fun setLastGame(c: Context, pkg: String, game: String?) {
        val edit = store(c).edit()
        if (game == null) edit.remove("last_$pkg") else edit.putString("last_$pkg", game)
        edit.apply()
    }
    fun autoChat(c: Context) = flag(c, "autoChat", false)

    // Each game profile keeps its own theme and sentence keys.
    private fun scoped(c: Context, key: String) =
        profile(c).let { if (it == Profiles.DEFAULT) key else "${key}_$it" }

    fun theme(c: Context): String {
        val own = if (profile(c) == Profiles.DEFAULT) "Slate" else profile(c)
        return store(c).getString(scoped(c, "theme"), own) ?: own
    }
    fun setTheme(c: Context, v: String) { store(c).edit().putString(scoped(c, "theme"), v).apply() }

    fun keyColor(c: Context, key: String) = store(c).getInt("color_$key", 0)
    fun setKeyColor(c: Context, key: String, color: Int) {
        val edit = store(c).edit()
        if (color == 0) edit.remove("color_$key") else edit.putInt("color_$key", color)
        edit.apply()
    }
    fun resetKeyColors(c: Context) {
        val edit = store(c).edit()
        store(c).all.keys.filter { it.startsWith("color_") }.forEach { edit.remove(it) }
        edit.apply()
    }

    fun phrases(c: Context): List<Phrase> {
        val saved = store(c).getString(scoped(c, "phrases"), null) ?: return Profiles.starterPhrases(profile(c)) ?: listOf(
            Phrase("Hello", "Hello!"),
            Phrase("GG", "Good game!", true),
            Phrase("Help", "Can you help me?", true),
            Phrase("BRB", "Be right back.", true)
        )
        return try {
            val array = JSONArray(saved)
            (0 until array.length()).map {
                val item = array.getJSONObject(it)
                Phrase(item.getString("label"), item.getString("text"), item.optBoolean("enter"), item.optInt("color"))
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun setPhrases(c: Context, phrases: List<Phrase>) {
        val array = JSONArray()
        phrases.forEach {
            array.put(JSONObject().put("label", it.label).put("text", it.text).put("enter", it.enter).put("color", it.color))
        }
        store(c).edit().putString(scoped(c, "phrases"), array.toString()).apply()
    }

    // Everything as one line of text, so it survives reinstalling the app.
    fun backup(c: Context): String {
        val json = JSONObject()
        store(c).all.forEach { (key, value) -> json.put(key, value) }
        return json.toString()
    }

    fun restore(c: Context, backup: String): Boolean {
        return try {
            val json = JSONObject(backup.trim())
            val edit = store(c).edit().clear()
            json.keys().forEach { key ->
                when (val value = json.get(key)) {
                    is Boolean -> edit.putBoolean(key, value)
                    is Int -> edit.putInt(key, value)
                    is String -> edit.putString(key, value)
                }
            }
            edit.apply()
            true
        } catch (e: Exception) {
            false
        }
    }
}
