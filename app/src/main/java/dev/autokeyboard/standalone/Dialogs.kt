package dev.autokeyboard.standalone

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast

fun Activity.dp(value: Int) = (value * resources.displayMetrics.density).toInt()

fun Activity.column(): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    setPadding(dp(16), dp(16), dp(16), dp(16))
}

fun Activity.button(label: String, action: () -> Unit): Button = Button(this).apply {
    text = label
    isAllCaps = false
    textSize = 15f
    setTextColor(Color.WHITE)
    stateListAnimator = null
    background = Ui.pressable(this@button, Ui.rounded(this@button, Ui.control, 12))
    setPadding(dp(12), dp(10), dp(12), dp(10))
    val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    params.setMargins(0, dp(4), 0, dp(4))
    layoutParams = params
    setOnClickListener { action() }
}

fun Activity.show(content: LinearLayout) {
    // Keep the scroll position when a screen is redrawn after a change.
    val old = findViewById<ScrollView>(android.R.id.primary)
    val position = old?.scrollY ?: 0
    val scroll = ScrollView(this).apply {
        id = android.R.id.primary
        fitsSystemWindows = true
        isFillViewport = true
        setBackgroundColor(Ui.page)
        addView(content)
    }
    setContentView(scroll)
    scroll.post { scroll.scrollTo(0, position) }
}

// Pick a swatch, type a hex code, or go back to the theme color (0).
fun Activity.pickColor(title: String, picked: (Int) -> Unit) {
    val content = column()
    var dialog: AlertDialog? = null
    Themes.swatches.chunked(5).forEach { colors ->
        val line = LinearLayout(this)
        colors.forEach { color ->
            val swatch = button("") { picked(color); dialog?.dismiss() }
            swatch.background = Themes.shape(this, color)
            val params = LinearLayout.LayoutParams(0, dp(44), 1f)
            params.setMargins(dp(3), dp(3), dp(3), dp(3))
            line.addView(swatch, params)
        }
        content.addView(line)
    }
    val hex = EditText(this).apply { hint = "Or a hex code, like #FF8800"; setSingleLine() }
    content.addView(hex)
    content.addView(button("Use hex code") {
        try {
            picked(Color.parseColor(hex.text.toString().trim()))
            dialog?.dismiss()
        } catch (e: IllegalArgumentException) {
            Toast.makeText(this, "That isn't a color code", Toast.LENGTH_SHORT).show()
        }
    })
    content.addView(button("Use theme color") { picked(0); dialog?.dismiss() })
    dialog = AlertDialog.Builder(this)
        .setTitle(title)
        .setView(ScrollView(this).apply { addView(content) })
        .setNegativeButton("Cancel", null)
        .show()
}
