package dev.autokeyboard.standalone

import android.content.Context

object Prefs {
    private const val FILE = "autokeyboard_settings"
    private fun p(c: Context) = c.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    fun gamepad(c: Context) = p(c).getBoolean("gamepad", true)
    fun setGamepad(c: Context, v: Boolean) { p(c).edit().putBoolean("gamepad", v).apply() }
    fun height(c: Context) = p(c).getInt("height", 48).coerceIn(36, 68)
    fun setHeight(c: Context, v: Int) { p(c).edit().putInt("height", v.coerceIn(36,68)).apply() }
    fun haptics(c: Context) = p(c).getBoolean("haptics", true)
    fun setHaptics(c: Context, v: Boolean) { p(c).edit().putBoolean("haptics", v).apply() }
}
