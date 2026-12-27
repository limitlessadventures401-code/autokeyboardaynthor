package dev.autokeyboard.standalone

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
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
    private val pages = listOf("Home", "Style", "Games", "Options")
    private var page = "Home"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        page = savedInstanceState?.getString("page") ?: "Home"
        draw()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("page", page)
    }

    // Refresh status and previews after returning from another screen.
    override fun onRestart() {
        super.onRestart()
        draw()
    }

    private fun draw() {
        val root = column()
        root.isFocusableInTouchMode = true
        root.addView(TextView(this).apply {
            text = "⌨ AUTOKEYBOARD"
            textSize = 26f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setPadding(0, dp(18), 0, dp(18))
            background = Ui.gradient(this@SettingsActivity, 18)
        })
        tabs(root, pages, page) { page = it; draw() }
        when (page) {
            "Style" -> style(root)
            "Games" -> games(root)
            "Options" -> options(root)
            else -> home(root)
        }
        show(root)
    }

    private fun home(root: LinearLayout) {
        val input = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val enabled = input.enabledInputMethodList.any { it.packageName == packageName }
        val selected = Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
            ?.startsWith("$packageName/") == true
        val controller = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            ?.contains("TripleStartService") == true

        val setup = card(root, if (enabled && selected) "✓ Ready to type" else "Get started")
        step(setup, enabled, "Enable AutoKeyboard") { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        step(setup, selected, "Choose it as your keyboard") { input.showInputMethodPicker() }
        step(setup, controller, "Controller access (optional)") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }

        val preview = card(root, "${Prefs.profile(this)} · ${Prefs.theme(this)}")
        keyboardPreview(preview)
        preview.addView(EditText(this).apply { hint = "Tap here to try your keyboard"; setTextColor(Color.WHITE); setHintTextColor(Ui.soft) })
    }

    private fun step(parent: LinearLayout, done: Boolean, label: String, action: () -> Unit) {
        parent.addView(button((if (done) "✓  " else "○  ") + label, action).apply {
            setTextColor(if (done) Ui.good else Color.WHITE)
        })
    }

    private fun style(root: LinearLayout) {
        val look = card(root, "Look")
        keyboardPreview(look)
        look.addView(button("Browse ${Themes.all.size} themes") { startActivity(Intent(this, ThemesActivity::class.java)) })
        look.addView(Switch(this).apply {
            text = "Moving backgrounds"
            setTextColor(Color.WHITE)
            isChecked = Prefs.animated(this@SettingsActivity)
            setOnCheckedChangeListener { _, on -> Prefs.setFlag(this@SettingsActivity, "animated", on); draw() }
        })
        look.addView(Switch(this).apply {
            text = "Extra room for background effects"
            setTextColor(Color.WHITE)
            isChecked = Prefs.roomy(this@SettingsActivity)
            setOnCheckedChangeListener { _, on -> Prefs.setFlag(this@SettingsActivity, "roomy", on) }
        })
        look.addView(button("Color each key") { startActivity(Intent(this, KeyColorsActivity::class.java)) })

        val layout = card(root, "Layout")
        val size = note("Key height: ${Prefs.height(this)} dp")
        layout.addView(size)
        layout.addView(SeekBar(this).apply {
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
        toggle(layout, "Number row above letters", "numberRow", Prefs.numberRow(this))
        toggle(layout, "Game keys (Esc, Tab, arrows, Paste)", "gameKeys", Prefs.gameKeys(this))

        card(root, "Sentence keys").apply {
            addView(note("Your own one-tap messages for ${Prefs.profile(this@SettingsActivity)}."))
            addView(button("Edit sentence keys ★") { startActivity(Intent(this@SettingsActivity, PhrasesActivity::class.java)) })
        }
    }

    private fun games(root: LinearLayout) {
        val playing = card(root, "Now playing")
        playing.addView(button("Profile: ${Prefs.profile(this)}") {
            val names = Profiles.names.toTypedArray()
            AlertDialog.Builder(this).setTitle("Game or console")
                .setItems(names) { _, i -> Prefs.setProfile(this, names[i]); draw() }
                .show()
        })
        playing.addView(note("Also switchable from the ★ page with the 🎮 key."))

        val auto = card(root, "Automatic switching")
        toggle(auto, "Switch theme when a game or emulator opens", "autoSwitch", Prefs.autoSwitch(this))
        toggle(auto, "Also open the keyboard then", "autoOpen", Prefs.autoOpen(this))
        toggle(auto, "Detect the game by its title in GameHub", "readTitles", Prefs.readTitles(this))
        auto.addView(note("Needs controller access. Title detection reads text in GameHub, Winlator and GameNative."))
        auto.addView(button("Choose themes for apps") { startActivity(Intent(this, AppsActivity::class.java)) })
        auto.addView(button("Add a game shortcut to the home screen") { addGameShortcut() })

        val open = card(root, "Opening the keyboard")
        open.addView(Switch(this).apply {
            text = "Floating keyboard button"
            setTextColor(Color.WHITE)
            isChecked = Prefs.bubble(this@SettingsActivity)
            setOnCheckedChangeListener { _, on ->
                Prefs.setFlag(this@SettingsActivity, "bubble", on)
                if (on && !Settings.canDrawOverlays(this@SettingsActivity)) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                }
            }
        })
        open.addView(button("Triple-press Start setup") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) })
        open.addView(note("With controller access on, press Start 3 times to open the keyboard."))
    }

    private fun options(root: LinearLayout) {
        val feel = card(root, "Controller and feedback")
        toggle(feel, "Controller navigation", "gamepad", Prefs.gamepad(this))
        toggle(feel, "Key press vibration", "haptics", Prefs.haptics(this))
        toggle(feel, "Key click sound", "sound", Prefs.sound(this))
        feel.addView(note("D-pad: move   A: type   B: delete   X: shift   Y: space   L1: ★   R1: numbers   Start: hide"))

        val backup = card(root, "Backup")
        backup.addView(button("Copy my settings") {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("AutoKeyboard backup", Prefs.backup(this)))
            toast("Copied")
        })
        backup.addView(button("Restore settings") {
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
    }

    private fun toggle(parent: LinearLayout, label: String, key: String, value: Boolean) {
        parent.addView(Switch(this).apply {
            text = label
            setTextColor(Color.WHITE)
            isChecked = value
            setPadding(0, dp(8), 0, dp(8))
            setOnCheckedChangeListener { _, on -> Prefs.setFlag(this@SettingsActivity, key, on) }
        })
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
