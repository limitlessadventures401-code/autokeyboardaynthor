package dev.autokeyboard.standalone

import android.view.accessibility.AccessibilityNodeInfo

// Looks for one of the game names on screen. A library showing several games is ignored.
object TitleReader {
    fun find(root: AccessibilityNodeInfo): String? {
        val names = Profiles.games.associateBy({ it.name.lowercase() }, { it.name })
        val found = mutableSetOf<String>()
        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(root)
        var visited = 0
        while (queue.isNotEmpty() && visited++ < 400) {
            val node = queue.removeFirst()
            listOf(node.text, node.contentDescription).forEach { value ->
                names[value?.toString()?.trim()?.lowercase()]?.let { found.add(it) }
            }
            for (i in 0 until node.childCount) node.getChild(i)?.let { queue.add(it) }
        }
        return found.singleOrNull()
    }
}
