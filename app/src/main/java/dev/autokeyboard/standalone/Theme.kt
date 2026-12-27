package dev.autokeyboard.standalone

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.StateListDrawable

class Theme(
    val name: String,
    val top: Int,
    val bottom: Int,
    val key: Int,
    val special: Int,
    val selection: Int,
    val text: Int = 0, // 0 picks black or white automatically
    val border: Int = 0,
    val specialBorder: Int = border,
    val radius: Int = 8,
    val depth: Int = 3, // height of the raised edge under each key
    val font: Typeface = Typeface.DEFAULT_BOLD
)

object Themes {
    private fun c(hex: String) = Color.parseColor(hex)

    val all: List<Theme> by lazy {
        val consoles = Consoles.all.map {
            Theme(it.name, c(it.top), c(it.bottom), c(it.key), c(it.special), c(it.selection), text = c(it.text), radius = it.radius, depth = 4)
        }
        listOf(
            Theme("Slate", c("#242935"), c("#14161D"), c("#3E4450"), c("#2C313C"), c("#FFD54F")),
            Theme("Retro", c("#D8CFB8"), c("#B9AF95"), c("#F3ECDA"), c("#8C8574"), c("#E8622C"),
                radius = 4, depth = 5, font = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)),
            Theme("Arcade", c("#1B1464"), c("#0B0830"), c("#E63946"), c("#1D6FE0"), c("#FFE600"),
                radius = 22, depth = 5),
            Theme("Game Boy", c("#C4C0B8"), c("#A8A49C"), c("#9BBC0F"), c("#8B1D52"), c("#0F380F"),
                radius = 6, depth = 4, font = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)),
            Theme("Neon", c("#0D0221"), c("#05010D"), c("#120A2A"), c("#1B0B33"), c("#FFFFFF"),
                text = c("#7DF9FF"), border = c("#00E5FF"), specialBorder = c("#FF2BD6"), depth = 0),
            Theme("Synthwave", c("#2B1055"), c("#D53A9D"), c("#3A1C71"), c("#24104F"), c("#FFF36D"),
                text = c("#FFFFFF"), border = c("#FF71CE"), specialBorder = c("#01CDFE")),
            Theme("Terminal", c("#000000"), c("#001A05"), c("#06140A"), c("#0B2A14"), c("#CCFFCC"),
                text = c("#39FF14"), border = c("#1F8A2E"), radius = 2, depth = 0, font = Typeface.MONOSPACE),
            Theme("Candy", c("#FFE3F1"), c("#CDE7FF"), c("#FFFFFF"), c("#FF9ECF"), c("#7B2CBF"), radius = 18),
            Theme("Black", c("#000000"), c("#000000"), c("#222226"), c("#151518"), c("#FFD54F"), depth = 0),
            Theme("Ocean", c("#0A3A5C"), c("#041826"), c("#145882"), c("#0D3F60"), c("#FFD54F")),
            Theme("Forest", c("#1E4230"), c("#0B1B11"), c("#2C663E"), c("#1F492D"), c("#FFD54F")),
            Theme("Crimson", c("#4A0E18"), c("#1C0509"), c("#8C202E"), c("#5E1420"), c("#FFD54F")),
            Theme("Purple", c("#35205C"), c("#140A24"), c("#603A96"), c("#43286B"), c("#FFD54F")),
            Theme("Light", c("#DDE1E9"), c("#C9CED8"), c("#FAFAFC"), c("#B8BECB"), c("#1457C8")),
            game("Raft", "#4FB3D9", "#0B4F77", "#A9744A", "#6E4A2C", "#FFF176", "#FFF6E5"),
            game("Terraria", "#79B8F2", "#5A3A22", "#3F8F3A", "#8A5A33", "#FFE14D", "#FFFFFF"),
            game("Stardew Valley", "#8FD0F0", "#6FAE4A", "#F6D49A", "#C9772E", "#B5341F", "#4A2A12"),
            game("Valheim", "#2E3D45", "#10171A", "#5B4A38", "#35504F", "#E8B64C", "#F2E6C9"),
            game("Don't Starve Together", "#3B342B", "#14110D", "#D9CBA3", "#8A7B58", "#A8261B", "#1E1810"),
            game("Lethal Company", "#1A0B00", "#000000", "#2B1403", "#4A2200", "#FFFFFF", "#FF9A2E"),
            game("Project Zomboid", "#2F332A", "#111310", "#4A4F43", "#6B1F1F", "#D9E86B", "#E6E4D5"),
            game("Deep Rock Galactic", "#26211C", "#0C0A09", "#E0941B", "#4C5157", "#35E0FF", "#1A1204"),
            game("Core Keeper", "#14213F", "#060A18", "#253B6E", "#1A6D78", "#FFD166", "#D6F6FF"),
            game("Sons of the Forest", "#2C4A36", "#0C160F", "#55663F", "#6E3B2A", "#FFD54F", "#F1EFE0"),
            game("Minecraft", "#7EC0EE", "#4A3220", "#7F7F7F", "#5B8C32", "#FFFF55", "#FFFFFF"),
            game("Hollow Knight", "#1A2238", "#05070D", "#2A3350", "#141A2C", "#FFFFFF", "#E8EEFF"),
            game("Hades", "#4A0D12", "#0D0406", "#2A1216", "#8C1C13", "#FFC857", "#FFE3B0"),
            game("Elden Ring", "#2B2616", "#0A0905", "#332E1E", "#1C1A12", "#F5D76E", "#EBDCA8"),
            game("Cyberpunk 2077", "#FCEE0A", "#C9BC00", "#101014", "#C5003C", "#00F0FF", "#00F0FF"),
            game("Skyrim", "#4A5560", "#1B2026", "#6B747C", "#363D45", "#CFE8FF", "#FFFFFF"),
            game("The Witcher 3", "#2A1210", "#0B0505", "#3A3330", "#7A1010", "#E8B64C", "#F0E6D8"),
            game("Cuphead", "#E9D9B0", "#C4AE7C", "#F7EDD2", "#A83A2C", "#1D5C8A", "#2B1D10"),
            game("Celeste", "#1B1F4A", "#6B4C9A", "#3C4A8C", "#C8375A", "#FFFFFF", "#FFFFFF"),
            game("Balatro", "#2E5E4E", "#12281F", "#374244", "#E0483E", "#FDA200", "#FFFFFF"),
            game("Vampire Survivors", "#3A0F4F", "#12041A", "#2D2A55", "#7A1F2B", "#FFD700", "#FFFFFF"),
            game("Portal 2", "#E8E9EB", "#B7BBC0", "#FFFFFF", "#FF9A00", "#0065FF", "#24272B"),
            game("Among Us", "#0B0F2A", "#000000", "#1F2A5C", "#C51111", "#38FEDC", "#FFFFFF"),
            game("Palworld", "#8ED6F8", "#3F9C6B", "#FFFFFF", "#2FA7D8", "#FF8A3D", "#1F3A4A")
        ) + consoles
    }

    private fun game(name: String, top: String, bottom: String, key: String, special: String, selection: String, text: String) =
        Theme(name, c(top), c(bottom), c(key), c(special), c(selection), text = c(text), radius = 6, depth = 4)

    private val specialKeys = setOf("⇧", "⌫", "↵", "?123", "ABC", "★", "⌄") + Keys.game

    val swatches = listOf(
        "#3E4450", "#111114", "#FFFFFF", "#D32F2F", "#E91E63",
        "#8E24AA", "#512DA8", "#1E63D0", "#0288D1", "#00897B",
        "#2E7D32", "#9CCC65", "#FDD835", "#FB8C00", "#6D4C41"
    ).map { Color.parseColor(it) }

    fun current(context: Context) = all.firstOrNull { it.name == Prefs.theme(context) } ?: all[0]

    // Black text on light keys, white text on dark keys.
    fun textOn(color: Int): Int =
        if (Color.red(color) * 299 + Color.green(color) * 587 + Color.blue(color) * 114 > 150000) Color.BLACK else Color.WHITE

    fun face(theme: Theme, id: String) = if (id in specialKeys) theme.special else theme.key

    fun textFor(theme: Theme, color: Int): Int =
        when {
            theme.text == 0 -> textOn(color)
            color == theme.key -> theme.text
            // Use the theme's text on special keys only when it contrasts with them.
            color == theme.special && (textOn(theme.text) != textOn(color)) -> theme.text
            else -> textOn(color)
        }

    private fun darker(color: Int) =
        Color.rgb(Color.red(color) * 6 / 10, Color.green(color) * 6 / 10, Color.blue(color) * 6 / 10)

    fun background(theme: Theme) =
        GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(theme.top, theme.bottom))

    // A flat rounded rectangle, used for swatches and panels.
    fun shape(context: Context, color: Int, radius: Int = 8): GradientDrawable {
        val shape = GradientDrawable()
        shape.setColor(color)
        shape.cornerRadius = radius * context.resources.displayMetrics.density
        return shape
    }

    // A raised key that sinks when pressed.
    fun key(context: Context, theme: Theme, color: Int, selected: Boolean = false): Drawable {
        val density = context.resources.displayMetrics.density
        val depth = (theme.depth * density).toInt()
        fun layers(faceColor: Int, pressed: Boolean): LayerDrawable {
            val face = shape(context, faceColor, theme.radius)
            val outline = if (color == theme.special) theme.specialBorder else theme.border
            if (selected) face.setStroke((4 * density).toInt(), theme.selection)
            else if (outline != 0) face.setStroke((1.5f * density).toInt(), outline)
            val edge = shape(context, darker(color), theme.radius)
            val layers = LayerDrawable(arrayOf<Drawable>(edge, face))
            layers.setLayerInset(0, 0, if (pressed) depth else 0, 0, 0)
            layers.setLayerInset(1, 0, if (pressed) depth else 0, 0, if (pressed) 0 else depth)
            return layers
        }
        val states = StateListDrawable()
        states.addState(intArrayOf(android.R.attr.state_pressed), layers(darker(color), true))
        states.addState(intArrayOf(), layers(color, false))
        return states
    }
}
