package dev.autokeyboard.standalone

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.view.InputDevice
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

// Sees controller buttons before any window does, on either screen.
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

    private var lastApp = ""

    private var lastRead = 0L

    // With title detection on, watch PC game launchers for the name of the game being opened.
    private fun readTitle(event: AccessibilityEvent) {
        val pkg = event.packageName?.toString() ?: return
        if (!Prefs.readTitles(this) || event.eventTime - lastRead < 700L) return
        if (!AppMatcher.runsPcGames(this, pkg)) return
        lastRead = event.eventTime
        val root = rootInActiveWindow ?: return
        if (root.packageName?.toString() != pkg) return
        val game = TitleReader.find(root) ?: return
        Prefs.setLastGame(this, pkg, game)
        AutoKeyboardIme.instance?.switchProfile(game)
    }

    // Otherwise only the name of the app that came to the front is used.
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        readTitle(event)
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        // The keyboard itself and system panels don't count as leaving the game.
        if (pkg == packageName || pkg == "com.android.systemui" || pkg == lastApp) return
        lastApp = pkg
        if (!Prefs.autoSwitch(this)) return
        val profile = AppMatcher.profileFor(this, pkg) ?: return
        val keyboard = AutoKeyboardIme.instance ?: return
        keyboard.switchProfile(profile)
        if (Prefs.autoOpen(this)) {
            // Give the game time to load before covering it.
            Handler(Looper.getMainLooper()).postDelayed({
                if (lastApp == pkg && !keyboard.isInputViewShown) keyboard.forceShow()
            }, 2500L)
        }
    }

    override fun onInterrupt() {}
}
