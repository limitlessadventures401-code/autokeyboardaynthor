package dev.autokeyboard.standalone

import android.content.Context
import android.content.Intent

// Decides which profile belongs to an app.
object AppMatcher {
    const val NONE = "Don't switch"

    fun launcherApps(c: Context): List<Pair<String, String>> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return c.packageManager.queryIntentActivities(intent, 0)
            .map { it.activityInfo.packageName to it.loadLabel(c.packageManager).toString() }
            .filter { it.first != c.packageName }
            .distinctBy { it.first }
    }

    fun guess(label: String): String? {
        val name = label.lowercase()
        // The longest match wins, and the name must end where a word ends.
        Profiles.games.filter { game ->
            val wanted = game.name.lowercase()
            name.startsWith(wanted) && name.getOrNull(wanted.length)?.isLetter() != true
        }.maxByOrNull { it.name.length }?.let { return it.name }
        // Whole words only, so "eden" does not match "Sweden".
        return Consoles.all.firstOrNull { console ->
            console.apps.any { Regex("(^|[^a-z0-9])" + Regex.escape(it) + "($|[^a-z])").containsMatchIn(name) }
        }?.name
    }

    // True for apps that run PC games, whatever theme the user gave them.
    fun runsPcGames(c: Context, pkg: String): Boolean = try {
        val info = c.packageManager.getApplicationInfo(pkg, 0)
        guess(c.packageManager.getApplicationLabel(info).toString()) == "Windows PC"
    } catch (e: Exception) {
        false
    }

    fun profileFor(c: Context, pkg: String): String? {
        Prefs.lastGame(c, pkg)?.let { return it }
        val saved = Prefs.appProfile(c, pkg)
        if (saved != null) return saved.takeIf { it != NONE }
        return try {
            val info = c.packageManager.getApplicationInfo(pkg, 0)
            guess(c.packageManager.getApplicationLabel(info).toString())
        } catch (e: Exception) {
            null
        }
    }
}
