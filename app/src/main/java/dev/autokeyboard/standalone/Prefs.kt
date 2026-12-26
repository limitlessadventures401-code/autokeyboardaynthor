package dev.autokeyboard.standalone

import android.content.Context

object Prefs {
    private const val FILE = "autokeyboard_settings"
    private fun p(c: Context) = c.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    fun store(c: Context) = p(c)
    fun bubble(c: Context) = p(c).getBoolean("bubble", false)
    fun setBubble(c: Context, v: Boolean) { p(c).edit().putBoolean("bubble", v).apply() }
    fun gamepad(c: Context) = p(c).getBoolean("gamepad", true)
    fun setGamepad(c: Context, v: Boolean) { p(c).edit().putBoolean("gamepad", v).apply() }
    fun height(c: Context) = p(c).getInt("height", 48).coerceIn(36, 68)
    fun setHeight(c: Context, v: Int) { p(c).edit().putInt("height", v.coerceIn(36,68)).apply() }
    fun haptics(c: Context) = p(c).getBoolean("haptics", true)
    fun setHaptics(c: Context, v: Boolean) { p(c).edit().putBoolean("haptics", v).apply() }
}
