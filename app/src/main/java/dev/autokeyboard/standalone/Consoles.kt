package dev.autokeyboard.standalone

// One theme and profile per console. Colors are inspired by the hardware; no logos are used.
class Console(
    val name: String,
    val top: String, val bottom: String,
    val key: String, val special: String,
    val selection: String, val text: String,
    val radius: Int = 8,
    // App names (lower case) that usually mean this console is being played.
    val apps: List<String> = emptyList()
)

object Consoles {
    val all = listOf(
        Console("Atari 2600", "#3A2414", "#120B06", "#1C1C1C", "#C4621D", "#FFD54F", "#F2E2C4", 3, listOf("stella", "2600")),
        Console("NES", "#C9C7C1", "#8F8D88", "#2B2B2B", "#B0151A", "#FFD54F", "#FFFFFF", 3, listOf("nes.emu", "nesoid", "john nes", "nostalgia.nes", "nes emulator")),
        Console("SNES", "#CFCBD6", "#A7A2B3", "#E9E7EF", "#5B4A9B", "#D12E4A", "#2A2440", 20, listOf("snes", "super retro")),
        Console("Sega Genesis", "#1B1B1F", "#050506", "#2C2C33", "#B3121B", "#FFFFFF", "#F4F4F4", 14, listOf("md.emu", "genesis", "mega drive", "genplus")),
        Console("Sega Saturn", "#2A2D38", "#0E1016", "#444A5C", "#20408F", "#FFD54F", "#FFFFFF", 16, listOf("saturn", "yaba", "kronos")),
        Console("Dreamcast", "#EDEDED", "#C8CCD0", "#FFFFFF", "#F26B1D", "#1457C8", "#2B2F36", 18, listOf("flycast", "redream", "reicast", "dreamcast")),
        Console("Game Boy Color", "#5B2A86", "#2B1045", "#8E5BC0", "#1FA3A3", "#FFF36D", "#FFFFFF", 12, listOf("gbc", "gambatte")),
        Console("Game Boy Advance", "#3D3A8C", "#1D1B4A", "#5C58B8", "#2E2B6E", "#FFD54F", "#FFFFFF", 14, listOf("gba", "mgba", "my boy")),
        Console("Nintendo 64", "#4A4D52", "#1F2124", "#6A6E75", "#2F7D46", "#FFD200", "#FFFFFF", 16, listOf("mupen", "m64", "n64")),
        Console("GameCube", "#4B3F8F", "#1E1846", "#6A5ACD", "#3B2F7F", "#46E08A", "#FFFFFF", 14, listOf("dolphin")),
        Console("Wii", "#F4F6F8", "#CFD8DF", "#FFFFFF", "#B9E3F5", "#0098D4", "#3A4248", 16),
        Console("Wii U", "#DDF3FA", "#9AD3E8", "#FFFFFF", "#009AC7", "#FF8A00", "#1D3B47", 10, listOf("cemu")),
        Console("Nintendo DS", "#B9BEC6", "#6E747E", "#E6E9ED", "#4C525C", "#1457C8", "#22262C", 6, listOf("melonds", "drastic")),
        Console("Nintendo 3DS", "#0E5A74", "#062733", "#12799C", "#0A3D50", "#FF5A5F", "#FFFFFF", 6, listOf("azahar", "citra", "lime3ds", "mandarine")),
        Console("Nintendo Switch", "#2D2D2D", "#161616", "#414141", "#E60012", "#00C3E3", "#FFFFFF", 8, listOf("citron", "eden", "sudachi", "yuzu", "ryujinx", "skyline", "kenji-nx", "torzu")),
        Console("PlayStation", "#A9ABB0", "#6C6E74", "#D7D9DD", "#4A4C55", "#1F5FBF", "#23252B", 14, listOf("duckstation", "epsxe", "fpse")),
        Console("PlayStation 2", "#05060F", "#0B1B4D", "#151A33", "#1C3FA8", "#6FD3FF", "#DCE6FF", 3, listOf("aethersx2", "nethersx2", "armsx2")),
        Console("PlayStation 3", "#101014", "#000000", "#26262C", "#14141A", "#E03A3A", "#F2F2F2", 6, listOf("rpcs3", "rpcsx", "aps3e")),
        Console("PSP", "#1A1D24", "#030305", "#2B303B", "#3C4252", "#5AB0FF", "#FFFFFF", 18, listOf("ppsspp")),
        Console("PS Vita", "#0A1F44", "#02060F", "#16356B", "#0F254C", "#37C6FF", "#FFFFFF", 22, listOf("vita3k")),
        Console("Xbox", "#0C1A0C", "#000000", "#1B2A1B", "#3E8E1F", "#C8FF3A", "#EFFFE8", 8, listOf("xemu", "x1 box")),
        Console("Xbox 360", "#EEF1EE", "#C5CCC5", "#FFFFFF", "#7FBA22", "#107C10", "#2E332E", 18, listOf("ax360e", "xenia")),
        Console("Windows PC", "#0B3D91", "#041B45", "#1E5FBF", "#10396F", "#FFD54F", "#FFFFFF", 4, listOf("gamehub", "winlator", "gamenative", "mobox", "exagear")),
        Console("Retro Multi", "#D8CFB8", "#B9AF95", "#F3ECDA", "#8C8574", "#E8622C", "#2A261F", 4, listOf("retroarch", "lemuroid"))
    )
}
