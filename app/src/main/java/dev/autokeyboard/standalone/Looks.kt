package dev.autokeyboard.standalone

enum class Scenery { STARS, SNOW, EMBERS, RAIN, BUBBLES, CONFETTI, GRID, SCANLINES, BLOCKS, WAVES, LEAVES }

// The banner emoji and moving scenery that go with each theme.
object Looks {
    private val looks = mapOf(
        "Slate" to ("⌨" to Scenery.STARS), "Retro" to ("💾" to Scenery.SCANLINES), "Arcade" to ("🕹" to Scenery.CONFETTI),
        "Game Boy" to ("👾" to Scenery.SCANLINES), "Neon" to ("⚡" to Scenery.GRID), "Synthwave" to ("🌇" to Scenery.GRID),
        "Terminal" to ("💻" to Scenery.RAIN), "Candy" to ("🍭" to Scenery.BUBBLES), "Black" to ("🌑" to Scenery.STARS),
        "Ocean" to ("🌊" to Scenery.WAVES), "Forest" to ("🌲" to Scenery.LEAVES), "Crimson" to ("🔥" to Scenery.EMBERS),
        "Purple" to ("🔮" to Scenery.BUBBLES), "Light" to ("☀" to Scenery.BUBBLES),
        "Raft" to ("🦈" to Scenery.WAVES), "Terraria" to ("⛏" to Scenery.BLOCKS), "Stardew Valley" to ("🌻" to Scenery.LEAVES),
        "Valheim" to ("🪓" to Scenery.SNOW), "Don't Starve Together" to ("🕯" to Scenery.EMBERS), "Lethal Company" to ("📦" to Scenery.SCANLINES),
        "Project Zomboid" to ("🧟" to Scenery.RAIN), "Deep Rock Galactic" to ("💎" to Scenery.EMBERS), "Core Keeper" to ("✨" to Scenery.STARS),
        "Sons of the Forest" to ("🌲" to Scenery.RAIN), "Minecraft" to ("🧱" to Scenery.BLOCKS), "Hollow Knight" to ("🦋" to Scenery.BUBBLES),
        "Hades" to ("🔥" to Scenery.EMBERS), "Elden Ring" to ("💍" to Scenery.EMBERS), "Cyberpunk 2077" to ("🤖" to Scenery.GRID),
        "Skyrim" to ("🐉" to Scenery.SNOW), "The Witcher 3" to ("🐺" to Scenery.EMBERS), "Cuphead" to ("☕" to Scenery.SCANLINES),
        "Celeste" to ("🍓" to Scenery.SNOW), "Balatro" to ("🃏" to Scenery.CONFETTI), "Vampire Survivors" to ("🦇" to Scenery.EMBERS),
        "Portal 2" to ("🌀" to Scenery.GRID), "Among Us" to ("🚀" to Scenery.STARS), "Palworld" to ("🐾" to Scenery.LEAVES),
        "Roblox" to ("🟥" to Scenery.BLOCKS), "Genshin Impact" to ("🌠" to Scenery.STARS), "Honkai: Star Rail" to ("🚆" to Scenery.STARS),
        "Zenless Zone Zero" to ("📺" to Scenery.SCANLINES), "Brawl Stars" to ("⭐" to Scenery.CONFETTI), "Clash of Clans" to ("🏰" to Scenery.LEAVES),
        "Call of Duty" to ("🎯" to Scenery.SCANLINES), "PUBG Mobile" to ("🪂" to Scenery.RAIN), "Grand Theft Auto V" to ("🚗" to Scenery.GRID),
        "Red Dead Redemption 2" to ("🤠" to Scenery.EMBERS), "Fallout 4" to ("☢" to Scenery.SCANLINES), "Subnautica" to ("🐠" to Scenery.BUBBLES),
        "Stray" to ("🐈" to Scenery.RAIN), "Dead Cells" to ("🗡" to Scenery.EMBERS), "Undertale" to ("❤" to Scenery.STARS),
        "Sonic Mania" to ("💨" to Scenery.CONFETTI), "Resident Evil 4" to ("🌿" to Scenery.RAIN), "Monster Hunter" to ("🦖" to Scenery.LEAVES),
        "Dark Souls III" to ("⚔" to Scenery.EMBERS), "Baldur's Gate 3" to ("🎲" to Scenery.STARS), "DOOM" to ("💀" to Scenery.EMBERS),
        "Forza Horizon 5" to ("🏁" to Scenery.CONFETTI)
    )

    private fun look(name: String) = looks[name]
        ?: if (Consoles.all.any { it.name == name }) "🎮" to Scenery.SCANLINES else "⌨" to Scenery.STARS

    fun emoji(name: String) = look(name).first
    fun scenery(name: String) = look(name).second
}
