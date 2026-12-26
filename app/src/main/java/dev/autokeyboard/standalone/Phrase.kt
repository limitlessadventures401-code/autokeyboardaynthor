package dev.autokeyboard.standalone

// A custom key that types a whole sentence. A color of 0 means "use the theme".
data class Phrase(val label: String, val text: String, val enter: Boolean = false, val color: Int = 0)
