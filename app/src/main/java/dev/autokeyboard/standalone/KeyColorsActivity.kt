package dev.autokeyboard.standalone

import android.app.Activity
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView

class KeyColorsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        draw()
    }

    private fun draw() {
        val content = column()
        content.addView(TextView(this).apply { text = "Tap any key to change its color."; textSize = 16f; setTextColor(Ui.soft) })
        val groups = listOf(
            "Letters" to Keys.letters,
            "Numbers and symbols" to Keys.symbols,
            "Bottom row" to listOf((Keys.bottom("letters") + "ABC"), listOf("⌄")),
            "Game keys" to listOf(Keys.game)
        )
        groups.forEach { (name, rows) ->
            content.addView(TextView(this).apply { text = name; textSize = 18f; setTextColor(Ui.accent); setPadding(0, dp(12), 0, dp(4)) })
            rows.forEach { row ->
                val line = LinearLayout(this)
                row.forEach { key ->
                    val theme = Themes.current(this)
                    val color = Prefs.keyColor(this, key).takeIf { it != 0 } ?: Themes.face(theme, key)
                    val view = button(key) {
                        pickColor("Color for $key") { Prefs.setKeyColor(this, key, it); draw() }
                    }
                    view.background = Themes.key(this, theme, color)
                    view.setTextColor(Themes.textFor(theme, color))
                    view.typeface = theme.font
                    view.minWidth = 0
                    view.minimumWidth = 0
                    view.setPadding(0, 0, 0, 0)
                    val params = LinearLayout.LayoutParams(0, dp(46), 1f)
                    params.setMargins(2, 3, 2, 3)
                    line.addView(view, params)
                }
                content.addView(line)
            }
        }
        content.addView(button("Reset all key colors") { Prefs.resetKeyColors(this); draw() })
        show(content)
    }
}
