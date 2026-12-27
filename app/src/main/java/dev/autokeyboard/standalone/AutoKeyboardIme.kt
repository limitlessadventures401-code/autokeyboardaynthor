package dev.autokeyboard.standalone

import android.content.ClipboardManager
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.media.AudioManager
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.text.InputType
import android.view.Display
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.KeyCharacterMap
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import kotlin.math.abs

class AutoKeyboardIme : InputMethodService() {
    companion object {
        // The running keyboard, if AutoKeyboard is the selected one.
        var instance: AutoKeyboardIme? = null
            private set
    }

    private val rows = mutableListOf<List<Button>>()
    private val heldKeys = mutableSetOf<Int>()
    private var row = 0
    private var column = 0
    private var shifted = false
    private var capsLock = false
    private var lastShift = 0L
    private var page = "letters"
    private var root: LinearLayout? = null
    private var bubble: View? = null
    private var bubbleWindow: WindowManager? = null
    private val prefsListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> updateBubble() }

    override fun onCreate() {
        super.onCreate()
        instance = this
        Prefs.store(this).registerOnSharedPreferenceChangeListener(prefsListener)
        updateBubble()
    }

    override fun onDestroy() {
        Prefs.store(this).unregisterOnSharedPreferenceChangeListener(prefsListener)
        removeBubble()
        instance = null
        super.onDestroy()
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        updateBubble()
    }

    // A small draggable button for games that never ask for a keyboard.
    private fun updateBubble() {
        if (!Prefs.bubble(this) || !Settings.canDrawOverlays(this)) {
            removeBubble()
            return
        }
        if (bubble != null) return
        try {
            val displays = getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
            var context = createDisplayContext(displays.getDisplay(Display.DEFAULT_DISPLAY))
            if (Build.VERSION.SDK_INT >= 30) {
                context = context.createWindowContext(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, null)
            }
            val window = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            val button = TextView(context)
            button.text = "⌨"
            button.textSize = 24f
            button.gravity = Gravity.CENTER
            val theme = Themes.current(this)
            button.setTextColor(Themes.textFor(theme, theme.key))
            button.background = Themes.key(context, theme, theme.key)
            button.alpha = 0.6f
            val params = WindowManager.LayoutParams(
                dp(48), dp(48),
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
            )
            params.gravity = Gravity.TOP or Gravity.START
            params.x = dp(8)
            params.y = dp(8)
            drag(button, window, params)
            button.setOnClickListener { toggleKeyboard(button) }
            window.addView(button, params)
            bubble = button
            bubbleWindow = window
        } catch (e: RuntimeException) {
            toast("Couldn't show the floating button")
        }
    }

    private fun removeBubble() {
        bubble?.let { bubbleWindow?.removeView(it) }
        bubble = null
        bubbleWindow = null
    }

    private fun drag(button: View, window: WindowManager, params: WindowManager.LayoutParams) {
        val slop = ViewConfiguration.get(this).scaledTouchSlop
        var startX = 0f
        var startY = 0f
        var originX = 0
        var originY = 0
        var dragging = false
        button.setOnTouchListener { view, event ->
            val dx = event.rawX - startX
            val dy = event.rawY - startY
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    startX = event.rawX
                    startY = event.rawY
                    originX = params.x
                    originY = params.y
                    dragging = false
                }
                MotionEvent.ACTION_MOVE -> {
                    if (abs(dx) > slop || abs(dy) > slop) dragging = true
                    if (dragging) {
                        params.x = originX + dx.toInt()
                        params.y = originY + dy.toInt()
                        window.updateViewLayout(view, params)
                    }
                }
                MotionEvent.ACTION_UP -> if (!dragging) view.performClick()
            }
            true
        }
    }

    private fun toggleKeyboard(button: View) {
        if (isInputViewShown) {
            requestHideSelf(0)
        } else if (Build.VERSION.SDK_INT >= 28) {
            requestShowSelf(0)
            button.postDelayed({
                if (!isInputViewShown) toast("Android wouldn't open the keyboard here")
            }, 800L)
        }
    }

    // Called when a game or emulator comes to the front.
    fun switchProfile(name: String) {
        if (Prefs.profile(this) == name) return
        Prefs.setProfile(this, name)
        rebuild()
    }

    // Ask Android to show the keyboard, and open the window ourselves if it refuses.
    fun forceShow() {
        if (Build.VERSION.SDK_INT >= 28) requestShowSelf(0)
        Handler(Looper.getMainLooper()).postDelayed({
            if (!isInputViewShown) {
                try {
                    showWindow(true)
                } catch (e: RuntimeException) {
                    toast("Android wouldn't open the keyboard here")
                }
            }
        }, 500L)
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onCreateInputView(): View {
        val view = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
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
            val numeric = kind == InputType.TYPE_CLASS_NUMBER ||
                kind == InputType.TYPE_CLASS_PHONE ||
                kind == InputType.TYPE_CLASS_DATETIME
            page = if (numeric) "symbols" else "letters"
            shifted = false
            capsLock = false
            row = 0
            column = 0
        }
        rebuild()
    }

    private fun rebuild() {
        val view = root ?: return
        view.removeAllViews()
        rows.clear()
        view.background = Themes.background(this, Themes.current(this), true)
        // Extra room lets the scenery show above, beside and below the keys.
        val roomy = Prefs.roomy(this)
        view.setPadding(dp(if (roomy) 16 else 3), dp(3), dp(if (roomy) 16 else 3), dp(if (roomy) 24 else 4))

        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val theme = Themes.current(this)
        val banner = TextView(this)
        banner.text = "${Looks.emoji(theme.name)}  ${theme.name.uppercase()}"
        banner.textSize = 13f
        banner.letterSpacing = 0.15f
        banner.typeface = theme.font
        banner.setTextColor(Themes.textOn(theme.top))
        banner.setShadowLayer(6f, 0f, 2f, if (Themes.textOn(theme.top) == Color.WHITE) Color.BLACK else Color.WHITE)
        banner.setPadding(dp(10), 0, 0, 0)
        top.addView(banner, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        top.addView(makeButton("⌄", keyColor("⌄")) { requestHideSelf(0) })
        view.addView(top, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(if (roomy) 46 else 34)))

        if (page == "phrases") {
            val plain = Themes.current(this).special
            val switches = mutableListOf(Key("🎮 ${Prefs.profile(this)} ▸", 2f, plain) { nextProfile() })
            if (Profiles.game(Prefs.profile(this)) != null) {
                val state = if (Prefs.autoChat(this)) "On" else "Off"
                switches.add(Key("Open chat first: $state", 1.5f, plain) {
                    Prefs.setFlag(this, "autoChat", !Prefs.autoChat(this))
                    rebuild()
                })
            }
            addRow(view, switches)
            val phrases = Prefs.phrases(this)
            phrases.chunked(4).forEach { group ->
                addRow(view, group.map { phrase ->
                    val color = if (phrase.color != 0) phrase.color else Themes.current(this).key
                    Key(phrase.label, 1f, color) { say(phrase) }
                })
            }
        } else {
            if (Prefs.gameKeys(this)) addRow(view, Keys.game.map { plainKey(it) })
            if (page == "letters" && Prefs.numberRow(this)) addRow(view, Keys.numbers.map { plainKey(it) })
            val layout = if (page == "symbols") Keys.symbols else Keys.letters
            layout.forEach { labels -> addRow(view, labels.map { plainKey(it) }) }
        }
        addRow(view, Keys.bottom(page).map { plainKey(it) })
        highlight()
    }

    private class Key(val label: String, val weight: Float, val color: Int, val action: () -> Unit)

    private fun plainKey(id: String): Key {
        val shown = when {
            id == "⇧" && capsLock -> "⇪"
            shifted && page == "letters" && id.length == 1 -> id.uppercase()
            else -> id
        }
        val weight = when (id) {
            "space" -> 4f
            "⇧", "⌫" -> 1.35f
            else -> 1f
        }
        return Key(shown, weight, keyColor(id)) { press(id) }
    }

    private fun keyColor(id: String): Int {
        val custom = Prefs.keyColor(this, id)
        return if (custom != 0) custom else Themes.face(Themes.current(this), id)
    }

    private fun addRow(view: LinearLayout, keys: List<Key>) {
        val line = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val buttons = keys.map { key ->
            val button = makeButton(key.label, key.color, key.action)
            val params = LinearLayout.LayoutParams(0, dp(Prefs.height(this)), key.weight)
            params.setMargins(dp(2), dp(3), dp(2), dp(3))
            line.addView(button, params)
            if (key.label == "⌫") repeatWhileHeld(button)
            button
        }
        rows.add(buttons)
        view.addView(line)
    }

    private fun makeButton(label: String, color: Int, action: () -> Unit): Button {
        val button = Button(this)
        button.text = label
        button.textSize = if (label.length > 1) 13f else 17f
        button.maxLines = 1
        button.isAllCaps = false
        val theme = Themes.current(this)
        button.setTextColor(Themes.textFor(theme, color))
        button.typeface = theme.font
        button.stateListAnimator = null
        button.tag = color
        button.background = Themes.key(this, theme, color)
        button.minHeight = 0
        button.minimumHeight = 0
        button.minWidth = 0
        button.minimumWidth = 0
        button.setPadding(2, 0, 2, 0)
        button.setOnClickListener { view ->
            if (Prefs.haptics(this)) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            if (Prefs.sound(this)) {
                val audio = getSystemService(Context.AUDIO_SERVICE) as AudioManager
                audio.playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD, 0.6f)
            }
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

    private fun press(id: String) {
        when (id) {
            "⌫" -> delete()
            "⇧" -> toggleShift()
            "?123" -> open("symbols")
            "ABC" -> open("letters")
            "★" -> open(if (page == "phrases") "letters" else "phrases")
            "space" -> type(" ")
            "↵" -> sendKeyChar('\n')
            "Esc" -> sendDownUpKeyEvents(KeyEvent.KEYCODE_ESCAPE)
            "Tab" -> sendDownUpKeyEvents(KeyEvent.KEYCODE_TAB)
            "←" -> sendDownUpKeyEvents(KeyEvent.KEYCODE_DPAD_LEFT)
            "↑" -> sendDownUpKeyEvents(KeyEvent.KEYCODE_DPAD_UP)
            "↓" -> sendDownUpKeyEvents(KeyEvent.KEYCODE_DPAD_DOWN)
            "→" -> sendDownUpKeyEvents(KeyEvent.KEYCODE_DPAD_RIGHT)
            "Paste" -> paste()
            else -> {
                type(if (shifted && page == "letters") id.uppercase() else id)
                if (shifted && !capsLock) {
                    shifted = false
                    rebuild()
                }
            }
        }
    }

    private fun open(next: String) {
        page = next
        rebuild()
    }

    private fun nextProfile() {
        val names = Profiles.names
        Prefs.setProfile(this, names[(names.indexOf(Prefs.profile(this)) + 1) % names.size])
        rebuild()
    }

    private fun say(phrase: Phrase) {
        val chat = Profiles.game(Prefs.profile(this))?.chatKey ?: ""
        if (!Prefs.autoChat(this) || chat.isEmpty()) {
            type(phrase.text)
            if (phrase.enter) sendKeyChar('\n')
            return
        }
        // Games need a moment to open the chat box before they accept typing.
        if (chat == "enter") sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER) else type(chat)
        val later = Handler(Looper.getMainLooper())
        later.postDelayed({
            type(phrase.text)
            if (phrase.enter) later.postDelayed({ sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER) }, 150L)
        }, 350L)
    }

    private fun paste() {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val text = clipboard.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString()
        if (text.isNullOrEmpty()) toast("Nothing to paste") else type(text)
    }

    private fun type(text: String) {
        val connection = currentInputConnection
        if (connection == null) {
            toast("This app isn't accepting keyboard input")
        } else if (currentInputEditorInfo?.inputType == InputType.TYPE_NULL) {
            // Game windows want real key presses rather than inserted text.
            val keys = KeyCharacterMap.load(KeyCharacterMap.VIRTUAL_KEYBOARD)
            val events = keys.getEvents(text.toCharArray())
            // Emoji and some accented letters have no key, so insert those as text.
            if (events == null) connection.commitText(text, 1) else events.forEach { connection.sendKeyEvent(it) }
        } else {
            connection.commitText(text, 1)
        }
    }

    // A real delete key also removes selected text and whole emoji.
    private fun delete() {
        sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
    }

    private fun toggleShift() {
        val now = SystemClock.uptimeMillis()
        if (capsLock) {
            capsLock = false
            shifted = false
        } else if (shifted && now - lastShift < 500L) {
            capsLock = true
        } else {
            shifted = !shifted
        }
        lastShift = now
        rebuild()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (!controllerPress(keyCode)) return super.onKeyDown(keyCode, event)
        heldKeys.add(keyCode)
        return true
    }

    // Also called by the controller service, for when another window holds the Joy-Cons.
    fun controllerPress(keyCode: Int): Boolean {
        // Leave the controller alone unless the keyboard is on screen.
        if (!isInputViewShown || !Prefs.gamepad(this)) return false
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
            KeyEvent.KEYCODE_BUTTON_L1 -> press("★")
            KeyEvent.KEYCODE_BUTTON_R1 -> open(if (page == "symbols") "letters" else "symbols")
            KeyEvent.KEYCODE_BUTTON_START -> requestHideSelf(0)
            else -> return false
        }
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
                button.background = Themes.key(this, Themes.current(this), button.tag as Int, controller && r == row && c == column)
                button.setPadding(2, 0, 2, 0)
            }
        }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
