package dev.autokeyboard.standalone

import android.app.Activity
import android.os.Bundle
import android.widget.Toast

// A home screen game shortcut lands here: pick the profile, then open the app that runs the game.
class ShortcutActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val game = intent.getStringExtra("game")
        val pkg = intent.getStringExtra("app")
        if (game != null && pkg != null) {
            Prefs.setLastGame(this, pkg, game)
            Prefs.setProfile(this, game)
            val launch = packageManager.getLaunchIntentForPackage(pkg)
            if (launch != null) startActivity(launch)
            else Toast.makeText(this, "That app isn't installed any more", Toast.LENGTH_SHORT).show()
        }
        finish()
    }
}
