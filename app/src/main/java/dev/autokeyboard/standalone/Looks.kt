package dev.autokeyboard.standalone

enum class Scenery { STARS, SNOW, EMBERS, RAIN, BUBBLES, CONFETTI, GRID, SCANLINES, BLOCKS, WAVES, LEAVES, WATER, FIRE, BLOCKWORLD, SPACE, WOODS, MATRIX,
    STORM, LAVA, CAVE, PORTAL, ALERT, AURORA, SWIRL, HALO, CITY, SUNSET, FIREFLIES, ABYSS }

// The banner emoji and moving scenery that go with each theme.
object Looks {
    private val looks = mapOf(
        "Slate" to ("⌨" to Scenery.STARS), "Retro" to ("💾" to Scenery.SCANLINES), "Arcade" to ("🕹" to Scenery.CONFETTI),
        "Game Boy" to ("👾" to Scenery.SCANLINES), "Neon" to ("⚡" to Scenery.GRID), "Synthwave" to ("🌇" to Scenery.GRID),
        "Terminal" to ("💻" to Scenery.MATRIX), "Candy" to ("🍭" to Scenery.BUBBLES), "Black" to ("🌑" to Scenery.STARS),
        "Ocean" to ("🌊" to Scenery.WATER), "Forest" to ("🌲" to Scenery.WOODS), "Crimson" to ("🔥" to Scenery.FIRE),
        "Purple" to ("🔮" to Scenery.BUBBLES), "Light" to ("☀" to Scenery.BUBBLES),
        "Raft" to ("🦈" to Scenery.WATER), "Terraria" to ("⛏" to Scenery.BLOCKWORLD), "Stardew Valley" to ("🌻" to Scenery.LEAVES),
        "Valheim" to ("🪓" to Scenery.WOODS), "Don't Starve Together" to ("🕯" to Scenery.FIRE), "Lethal Company" to ("📦" to Scenery.SCANLINES),
        "Project Zomboid" to ("🧟" to Scenery.RAIN), "Deep Rock Galactic" to ("💎" to Scenery.EMBERS), "Core Keeper" to ("✨" to Scenery.STARS),
        "Sons of the Forest" to ("🌲" to Scenery.WOODS), "Minecraft" to ("🧱" to Scenery.BLOCKWORLD), "Hollow Knight" to ("🦋" to Scenery.BUBBLES),
        "Hades" to ("🔥" to Scenery.FIRE), "Elden Ring" to ("💍" to Scenery.FIRE), "Cyberpunk 2077" to ("🤖" to Scenery.GRID),
        "Skyrim" to ("🐉" to Scenery.SNOW), "The Witcher 3" to ("🐺" to Scenery.EMBERS), "Cuphead" to ("☕" to Scenery.SCANLINES),
        "Celeste" to ("🍓" to Scenery.SNOW), "Balatro" to ("🃏" to Scenery.CONFETTI), "Vampire Survivors" to ("🦇" to Scenery.EMBERS),
        "Portal 2" to ("🌀" to Scenery.GRID), "Among Us" to ("🚀" to Scenery.SPACE), "Palworld" to ("🐾" to Scenery.LEAVES),
        "Roblox" to ("🟥" to Scenery.BLOCKS), "Genshin Impact" to ("🌠" to Scenery.STARS), "Honkai: Star Rail" to ("🚆" to Scenery.SPACE),
        "Zenless Zone Zero" to ("📺" to Scenery.SCANLINES), "Brawl Stars" to ("⭐" to Scenery.CONFETTI), "Clash of Clans" to ("🏰" to Scenery.LEAVES),
        "Call of Duty" to ("🎯" to Scenery.SCANLINES), "PUBG Mobile" to ("🪂" to Scenery.RAIN), "Grand Theft Auto V" to ("🚗" to Scenery.GRID),
        "Red Dead Redemption 2" to ("🤠" to Scenery.EMBERS), "Fallout 4" to ("☢" to Scenery.MATRIX), "Subnautica" to ("🐠" to Scenery.WATER),
        "Stray" to ("🐈" to Scenery.RAIN), "Dead Cells" to ("🗡" to Scenery.EMBERS), "Undertale" to ("❤" to Scenery.STARS),
        "Sonic Mania" to ("💨" to Scenery.CONFETTI), "Resident Evil 4" to ("🌿" to Scenery.RAIN), "Monster Hunter" to ("🦖" to Scenery.LEAVES),
        "Dark Souls III" to ("⚔" to Scenery.FIRE), "Baldur's Gate 3" to ("🎲" to Scenery.STARS), "DOOM" to ("💀" to Scenery.FIRE),
        "Forza Horizon 5" to ("🏁" to Scenery.CONFETTI)
    )

    private fun look(name: String) = looks[name]
        ?: if (Consoles.all.any { it.name == name }) "🎮" to Scenery.SCANLINES else "⌨" to Scenery.STARS

    fun emoji(name: String) = look(name.substringBefore(" · ")).first
    fun scenery(name: String) = Variants.find(name)?.scenery ?: look(name).second
}
