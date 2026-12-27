package dev.autokeyboard.standalone

import android.accessibilityservice.AccessibilityService
import android.view.InputDevice
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

// Sees controller buttons before any window does, on either screen. It reads nothing on screen.
class TripleStartService : AccessibilityService() {
    private val presses = ArrayDeque<Long>()
    private val swallowed = mutableSetOf<Int>()

    override fun onKeyEvent(event: KeyEvent): Boolean {
        val code = event.keyCode
        // Hide the release of any press that was kept from the app.
        if (event.action == KeyEvent.ACTION_UP) return swallowed.remove(code)
        // A typing keyboard's arrow keys are left alone.
        if (event.device?.keyboardType == InputDevice.KEYBOARD_TYPE_ALPHABETIC) return false

        val keyboard = AutoKeyboardIme.instance
        if (keyboard?.isInputViewShown == true) {
            presses.clear()
            if (!keyboard.controllerPress(code)) return false
            swallowed.add(code)
            return true
        }

        if (code != KeyEvent.KEYCODE_BUTTON_START || event.repeatCount > 0) return code in swallowed
        presses.addLast(event.eventTime)
        while (event.eventTime - presses.first() > 1500L) presses.removeFirst()
        if (presses.size < 3) return false
        presses.clear()
        if (keyboard == null) {
            Toast.makeText(this, "Choose AutoKeyboard as your keyboard first", Toast.LENGTH_SHORT).show()
            return false
        }
        // Keeping the third press means a game's pause menu opens and closes again.
        swallowed.add(code)
        keyboard.forceShow()
        return true
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}
}
