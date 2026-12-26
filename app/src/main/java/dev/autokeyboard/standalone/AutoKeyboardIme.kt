package dev.autokeyboard.standalone

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.text.InputType
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout

class AutoKeyboardIme : InputMethodService() {
    private val rows = mutableListOf<List<Button>>()
    private val heldKeys = mutableSetOf<Int>()
    private var row = 0
    private var column = 0
    private var shifted = false
    private var symbols = false
    private var root: LinearLayout? = null

    override fun onCreateInputView(): View {
        val view = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(5, 5, 5, 5)
            setBackgroundColor(Color.rgb(25, 28, 35))
        }
        root = view
        rebuild()
        return view
    }

    // Show the keyboard even if Android thinks a hardware keyboard is attached.
    override fun onEvaluateInputViewShown(): Boolean {
        super.onEvaluateInputViewShown()
        return true
    }

    // Games often make a "soft" request, which Android otherwise refuses with a hardware keyboard.
    override fun onShowInputRequested(flags: Int, configChange: Boolean): Boolean {
        super.onShowInputRequested(flags, configChange)
        return true
    }

    // Never take over the whole screen in landscape.
    override fun onEvaluateFullscreenMode(): Boolean = false

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        if (!restarting) {
            val kind = (info?.inputType ?: 0) and InputType.TYPE_MASK_CLASS
            symbols = kind == InputType.TYPE_CLASS_NUMBER ||
                kind == InputType.TYPE_CLASS_PHONE ||
                kind == InputType.TYPE_CLASS_DATETIME
            shifted = false
            row = 0
            column = 0
        }
        rebuild()
    }

    private fun rebuild() {
        val view = root ?: return
        view.removeAllViews()
        rows.clear()

        val top = LinearLayout(this).apply { gravity = Gravity.END }
        top.addView(makeButton("⌄") { requestHideSelf(0) })
        view.addView(top)

        val letters = if (symbols) listOf(
            listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
            listOf("@", "#", "$", "%", "&", "-", "+", "(", ")", "/"),
            listOf("=", "*", "\"", "'", ":", ";", "!", "?", "_", "⌫")
        ) else listOf(
            "qwertyuiop".map { it.toString() },
            "asdfghjkl".map { it.toString() },
            listOf("⇧") + "zxcvbnm".map { it.toString() } + "⌫"
        )
        val bottom = listOf(if (symbols) "ABC" else "?123", ",", "space", ".", "↵")

        (letters + listOf(bottom)).forEach { labels ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            val buttons = labels.map { label ->
                val shown = if (shifted && !symbols && label.length == 1) label.uppercase() else label
                val button = makeButton(shown) { press(label) }
                val weight = when (label) {
                    "space" -> 4f
                    "⇧", "⌫" -> 1.35f
                    else -> 1f
                }
                val params = LinearLayout.LayoutParams(0, dp(Prefs.height(this)), weight)
                params.setMargins(2, 3, 2, 3)
                line.addView(button, params)
                if (label == "⌫") repeatWhileHeld(button)
                button
            }
            rows.add(buttons)
            view.addView(line)
        }
        highlight()
    }

    private fun makeButton(label: String, action: () -> Unit): Button {
        val button = Button(this)
        button.text = label
        button.textSize = if (label == "space") 13f else 17f
        button.isAllCaps = false
        button.setTextColor(Color.WHITE)
        button.typeface = Typeface.DEFAULT_BOLD
        button.background = keyBackground(false)
        button.minHeight = 0
        button.minimumHeight = 0
        button.minWidth = 0
        button.minimumWidth = 0
        button.setPadding(2, 0, 2, 0)
        button.setOnClickListener { view ->
            if (Prefs.haptics(this)) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            action()
        }
        return button
    }

    private fun repeatWhileHeld(button: Button) {
        val repeat = object : Runnable {
            override fun run() {
                if (!button.isPressed) return
                delete()
                button.postDelayed(this, 60L)
            }
        }
        button.setOnLongClickListener {
            repeat.run()
            true
        }
    }

    private fun press(label: String) {
        when (label) {
            "⌫" -> delete()
            "⇧" -> toggleShift()
            "?123", "ABC" -> {
                symbols = !symbols
                rebuild()
            }
            "space" -> type(" ")
            "↵" -> sendKeyChar('\n')
            else -> {
                type(if (shifted && !symbols) label.uppercase() else label)
                if (shifted) toggleShift()
            }
        }
    }

    private fun type(text: String) {
        currentInputConnection?.commitText(text, 1)
    }

    // A real delete key also removes selected text and whole emoji.
    private fun delete() {
        sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
    }

    private fun toggleShift() {
        shifted = !shifted
        rebuild()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        // Leave the controller alone unless the keyboard is on screen.
        if (!isInputViewShown || !Prefs.gamepad(this)) return super.onKeyDown(keyCode, event)
        when (keyCode) {
            KeyEvent.KEYCODE_DPAD_LEFT -> move(0, -1)
            KeyEvent.KEYCODE_DPAD_RIGHT -> move(0, 1)
            KeyEvent.KEYCODE_DPAD_UP -> move(-1, 0)
            KeyEvent.KEYCODE_DPAD_DOWN -> move(1, 0)
            KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_DPAD_CENTER ->
                rows.getOrNull(row)?.getOrNull(column)?.performClick()
            KeyEvent.KEYCODE_BUTTON_B -> delete()
            KeyEvent.KEYCODE_BUTTON_X -> toggleShift()
            KeyEvent.KEYCODE_BUTTON_Y -> type(" ")
            KeyEvent.KEYCODE_BUTTON_START -> requestHideSelf(0)
            else -> return super.onKeyDown(keyCode, event)
        }
        heldKeys.add(keyCode)
        return true
    }

    // Swallow the release too, so the app underneath never sees half a button press.
    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        if (heldKeys.remove(keyCode)) return true
        return super.onKeyUp(keyCode, event)
    }

    private fun move(down: Int, right: Int) {
        if (rows.isEmpty()) return
        if (down != 0) {
            val next = (row + down).coerceIn(0, rows.lastIndex)
            // Keep roughly the same horizontal position between rows of different lengths.
            val position = (column + 0.5f) / rows[row].size
            column = (position * rows[next].size).toInt()
            row = next
        }
        column = (column + right).coerceIn(0, rows[row].lastIndex)
        highlight()
    }

    private fun highlight() {
        if (rows.isEmpty()) return
        row = row.coerceIn(0, rows.lastIndex)
        column = column.coerceIn(0, rows[row].lastIndex)
        val controller = Prefs.gamepad(this)
        rows.forEachIndexed { r, buttons ->
            buttons.forEachIndexed { c, button ->
                button.background = keyBackground(controller && r == row && c == column)
            }
        }
    }

    private fun keyBackground(selected: Boolean): GradientDrawable {
        val shape = GradientDrawable()
        shape.setColor(if (selected) Color.rgb(35, 115, 190) else Color.rgb(62, 68, 80))
        shape.cornerRadius = dp(7).toFloat()
        return shape
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
