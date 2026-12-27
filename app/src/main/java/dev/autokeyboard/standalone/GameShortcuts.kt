package dev.autokeyboard.standalone

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import android.widget.Toast

// Asks for a game and the app that runs it, then pins a shortcut to the home screen.
fun Activity.addGameShortcut() {
    val games = Profiles.games.map { it.name }.toTypedArray()
    AlertDialog.Builder(this).setTitle("Which game?")
        .setItems(games) { _, g ->
            // Apps that run PC games come first.
            val apps = AppMatcher.launcherApps(this)
                .sortedWith(compareBy<Pair<String, String>>({ AppMatcher.guess(it.second) != "Windows PC" }, { it.second.lowercase() }))
            AlertDialog.Builder(this).setTitle("Which app runs it?")
                .setItems(apps.map { it.second }.toTypedArray()) { _, a -> pin(games[g], apps[a].first) }
                .show()
        }
        .show()
}

private fun Activity.pin(game: String, pkg: String) {
    val manager = getSystemService(ShortcutManager::class.java)
    if (!manager.isRequestPinShortcutSupported) {
        Toast.makeText(this, "Your home screen doesn't support shortcuts", Toast.LENGTH_LONG).show()
        return
    }
    val intent = Intent(this, ShortcutActivity::class.java)
        .setAction(Intent.ACTION_VIEW)
        .putExtra("game", game)
        .putExtra("app", pkg)
    val shortcut = ShortcutInfo.Builder(this, "game_${game}_$pkg")
        .setShortLabel(game)
        .setIcon(Icon.createWithResource(this, R.drawable.ic_launcher))
        .setIntent(intent)
        .build()
    manager.requestPinShortcut(shortcut, null)
}
