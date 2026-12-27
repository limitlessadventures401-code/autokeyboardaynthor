package dev.autokeyboard.standalone

// chatKey is what opens the game's text chat on PC: "enter", a character, or "" for none.
class Profile(val name: String, val chatKey: String, val phrases: List<Phrase>)

object Profiles {
    const val DEFAULT = "Default"

    private fun say(label: String, text: String) = Phrase(label, text, true)

    // General chat phrases, editable per profile.
    private val general = listOf(
        say("GG", "Good game!"), say("Hello", "Hello!"),
        say("Ready", "Ready when you are."), say("BRB", "Be right back.")
    )

    // Each game's theme in Themes has the same name as its profile.
    val games = listOf(
        Profile("Raft", "enter", listOf(
            say("Shark!", "Shark! Watch the raft!"), say("Island", "Island ahead, get ready to anchor."),
            say("Anchor", "Anchor is down."), say("Planks", "We need more planks."),
            say("Water", "Low on food and water."), say("Birds", "Seagull on the crops!"),
            say("Dive", "Going diving, watch for the shark."), say("Sail", "Raising the sail, hop on!"))),
        Profile("Terraria", "enter", listOf(
            say("Boss", "Boss time, everyone get ready!"), say("Blood moon", "Blood moon! Get inside."),
            say("Base", "Meet me at base."), say("Potions", "I need healing potions."),
            say("Mining", "Going mining, back soon."), say("Goblins", "Goblin army incoming!"),
            say("Loot", "Found a chest!"), say("Night", "Night is coming, head home."))),
        Profile("Stardew Valley", "t", listOf(
            say("Watered", "Crops are watered."), say("Animals", "Animals are fed."),
            say("Mines", "Heading to the mines."), say("Bed", "Ready for bed?"),
            say("Festival", "Festival today, don't miss it!"), say("Fishing", "Gone fishing."),
            say("Shop", "Going to the shop, need anything?"), say("Gift", "It's a villager's birthday today."))),
        Profile("Valheim", "enter", listOf(
            say("Troll", "Troll! Back up!"), say("Rest", "Get rested before we leave."),
            say("Portal", "Building a portal, pick a name."), say("Boat", "Boat is ready."),
            say("I died", "I died. Help me get my tombstone."), say("Wood", "We need more wood."),
            say("Boss", "Ready for the boss?"), say("Storm", "Storm coming, stay close."))),
        Profile("Don't Starve Together", "y", listOf(
            say("Fire", "Night is coming, make a fire!"), say("Hounds", "Hounds are coming!"),
            say("Sanity", "My sanity is low."), say("Food", "I need food."),
            say("Winter", "Get ready for winter."), say("Giant", "Giant incoming!"),
            say("Heal", "I need healing."), say("Camp", "Back to camp."))),
        Profile("Lethal Company", "/", listOf(
            say("Ship", "Back to the ship!"), say("RUN", "Monster! Run!"),
            say("Loot", "I've got scrap, coming out."), say("Leaving", "Ship is leaving soon."),
            say("Trap", "Careful, trap here."), say("Help", "Help, I'm lost inside."),
            say("Quiet", "Stay quiet."), say("Quota", "Did we make quota?"))),
        Profile("Project Zomboid", "t", listOf(
            say("Horde", "Horde nearby, stay quiet."), say("Hurt", "I'm hurt, need a bandage."),
            say("Loot run", "Going on a loot run."), say("Gas", "The car needs gas."),
            say("Safe", "All clear here."), say("RUN", "Run! Too many of them."),
            say("Food", "Found food."), say("Base", "Heading back to base."))),
        Profile("Deep Rock Galactic", "enter", listOf(
            say("ROCK!", "Rock and Stone!"), say("Ammo", "Low on ammo, calling resupply."),
            say("Swarm", "Swarm incoming!"), say("Revive", "Need a revive!"),
            say("Pod", "Get to the drop pod!"), say("Gold", "Gold over here!"),
            say("Wait", "Wait for me!"), say("Light", "Need more light."))),
        Profile("Core Keeper", "enter", listOf(
            say("Boss", "Ready for the boss?"), say("Core", "Meet at the Core."),
            say("Torches", "Need more torches."), say("Ore", "Found ore!"),
            say("Fishing", "Gone fishing."), say("Farm", "Tending the farm."),
            say("Food", "Cooking food, come get some."), say("Help", "Help me over here!"))),
        Profile("Sons of the Forest", "enter", listOf(
            say("Cannibals", "Cannibals at camp!"), say("Mutant", "Mutant! Run!"),
            say("Logs", "We need more logs."), say("Build", "Let's build here."),
            say("Night", "Getting dark, head back."), say("Cave", "Found a cave."),
            say("Hurt", "I need meds."), say("Regroup", "Regroup on me.")))
    ) + listOf("Minecraft", "Hollow Knight", "Hades", "Elden Ring", "Cyberpunk 2077", "Skyrim", "The Witcher 3", "Cuphead", "Celeste", "Balatro", "Vampire Survivors", "Portal 2", "Among Us", "Palworld", "Roblox", "Genshin Impact", "Honkai: Star Rail", "Zenless Zone Zero", "Brawl Stars", "Clash of Clans", "Call of Duty", "PUBG Mobile", "Grand Theft Auto V", "Red Dead Redemption 2", "Fallout 4", "Subnautica", "Stray", "Dead Cells", "Undertale", "Sonic Mania", "Resident Evil 4", "Monster Hunter", "Dark Souls III", "Baldur's Gate 3", "DOOM", "Forza Horizon 5").map { Profile(it, "", general) }

    val names = listOf(DEFAULT) + games.map { it.name } + Consoles.all.map { it.name }
    fun game(name: String) = games.firstOrNull { it.name == name }
    fun starterPhrases(name: String) = game(name)?.phrases ?: general.takeIf { Consoles.all.any { it.name == name } }
}
