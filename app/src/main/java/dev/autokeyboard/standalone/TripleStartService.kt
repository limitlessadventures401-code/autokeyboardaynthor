package dev.autokeyboard.standalone

import android.accessibilityservice.AccessibilityService
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

// Sees controller buttons before the game does. It only looks for Start and reads nothing on screen.
class TripleStartService : AccessibilityService() {
    private val presses = ArrayDeque<Long>()
    private var swallowRelease = false

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode != KeyEvent.KEYCODE_BUTTON_START) return false
        if (event.action == KeyEvent.ACTION_UP) {
            val swallow = swallowRelease
            swallowRelease = false
            return swallow
        }
        if (event.repeatCount > 0) return swallowRelease
        val keyboard = AutoKeyboardIme.instance
        if (keyboard?.isInputViewShown == true) {
            presses.clear()
            return false
        }
        presses.addLast(event.eventTime)
        while (event.eventTime - presses.first() > 1500L) presses.removeFirst()
        if (presses.size < 3) return false
        presses.clear()
        if (keyboard == null) {
            Toast.makeText(this, "Choose AutoKeyboard as your keyboard first", Toast.LENGTH_SHORT).show()
            return false
        }
        // Keeping the third press means a game's pause menu opens and closes again.
        swallowRelease = true
        keyboard.forceShow()
        return true
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}
}
