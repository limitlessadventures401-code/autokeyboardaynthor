package dev.autokeyboard.standalone

import android.app.Activity
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

// The app's shared look.
object Ui {
    val page = Color.rgb(14, 15, 23)
    val card = Color.rgb(27, 29, 42)
    val control = Color.rgb(45, 48, 68)
    val accent = Color.rgb(213, 58, 157)
    val deep = Color.rgb(74, 34, 140)
    val soft = Color.rgb(170, 174, 196)
    val good = Color.rgb(110, 225, 150)
    val warn = Color.rgb(255, 196, 90)

    fun rounded(activity: Activity, color: Int, radius: Int = 14) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = activity.dp(radius).toFloat()
    }

    fun gradient(activity: Activity, radius: Int = 14) =
        GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(deep, accent)).apply {
            cornerRadius = activity.dp(radius).toFloat()
        }

    // Ripple on touch, and a visible highlight when a controller moves focus here.
    fun pressable(activity: Activity, base: GradientDrawable) =
        RippleDrawable(ColorStateList.valueOf(Color.argb(90, 255, 255, 255)), base, null)
}

fun Activity.note(value: String, color: Int = Ui.soft): TextView = TextView(this).apply {
    text = value
    textSize = 13f
    setTextColor(color)
    setPadding(0, dp(4), 0, dp(6))
}

// A titled panel. Add controls to the returned layout.
fun Activity.card(parent: LinearLayout, title: String): LinearLayout {
    val panel = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = Ui.rounded(this@card, Ui.card, 18)
        setPadding(dp(14), dp(12), dp(14), dp(14))
    }
    panel.addView(TextView(this).apply {
        text = title
        textSize = 18f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(Color.WHITE)
        setPadding(0, 0, 0, dp(6))
    })
    val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    params.setMargins(0, dp(12), 0, 0)
    parent.addView(panel, params)
    return panel
}

// A row of choices with the current one filled in.
fun Activity.tabs(parent: LinearLayout, names: List<String>, current: String, picked: (String) -> Unit) {
    val line = LinearLayout(this)
    names.forEach { name ->
        val tab = TextView(this).apply {
            text = name
            gravity = Gravity.CENTER
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(if (name == current) Color.WHITE else Ui.soft)
            val base = if (name == current) Ui.gradient(this@tabs, 22) else Ui.rounded(this@tabs, Ui.card, 22)
            background = Ui.pressable(this@tabs, base)
            isFocusable = true
            setOnClickListener { picked(name) }
        }
        val params = LinearLayout.LayoutParams(0, dp(44), 1f)
        params.setMargins(dp(3), dp(10), dp(3), 0)
        line.addView(tab, params)
    }
    parent.addView(line)
}

// A miniature of the keyboard in the current theme.
fun Activity.keyboardPreview(parent: LinearLayout) {
    val theme = Themes.current(this)
    val board = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = Themes.background(this@keyboardPreview, theme, true)
        setPadding(dp(16), dp(46), dp(16), dp(24))
    }
    listOf(listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"), listOf("⇧", "Z", "X", "C", "V", "B", "⌫")).forEach { row ->
        val line = LinearLayout(this)
        row.forEach { label ->
            val color = Prefs.keyColor(this, label.lowercase()).takeIf { it != 0 } ?: Themes.face(theme, label)
            val key = TextView(this).apply {
                text = label
                gravity = Gravity.CENTER
                typeface = theme.font
                setTextColor(Themes.textFor(theme, color))
                background = Themes.key(this@keyboardPreview, theme, color)
            }
            val params = LinearLayout.LayoutParams(0, dp(36), 1f)
            params.setMargins(dp(2), dp(2), dp(2), dp(2))
            line.addView(key, params)
        }
        board.addView(line)
    }
    parent.addView(board)
}
