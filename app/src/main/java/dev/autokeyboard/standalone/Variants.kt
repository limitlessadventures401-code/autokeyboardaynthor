package dev.autokeyboard.standalone

// Extra looks for a game. The name is "<game> · <mood>".
class Variant(
    val name: String,
    val top: String, val bottom: String,
    val key: String, val special: String,
    val selection: String, val text: String,
    val scenery: Scenery
) {
    val game get() = name.substringBefore(" · ")
}

object Variants {
    val all = listOf(
        Variant("Raft · Storm", "#26313F", "#0A1119", "#4A4036", "#2B333B", "#FFF176", "#F2F6FA", Scenery.STORM),
        Variant("Raft · Sunset", "#FF8A4C", "#5B2A6E", "#8A5533", "#5A3320", "#FFF176", "#FFF2DE", Scenery.WATER),
        Variant("Raft · Deep Dive", "#0B4F77", "#01121F", "#12566E", "#0A3447", "#7DF9FF", "#E5FBFF", Scenery.ABYSS),
        Variant("Minecraft · Nether", "#3A0A0A", "#160303", "#5A2323", "#35100F", "#FFD54F", "#FFE9DD", Scenery.LAVA),
        Variant("Minecraft · Caves", "#24242A", "#08080B", "#55565C", "#33343A", "#7DF9FF", "#FFFFFF", Scenery.CAVE),
        Variant("Terraria · Underworld", "#4A1408", "#140402", "#6B2E1A", "#3C160C", "#FFD54F", "#FFF0E0", Scenery.LAVA),
        Variant("Terraria · Cavern", "#1B2030", "#07080D", "#4A4E63", "#2C2F3F", "#FFE14D", "#FFFFFF", Scenery.CAVE),
        Variant("Stardew Valley · Fireflies", "#1F2A5A", "#0B1A16", "#5B4324", "#3A2A16", "#FFE066", "#FFF3D6", Scenery.FIREFLIES),
        Variant("Valheim · Aurora", "#07142B", "#02060D", "#26394A", "#152433", "#7CFFB2", "#E8FFF5", Scenery.AURORA),
        Variant("Skyrim · Aurora", "#0A1030", "#03040C", "#2E3A55", "#1A2236", "#9BE7FF", "#F0F8FF", Scenery.AURORA),
        Variant("Hollow Knight · Soul", "#10162B", "#02030A", "#222B47", "#131A2E", "#FFFFFF", "#EAF2FF", Scenery.FIREFLIES),
        Variant("Lethal Company · Alarm", "#1A0303", "#050000", "#2E0E0A", "#4A1208", "#FFFFFF", "#FF9A6A", Scenery.ALERT),
        Variant("Among Us · Emergency", "#2A0508", "#0A0102", "#3A1218", "#8A1016", "#38FEDC", "#FFFFFF", Scenery.ALERT),
        Variant("Project Zomboid · Outbreak", "#1C1F14", "#070804", "#3C4030", "#5A1A14", "#D9E86B", "#EEF0DC", Scenery.ALERT),
        Variant("Deep Rock Galactic · Crystals", "#1A1030", "#06030D", "#3A2A55", "#241838", "#35E0FF", "#F2E9FF", Scenery.CAVE),
        Variant("Core Keeper · Glow Cave", "#062028", "#01090C", "#0F4250", "#0A2A35", "#FFD166", "#DCFBFF", Scenery.CAVE),
        Variant("Portal 2 · Portals", "#2B2F36", "#111317", "#E9ECEF", "#3D434C", "#00A2FF", "#1C2026", Scenery.PORTAL),
        Variant("Balatro · Swirl", "#7A1E2B", "#123A5C", "#F1EBDD", "#C8362E", "#FDA200", "#232A2C", Scenery.SWIRL),
        Variant("Elden Ring · Golden Order", "#3A2E0C", "#0C0902", "#3D3318", "#221C0C", "#FFF0A8", "#FFE9A0", Scenery.HALO),
        Variant("Cyberpunk 2077 · Night City", "#2A0A4A", "#070214", "#171030", "#3A0E3E", "#FCEE0A", "#6FF6FF", Scenery.CITY),
        Variant("Grand Theft Auto V · Sunset", "#FF7E5F", "#3A1C71", "#261A3A", "#8A2A6A", "#FFD166", "#FFF0E6", Scenery.SUNSET),
        Variant("Forza Horizon 5 · Sunset", "#FFB347", "#B0246A", "#2A1440", "#6A1458", "#00F0FF", "#FFFFFF", Scenery.SUNSET),
        Variant("Red Dead Redemption 2 · Dusk", "#E0602A", "#2A0C08", "#3A1E14", "#6A2010", "#F2C14E", "#FBEBD0", Scenery.SUNSET),
        Variant("Hades · River of Fire", "#2A0508", "#0A0102", "#3A1216", "#6A1A10", "#FFC857", "#FFE3B0", Scenery.LAVA),
        Variant("DOOM · Lava", "#1C0500", "#050100", "#33211C", "#5A1C0A", "#39FF14", "#FFB347", Scenery.LAVA),
        Variant("Subnautica · Abyss", "#032433", "#000308", "#0A3040", "#06202C", "#7DF9FF", "#D8FBFF", Scenery.ABYSS),
        Variant("Roblox · Block World", "#5BB8FF", "#BFE6FF", "#FFFFFF", "#393B3D", "#00A2FF", "#232527", Scenery.BLOCKWORLD)
    )
    fun find(name: String) = all.firstOrNull { it.name == name }
}
