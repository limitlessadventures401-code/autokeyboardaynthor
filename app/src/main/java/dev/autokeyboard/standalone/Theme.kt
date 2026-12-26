package dev.autokeyboard.standalone

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable

class Theme(val name: String, val background: Int, val key: Int)

object Themes {
    val all = listOf(
        Theme("Slate", Color.rgb(25, 28, 35), Color.rgb(62, 68, 80)),
        Theme("Black", Color.rgb(0, 0, 0), Color.rgb(34, 34, 38)),
        Theme("Ocean", Color.rgb(8, 30, 52), Color.rgb(20, 88, 130)),
        Theme("Forest", Color.rgb(16, 36, 24), Color.rgb(44, 102, 62)),
        Theme("Crimson", Color.rgb(38, 10, 14), Color.rgb(140, 32, 46)),
        Theme("Purple", Color.rgb(28, 16, 46), Color.rgb(96, 58, 150)),
        Theme("Light", Color.rgb(214, 218, 226), Color.rgb(250, 250, 252))
    )
    val swatches = listOf(
        "#3E4450", "#111114", "#FFFFFF", "#D32F2F", "#E91E63",
        "#8E24AA", "#512DA8", "#1E63D0", "#0288D1", "#00897B",
        "#2E7D32", "#9CCC65", "#FDD835", "#FB8C00", "#6D4C41"
    ).map { Color.parseColor(it) }

    fun current(c: Context) = all.firstOrNull { it.name == Prefs.theme(c) } ?: all[0]

    // Black text on light keys, white text on dark keys.
    fun textOn(color: Int): Int =
        if (Color.red(color) * 299 + Color.green(color) * 587 + Color.blue(color) * 114 > 150000) Color.BLACK else Color.WHITE

    fun shape(c: Context, color: Int, selected: Boolean = false): GradientDrawable {
        val density = c.resources.displayMetrics.density
        val shape = GradientDrawable()
        shape.setColor(color)
        shape.cornerRadius = 7 * density
        // A two-tone outline stays visible on any key color.
        if (selected) shape.setStroke((4 * density).toInt(), if (textOn(color) == Color.BLACK) Color.rgb(20, 90, 200) else Color.YELLOW)
        return shape
    }
}
