package dev.autokeyboard.standalone

// Key layouts, shared by the keyboard and the color editor.
object Keys {
    val numbers = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
    val letters = listOf(
        "qwertyuiop".map { it.toString() },
        "asdfghjkl".map { it.toString() },
        listOf("⇧") + "zxcvbnm".map { it.toString() } + "⌫"
    )
    val symbols = listOf(
        numbers,
        listOf("@", "#", "$", "%", "&", "-", "+", "(", ")", "/"),
        listOf("=", "*", "\"", "'", ":", ";", "!", "?", "_", "⌫")
    )
    val game = listOf("Esc", "Tab", "←", "↑", "↓", "→", "Paste")
    fun bottom(page: String) = listOf(if (page == "letters") "?123" else "ABC", "★", ",", "space", ".", "↵")
}
