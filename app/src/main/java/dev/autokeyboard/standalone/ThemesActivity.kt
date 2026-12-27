package dev.autokeyboard.standalone

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

// A gallery with a live preview of every theme.
class ThemesActivity : Activity() {
    private var group = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        draw()
    }

    private fun groupOf(name: String) = when {
        Consoles.all.any { it.name == name } -> "Consoles"
        Profiles.game(name.substringBefore(" · ")) != null -> "Games"
        else -> "Classic"
    }

    private fun draw() {
        val content = column()
        content.addView(TextView(this).apply { text = "Themes for ${Prefs.profile(this@ThemesActivity)}"; textSize = 24f; setTextColor(Color.WHITE) })
        val chosen = Themes.current(this)
        if (group.isEmpty()) group = groupOf(chosen.name)
        tabs(content, listOf("Classic", "Games", "Consoles"), group) { group = it; draw() }
        // The current game's looks come first.
        val playing = Prefs.profile(this)
        Themes.all.filter { groupOf(it.name) == group }
            .sortedBy { if (it.name.substringBefore(" · ") == playing) 0 else 1 }
            .forEach { theme ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), dp(8), dp(12), dp(10))
                background = Themes.background(this@ThemesActivity, theme, false)
                setOnClickListener { Prefs.setTheme(this@ThemesActivity, theme.name); draw() }
                isFocusable = true
            }
            card.addView(TextView(this).apply {
                text = "${Looks.emoji(theme.name)}  ${theme.name}" + if (theme === chosen) "  ✓" else ""
                textSize = 16f
                typeface = theme.font
                setTextColor(if (theme.text != 0) theme.text else Themes.textOn(theme.top))
            })
            val line = LinearLayout(this)
            listOf("⇧", "Q", "W", "E", "R", "T", "⌫").forEach { label ->
                val color = Themes.face(theme, label)
                val preview = TextView(this).apply {
                    text = label
                    gravity = Gravity.CENTER
                    typeface = theme.font
                    setTextColor(Themes.textFor(theme, color))
                    background = Themes.key(this@ThemesActivity, theme, color)
                }
                val params = LinearLayout.LayoutParams(0, dp(40), 1f)
                params.setMargins(dp(2), dp(4), dp(2), 0)
                line.addView(preview, params)
            }
            card.addView(line)
            val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            params.setMargins(0, dp(8), 0, 0)
            content.addView(card, params)
        }
        show(content)
    }
}
