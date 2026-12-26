package dev.autokeyboard.standalone

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.*

class SettingsActivity : Activity() {
    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        val d = resources.displayMetrics.density
        val pad = (20*d).toInt()
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(pad,pad,pad,pad); isFocusableInTouchMode=true }
        root.addView(TextView(this).apply { text="AUTOKEYBOARD"; textSize=27f; setTypeface(typeface, android.graphics.Typeface.BOLD) })
        root.addView(TextView(this).apply { text="Standalone dual-screen-friendly Android keyboard"; textSize=14f; setPadding(0,0,0,pad) })
        root.addView(Button(this).apply { text="1. Enable AutoKeyboard"; setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) } })
        root.addView(Button(this).apply { text="2. Choose AutoKeyboard"; setOnClickListener { (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker() } })
        root.addView(EditText(this).apply { hint="Tap here to test the keyboard" })
        section(root,"Games")
        root.addView(Switch(this).apply {
            text="Floating keyboard button"
            isChecked=Prefs.bubble(this@SettingsActivity)
            setOnCheckedChangeListener { _,v ->
                Prefs.setBubble(this@SettingsActivity,v)
                if (v && !Settings.canDrawOverlays(this@SettingsActivity)) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                }
            }
        })
        root.addView(TextView(this).apply { text="For games that don't open the keyboard. Needs permission to display over other apps. Tap to open or close, drag to move."; textSize=13f })
        root.addView(Button(this).apply { text="Turn on triple-press Start"; setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } })
        root.addView(TextView(this).apply { text="Press Start 3 times quickly to open the keyboard."; textSize=13f })
        section(root,"Controller")
        root.addView(Switch(this).apply { text="Enable Joy-Con / gamepad navigation"; isChecked=Prefs.gamepad(this@SettingsActivity); setOnCheckedChangeListener { _,v -> Prefs.setGamepad(this@SettingsActivity,v) } })
        root.addView(TextView(this).apply { text="D-pad: move between keys   A: select   B: delete   X: shift   Y: space   Start: hide"; textSize=13f; setPadding(0,4,0,8) })
        root.addView(Switch(this).apply { text="Key press vibration"; isChecked=Prefs.haptics(this@SettingsActivity); setOnCheckedChangeListener { _,v -> Prefs.setHaptics(this@SettingsActivity,v) } })
        section(root,"Appearance")
        val size = TextView(this).apply { text="Key height: ${Prefs.height(this@SettingsActivity)} dp" }
        root.addView(size)
        root.addView(SeekBar(this).apply { max=32; progress=Prefs.height(this@SettingsActivity)-36; setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s:SeekBar?,p:Int,u:Boolean) { size.text="Key height: ${p+36} dp"; if(u) Prefs.setHeight(this@SettingsActivity,p+36) }
            override fun onStartTrackingTouch(s:SeekBar?) {}; override fun onStopTrackingTouch(s:SeekBar?) {}
        }) })
        root.addView(TextView(this).apply { text="Joy-Con buttons are handled as standard Android gamepad keys. Some controller firmware maps buttons differently; if a button does not match, use the touchscreen or adjust the controller mapping in Android."; textSize=12f; setPadding(0,pad,0,0) })
        setContentView(ScrollView(this).apply { fitsSystemWindows=true; addView(root) })
    }
    private fun section(root: LinearLayout, name: String) { root.addView(TextView(this).apply { text=name; textSize=18f; setTypeface(typeface,android.graphics.Typeface.BOLD); setPadding(0,16,0,6) }) }
}
