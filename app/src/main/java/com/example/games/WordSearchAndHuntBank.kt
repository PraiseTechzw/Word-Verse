package com.example.games

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.ui.theme.*
import kotlin.random.Random

data class WordSearchCategory(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val accent: Color,
    val container: Color,
    @DrawableRes val emblemRes: Int? = null,
    val unlockStage: Int = 1,
    val easyWords: List<String>,
    val mediumWords: List<String>,
    val hardWords: List<String>,
    val wordMeanings: Map<String, String> = emptyMap()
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
    val icon: ImageVector,
    val title: String,
    val difficulty: Difficulty,
    val letters: String,
    val candidateWords: List<String>,
    @DrawableRes val emblemRes: Int? = null,
    val wordMeanings: Map<String, String> = emptyMap()
)

data class HuntLevelConfig(
    val pack: WordHuntCategoryPack,
    val letters: String,
    val targetWords: List<String>,
    val bonusWords: Set<String>,
    val tierLabel: String
)

object WordSearchAndHuntBank {

    /** Verified ChiShona → English meanings used across Word Search, Word Hunt, Wordle & Scramble. */
    val shonaMeanings: Map<String, String> = mapOf(
        "MHORO" to "Hello",
        "BABA" to "Father",
        "AMAI" to "Mother",
        "VANA" to "Children",
        "MWANA" to "Child",
        "MUNHU" to "Person",
        "VANHU" to "People",
        "HAMA" to "Relative",
        "SHAMWARI" to "Friend",
        "MUDZIDZI" to "Student",
        "MUDZIDZISI" to "Teacher",
        "SEKURU" to "Grandfather",
        "AMBUYA" to "Grandmother",
        "MHURI" to "Family",
        "MVURA" to "Water / Rain",
        "MOTO" to "Fire",
        "GOMO" to "Mountain",
        "ZUVA" to "Sun / Day",
        "MWEDZI" to "Moon / Month",
        "NYENYEDZI" to "Star",
        "SHIRI" to "Bird",
        "MBWA" to "Dog",
        "MOMBE" to "Cattle",
        "SHUMBA" to "Lion",
        "NZOU" to "Elephant",
        "NGWENA" to "Crocodile",
        "HOVE" to "Fish",
        "MBUDZI" to "Goat",
        "HWAI" to "Sheep",
        "TSURO" to "Hare",
        "HUKU" to "Chicken",
        "NYOKA" to "Snake",
        "MBIZI" to "Zebra",
        "SORA" to "Grass",
        "DANDA" to "Log",
        "MUTI" to "Tree",
        "SHIZHA" to "Leaf",
        "RUKOVA" to "River",
        "DZIVA" to "Pool",
        "MHEPO" to "Wind",
        "GORE" to "Cloud / Year",
        "NYIKA" to "Country",
        "DOMBO" to "Rock",
        "SANGO" to "Forest",
        "MUCHERO" to "Fruit",
        "MBEU" to "Seed",
        "SADZA" to "Maize meal",
        "CHIBAGE" to "Maize",
        "CHIKAFU" to "Food",
        "ZVOKUDYA" to "Meals",
        "MUKAKA" to "Milk",
        "NYAMA" to "Meat",
        "MUPUNGA" to "Rice",
        "MUNYU" to "Salt",
        "UCHI" to "Honey",
        "MANGO" to "Mango",
        "MURIWO" to "Vegetable",
        "IMBA" to "House",
        "CHIGARO" to "Chair",
        "TAFURA" to "Table",
        "MUSIKA" to "Market",
        "CHIKORO" to "School",
        "TSAMBA" to "Letter",
        "BHUKU" to "Book",
        "CHIVAKO" to "Building",
        "NZIRA" to "Path / Road",
        "MBIRA" to "Thumb piano",
        "NGOMA" to "Drum",
        "MUTAMBO" to "Game / Event",
        "TSORO" to "Board game",
        "RWIZI" to "River",
        "RWENDO" to "Journey",
        "MAZWI" to "Words",
        "MASHOKO" to "Messages",
        "MUSHONGA" to "Medicine",
        "MUBAYIRO" to "Prize / Reward",
        "ZIMBABWE" to "House of stone",
        "CHIKWATA" to "Team / Group",
        "CHINANGWA" to "Goal / Purpose",
        "RUDO" to "Love",
        "RUGARE" to "Peace",
        "MUFARO" to "Joy",
        "KUFARA" to "Happiness",
        "RUVIMBO" to "Hope / Trust",
        "CHOKWADI" to "Truth",
        "DZIDZO" to "Education",
        "HUPENYU" to "Life",
        "MUKA" to "Wake up",
        "FARA" to "Be happy",
        "RARA" to "Sleep",
        "TORA" to "Take",
        "RIMA" to "Plough / Darkness",
        "ENDA" to "Go",
        "UYA" to "Come",
        "TAURA" to "Speak",
        "BATA" to "Hold",
        "NYORA" to "Write",
        "GARA" to "Sit / Live",
        "MIRA" to "Stand / Wait",
        "BIRA" to "Cross / Ceremony",
        "SARA" to "Remain",
        "VARA" to "Color / Letter",
        "GONA" to "Be able",
        "VAKA" to "Build",
        "RUTA" to "Teach",
        "TENDA" to "Thank",
        "MANGWANI" to "Morning",
        "MASIKATI" to "Afternoon",
        "MANHERU" to "Evening",
        "USIKU" to "Night",
        "NHASI" to "Today",
        "MANGWANA" to "Tomorrow",
        "NEZURO" to "Yesterday",
        "TINOTENDA" to "We thank you",
        "MAKOROKOTO" to "Congratulations",
        "MUCHATO" to "Wedding",
        "KUWIRIRANA" to "Harmony",
        "ZVISHOMA" to "A little",
        "ZITA" to "Name",
        "RUKA" to "Weave",
        "PIMA" to "Measure",
        "KURA" to "Grow",
        "NAMA" to "Clay / Stick",
        "MARI" to "Money",
        "BORA" to "Ball",
        "GAMA" to "Catch",
        "TAMA" to "Move house",
        "MURA" to "Take from",
        "GURA" to "Cut",
        "VURA" to "Open",
        "TURA" to "Put down",
        "DANA" to "Call",
        "MANA" to "Village",
        "MAOKO" to "Hands",
        "MESO" to "Eyes",
        "RUMA" to "Bite",
        "RUMO" to "Tip",
        "ONA" to "See",
        "ISA" to "Put",
        "ITA" to "Do",
        "OMA" to "Dry",
        "UMA" to "Dry",
        "TANA" to "Share",
        "RAMA" to "Live long",
        "AMBO" to "Ever",
        "SAMA" to "Partner",
        "MARA" to "Spot",
        "FUKA" to "Cover",
        "RASA" to "Drop",
        "NGA" to "Let"
    )

    private val TerracottaAccent = Color(0xFFB45309)
    private val TerracottaContainer = Color(0xFFFEF3C7)
    private val RoseAccent = Color(0xFFDB2777)
    private val RoseContainer = Color(0xFFFCE7F3)
    private val IndigoAccent = Color(0xFF4F46E5)
    private val IndigoContainer = Color(0xFFE0E7FF)

    fun categoryIconFor(category: String): ImageVector = when (category.lowercase()) {
        "shona" -> Icons.Rounded.Translate
        "nature" -> Icons.Rounded.Eco
        "space" -> Icons.Rounded.RocketLaunch
        "ocean" -> Icons.Rounded.Waves
        "food" -> Icons.Rounded.Restaurant
        "animals" -> Icons.Rounded.Pets
        "tech" -> Icons.Rounded.Memory
        "music" -> Icons.Rounded.MusicNote
        "sports" -> Icons.Rounded.EmojiEvents
        "travel" -> Icons.Rounded.Explore
        "fantasy" -> Icons.Rounded.Castle
        "weather" -> Icons.Rounded.Thunderstorm
        "history" -> Icons.Rounded.AccountBalance
        "city" -> Icons.Rounded.LocationCity
        "wordcraft", "words" -> Icons.Rounded.MenuBook
        "mood" -> Icons.Rounded.WbSunny
        "mind" -> Icons.Rounded.Psychology
        "treasure" -> Icons.Rounded.Diamond
        "arts" -> Icons.Rounded.Palette
        else -> Icons.Rounded.Category
    }

    @DrawableRes
    fun categoryEmblemFor(category: String): Int? = when (category.lowercase()) {
        "shona" -> R.drawable.img_cat_shona_emblem_1798368380060
        "nature" -> R.drawable.img_cat_nature_emblem_1798368380554
        "space" -> R.drawable.img_cat_cosmos_emblem_1798368381084
        else -> null
    }

    fun categoryAccentFor(category: String): Color = when (category.lowercase()) {
        "shona" -> TerracottaAccent
        "nature" -> EmeraldTertiary
        "space" -> CobaltPrimary
        "ocean" -> AccentCyan
        "food" -> CoralError
        "animals" -> MarigoldSecondary
        "tech" -> IndigoAccent
        "music" -> RoseAccent
        "sports" -> MarigoldBright
        "travel" -> AccentTeal
        "fantasy" -> AccentViolet
        "weather" -> CobaltPrimary
        "history" -> TerracottaAccent
        "city" -> AccentTeal
        "wordcraft", "words" -> AccentViolet
        "mood" -> MarigoldSecondary
        "mind" -> IndigoAccent
        "treasure" -> GoldTrim
        "arts" -> RoseAccent
        else -> CobaltPrimary
    }

    fun categoryContainerFor(category: String): Color = when (category.lowercase()) {
        "shona" -> TerracottaContainer
        "nature" -> EmeraldContainer
        "space" -> CobaltContainer
        "ocean" -> AccentCyanContainer
        "food" -> CoralContainer
        "animals" -> MarigoldContainer
        "tech" -> IndigoContainer
        "music" -> RoseContainer
        "sports" -> MarigoldContainer
        "travel" -> AccentTealContainer
        "fantasy" -> AccentVioletContainer
        "weather" -> CobaltContainer
        "history" -> TerracottaContainer
        "city" -> AccentTealContainer
        "wordcraft", "words" -> AccentVioletContainer
        "mood" -> MarigoldContainer
        "mind" -> IndigoContainer
        "treasure" -> MarigoldContainer
        "arts" -> RoseContainer
        else -> CobaltContainer
    }

    /** Progressive stage milestone required to unlock each Word Hunt category. */
    fun huntUnlockStageFor(category: String): Int = when (category.lowercase()) {
        "shona", "nature", "space" -> 1
        "ocean" -> 3
        "food" -> 6
        "music" -> 10
        "mood" -> 15
        "city" -> 20
        "weather" -> 26
        "mind" -> 32
        "arts" -> 40
        "travel" -> 48
        "fantasy" -> 58
        "treasure" -> 68
        "wordcraft", "words" -> 80
        else -> 1
    }

    // 15 rich themed Word Search categories (including Shona!) with stage-based unlocking
    val searchCategories: List<WordSearchCategory> = listOf(
        WordSearchCategory(
            id = "nature",
            title = "Nature",
            icon = Icons.Rounded.Eco,
            accent = EmeraldTertiary,
            container = EmeraldContainer,
            emblemRes = R.drawable.img_cat_nature_emblem_1798368380554,
            unlockStage = 1,
            easyWords = listOf("TREE", "LEAF", "FERN", "MOSS", "BARK", "WOOD", "POND", "VINE", "ROOT", "SEED", "ROSE", "LILY", "PINE", "OAK", "BUSH"),
            mediumWords = listOf("FOREST", "MEADOW", "STREAM", "CANYON", "VALLEY", "GROVE", "THORN", "CLOVER", "WILLOW", "PETAL", "POLLEN", "BAMBOO", "CEDAR", "BIRCH", "MAPLE"),
            hardWords = listOf("WILDERNESS", "EVERGREEN", "REDWOOD", "WATERFALL", "WOODLAND", "SYCAMORE", "WILDFLOWER", "SUNFLOWER", "MOUNTAIN", "SAVANNA", "ECOSYSTEM", "BOTANICAL", "RAINFOREST", "DRIFTWOOD")
        ),
        WordSearchCategory(
            id = "shona",
            title = "Shona",
            icon = Icons.Rounded.Translate,
            accent = TerracottaAccent,
            container = TerracottaContainer,
            emblemRes = R.drawable.img_cat_shona_emblem_1798368380060,
            unlockStage = 1,
            easyWords = listOf("MHORO", "MVURA", "MOTO", "SHIRI", "MBWA", "MOMBE", "GOMO", "ZUVA", "BABA", "AMAI", "VANA", "RUDO", "NYIKA", "SADZA", "HOVE", "NZOU", "SORA", "MUKA", "FARA", "IMBA"),
            mediumWords = listOf("SHUMBA", "NGWENA", "MWEDZI", "CHIBAGE", "MASHOKO", "RUGARE", "MUTAMBO", "TSORO", "CHIKORO", "TSAMBA", "DZIDZO", "RUVIMBO", "MUCHATO", "HUPENYU", "MBIRA", "KUFARA", "RUKOVA", "MUSIKA", "NGOMA", "MUFARO"),
            hardWords = listOf("TINOTENDA", "MAKOROKOTO", "ZIMBABWE", "MANGWANI", "MASIKATI", "MANHERU", "SHAMWARI", "MUDZIDZI", "MUDZIDZISI", "MUSHONGA", "CHIKWATA", "CHINANGWA", "MUBAYIRO", "NYENYEDZI", "CHOKWADI", "ZVOKUDYA", "CHIVAKO", "CHIGARO", "KUWIRIRANA"),
            wordMeanings = shonaMeanings
        ),
        WordSearchCategory(
            id = "space",
            title = "Space",
            icon = Icons.Rounded.RocketLaunch,
            accent = CobaltPrimary,
            container = CobaltContainer,
            emblemRes = R.drawable.img_cat_cosmos_emblem_1798368381084,
            unlockStage = 1,
            easyWords = listOf("STAR", "MOON", "MARS", "SUN", "RING", "VOID", "DUST", "GLOW", "BEAM", "ORBIT", "HALO", "SKY", "DAWN", "DUSK", "NOVA"),
            mediumWords = listOf("PLANET", "COMET", "GALAXY", "METEOR", "SATURN", "NEBULA", "ROCKET", "COSMOS", "ECLIPSE", "QUASAR", "PULSAR", "VENUS", "CRATER", "LUNAR", "SOLAR"),
            hardWords = listOf("ASTEROID", "TELESCOPE", "ASTRONAUT", "SATELLITE", "SUPERNOVA", "STARLIGHT", "SPACESHIP", "LIGHTYEAR", "MERCURY", "JUPITER", "GRAVITY", "UNIVERSE", "SOLSTICE", "MOONLIGHT")
        ),
        WordSearchCategory(
            id = "ocean",
            title = "Ocean",
            icon = Icons.Rounded.Waves,
            accent = AccentCyan,
            container = AccentCyanContainer,
            unlockStage = 3,
            easyWords = listOf("WAVE", "TIDE", "SAND", "REEF", "FOAM", "CLAM", "CRAB", "KELP", "SEAL", "FISH", "SALT", "SURF", "BAY", "COVE", "PIER"),
            mediumWords = listOf("CORAL", "WHALE", "SHARK", "SQUID", "OCEAN", "SHELL", "PEARL", "ANCHOR", "ISLAND", "LAGOON", "HARBOR", "TURTLE", "OTTER", "OYSTER", "WALRUS"),
            hardWords = listOf("DOLPHIN", "STARFISH", "JELLYFISH", "SEAHORSE", "SUBMARINE", "SHIPWRECK", "TIDALWAVE", "LIGHTHOUSE", "SWORDFISH", "BARNACLE", "STINGRAY", "NAUTILUS", "PACIFIC", "CURRENT")
        ),
        WordSearchCategory(
            id = "food",
            title = "Food",
            icon = Icons.Rounded.Restaurant,
            accent = CoralError,
            container = CoralContainer,
            unlockStage = 6,
            easyWords = listOf("CAKE", "TART", "SOUP", "RICE", "TACO", "PEAR", "PLUM", "FIG", "MILK", "SALT", "EGG", "BREAD", "JAM", "PIE", "OAT"),
            mediumWords = listOf("PIZZA", "PASTA", "SALAD", "CURRY", "HONEY", "BAGEL", "WAFFLE", "MUFFIN", "CHEESE", "BUTTER", "COOKIE", "DONUT", "MANGO", "BERRY", "GINGER"),
            hardWords = listOf("CHOCOLATE", "CINNAMON", "PANCAKE", "SPAGHETTI", "AVOCADO", "CROISSANT", "BLUEBERRY", "PINEAPPLE", "SMOOTHIE", "SANDWICH", "ESPRESSO", "LASAGNA", "MACARON", "CARAMEL")
        ),
        WordSearchCategory(
            id = "animals",
            title = "Animals",
            icon = Icons.Rounded.Pets,
            accent = MarigoldSecondary,
            container = MarigoldContainer,
            unlockStage = 10,
            easyWords = listOf("LION", "BEAR", "WOLF", "DEER", "FROG", "DUCK", "HAWK", "SWAN", "FOX", "OWL", "SEAL", "MOLE", "LYNX", "GOAT", "BULL"),
            mediumWords = listOf("TIGER", "ZEBRA", "PANDA", "KOALA", "OTTER", "EAGLE", "RAVEN", "BISON", "CAMEL", "HYENA", "GECKO", "COBRA", "SLOTH", "MOOSE", "BADGER"),
            hardWords = listOf("ELEPHANT", "KANGAROO", "GIRAFFE", "PANTHER", "CHEETAH", "PENGUIN", "FLAMINGO", "SQUIRREL", "HEDGEHOG", "CROCODILE", "CHAMELEON", "LEOPARD", "PORCUPINE", "WOLVERINE")
        ),
        WordSearchCategory(
            id = "tech",
            title = "Tech",
            icon = Icons.Rounded.Memory,
            accent = IndigoAccent,
            container = IndigoContainer,
            unlockStage = 20,
            easyWords = listOf("CODE", "BYTE", "DATA", "APP", "CHIP", "LINK", "SYNC", "WIFI", "PORT", "NODE", "DISK", "GRID", "HTML", "BUG", "KEY"),
            mediumWords = listOf("ROBOT", "CLOUD", "PIXEL", "MODEM", "LOGIC", "CACHE", "LASER", "DRONE", "DEBUG", "STACK", "TOKEN", "ARRAY", "QUERY", "INPUT", "SERVER"),
            hardWords = listOf("ALGORITHM", "DATABASE", "KEYBOARD", "SOFTWARE", "HARDWARE", "PROTOCOL", "COMPILER", "FIREWALL", "BANDWIDTH", "WIRELESS", "ENCRYPT", "PROCESSOR", "BLUETOOTH", "INTERFACE")
        ),
        WordSearchCategory(
            id = "music",
            title = "Music",
            icon = Icons.Rounded.MusicNote,
            accent = RoseAccent,
            container = RoseContainer,
            unlockStage = 15,
            easyWords = listOf("SONG", "NOTE", "DRUM", "HARP", "BEAT", "TUNE", "BASS", "JAZZ", "JIVE", "HYMN", "DUET", "SOLO", "CLEF", "ECHO", "LUTE"),
            mediumWords = listOf("FLUTE", "PIANO", "CHORD", "TEMPO", "VIOLIN", "CELLO", "BANJO", "LYRIC", "OPERA", "SALSA", "WALTZ", "CHOIR", "SOUND", "VOICE", "SCALE"),
            hardWords = listOf("SYMPHONY", "ORCHESTRA", "HARMONY", "MELODY", "ACOUSTIC", "SAXOPHONE", "TROMBONE", "CLARINET", "UKULELE", "MANDOLIN", "KEYBOARD", "SERENADE", "RHAPSODY", "BARITONE")
        ),
        WordSearchCategory(
            id = "sports",
            title = "Sports",
            icon = Icons.Rounded.EmojiEvents,
            accent = MarigoldBright,
            container = MarigoldContainer,
            unlockStage = 26,
            easyWords = listOf("GOAL", "BALL", "RACE", "SWIM", "JUMP", "GOLF", "DART", "RUN", "WIN", "TEAM", "KICK", "PASS", "SURF", "ROW", "SKI"),
            mediumWords = listOf("SOCCER", "TENNIS", "HOCKEY", "BOXING", "RACKET", "TROPHY", "MEDAL", "SPRINT", "HURDLE", "STADIUM", "KARATE", "ROWING", "CYCLING", "COACH", "TRACK"),
            hardWords = listOf("MARATHON", "BADMINTON", "CHAMPION", "BASEBALL", "FOOTBALL", "VOLLEYBALL", "BASKETBALL", "OLYMPICS", "ATHLETIC", "GYMNAST", "SWIMMING", "ARCHERY", "FENCING", "BASECAMP")
        ),
        WordSearchCategory(
            id = "travel",
            title = "Travel",
            icon = Icons.Rounded.Explore,
            accent = AccentTeal,
            container = AccentTealContainer,
            unlockStage = 32,
            easyWords = listOf("MAP", "TRIP", "TOUR", "SHIP", "PORT", "TAXI", "PATH", "ROAD", "VISA", "CAMP", "BAG", "JET", "INN", "RAIL", "BIKE"),
            mediumWords = listOf("FLIGHT", "BRIDGE", "HARBOR", "TUNNEL", "HOTEL", "PLAZA", "BEACH", "TRAIN", "METRO", "ROUTE", "GUIDE", "GLOBE", "DESERT", "CASTLE", "MUSEUM"),
            hardWords = listOf("PASSPORT", "ADVENTURE", "COMPASS", "LUGGAGE", "AIRPORT", "EXPEDITION", "VOYAGER", "MOUNTAIN", "CONTINENT", "CATHEDRAL", "LANDMARK", "CRUISING", "TERMINAL", "EXCURSION")
        ),
        WordSearchCategory(
            id = "fantasy",
            title = "Fantasy",
            icon = Icons.Rounded.Castle,
            accent = AccentViolet,
            container = AccentVioletContainer,
            unlockStage = 48,
            easyWords = listOf("WAND", "ELF", "IMP", "RUNE", "ORB", "HERO", "KING", "KEEP", "MOAT", "GEM", "GOLD", "MAGE", "MYTH", "FATE", "LORE"),
            mediumWords = listOf("DRAGON", "CASTLE", "KNIGHT", "WIZARD", "POTION", "SCROLL", "PORTAL", "SHIELD", "CROWN", "FAIRY", "GOBLIN", "SWORD", "ARMOR", "THRONE", "SPIRIT"),
            hardWords = listOf("LABYRINTH", "SORCERER", "GRYPHON", "PHOENIX", "ENCHANTED", "KINGDOM", "TREASURE", "PROPHECY", "SPELLBOOK", "GUARDIAN", "UNICORN", "ALCHEMIST", "CHAMPION", "LEGENDARY")
        ),
        WordSearchCategory(
            id = "weather",
            title = "Weather",
            icon = Icons.Rounded.Thunderstorm,
            accent = CobaltPrimary,
            container = CobaltContainer,
            unlockStage = 40,
            easyWords = listOf("RAIN", "SNOW", "WIND", "HAIL", "MIST", "FOG", "GALE", "WARM", "COLD", "ICE", "HEAT", "DEW", "SUN", "SKY", "GUST"),
            mediumWords = listOf("STORM", "CLOUD", "FROST", "SLEET", "BREEZE", "SQUALL", "HUMID", "SUNNY", "FLOOD", "CHILL", "FLURRY", "DRIZZLE", "VAPOR", "SHOWER", "THERMAL"),
            hardWords = listOf("HURRICANE", "LIGHTNING", "BLIZZARD", "THUNDER", "RAINBOW", "CYCLONE", "TORNADO", "MONSOON", "BAROMETER", "CLIMATE", "FORECAST", "OVERCAST", "SUNSHINE", "AVALANCHE")
        ),
        WordSearchCategory(
            id = "history",
            title = "History",
            icon = Icons.Rounded.AccountBalance,
            accent = TerracottaAccent,
            container = TerracottaContainer,
            unlockStage = 58,
            easyWords = listOf("ERA", "FORT", "KING", "COIN", "TOMB", "ARCH", "FLAG", "RULE", "HELM", "SEAL", "AGE", "WAR", "AXE", "MAP", "CLAN"),
            mediumWords = listOf("EMPIRE", "TEMPLE", "PALACE", "CROWN", "TREATY", "SCROLL", "SENATE", "ARMOR", "CHARTER", "STATUE", "CASTLE", "MONARCH", "LEGION", "SHIELD", "RELIC"),
            hardWords = listOf("PYRAMID", "CHRONICLE", "MONUMENT", "DYNASTY", "FORTRESS", "COLOSSEUM", "ARTIFACT", "PHARAOH", "KNIGHTHOOD", "ARCHIVES", "CITADEL", "MEDIEVAL", "ANCIENT", "CIVILIZE")
        ),
        WordSearchCategory(
            id = "city",
            title = "City Life",
            icon = Icons.Rounded.LocationCity,
            accent = AccentTeal,
            container = AccentTealContainer,
            unlockStage = 68,
            easyWords = listOf("ROAD", "PARK", "CAFE", "BANK", "MALL", "LANE", "TAXI", "LOFT", "SHOP", "BUS", "CURB", "SIGN", "ALLEY", "LOT", "BAR"),
            mediumWords = listOf("PLAZA", "METRO", "TOWER", "STREET", "BRIDGE", "MARKET", "AVENUE", "CINEMA", "BAKERY", "SCHOOL", "CLINIC", "ARCADE", "LIBRARY", "STATUE", "GARDEN"),
            hardWords = listOf("SKYSCRAPER", "BOULEVARD", "DOWNTOWN", "SIDEWALK", "FOUNTAIN", "CROSSWALK", "APARTMENT", "NEIGHBOR", "COMMUTER", "SUBWAY", "LANDMARK", "HIGHWAY", "TERMINAL", "DISTRICT")
        ),
        WordSearchCategory(
            id = "words",
            title = "Wordcraft",
            icon = Icons.Rounded.MenuBook,
            accent = AccentViolet,
            container = AccentVioletContainer,
            unlockStage = 80,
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
        val stage = stageNumber.coerceIn(1, GameCatalog.STAGES_PER_GAME)
        val rng = Random(seed + stage * 31 + categoryIndex * 17)

        val gridSize = when {
            stage <= 10 -> 6
            stage <= 25 -> 7
            stage <= 45 -> 8
            stage <= 70 -> 9
            else -> 10
        }
        val targetCount = when {
            stage <= 10 -> 5
            stage <= 25 -> 6
            stage <= 45 -> 7
            stage <= 65 -> 8
            stage <= 85 -> 9
            else -> 10
        }

        val allowDiagonal = stage >= 16
        val allowReverse = stage >= 36

        val directions = buildList {
            add(0 to 1)   // Right
            add(1 to 0)   // Down
            if (allowDiagonal) {
                add(1 to 1)   // Down-Right
                add(-1 to 1)  // Up-Right
            }
            if (allowReverse) {
                add(0 to -1)   // Left
                add(-1 to 0)   // Up
                if (allowDiagonal) {
                    add(1 to -1)   // Down-Left
                    add(-1 to -1)  // Up-Left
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

    // Categorized Word Hunt Wheel packs across 3 progressive difficulty tiers (including authentic Shona packs!)
    val huntCategoryPacks: List<WordHuntCategoryPack> = listOf(
        // === BEGINNER (5-6 letters, friendly core vocabulary) ===
        WordHuntCategoryPack("hunt_b_star", "Space", Icons.Rounded.RocketLaunch, "Starlight", Difficulty.BEGINNER, "STARS",
            listOf("STARS", "STAR", "RATS", "TARS", "ARTS", "SAT", "RAT", "TAR", "ART"),
            emblemRes = R.drawable.img_cat_cosmos_emblem_1798368381084),
        WordHuntCategoryPack("hunt_b_shona_mufaro", "Shona", Icons.Rounded.Translate, "Mufaro (Joy)", Difficulty.BEGINNER, "MUFARO",
            listOf("MUFARO", "MURA", "RUMA", "RUMO", "OMA", "UMA"),
            emblemRes = R.drawable.img_cat_shona_emblem_1798368380060, wordMeanings = shonaMeanings),
        WordHuntCategoryPack("hunt_b_shona_kufara", "Shona", Icons.Rounded.Translate, "Kufara (Happy)", Difficulty.BEGINNER, "KUFARA",
            listOf("KUFARA", "FARA", "FUKA", "KURA", "RUKA"),
            emblemRes = R.drawable.img_cat_shona_emblem_1798368380060, wordMeanings = shonaMeanings),
        WordHuntCategoryPack("hunt_b_tone", "Music", Icons.Rounded.MusicNote, "Melody", Difficulty.BEGINNER, "TONES",
            listOf("TONES", "STONE", "NOTES", "TONE", "NOTE", "ONES", "SENT", "SNOT", "TOES", "SON", "NET", "TEN", "TON", "ONE", "SET", "TOE")),
        WordHuntCategoryPack("hunt_b_earth", "Nature", Icons.Rounded.Eco, "Earth", Difficulty.BEGINNER, "EARTH",
            listOf("EARTH", "HEART", "HATER", "HEAT", "HEAR", "HARE", "RATE", "TEAR", "ART", "EAR", "EAT", "ERA", "HAT", "HER", "RAT", "TAR", "TEA"),
            emblemRes = R.drawable.img_cat_nature_emblem_1798368380554),
        WordHuntCategoryPack("hunt_b_bread", "Food", Icons.Rounded.Restaurant, "Bakery", Difficulty.BEGINNER, "BREAD",
            listOf("BREAD", "BEARD", "BARE", "BEAR", "BRED", "DARE", "DEAR", "DRAB", "READ", "BAD", "BAR", "BED", "EAR", "ERA", "RED")),
        WordHuntCategoryPack("hunt_b_ocean", "Ocean", Icons.Rounded.Waves, "Beach", Difficulty.BEGINNER, "SHORE",
            listOf("SHORE", "HORSE", "HERO", "HOSE", "ORES", "ROSE", "SHOE", "SORE", "HER", "ORE", "SHE")),
        WordHuntCategoryPack("hunt_b_leaf", "Nature", Icons.Rounded.Eco, "Petals", Difficulty.BEGINNER, "LEAST",
            listOf("LEAST", "SLATE", "STALE", "STEAL", "TALES", "EAST", "EATS", "LAST", "LATE", "SALE", "SALT", "SEAL", "SEAT", "SLAT", "TALE", "TEAL", "ALE", "ATE", "EAT", "LET", "SAT", "SEA", "SET", "TEA"),
            emblemRes = R.drawable.img_cat_nature_emblem_1798368380554),
        WordHuntCategoryPack("hunt_b_smile", "Mood", Icons.Rounded.WbSunny, "Bright", Difficulty.BEGINNER, "SMILE",
            listOf("SMILE", "LIMES", "MILES", "SLIME", "ISLE", "LIES", "LIME", "MILE", "SEMI", "ELM", "LIE")),
        WordHuntCategoryPack("hunt_b_craft", "City", Icons.Rounded.Palette, "Crafts", Difficulty.BEGINNER, "CRAFT",
            listOf("CRAFT", "CART", "FACT", "RAFT", "ACT", "ART", "CAR", "CAT", "FAR", "FAT", "RAT", "TAR")),
        WordHuntCategoryPack("hunt_b_cloud", "Weather", Icons.Rounded.Cloud, "Skies", Difficulty.BEGINNER, "CLOUD",
            listOf("CLOUD", "COULD", "CLOD", "COLD", "LOUD", "COD", "OLD")),
        WordHuntCategoryPack("hunt_b_dream", "Mind", Icons.Rounded.Psychology, "Dreams", Difficulty.BEGINNER, "DREAM",
            listOf("DREAM", "ARMED", "DARE", "DEAR", "DRAM", "MADE", "MARE", "MEAD", "READ", "ARE", "ARM", "DAM", "EAR", "ERA", "MAD", "MAR", "RAM", "RED")),

        // === INTERMEDIATE (6-8 letters, richer vocabulary) ===
        WordHuntCategoryPack("hunt_m_shona_rukova", "Shona", Icons.Rounded.Translate, "Rukova (River)", Difficulty.INTERMEDIATE, "RUKOVA",
            listOf("RUKOVA", "KURA", "RUKA", "VURA"),
            emblemRes = R.drawable.img_cat_shona_emblem_1798368380060, wordMeanings = shonaMeanings),
        WordHuntCategoryPack("hunt_m_shona_mangwana", "Shona", Icons.Rounded.Translate, "Mangwana", Difficulty.INTERMEDIATE, "MANGWANA",
            listOf("MANGWANA", "MWANA", "GAMA", "MANA", "NAMA", "NGA"),
            emblemRes = R.drawable.img_cat_shona_emblem_1798368380060, wordMeanings = shonaMeanings),
        WordHuntCategoryPack("hunt_m_shona_mushonga", "Shona", Icons.Rounded.Translate, "Mushonga", Difficulty.INTERMEDIATE, "MUSHONGA",
            listOf("MUSHONGA", "MANGO", "NGOMA", "SANGO", "GONA", "NGA", "OMA", "ONA", "UMA"),
            emblemRes = R.drawable.img_cat_shona_emblem_1798368380060, wordMeanings = shonaMeanings),
        WordHuntCategoryPack("hunt_m_planet", "Space", Icons.Rounded.RocketLaunch, "Planetary", Difficulty.INTERMEDIATE, "PLANET",
            listOf("PLANET", "PLANE", "PLANT", "PLATE", "PETAL", "LEANT", "PLEAT", "LATE", "LEAN", "LEAP", "NEAT", "PALE", "PANE", "PANT", "PEAT", "PLAN", "TALE", "TAPE", "ANT", "APE", "APT", "ATE", "EAT", "LAP", "LET", "NAP", "NET", "PAN", "PAT", "PEA", "PEN", "PET", "TAN", "TAP", "TEA", "TEN"),
            emblemRes = R.drawable.img_cat_cosmos_emblem_1798368381084),
        WordHuntCategoryPack("hunt_m_garden", "Nature", Icons.Rounded.Eco, "Garden", Difficulty.INTERMEDIATE, "GARDEN",
            listOf("GARDEN", "DANGER", "GANDER", "RANGED", "GRADE", "GRAND", "RANGE", "AGED", "DARE", "DARN", "DEAR", "DRAG", "EARN", "GEAR", "NEAR", "NERD", "RAGE", "RANG", "READ", "AGE", "AND", "ARE", "DEN", "EAR", "END", "ERA", "RAG", "RAN", "RED"),
            emblemRes = R.drawable.img_cat_nature_emblem_1798368380554),
        WordHuntCategoryPack("hunt_m_stream", "Ocean", Icons.Rounded.Waves, "Streams", Difficulty.INTERMEDIATE, "STREAM",
            listOf("STREAM", "MASTER", "SMART", "STEAM", "STARE", "ASTER", "TAMER", "ARMS", "ARTS", "EAST", "EATS", "MARE", "MARS", "MAST", "MATE", "MEAT", "RATE", "REST", "SAME", "SEAM", "SEAR", "SEAT", "STAR", "STEM", "TAME", "TEAM", "TEAR", "TERM", "TRAM", "ARE", "ARM", "ART", "ATE", "EAR", "EAT", "ERA", "MAT", "MET", "RAM", "RAT", "SAT", "SEA", "SET", "TAR", "TEA")),
        WordHuntCategoryPack("hunt_m_castle", "Fantasy", Icons.Rounded.Castle, "Castle", Difficulty.INTERMEDIATE, "CASTLE",
            listOf("CASTLE", "CLEATS", "SCALE", "SLATE", "STALE", "STEAL", "LEAST", "CLEAT", "CASE", "CAST", "CATS", "LACE", "LAST", "LATE", "SALE", "SALT", "SEAL", "SEAT", "TALE", "TEAL", "ACT", "ALE", "ATE", "CAT", "EAT", "LET", "SAT", "SEA", "SET", "TEA")),
        WordHuntCategoryPack("hunt_m_silver", "Treasure", Icons.Rounded.Diamond, "Silver", Difficulty.INTERMEDIATE, "SILVER",
            listOf("SILVER", "SLIVER", "LIVES", "LIVER", "EVIL", "LIES", "LIVE", "RISE", "VEIL", "VILE", "IRE", "LIE", "REV", "SIR", "VIE")),
        WordHuntCategoryPack("hunt_m_forest", "Nature", Icons.Rounded.Forest, "Forest", Difficulty.INTERMEDIATE, "FOREST",
            listOf("FOREST", "FOSTER", "SOFTER", "STORE", "FORTS", "FROST", "FORT", "REST", "ROSE", "SOFT", "SORE", "SORT", "TORE", "FOR", "ORE", "ROT", "SET", "TOE"),
            emblemRes = R.drawable.img_cat_nature_emblem_1798368380554),
        WordHuntCategoryPack("hunt_m_marvel", "Fantasy", Icons.Rounded.AutoAwesome, "Marvels", Difficulty.INTERMEDIATE, "MARVEL",
            listOf("MARVEL", "REALM", "MARE", "LAME", "MALE", "MEAL", "RAVE", "REAL", "VALE", "VEAL", "ALE", "ARE", "ARM", "EAR", "ELM", "ERA", "RAM")),
        WordHuntCategoryPack("hunt_m_bright", "Mood", Icons.Rounded.WbSunny, "Radiance", Difficulty.INTERMEDIATE, "BRIGHT",
            listOf("BRIGHT", "BIRTH", "RIGHT", "GIRTH", "GRIT", "BRIT", "BIT", "BIG", "HIT", "RIB", "RIG")),
        WordHuntCategoryPack("hunt_m_orbit", "Space", Icons.Rounded.RocketLaunch, "Orbitals", Difficulty.INTERMEDIATE, "ORBITS",
            listOf("ORBITS", "ORBIT", "RIOTS", "SORT", "STIR", "TRIO", "BITS", "ORBS", "RIBS", "RIOT", "ROTS", "BIT", "ORB", "RIB", "ROT", "SIR", "SIT", "SOB"),
            emblemRes = R.drawable.img_cat_cosmos_emblem_1798368381084),
        WordHuntCategoryPack("hunt_m_artist", "Arts", Icons.Rounded.Palette, "Artistry", Difficulty.INTERMEDIATE, "ARTIST",
            listOf("ARTIST", "TRAITS", "START", "TRAIT", "STAIR", "ARTS", "RATS", "STAR", "STIR", "TARS", "AIR", "ART", "RAT", "SAT", "SIR", "SIT", "TAR")),

        // === EXPERT (7-8 letters, longer master puzzles) ===
        WordHuntCategoryPack("hunt_x_shona_shamwari", "Shona", Icons.Rounded.Translate, "Shamwari", Difficulty.EXPERT, "SHAMWARI",
            listOf("SHAMWARI", "AMAI", "HAMA", "HWAI", "MARA", "MARI", "MIRA", "RAMA", "RASA", "RIMA", "SAMA", "SARA", "ISA"),
            emblemRes = R.drawable.img_cat_shona_emblem_1798368380060, wordMeanings = shonaMeanings),
        WordHuntCategoryPack("hunt_x_shona_mubayiro", "Shona", Icons.Rounded.Translate, "Mubayiro", Difficulty.EXPERT, "MUBAYIRO",
            listOf("MUBAYIRO", "MBIRA", "AMBO", "BIRA", "BORA", "IMBA", "MARI", "MIRA", "MURA", "RIMA", "RUMA", "RUMO", "OMA", "UMA", "UYA"),
            emblemRes = R.drawable.img_cat_shona_emblem_1798368380060, wordMeanings = shonaMeanings),
        WordHuntCategoryPack("hunt_x_shona_masikati", "Shona", Icons.Rounded.Translate, "Masikati", Difficulty.EXPERT, "MASIKATI",
            listOf("MASIKATI", "AMAI", "SAMA", "TAMA", "ISA", "ITA"),
            emblemRes = R.drawable.img_cat_shona_emblem_1798368380060, wordMeanings = shonaMeanings),
        WordHuntCategoryPack("hunt_x_planets", "Space", Icons.Rounded.RocketLaunch, "Cosmos", Difficulty.EXPERT, "PLANETS",
            listOf("PLANETS", "PLANET", "PLANTS", "PLATES", "PLANES", "SLATE", "PLATE", "PLANE", "PLANT", "PASTE", "PETAL", "PANEL", "LEAST", "STALE", "STEAL", "SLANT", "SPELT", "LATE", "PALE", "SALE", "SALT", "SEAL", "SEAT", "STEP", "TALE", "TAPE", "NEAT", "NEST", "LANE", "LAST", "LEAN", "LEAP", "PANT", "PAST", "PEAT", "PEST", "PLAN", "SNAP", "SPAN", "ANT", "APE", "APT", "ATE", "LAP", "LET", "NAP", "NET", "PAN", "PAT", "PEA", "PEN", "PET", "SAT", "SEA", "SET", "SPA", "TAN", "TAP", "TEA", "TEN"),
            emblemRes = R.drawable.img_cat_cosmos_emblem_1798368381084),
        WordHuntCategoryPack("hunt_x_streams", "Ocean", Icons.Rounded.Waves, "Currents", Difficulty.EXPERT, "STREAMS",
            listOf("STREAMS", "STREAM", "MASTER", "SMART", "STEAM", "STARE", "SEAMS", "TEAMS", "TERMS", "MEATS", "MATES", "RATES", "ASTER", "ARMS", "ARTS", "EAST", "EATS", "MARE", "MARS", "MAST", "MATE", "MEAT", "RATE", "REST", "SAME", "SEAM", "SEAR", "SEAT", "STAR", "STEM", "TAME", "TEAM", "TEAR", "TERM", "TRAM", "ARE", "ARM", "ART", "ATE", "EAR", "EAT", "ERA", "MAT", "MET", "RAM", "RAT", "SAT", "SEA", "SET", "TAR", "TEA")),
        WordHuntCategoryPack("hunt_x_gardens", "Nature", Icons.Rounded.Eco, "Botanical", Difficulty.EXPERT, "GARDENS",
            listOf("GARDENS", "GARDEN", "DANGER", "GANDER", "RANGED", "GRADE", "GRAND", "RANGE", "SANER", "SNARE", "AGED", "DARE", "DARN", "DEAR", "DRAG", "EARN", "EARS", "GEAR", "NEAR", "NERD", "RAGE", "RANG", "READ", "SAGE", "SAND", "SANG", "SEAR", "SEND", "AGE", "AND", "ARE", "DEN", "EAR", "END", "ERA", "RAG", "RAN", "RED", "SAD", "SEA"),
            emblemRes = R.drawable.img_cat_nature_emblem_1798368380554),
        WordHuntCategoryPack("hunt_x_wonders", "Travel", Icons.Rounded.Explore, "Wonders", Difficulty.EXPERT, "WONDERS",
            listOf("WONDERS", "WONDER", "OWNERS", "DRONE", "OWNER", "ROWED", "SWORN", "WORDS", "DOWN", "DONE", "DOES", "NEWS", "NODE", "NOSE", "ONES", "ORES", "OWNS", "RODE", "ROSE", "ROWS", "SEND", "SNOW", "SORE", "WORD", "WORN", "DEN", "DEW", "END", "NEW", "NOD", "NOR", "NOW", "ODE", "ONE", "ORE", "OWE", "OWN", "RED", "ROD", "ROW", "SEW", "SON", "SOW", "WED", "WON")),
        WordHuntCategoryPack("hunt_x_sparkle", "Treasure", Icons.Rounded.Diamond, "Sparkle", Difficulty.EXPERT, "SPARKLE",
            listOf("SPARKLE", "SPARK", "SPEAK", "PEARL", "LARKS", "PARKS", "PARSE", "RAKES", "EARLS", "APES", "EARL", "LAKE", "LARK", "LEAK", "LEAP", "PALE", "PARK", "PEAR", "PEAS", "RAKE", "REAL", "SAKE", "SALE", "SEAL", "SEAR", "SLAP", "ALE", "APE", "ARE", "ARK", "ASK", "EAR", "ELK", "ERA", "LAP", "PAL", "PAR", "PEA", "RAP", "SAP", "SEA", "SPA")),
        WordHuntCategoryPack("hunt_x_harmony", "Music", Icons.Rounded.MusicNote, "Harmony", Difficulty.EXPERT, "HARMONY",
            listOf("HARMONY", "MAYOR", "MANOR", "ROMAN", "HARM", "HORN", "MANY", "MOAN", "NORM", "ROAM", "YARN", "ARM", "HAM", "HAY", "MAN", "MAR", "MAY", "NAY", "NOR", "OAR", "RAM", "RAN", "RAY", "YAM")),
        WordHuntCategoryPack("hunt_x_orbital", "Space", Icons.Rounded.RocketLaunch, "Orbital", Difficulty.EXPERT, "ORBITAL",
            listOf("ORBITAL", "ORBIT", "TRAIL", "TRIAL", "RATIO", "LABOR", "BOLT", "BOAT", "BLOT", "RAIL", "ROIL", "TAIL", "TOIL", "ORAL", "LIAR", "AIR", "ART", "BAT", "BIT", "LAB", "LIT", "LOT", "OAR", "OAT", "OIL", "ORB", "RAT", "RIB", "ROT", "TAB", "TAR"),
            emblemRes = R.drawable.img_cat_cosmos_emblem_1798368381084),
        WordHuntCategoryPack("hunt_x_castles", "Fantasy", Icons.Rounded.Castle, "Kingdom", Difficulty.EXPERT, "CASTLES",
            listOf("CASTLES", "CASTLE", "CLEATS", "SCALE", "SLATE", "STALE", "STEAL", "LEAST", "TALES", "SEATS", "CASE", "CAST", "CATS", "LACE", "LAST", "LATE", "LESS", "SALE", "SALT", "SEAL", "SEAT", "TALE", "ACT", "ALE", "ATE", "CAT", "EAT", "LET", "SAT", "SEA", "SET", "TEA")),
        WordHuntCategoryPack("hunt_x_chapter", "Wordcraft", Icons.Rounded.MenuBook, "Chapter", Difficulty.EXPERT, "CHAPTER",
            listOf("CHAPTER", "PATCH", "REACH", "TEACH", "HEART", "EARTH", "CHART", "CHEAP", "CHEAT", "CRATE", "REACT", "TRACE", "PART", "PATH", "PEAR", "CHAT", "ARCH", "EACH", "HEAT", "HEAR", "RATE", "TAPE", "TEAR", "TRAP", "ACE", "ACT", "APE", "APT", "ARC", "ARE", "ART", "CAP", "CAR", "CAT", "EAR", "EAT", "ERA", "HAT", "HER", "PAR", "PAT", "PEA", "PET", "RAP", "RAT", "TAP", "TAR", "TEA")),
        WordHuntCategoryPack("hunt_x_painter", "Arts", Icons.Rounded.Palette, "Painter", Difficulty.EXPERT, "PAINTER",
            listOf("PAINTER", "REPAINT", "PRINT", "PAINT", "TRAIN", "INERT", "IRATE", "PANE", "PANT", "PART", "PEAR", "PERT", "PIER", "PINT", "RAIN", "RANT", "RATE", "REAP", "RENT", "RIPE", "TAPE", "TEAR", "TIRE", "TRAP", "TRIP", "AIR", "ANT", "APE", "APT", "ARE", "ART", "EAR", "EAT", "ERA", "IRE", "NAP", "NET", "NIP", "PAN", "PAR", "PAT", "PEA", "PEN", "PET", "PIE", "PIN", "PIT", "RAN", "RAP", "RAT", "RIP", "TAN", "TAP", "TAR", "TEA", "TEN", "TIE", "TIN", "TIP")),
        WordHuntCategoryPack("hunt_x_captain", "Travel", Icons.Rounded.Explore, "Captain", Difficulty.EXPERT, "CAPTAIN",
            listOf("CAPTAIN", "PAINT", "PANIC", "ACTIN", "PANT", "PINT", "PITA", "PAIN", "PACT", "ACT", "ANT", "APT", "CAN", "CAP", "CAT", "NAP", "NIP", "PAN", "PAT", "PIN", "PIT", "TAN", "TAP", "TIN", "TIP")),
        WordHuntCategoryPack("hunt_x_teacher", "Wordcraft", Icons.Rounded.School, "Scholar", Difficulty.EXPERT, "TEACHER",
            listOf("TEACHER", "CHEATER", "RETEACH", "CREATE", "HEATER", "HEART", "EARTH", "CHEAT", "REACT", "TRACE", "TEACH", "REACH", "CHART", "THREE", "THERE", "TREE", "HERE", "HEAR", "HEAT", "EACH", "CARE", "CART", "RACE", "RATE", "TEAR", "ACE", "ACT", "ARC", "ARE", "ART", "CAR", "CAT", "EAR", "EAT", "ERA", "HAT", "HER", "RAT", "TAR", "TEA", "TEE"))
    )

    // Combined large offline dictionary for bonus word recognition
    val masterDictionary: Set<String> by lazy {
        val base = HashSet<String>(WordBank.validDictionarySet.size + 800)
        base.addAll(WordBank.validDictionarySet)
        base.addAll(WordBank.wordle5Words)
        base.addAll(WordBank.wordle6Words)
        base.addAll(WordBank.fastTypeWords)
        base.addAll(shonaMeanings.keys)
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
        categoryFilter: String? = null,
        allowedCategories: Set<String>? = null
    ): HuntLevelConfig {
        val stage = stageNumber.coerceIn(1, GameCatalog.STAGES_PER_GAME)
        val autoDiff = GameCatalog.difficultyForStage(stage)
        val scopedPacks = if (!allowedCategories.isNullOrEmpty()) {
            huntCategoryPacks.filter { it.category in allowedCategories }.ifEmpty { huntCategoryPacks }
        } else huntCategoryPacks
        val filtered = scopedPacks.filter { pack ->
            val diffMatch = pack.difficulty == autoDiff
            val catMatch = categoryFilter == null || pack.category.equals(categoryFilter, ignoreCase = true)
            diffMatch && catMatch
        }.ifEmpty {
            if (categoryFilter != null) {
                scopedPacks.filter { it.category.equals(categoryFilter, ignoreCase = true) }
            } else {
                emptyList()
            }
        }.ifEmpty {
            scopedPacks.filter { it.difficulty == autoDiff }
        }.ifEmpty { scopedPacks }

        val pack = filtered[(seed + stage).mod(filtered.size)]
        val upperLetters = pack.letters.uppercase()
        val isShonaPack = pack.category.equals("Shona", ignoreCase = true)

        // Keep Shona packs 100% pure Shona; English packs verify against masterDictionary
        val bonusDictionary = if (isShonaPack) shonaMeanings.keys else masterDictionary
        val verifiedAll = (pack.candidateWords + bonusDictionary)
            .asSequence()
            .map { it.uppercase().trim() }
            .filter { it.length in 3..upperLetters.length && canBuildFromLetters(it, upperLetters) }
            .distinct()
            .toList()

        val targetCount = when {
            stage <= 10 -> 4
            stage <= 25 -> 5
            stage <= 45 -> 6
            stage <= 65 -> 7
            stage <= 85 -> 8
            else -> 9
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

        val stageTier = GameCatalog.stageTierFor(stage)
        val tierLabel = "${upperLetters.length} Letters • ${stageTier.label}"

        return HuntLevelConfig(
            pack = pack,
            letters = upperLetters,
            targetWords = sortedTargets,
            bonusWords = bonusSet,
            tierLabel = tierLabel
        )
    }

    val huntCategories: List<String> by lazy {
        val raw = huntCategoryPacks.map { it.category }.distinct().sorted()
        // Surface Shona right at the front alongside Space & Nature for quick discovery
        val featured = listOf("Shona", "Nature", "Space").filter { it in raw }
        featured + raw.filter { it !in featured }
    }
}
