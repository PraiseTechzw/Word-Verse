package com.example.games

import kotlin.random.Random

data class WordSearchCategory(
    val id: String,
    val title: String,
    val emoji: String,
    val easyWords: List<String>,
    val mediumWords: List<String>,
    val hardWords: List<String>
)

data class SearchLevelConfig(
    val category: WordSearchCategory,
    val gridSize: Int,
    val targetWords: List<String>,
    val directions: List<Pair<Int, Int>>,
    val allowDiagonal: Boolean,
    val allowReverse: Boolean,
    val tierLabel: String
)

data class WordHuntCategoryPack(
    val id: String,
    val category: String,
    val emoji: String,
    val title: String,
    val difficulty: Difficulty,
    val letters: String,
    val candidateWords: List<String>
)

data class HuntLevelConfig(
    val pack: WordHuntCategoryPack,
    val letters: String,
    val targetWords: List<String>,
    val bonusWords: Set<String>,
    val tierLabel: String
)

object WordSearchAndHuntBank {

    // 14 rich themed Word Search categories across Easy, Medium & Hard tiers (420+ curated words)
    val searchCategories: List<WordSearchCategory> = listOf(
        WordSearchCategory(
            id = "nature",
            title = "Nature",
            emoji = "🌿",
            easyWords = listOf("TREE", "LEAF", "FERN", "MOSS", "BARK", "WOOD", "POND", "VINE", "ROOT", "SEED", "ROSE", "LILY", "PINE", "OAK", "BUSH"),
            mediumWords = listOf("FOREST", "MEADOW", "STREAM", "CANYON", "VALLEY", "GROVE", "THORN", "CLOVER", "WILLOW", "PETAL", "POLLEN", "BAMBOO", "CEDAR", "BIRCH", "MAPLE"),
            hardWords = listOf("WILDERNESS", "EVERGREEN", "REDWOOD", "WATERFALL", "WOODLAND", "SYCAMORE", "WILDFLOWER", "SUNFLOWER", "MOUNTAIN", "SAVANNA", "ECOSYSTEM", "BOTANICAL", "RAINFOREST", "DRIFTWOOD")
        ),
        WordSearchCategory(
            id = "space",
            title = "Space",
            emoji = "🚀",
            easyWords = listOf("STAR", "MOON", "MARS", "SUN", "RING", "VOID", "DUST", "GLOW", "BEAM", "ORBIT", "HALO", "SKY", "DAWN", "DUSK", "NOVA"),
            mediumWords = listOf("PLANET", "COMET", "GALAXY", "METEOR", "SATURN", "NEBULA", "ROCKET", "COSMOS", "ECLIPSE", "QUASAR", "PULSAR", "VENUS", "CRATER", "LUNAR", "SOLAR"),
            hardWords = listOf("ASTEROID", "TELESCOPE", "ASTRONAUT", "SATELLITE", "SUPERNOVA", "STARLIGHT", "SPACESHIP", "LIGHTYEAR", "MERCURY", "JUPITER", "GRAVITY", "UNIVERSE", "SOLSTICE", "MOONLIGHT")
        ),
        WordSearchCategory(
            id = "ocean",
            title = "Ocean",
            emoji = "🌊",
            easyWords = listOf("WAVE", "TIDE", "SAND", "REEF", "FOAM", "CLAM", "CRAB", "KELP", "SEAL", "FISH", "SALT", "SURF", "BAY", "COVE", "PIER"),
            mediumWords = listOf("CORAL", "WHALE", "SHARK", "SQUID", "OCEAN", "SHELL", "PEARL", "ANCHOR", "ISLAND", "LAGOON", "HARBOR", "TURTLE", "OTTER", "OYSTER", "WALRUS"),
            hardWords = listOf("DOLPHIN", "STARFISH", "JELLYFISH", "SEAHORSE", "SUBMARINE", "SHIPWRECK", "TIDALWAVE", "LIGHTHOUSE", "SWORDFISH", "BARNACLE", "STINGRAY", "NAUTILUS", "PACIFIC", "CURRENT")
        ),
        WordSearchCategory(
            id = "food",
            title = "Food",
            emoji = "🍕",
            easyWords = listOf("CAKE", "TART", "SOUP", "RICE", "TACO", "PEAR", "PLUM", "FIG", "MILK", "SALT", "EGG", "BREAD", "JAM", "PIE", "OAT"),
            mediumWords = listOf("PIZZA", "PASTA", "SALAD", "CURRY", "HONEY", "BAGEL", "WAFFLE", "MUFFIN", "CHEESE", "BUTTER", "COOKIE", "DONUT", "MANGO", "BERRY", "GINGER"),
            hardWords = listOf("CHOCOLATE", "CINNAMON", "PANCAKE", "SPAGHETTI", "AVOCADO", "CROISSANT", "BLUEBERRY", "PINEAPPLE", "SMOOTHIE", "SANDWICH", "ESPRESSO", "LASAGNA", "MACARON", "CARAMEL")
        ),
        WordSearchCategory(
            id = "animals",
            title = "Animals",
            emoji = "🦁",
            easyWords = listOf("LION", "BEAR", "WOLF", "DEER", "FROG", "DUCK", "HAWK", "SWAN", "FOX", "OWL", "SEAL", "MOLE", "LYNX", "GOAT", "BULL"),
            mediumWords = listOf("TIGER", "ZEBRA", "PANDA", "KOALA", "OTTER", "EAGLE", "RAVEN", "BISON", "CAMEL", "HYENA", "GECKO", "COBRA", "SLOTH", "MOOSE", "BADGER"),
            hardWords = listOf("ELEPHANT", "KANGAROO", "GIRAFFE", "PANTHER", "CHEETAH", "PENGUIN", "FLAMINGO", "SQUIRREL", "HEDGEHOG", "CROCODILE", "CHAMELEON", "LEOPARD", "PORCUPINE", "WOLVERINE")
        ),
        WordSearchCategory(
            id = "tech",
            title = "Tech",
            emoji = "💻",
            easyWords = listOf("CODE", "BYTE", "DATA", "APP", "CHIP", "LINK", "SYNC", "WIFI", "PORT", "NODE", "DISK", "GRID", "HTML", "BUG", "KEY"),
            mediumWords = listOf("ROBOT", "CLOUD", "PIXEL", "MODEM", "LOGIC", "CACHE", "LASER", "DRONE", "DEBUG", "STACK", "TOKEN", "ARRAY", "QUERY", "INPUT", "SERVER"),
            hardWords = listOf("ALGORITHM", "DATABASE", "KEYBOARD", "SOFTWARE", "HARDWARE", "PROTOCOL", "COMPILER", "FIREWALL", "BANDWIDTH", "WIRELESS", "ENCRYPT", "PROCESSOR", "BLUETOOTH", "INTERFACE")
        ),
        WordSearchCategory(
            id = "music",
            title = "Music",
            emoji = "🎵",
            easyWords = listOf("SONG", "NOTE", "DRUM", "HARP", "BEAT", "TUNE", "BASS", "JAZZ", "JIVE", "HYMN", "DUET", "SOLO", "CLEF", "ECHO", "LUTE"),
            mediumWords = listOf("FLUTE", "PIANO", "CHORD", "TEMPO", "VIOLIN", "CELLO", "BANJO", "LYRIC", "OPERA", "SALSA", "WALTZ", "CHOIR", "SOUND", "VOICE", "SCALE"),
            hardWords = listOf("SYMPHONY", "ORCHESTRA", "HARMONY", "MELODY", "ACOUSTIC", "SAXOPHONE", "TROMBONE", "CLARINET", "UKULELE", "MANDOLIN", "KEYBOARD", "SERENADE", "RHAPSODY", "BARITONE")
        ),
        WordSearchCategory(
            id = "sports",
            title = "Sports",
            emoji = "🏆",
            easyWords = listOf("GOAL", "BALL", "RACE", "SWIM", "JUMP", "GOLF", "DART", "RUN", "WIN", "TEAM", "KICK", "PASS", "SURF", "ROW", "SKI"),
            mediumWords = listOf("SOCCER", "TENNIS", "HOCKEY", "BOXING", "RACKET", "TROPHY", "MEDAL", "SPRINT", "HURDLE", "STADIUM", "KARATE", "ROWING", "CYCLING", "COACH", "TRACK"),
            hardWords = listOf("MARATHON", "BADMINTON", "CHAMPION", "BASEBALL", "FOOTBALL", "VOLLEYBALL", "BASKETBALL", "OLYMPICS", "ATHLETIC", "GYMNAST", "SWIMMING", "ARCHERY", "FENCING", "BASECAMP")
        ),
        WordSearchCategory(
            id = "travel",
            title = "Travel",
            emoji = "✈️",
            easyWords = listOf("MAP", "TRIP", "TOUR", "SHIP", "PORT", "TAXI", "PATH", "ROAD", "VISA", "CAMP", "BAG", "JET", "INN", "RAIL", "BIKE"),
            mediumWords = listOf("FLIGHT", "BRIDGE", "HARBOR", "TUNNEL", "HOTEL", "PLAZA", "BEACH", "TRAIN", "METRO", "ROUTE", "GUIDE", "GLOBE", "DESERT", "CASTLE", "MUSEUM"),
            hardWords = listOf("PASSPORT", "ADVENTURE", "COMPASS", "LUGGAGE", "AIRPORT", "EXPEDITION", "VOYAGER", "MOUNTAIN", "CONTINENT", "CATHEDRAL", "LANDMARK", "CRUISING", "TERMINAL", "EXCURSION")
        ),
        WordSearchCategory(
            id = "fantasy",
            title = "Fantasy",
            emoji = "🐉",
            easyWords = listOf("WAND", "ELF", "IMP", "RUNE", "ORB", "HERO", "KING", "KEEP", "MOAT", "GEM", "GOLD", "MAGE", "MYTH", "FATE", "LORE"),
            mediumWords = listOf("DRAGON", "CASTLE", "KNIGHT", "WIZARD", "POTION", "SCROLL", "PORTAL", "SHIELD", "CROWN", "FAIRY", "GOBLIN", "SWORD", "ARMOR", "THRONE", "SPIRIT"),
            hardWords = listOf("LABYRINTH", "SORCERER", "GRYPHON", "PHOENIX", "ENCHANTED", "KINGDOM", "TREASURE", "PROPHECY", "SPELLBOOK", "GUARDIAN", "UNICORN", "ALCHEMIST", "CHAMPION", "LEGENDARY")
        ),
        WordSearchCategory(
            id = "weather",
            title = "Weather",
            emoji = "⛈️",
            easyWords = listOf("RAIN", "SNOW", "WIND", "HAIL", "MIST", "FOG", "GALE", "WARM", "COLD", "ICE", "HEAT", "DEW", "SUN", "SKY", "GUST"),
            mediumWords = listOf("STORM", "CLOUD", "FROST", "SLEET", "BREEZE", "SQUALL", "HUMID", "SUNNY", "FLOOD", "CHILL", "FLURRY", "DRIZZLE", "VAPOR", "SHOWER", "THERMAL"),
            hardWords = listOf("HURRICANE", "LIGHTNING", "BLIZZARD", "THUNDER", "RAINBOW", "CYCLONE", "TORNADO", "MONSOON", "BAROMETER", "CLIMATE", "FORECAST", "OVERCAST", "SUNSHINE", "AVALANCHE")
        ),
        WordSearchCategory(
            id = "history",
            title = "History",
            emoji = "🏛️",
            easyWords = listOf("ERA", "FORT", "KING", "COIN", "TOMB", "ARCH", "FLAG", "RULE", "HELM", "SEAL", "AGE", "WAR", "AXE", "MAP", "CLAN"),
            mediumWords = listOf("EMPIRE", "TEMPLE", "PALACE", "CROWN", "TREATY", "SCROLL", "SENATE", "ARMOR", "CHARTER", "STATUE", "CASTLE", "MONARCH", "LEGION", "SHIELD", "RELIC"),
            hardWords = listOf("PYRAMID", "CHRONICLE", "MONUMENT", "DYNASTY", "FORTRESS", "COLOSSEUM", "ARTIFACT", "PHARAOH", "KNIGHTHOOD", "ARCHIVES", "CITADEL", "MEDIEVAL", "ANCIENT", "CIVILIZE")
        ),
        WordSearchCategory(
            id = "city",
            title = "City Life",
            emoji = "🏙️",
            easyWords = listOf("ROAD", "PARK", "CAFE", "BANK", "MALL", "LANE", "TAXI", "LOFT", "SHOP", "BUS", "CURB", "SIGN", "ALLEY", "LOT", "BAR"),
            mediumWords = listOf("PLAZA", "METRO", "TOWER", "STREET", "BRIDGE", "MARKET", "AVENUE", "CINEMA", "BAKERY", "SCHOOL", "CLINIC", "ARCADE", "LIBRARY", "STATUE", "GARDEN"),
            hardWords = listOf("SKYSCRAPER", "BOULEVARD", "DOWNTOWN", "SIDEWALK", "FOUNTAIN", "CROSSWALK", "APARTMENT", "NEIGHBOR", "COMMUTER", "SUBWAY", "LANDMARK", "HIGHWAY", "TERMINAL", "DISTRICT")
        ),
        WordSearchCategory(
            id = "words",
            title = "Wordcraft",
            emoji = "📚",
            easyWords = listOf("WORD", "BOOK", "PAGE", "QUIZ", "HINT", "CLUE", "VERB", "NOUN", "INK", "PEN", "POEM", "PLOT", "READ", "EDIT", "TYPE"),
            mediumWords = listOf("NOVEL", "STORY", "VERSE", "RHYME", "ESSAY", "DRAFT", "TITLE", "GENRE", "FABLE", "QUOTE", "AUTHOR", "EDITOR", "PHRASE", "LETTER", "PUZZLE"),
            hardWords = listOf("VOCABULARY", "METAPHOR", "SYNONYM", "ANTONYM", "ALPHABET", "CROSSWORD", "GRAMMAR", "PARAGRAPH", "DICTIONARY", "THESAURUS", "BOOKMARK", "CHAPTER", "CHRONICLE", "ELOQUENT")
        )
    )

    fun buildSearchLevel(
        categoryIndex: Int,
        difficulty: Difficulty,
        stageNumber: Int,
        seed: Int
    ): SearchLevelConfig {
        val cat = searchCategories[categoryIndex.mod(searchCategories.size)]
        val stage = stageNumber.coerceIn(1, 10)
        val rng = Random(seed + stage * 31 + categoryIndex * 17)

        val gridSize = when (difficulty) {
            Difficulty.BEGINNER -> if (stage <= 5) 6 else 7
            Difficulty.INTERMEDIATE -> if (stage <= 5) 8 else 8
            Difficulty.EXPERT -> if (stage <= 5) 9 else 10
        }
        val targetCount = when (difficulty) {
            Difficulty.BEGINNER -> if (stage <= 4) 5 else 6
            Difficulty.INTERMEDIATE -> if (stage <= 5) 7 else 8
            Difficulty.EXPERT -> if (stage <= 5) 9 else 10
        }

        val allowDiagonal = difficulty != Difficulty.BEGINNER || stage >= 7
        val allowReverse = difficulty == Difficulty.EXPERT || (difficulty == Difficulty.INTERMEDIATE && stage >= 7)

        val directions = buildList {
            add(0 to 1)   // Right →
            add(1 to 0)   // Down ↓
            if (allowDiagonal) {
                add(1 to 1)   // Down-Right ↘
                add(-1 to 1)  // Up-Right ↗
            }
            if (allowReverse) {
                add(0 to -1)   // Left ←
                add(-1 to 0)   // Up ↑
                if (allowDiagonal) {
                    add(1 to -1)   // Down-Left ↙
                    add(-1 to -1)  // Up-Left ↖
                }
            }
        }

        val rawPool = when (difficulty) {
            Difficulty.BEGINNER -> if (stage <= 5) cat.easyWords else cat.easyWords + cat.mediumWords
            Difficulty.INTERMEDIATE -> cat.mediumWords + cat.easyWords.filter { it.length >= 4 } + cat.hardWords.filter { it.length <= gridSize }
            Difficulty.EXPERT -> cat.hardWords + cat.mediumWords
        }

        val eligible = rawPool
            .map { it.uppercase().filter { ch -> ch.isLetter() } }
            .distinct()
            .filter { it.length in 3..gridSize }
            .shuffled(rng)

        val picked = eligible.take(targetCount).sortedByDescending { it.length }
        val tierLabel = when {
            allowReverse -> "${gridSize}×${gridSize} • 8-Dir"
            allowDiagonal -> "${gridSize}×${gridSize} • Diag"
            else -> "${gridSize}×${gridSize} • Classic"
        }

        return SearchLevelConfig(
            category = cat,
            gridSize = gridSize,
            targetWords = picked,
            directions = directions,
            allowDiagonal = allowDiagonal,
            allowReverse = allowReverse,
            tierLabel = tierLabel
        )
    }

    /** Returns true if [word] can be constructed from the exact letter multiset of [letters]. */
    fun canBuildFromLetters(word: String, letters: String): Boolean {
        val available = IntArray(26)
        for (ch in letters.uppercase()) {
            if (ch in 'A'..'Z') available[ch - 'A']++
        }
        for (ch in word.uppercase()) {
            if (ch !in 'A'..'Z') return false
            val idx = ch - 'A'
            if (available[idx] <= 0) return false
            available[idx]--
        }
        return true
    }

    // Categorized Word Hunt Wheel packs across 3 progressive difficulty tiers
    val huntCategoryPacks: List<WordHuntCategoryPack> = listOf(
        // === BEGINNER (5-6 letters, friendly core vocabulary) ===
        WordHuntCategoryPack("hunt_b_star", "Space", "🚀", "Starlight", Difficulty.BEGINNER, "STARS",
            listOf("STARS", "STAR", "RATS", "TARS", "ARTS", "SAT", "RAT", "TAR", "ART")),
        WordHuntCategoryPack("hunt_b_tone", "Music", "🎵", "Melody", Difficulty.BEGINNER, "TONES",
            listOf("TONES", "STONE", "NOTES", "TONE", "NOTE", "ONES", "SENT", "SNOT", "TOES", "SON", "NET", "TEN", "TON", "ONE", "SET", "TOE")),
        WordHuntCategoryPack("hunt_b_earth", "Nature", "🌿", "Earth", Difficulty.BEGINNER, "EARTH",
            listOf("EARTH", "HEART", "HATER", "HEAT", "HEAR", "HARE", "RATE", "TEAR", "ART", "EAR", "EAT", "ERA", "HAT", "HER", "RAT", "TAR", "TEA")),
        WordHuntCategoryPack("hunt_b_bread", "Food", "🍞", "Bakery", Difficulty.BEGINNER, "BREAD",
            listOf("BREAD", "BEARD", "BARE", "BEAR", "BRED", "DARE", "DEAR", "DRAB", "READ", "BAD", "BAR", "BED", "EAR", "ERA", "RED")),
        WordHuntCategoryPack("hunt_b_ocean", "Ocean", "🌊", "Beach", Difficulty.BEGINNER, "SHORE",
            listOf("SHORE", "HORSE", "HERO", "HOSE", "ORES", "ROSE", "SHOE", "SORE", "HER", "ORE", "SHE")),
        WordHuntCategoryPack("hunt_b_leaf", "Nature", "🍃", "Petals", Difficulty.BEGINNER, "LEAST",
            listOf("LEAST", "SLATE", "STALE", "STEAL", "TALES", "EAST", "EATS", "LAST", "LATE", "SALE", "SALT", "SEAL", "SEAT", "SLAT", "TALE", "TEAL", "ALE", "ATE", "EAT", "LET", "SAT", "SEA", "SET", "TEA")),
        WordHuntCategoryPack("hunt_b_smile", "Mood", "✨", "Bright", Difficulty.BEGINNER, "SMILE",
            listOf("SMILE", "LIMES", "MILES", "SLIME", "ISLE", "LIES", "LIME", "MILE", "SEMI", "ELM", "LIE")),
        WordHuntCategoryPack("hunt_b_craft", "City", "🎨", "Crafts", Difficulty.BEGINNER, "CRAFT",
            listOf("CRAFT", "CART", "FACT", "RAFT", "ACT", "ART", "CAR", "CAT", "FAR", "FAT", "RAT", "TAR")),
        WordHuntCategoryPack("hunt_b_cloud", "Weather", "☁️", "Skies", Difficulty.BEGINNER, "CLOUD",
            listOf("CLOUD", "COULD", "CLOD", "COLD", "LOUD", "COD", "OLD")),
        WordHuntCategoryPack("hunt_b_dream", "Mind", "💭", "Dreams", Difficulty.BEGINNER, "DREAM",
            listOf("DREAM", "ARMED", "DARE", "DEAR", "DRAM", "MADE", "MARE", "MEAD", "READ", "ARE", "ARM", "DAM", "EAR", "ERA", "MAD", "MAR", "RAM", "RED")),

        // === INTERMEDIATE (6-7 letters, richer vocabulary) ===
        WordHuntCategoryPack("hunt_m_planet", "Space", "🪐", "Planetary", Difficulty.INTERMEDIATE, "PLANET",
            listOf("PLANET", "PLANE", "PLANT", "PLATE", "PETAL", "LEANT", "PLEAT", "LATE", "LEAN", "LEAP", "NEAT", "PALE", "PANE", "PANT", "PEAT", "PLAN", "TALE", "TAPE", "ANT", "APE", "APT", "ATE", "EAT", "LAP", "LET", "NAP", "NET", "PAN", "PAT", "PEA", "PEN", "PET", "TAN", "TAP", "TEA", "TEN")),
        WordHuntCategoryPack("hunt_m_garden", "Nature", "🌸", "Garden", Difficulty.INTERMEDIATE, "GARDEN",
            listOf("GARDEN", "DANGER", "GANDER", "RANGED", "GRADE", "GRAND", "RANGE", "AGED", "DARE", "DARN", "DEAR", "DRAG", "EARN", "GEAR", "NEAR", "NERD", "RAGE", "RANG", "READ", "AGE", "AND", "ARE", "DEN", "EAR", "END", "ERA", "RAG", "RAN", "RED")),
        WordHuntCategoryPack("hunt_m_stream", "Ocean", "💧", "Streams", Difficulty.INTERMEDIATE, "STREAM",
            listOf("STREAM", "MASTER", "SMART", "STEAM", "STARE", "ASTER", "TAMER", "ARMS", "ARTS", "EAST", "EATS", "MARE", "MARS", "MAST", "MATE", "MEAT", "RATE", "REST", "SAME", "SEAM", "SEAR", "SEAT", "STAR", "STEM", "TAME", "TEAM", "TEAR", "TERM", "TRAM", "ARE", "ARM", "ART", "ATE", "EAR", "EAT", "ERA", "MAT", "MET", "RAM", "RAT", "SAT", "SEA", "SET", "TAR", "TEA")),
        WordHuntCategoryPack("hunt_m_castle", "Fantasy", "🏰", "Castle", Difficulty.INTERMEDIATE, "CASTLE",
            listOf("CASTLE", "CLEATS", "SCALE", "SLATE", "STALE", "STEAL", "LEAST", "CLEAT", "CASE", "CAST", "CATS", "LACE", "LAST", "LATE", "SALE", "SALT", "SEAL", "SEAT", "TALE", "TEAL", "ACT", "ALE", "ATE", "CAT", "EAT", "LET", "SAT", "SEA", "SET", "TEA")),
        WordHuntCategoryPack("hunt_m_silver", "Treasure", "💎", "Silver", Difficulty.INTERMEDIATE, "SILVER",
            listOf("SILVER", "SLIVER", "LIVES", "LIVER", "EVIL", "LIES", "LIVE", "RISE", "VEIL", "VILE", "IRE", "LIE", "REV", "SIR", "VIE")),
        WordHuntCategoryPack("hunt_m_forest", "Nature", "🌲", "Forest", Difficulty.INTERMEDIATE, "FOREST",
            listOf("FOREST", "FOSTER", "SOFTER", "STORE", "FORTS", "FROST", "FORT", "REST", "ROSE", "SOFT", "SORE", "SORT", "TORE", "FOR", "ORE", "ROT", "SET", "TOE")),
        WordHuntCategoryPack("hunt_m_marvel", "Fantasy", "✨", "Marvels", Difficulty.INTERMEDIATE, "MARVEL",
            listOf("MARVEL", "REALM", "MARE", "LAME", "MALE", "MEAL", "RAVE", "REAL", "VALE", "VEAL", "ALE", "ARE", "ARM", "EAR", "ELM", "ERA", "RAM")),
        WordHuntCategoryPack("hunt_m_bright", "Mood", "🌟", "Radiance", Difficulty.INTERMEDIATE, "BRIGHT",
            listOf("BRIGHT", "BIRTH", "RIGHT", "GIRTH", "GRIT", "BRIT", "BIT", "BIG", "HIT", "RIB", "RIG")),
        WordHuntCategoryPack("hunt_m_orbit", "Space", "🛰️", "Orbitals", Difficulty.INTERMEDIATE, "ORBITS",
            listOf("ORBITS", "ORBIT", "RIOTS", "SORT", "STIR", "TRIO", "BITS", "ORBS", "RIBS", "RIOT", "ROTS", "BIT", "ORB", "RIB", "ROT", "SIR", "SIT", "SOB")),
        WordHuntCategoryPack("hunt_m_artist", "Arts", "🎭", "Artistry", Difficulty.INTERMEDIATE, "ARTIST",
            listOf("ARTIST", "TRAITS", "START", "TRAIT", "STAIR", "ARTS", "RATS", "STAR", "STIR", "TARS", "AIR", "ART", "RAT", "SAT", "SIR", "SIT", "TAR")),

        // === EXPERT (7-8 letters, longer master puzzles) ===
        WordHuntCategoryPack("hunt_x_planets", "Space", "🌌", "Cosmos", Difficulty.EXPERT, "PLANETS",
            listOf("PLANETS", "PLANET", "PLANTS", "PLATES", "PLANES", "SLATE", "PLATE", "PLANE", "PLANT", "PASTE", "PETAL", "PANEL", "LEAST", "STALE", "STEAL", "SLANT", "SPELT", "LATE", "PALE", "SALE", "SALT", "SEAL", "SEAT", "STEP", "TALE", "TAPE", "NEAT", "NEST", "LANE", "LAST", "LEAN", "LEAP", "PANT", "PAST", "PEAT", "PEST", "PLAN", "SNAP", "SPAN", "ANT", "APE", "APT", "ATE", "LAP", "LET", "NAP", "NET", "PAN", "PAT", "PEA", "PEN", "PET", "SAT", "SEA", "SET", "SPA", "TAN", "TAP", "TEA", "TEN")),
        WordHuntCategoryPack("hunt_x_streams", "Ocean", "🌊", "Currents", Difficulty.EXPERT, "STREAMS",
            listOf("STREAMS", "STREAM", "MASTER", "SMART", "STEAM", "STARE", "SEAMS", "TEAMS", "TERMS", "MEATS", "MATES", "RATES", "ASTER", "ARMS", "ARTS", "EAST", "EATS", "MARE", "MARS", "MAST", "MATE", "MEAT", "RATE", "REST", "SAME", "SEAM", "SEAR", "SEAT", "STAR", "STEM", "TAME", "TEAM", "TEAR", "TERM", "TRAM", "ARE", "ARM", "ART", "ATE", "EAR", "EAT", "ERA", "MAT", "MET", "RAM", "RAT", "SAT", "SEA", "SET", "TAR", "TEA")),
        WordHuntCategoryPack("hunt_x_gardens", "Nature", "🌺", "Botanical", Difficulty.EXPERT, "GARDENS",
            listOf("GARDENS", "GARDEN", "DANGER", "GANDER", "RANGED", "GRADE", "GRAND", "RANGE", "SANER", "SNARE", "AGED", "DARE", "DARN", "DEAR", "DRAG", "EARN", "EARS", "GEAR", "NEAR", "NERD", "RAGE", "RANG", "READ", "SAGE", "SAND", "SANG", "SEAR", "SEND", "AGE", "AND", "ARE", "DEN", "EAR", "END", "ERA", "RAG", "RAN", "RED", "SAD", "SEA")),
        WordHuntCategoryPack("hunt_x_wonders", "Travel", "🧭", "Wonders", Difficulty.EXPERT, "WONDERS",
            listOf("WONDERS", "WONDER", "OWNERS", "DRONE", "OWNER", "ROWED", "SWORN", "WORDS", "DOWN", "DONE", "DOES", "NEWS", "NODE", "NOSE", "ONES", "ORES", "OWNS", "RODE", "ROSE", "ROWS", "SEND", "SNOW", "SORE", "WORD", "WORN", "DEN", "DEW", "END", "NEW", "NOD", "NOR", "NOW", "ODE", "ONE", "ORE", "OWE", "OWN", "RED", "ROD", "ROW", "SEW", "SON", "SOW", "WED", "WON")),
        WordHuntCategoryPack("hunt_x_sparkle", "Treasure", "✨", "Sparkle", Difficulty.EXPERT, "SPARKLE",
            listOf("SPARKLE", "SPARK", "SPEAK", "PEARL", "LARKS", "PARKS", "PARSE", "RAKES", "EARLS", "APES", "EARL", "LAKE", "LARK", "LEAK", "LEAP", "PALE", "PARK", "PEAR", "PEAS", "RAKE", "REAL", "SAKE", "SALE", "SEAL", "SEAR", "SLAP", "ALE", "APE", "ARE", "ARK", "ASK", "EAR", "ELK", "ERA", "LAP", "PAL", "PAR", "PEA", "RAP", "SAP", "SEA", "SPA")),
        WordHuntCategoryPack("hunt_x_harmony", "Music", "🎼", "Harmony", Difficulty.EXPERT, "HARMONY",
            listOf("HARMONY", "MAYOR", "MANOR", "ROMAN", "HARM", "HORN", "MANY", "MOAN", "NORM", "ROAM", "YARN", "ARM", "HAM", "HAY", "MAN", "MAR", "MAY", "NAY", "NOR", "OAR", "RAM", "RAN", "RAY", "YAM")),
        WordHuntCategoryPack("hunt_x_orbital", "Space", "🛰️", "Orbital", Difficulty.EXPERT, "ORBITAL",
            listOf("ORBITAL", "ORBIT", "TRAIL", "TRIAL", "RATIO", "LABOR", "BOLT", "BOAT", "BLOT", "RAIL", "ROIL", "TAIL", "TOIL", "ORAL", "LIAR", "AIR", "ART", "BAT", "BIT", "LAB", "LIT", "LOT", "OAR", "OAT", "OIL", "ORB", "RAT", "RIB", "ROT", "TAB", "TAR")),
        WordHuntCategoryPack("hunt_x_castles", "Fantasy", "⚔️", "Kingdom", Difficulty.EXPERT, "CASTLES",
            listOf("CASTLES", "CASTLE", "CLEATS", "SCALE", "SLATE", "STALE", "STEAL", "LEAST", "TALES", "SEATS", "CASE", "CAST", "CATS", "LACE", "LAST", "LATE", "LESS", "SALE", "SALT", "SEAL", "SEAT", "TALE", "ACT", "ALE", "ATE", "CAT", "EAT", "LET", "SAT", "SEA", "SET", "TEA")),
        WordHuntCategoryPack("hunt_x_chapter", "Wordcraft", "📖", "Chapter", Difficulty.EXPERT, "CHAPTER",
            listOf("CHAPTER", "PATCH", "REACH", "TEACH", "HEART", "EARTH", "CHART", "CHEAP", "CHEAT", "CRATE", "REACT", "TRACE", "PART", "PATH", "PEAR", "CHAT", "ARCH", "EACH", "HEAT", "HEAR", "RATE", "TAPE", "TEAR", "TRAP", "ACE", "ACT", "APE", "APT", "ARC", "ARE", "ART", "CAP", "CAR", "CAT", "EAR", "EAT", "ERA", "HAT", "HER", "PAR", "PAT", "PEA", "PET", "RAP", "RAT", "TAP", "TAR", "TEA")),
        WordHuntCategoryPack("hunt_x_painter", "Arts", "🖼️", "Painter", Difficulty.EXPERT, "PAINTER",
            listOf("PAINTER", "REPAINT", "PRINT", "PAINT", "TRAIN", "INERT", "IRATE", "PANE", "PANT", "PART", "PEAR", "PERT", "PIER", "PINT", "RAIN", "RANT", "RATE", "REAP", "RENT", "RIPE", "TAPE", "TEAR", "TIRE", "TRAP", "TRIP", "AIR", "ANT", "APE", "APT", "ARE", "ART", "EAR", "EAT", "ERA", "IRE", "NAP", "NET", "NIP", "PAN", "PAR", "PAT", "PEA", "PEN", "PET", "PIE", "PIN", "PIT", "RAN", "RAP", "RAT", "RIP", "TAN", "TAP", "TAR", "TEA", "TEN", "TIE", "TIN", "TIP")),
        WordHuntCategoryPack("hunt_x_captain", "Travel", "⚓", "Captain", Difficulty.EXPERT, "CAPTAIN",
            listOf("CAPTAIN", "PAINT", "PANIC", "ATTAIN", "ACTIN", "PANT", "PINT", "PITA", "PAIN", "PACT", "TACT", "ACT", "ANT", "APT", "CAN", "CAP", "CAT", "NAP", "NIP", "PAN", "PAT", "PIN", "PIT", "TAN", "TAP", "TIN", "TIP")),
        WordHuntCategoryPack("hunt_x_teacher", "Wordcraft", "🎓", "Scholar", Difficulty.EXPERT, "TEACHER",
            listOf("TEACHER", "CHEATER", "RETEACH", "CREATE", "HEATER", "HEART", "EARTH", "CHEAT", "REACT", "TRACE", "TEACH", "REACH", "CHART", "THREE", "THERE", "TREE", "HERE", "HEAR", "HEAT", "EACH", "CARE", "CART", "RACE", "RATE", "TEAR", "ACE", "ACT", "ARC", "ARE", "ART", "CAR", "CAT", "EAR", "EAT", "ERA", "HAT", "HER", "RAT", "TAR", "TEA", "TEE"))
    )

    // Combined large offline dictionary for bonus word recognition
    val masterDictionary: Set<String> by lazy {
        val base = HashSet<String>(WordBank.validDictionarySet.size + 600)
        base.addAll(WordBank.validDictionarySet)
        base.addAll(WordBank.wordle5Words)
        base.addAll(WordBank.wordle6Words)
        base.addAll(WordBank.fastTypeWords)
        searchCategories.forEach { cat ->
            cat.easyWords.forEach { base.add(it.uppercase()) }
            cat.mediumWords.forEach { base.add(it.uppercase()) }
            cat.hardWords.forEach { base.add(it.uppercase()) }
        }
        huntCategoryPacks.forEach { p ->
            p.candidateWords.forEach { base.add(it.uppercase()) }
        }
        base
    }

    fun buildHuntLevel(
        difficulty: Difficulty,
        stageNumber: Int,
        seed: Int,
        categoryFilter: String? = null
    ): HuntLevelConfig {
        val stage = stageNumber.coerceIn(1, 10)
        val filtered = huntCategoryPacks.filter { pack ->
            val diffMatch = pack.difficulty == difficulty
            val catMatch = categoryFilter == null || pack.category.equals(categoryFilter, ignoreCase = true)
            diffMatch && catMatch
        }.ifEmpty {
            huntCategoryPacks.filter { it.difficulty == difficulty }
        }.ifEmpty { huntCategoryPacks }

        val pack = filtered[seed.mod(filtered.size)]
        val upperLetters = pack.letters.uppercase()

        // Strictly verify every candidate word can be formed from the exact wheel letters
        val verifiedAll = (pack.candidateWords + masterDictionary)
            .asSequence()
            .map { it.uppercase().trim() }
            .filter { it.length in 3..upperLetters.length && canBuildFromLetters(it, upperLetters) }
            .distinct()
            .toList()

        val targetCount = when (difficulty) {
            Difficulty.BEGINNER -> if (stage <= 4) 4 else 5
            Difficulty.INTERMEDIATE -> if (stage <= 5) 6 else 7
            Difficulty.EXPERT -> if (stage <= 5) 7 else 9
        }.coerceAtMost(verifiedAll.size)

        // Prioritize the pack's own longest signature words first so every level feels crafted & rewarding
        val signature = pack.candidateWords
            .map { it.uppercase().trim() }
            .filter { it.length in 3..upperLetters.length && canBuildFromLetters(it, upperLetters) }
            .distinct()

        // Mix lengths smoothly (at least one full-length anchor word + crisp mid/short words)
        val longestFirst = signature.sortedWith(compareByDescending<String> { it.length }.thenBy { it })
        val chosen = mutableListOf<String>()
        longestFirst.firstOrNull()?.let { chosen.add(it) }
        val poolForRest = when (difficulty) {
            Difficulty.BEGINNER -> signature.filter { it.length in 3..5 } + longestFirst
            Difficulty.INTERMEDIATE -> signature.filter { it.length in 4..6 } + longestFirst
            Difficulty.EXPERT -> signature.filter { it.length >= 4 } + longestFirst
        }.distinct()
        val rng = Random(seed + stage * 19)
        for (w in poolForRest.filter { it !in chosen }.shuffled(rng)) {
            if (chosen.size >= targetCount) break
            chosen.add(w)
        }
        // Fallback fill if needed
        for (w in verifiedAll) {
            if (chosen.size >= targetCount) break
            if (w !in chosen) chosen.add(w)
        }

        val sortedTargets = chosen.sortedWith(compareBy<String> { it.length }.thenBy { it })
        val targetSet = sortedTargets.toSet()
        val bonusSet = verifiedAll.filter { it !in targetSet }.toSet()

        val tierLabel = when (difficulty) {
            Difficulty.BEGINNER -> "${upperLetters.length} Letters • Easy"
            Difficulty.INTERMEDIATE -> "${upperLetters.length} Letters • Medium"
            Difficulty.EXPERT -> "${upperLetters.length} Letters • Hard"
        }

        return HuntLevelConfig(
            pack = pack,
            letters = upperLetters,
            targetWords = sortedTargets,
            bonusWords = bonusSet,
            tierLabel = tierLabel
        )
    }

    val huntCategories: List<String> by lazy {
        huntCategoryPacks.map { it.category }.distinct().sorted()
    }
}
