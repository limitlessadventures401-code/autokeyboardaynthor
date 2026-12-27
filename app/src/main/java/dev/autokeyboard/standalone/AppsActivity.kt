package dev.autokeyboard.standalone

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.widget.TextView

// Choose which theme each installed app switches to.
class AppsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        draw()
    }

    private fun draw() {
        val content = column()
        content.addView(TextView(this).apply { text = "Tap an app to choose its keyboard. Recognized games and emulators are listed first."; textSize = 16f; setTextColor(Ui.soft) })
        AppMatcher.launcherApps(this)
            .map { Triple(it.first, it.second, AppMatcher.profileFor(this, it.first)) }
            .sortedWith(compareBy<Triple<String, String, String?>>({ it.third == null }, { it.second.lowercase() }))
            .forEach { (pkg, label, profile) ->
                content.addView(button("$label  →  ${profile ?: "no change"}") {
                    val choices = (listOf(AppMatcher.NONE) + Profiles.names).toTypedArray()
                    AlertDialog.Builder(this).setTitle(label)
                        .setItems(choices) { _, i ->
                            Prefs.setAppProfile(this, pkg, choices[i])
                            Prefs.setLastGame(this, pkg, null)
                            draw()
                        }
                        .show()
                })
            }
        show(content)
    }
}
