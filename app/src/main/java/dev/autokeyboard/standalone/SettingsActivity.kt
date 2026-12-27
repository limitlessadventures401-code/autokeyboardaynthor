package dev.autokeyboard.standalone

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class SettingsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        draw()
    }

    // Refresh the status line and theme name after returning from another screen.
    override fun onRestart() {
        super.onRestart()
        draw()
    }

    private fun draw() {
        val root = column()
        root.isFocusableInTouchMode = true
        root.setBackgroundColor(Color.rgb(16, 18, 26))
        val header = TextView(this).apply {
            text = "⌨ AUTOKEYBOARD"
            textSize = 28f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setPadding(0, dp(24), 0, dp(24))
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.rgb(43, 16, 85), Color.rgb(213, 58, 157))).apply { cornerRadius = dp(16).toFloat() }
        }
        root.addView(header)
        val selected = Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        root.addView(TextView(this).apply {
            val ready = selected?.startsWith("$packageName/") == true
            text = if (ready) "✓ Ready: AutoKeyboard is your keyboard" else "Finish the two set up steps below"
            gravity = Gravity.CENTER
            setTextColor(if (ready) Color.rgb(120, 230, 150) else Color.rgb(255, 200, 90))
            setPadding(0, dp(10), 0, 0)
        })

        section(root, "Set up")
        root.addView(button("1. Enable AutoKeyboard") { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) })
        root.addView(button("2. Choose AutoKeyboard") {
            (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
        })
        root.addView(EditText(this).apply { hint = "Tap here to test the keyboard" })

        section(root, "Game profile")
        root.addView(button("Playing: ${Prefs.profile(this)}") {
            val names = Profiles.names.toTypedArray()
            AlertDialog.Builder(this).setTitle("Game profile")
                .setItems(names) { _, i -> Prefs.setProfile(this, names[i]); draw() }
                .show()
        })
        root.addView(TextView(this).apply { text = "Sets the theme and sentence keys. You can also switch from the ★ page on the keyboard." })

        section(root, "Automatic themes")
        toggle(root, "Switch theme when a game or emulator opens", "autoSwitch", Prefs.autoSwitch(this))
        toggle(root, "Also open the keyboard then", "autoOpen", Prefs.autoOpen(this))
        root.addView(button("Choose themes for apps") { startActivity(Intent(this, AppsActivity::class.java)) })
        root.addView(TextView(this).apply { text = "Needs controller access switched on (under Games)." })
        toggle(root, "Detect the game from its title in GameHub", "readTitles", Prefs.readTitles(this))
        root.addView(TextView(this).apply { text = "Lets AutoKeyboard read text in GameHub, Winlator and GameNative. Open the game's page before pressing play." })
        root.addView(button("Add a game shortcut to the home screen") { addGameShortcut() })

        section(root, "Customize")
        root.addView(button("Color each key") { startActivity(Intent(this, KeyColorsActivity::class.java)) })
        root.addView(button("Sentence keys (★)") { startActivity(Intent(this, PhrasesActivity::class.java)) })
        root.addView(button("Themes: ${Prefs.theme(this)}") { startActivity(Intent(this, ThemesActivity::class.java)) })
        toggle(root, "Number row above letters", "numberRow", Prefs.numberRow(this))
        toggle(root, "Game keys (Esc, Tab, arrows, Paste)", "gameKeys", Prefs.gameKeys(this))
        val size = TextView(this).apply { text = "Key height: ${Prefs.height(this@SettingsActivity)} dp" }
        root.addView(size)
        root.addView(SeekBar(this).apply {
            max = 32
            progress = Prefs.height(this@SettingsActivity) - 36
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {
                    size.text = "Key height: ${p + 36} dp"
                    if (fromUser) Prefs.setHeight(this@SettingsActivity, p + 36)
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        })

        section(root, "Games")
        root.addView(Switch(this).apply {
            text = "Floating keyboard button"
            isChecked = Prefs.bubble(this@SettingsActivity)
            setOnCheckedChangeListener { _, on ->
                Prefs.setFlag(this@SettingsActivity, "bubble", on)
                if (on && !Settings.canDrawOverlays(this@SettingsActivity)) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                }
            }
        })
        root.addView(button("Turn on controller access (triple Start)") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) })

        root.addView(TextView(this).apply { text = "Press Start 3 times to open the keyboard. This also fixes Joy-Cons staying with the other screen." })

        section(root, "Controller")
        toggle(root, "Controller navigation", "gamepad", Prefs.gamepad(this))
        root.addView(TextView(this).apply { text = "D-pad: move   A: type   B: delete   X: shift (twice for caps lock)   Y: space   L1: ★   R1: numbers   Start: hide" })
        toggle(root, "Key press vibration", "haptics", Prefs.haptics(this))
        toggle(root, "Key click sound", "sound", Prefs.sound(this))

        section(root, "Backup")
        root.addView(TextView(this).apply { text = "Copy your settings before uninstalling, paste the text somewhere safe, then restore it afterwards." })
        root.addView(button("Copy my settings") {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("AutoKeyboard backup", Prefs.backup(this)))
            toast("Copied")
        })
        root.addView(button("Restore settings") {
            val input = EditText(this).apply { hint = "Paste your backup here" }
            AlertDialog.Builder(this).setTitle("Restore settings").setView(input)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Restore") { _, _ ->
                    val ok = Prefs.restore(this, input.text.toString())
                    toast(if (ok) "Restored" else "That isn't a backup")
                    if (ok) draw()
                }
                .show()
        })
        show(root)
    }

    private fun toggle(root: LinearLayout, label: String, key: String, value: Boolean) {
        root.addView(Switch(this).apply {
            text = label
            isChecked = value
            setOnCheckedChangeListener { _, on -> Prefs.setFlag(this@SettingsActivity, key, on) }
        })
    }

    private fun section(root: LinearLayout, name: String) {
        root.addView(TextView(this).apply {
            text = name.uppercase()
            textSize = 14f
            letterSpacing = 0.12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(255, 113, 206))
            setPadding(0, dp(22), 0, dp(6))
        })
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
