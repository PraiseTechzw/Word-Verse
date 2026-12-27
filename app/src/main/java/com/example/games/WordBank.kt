package com.example.games

import androidx.compose.ui.graphics.vector.ImageVector

data class QuizItem(
    val prompt: String,
    val subtitle: String = "",
    val answer: String,
    val options: List<String>,
    val hint: String = ""
)

data class FourPicsItem(
    val icons: List<Pair<ImageVector, String>>,
    val answer: String,
    val options: List<String>,
    val clue: String
)

data class MatchPairItem(
    val left: String,
    val right: String
)

data class ConnectionGroup(
    val title: String,
    val words: List<String>,
    val colorIndex: Int
)

data class MiniCrossword(
    val title: String,
    val size: Int,
    val grid: List<String>,
    val acrossClues: List<Pair<Int, String>>,
    val downClues: List<Pair<Int, String>>
)

data class HuntPack(
    val title: String,
    val letters: String,
    val validWords: List<String>
)

data class CipherItem(
    val plain: String,
    val hint: String,
    val shift: Int
)

data class SentencePack(
    val sentence: String,
    val storyWords: List<String>
)

data class WordSearchTheme(
    val title: String,
    val words: List<String>
)

data class LadderPack(
    val start: String,
    val goal: String,
    val steps: List<String>
)

object WordBank {
    // 140+ verified unique 5-letter target words
    val wordle5Words: List<String> = listOf(
        "SPARK", "LIGHT", "CROWN", "OCEAN", "BRAIN", "CLOUD", "STORM", "FLAME", "DREAM", "MAGIC",
        "QUEST", "SMILE", "BRAVE", "SWIFT", "HEART", "MUSIC", "RIVER", "PLANT", "STONE", "GLOBE",
        "TRAIN", "FRESH", "SMART", "HONEY", "ZEBRA", "PEARL", "TIGER", "GIANT", "FROST", "BLOOM",
        "CHESS", "GRAPE", "SOLAR", "FLUTE", "BEACH", "CRANE", "PRISM", "NOBLE", "VIVID", "ALPHA",
        "CEDAR", "DRIFT", "EMBER", "FOCUS", "GLIDE", "HAVEN", "IVORY", "JOKER", "LUNAR", "MAPLE",
        "NORTH", "OLIVE", "ORBIT", "PAINT", "PANEL", "PARTY", "PEACE", "PEACH", "PILOT", "PITCH",
        "PLANE", "PLATE", "POINT", "POWER", "PRESS", "PRIDE", "PRIME", "PRINT", "PRIZE", "PULSE",
        "QUEEN", "QUICK", "QUIET", "RADIO", "RANGE", "RAPID", "REACH", "ROBIN", "ROBOT", "ROYAL",
        "SCALE", "SCENE", "SCORE", "SCOUT", "SHADE", "SHAPE", "SHARE", "SHARK", "SHELL", "SHINE",
        "SHORE", "SHORT", "SIGHT", "SKILL", "SLEEP", "SLICE", "SMOKE", "SNAKE", "SOLID", "SOUND",
        "SOUTH", "SPACE", "SPEAK", "SPEED", "SPELL", "SPICE", "SPORT", "STAGE", "STAMP", "STAND",
        "START", "STATE", "STEAM", "STEEL", "STORE", "STORY", "STUDY", "STYLE", "SUGAR", "SWEET",
        "SWING", "TABLE", "TASTE", "TEACH", "THEME", "THINK", "TITLE", "TOAST", "TODAY", "TOKEN",
        "TOWER", "TRACE", "TRACK", "TRADE", "TRAIL", "TREAT", "TREND", "TRIAL", "TRICK", "TRUST",
        "TRUTH", "UNION", "UNITY", "VALUE", "VERSE", "VIDEO", "VISIT", "VOICE", "WATER", "WHALE"
    ).filter { it.length == 5 }.distinct()

    // 60 verified unique 6-letter target words (Expert mode)
    val wordle6Words: List<String> = listOf(
        "BRIGHT", "PLANET", "PUZZLE", "GOLDEN", "GARDEN", "CASTLE", "SILVER", "STREAM", "WINTER", "SPRING",
        "FOREST", "MARKET", "WONDER", "TRAVEL", "FRIEND", "ROCKET", "SPIRIT", "BRIDGE", "DRAGON", "HARBOR",
        "MEADOW", "ANCHOR", "BREEZE", "CANYON", "CANDLE", "CIRCLE", "CLOVER", "COBALT", "COMBAT", "COPPER",
        "CORNER", "COSMOS", "CREATE", "SUMMIT", "DESERT", "DOCTOR", "ENERGY", "FABRIC", "FLIGHT", "FLOWER",
        "FUTURE", "GALAXY", "GENTLE", "TIMBER", "GLOBAL", "IMPACT", "ISLAND", "JUNGLE", "KNIGHT", "LEGEND",
        "LETTER", "MAGNET", "MASTER", "MEMORY", "MIRROR", "MODERN", "NATURE", "NEBULA", "ORCHID", "ORIGIN",
        "PALACE", "PARADE", "PENCIL", "SUNSET", "POETRY", "PORTAL", "QUARTZ", "TEMPLE", "REASON", "REWARD"
    ).filter { it.length == 6 }.distinct()

    // Verified 5-letter & 6-letter ChiShona words for Wordle category toggle
    val shonaWordle5Words: List<String> = listOf(
        "MHORO", "MVURA", "SHIRI", "MOMBE", "SADZA", "NYIKA", "MBIRA", "NGOMA", "TSORO", "MAZWI",
        "MWANA", "MUNHU", "VANHU", "MHURI", "HWAI", "TSURO", "NYOKA", "MBIZI", "DANDA", "DZIVA",
        "MHEPO", "DOMBO", "SANGO", "NYAMA", "MUNYU", "MANGO", "NZIRA", "RWIZI", "NHASI", "USIKU",
        "TAURA", "NYORA", "TENDA", "MAOKO", "MUKAI", "RUDO"
    ).filter { it.length == 5 }.distinct()

    val shonaWordle6Words: List<String> = listOf(
        "SHUMBA", "NGWENA", "MWEDZI", "RUGARE", "TSAMBA", "DZIDZO", "KUFARA", "RUKOVA", "MUSIKA",
        "MUFARO", "SEKURU", "AMBUYA", "MBUDZI", "SHIZHA", "MUKAKA", "TAFURA", "RWENDO", "SHAMBA"
    ).filter { it.length == 6 }.distinct()

    val shonaScramblePool: List<Pair<String, String>> = listOf(
        "MHORO" to "Hello / Friendly greeting",
        "MVURA" to "Water or refreshing rain",
        "SADZA" to "Beloved staple maize meal",
        "SHUMBA" to "Lion, king of the savanna",
        "MWEDZI" to "Glowing moon or month",
        "MBIRA" to "Traditional thumb piano",
        "NGOMA" to "Rhythmic traditional drum",
        "RUGARE" to "Peace and calm comfort",
        "MUFARO" to "Pure joy and delight",
        "CHIKORO" to "School where you learn",
        "SHAMWARI" to "Loyal trusted friend",
        "MANGWANI" to "Bright morning greeting",
        "ZIMBABWE" to "Great house of stone",
        "RUVIMBO" to "Hope and steadfast trust",
        "CHOKWADI" to "Truth and honesty",
        "RUKOVA" to "Flowing country river",
        "MUTAMBO" to "Game or joyful festival",
        "TINOTENDA" to "We thank you warmly"
    )

    // 90 Scramble/Jumble/Spelling words (30 per difficulty)
    val scramblePool: Map<Difficulty, List<Pair<String, String>>> = mapOf(
        Difficulty.BEGINNER to listOf(
            "APPLE" to "Crisp orchard fruit",
            "CLOUD" to "Floats across blue skies",
            "RIVER" to "Flowing freshwater stream",
            "SMILE" to "Happy curve on your face",
            "PIANO" to "Instrument with keys",
            "BEACH" to "Sandy edge of the sea",
            "GREEN" to "Color of spring leaves",
            "CHAIR" to "Something you sit upon",
            "MUSIC" to "Melody and rhythm combined",
            "BRAVE" to "Courageous in hard moments",
            "BREAD" to "Baked golden daily loaf",
            "CANDY" to "Sweet sugary treat",
            "EARTH" to "Our blue ocean planet",
            "FLAME" to "Warm dancing fire glow",
            "GRAPE" to "Tiny purple vine fruit",
            "HEART" to "Beats inside your chest",
            "HOUSE" to "Cozy place you live",
            "LEMON" to "Sour bright yellow citrus",
            "LIGHT" to "Drives away darkness",
            "MAGIC" to "Wondrous illusion or charm",
            "PLANT" to "Grows roots and leaves",
            "QUEEN" to "Royal ruler with a crown",
            "SHELL" to "Curved treasure on the shore",
            "SPARK" to "Tiny flash of bright fire",
            "STONE" to "Smooth hard rock",
            "TABLE" to "Gather around for dinner",
            "TIGER" to "Striped jungle big cat",
            "TRAIN" to "Rides on iron tracks",
            "WATER" to "Essential clear drink",
            "WHALE" to "Largest ocean mammal"
        ),
        Difficulty.INTERMEDIATE to listOf(
            "LANTERN" to "Portable glowing lamp",
            "COMPASS" to "Finds magnetic north",
            "HARMONY" to "Pleasing musical blend",
            "ORCHARD" to "Grove of fruit trees",
            "JOURNEY" to "Long rewarding voyage",
            "CRYSTAL" to "Clear geometric mineral",
            "FEATHER" to "Light plume on a bird",
            "GALAXY" to "Billions of stars together",
            "VOLCANO" to "Mountain breathing lava",
            "DIAMOND" to "Hardest precious gemstone",
            "BALLOON" to "Floats high with helium",
            "BICYCLE" to "Two-wheeled pedal ride",
            "BLANKET" to "Warm cozy bed cover",
            "CAPTAIN" to "Leader of a ship",
            "CHAPTER" to "Section inside a novel",
            "CHIMNEY" to "Smoke rises through it",
            "CONCERT" to "Live musical performance",
            "CURTAIN" to "Hangs beside a window",
            "DOLPHIN" to "Playful clever sea mammal",
            "EMERALD" to "Deep green precious gem",
            "FESTIVAL" to "Joyful community celebration",
            "FOUNTAIN" to "Sprays arching water",
            "GIRAFFE" to "Tallest spotted mammal",
            "HARVEST" to "Gathering ripe crops",
            "KINGDOM" to "Land ruled by a monarch",
            "LIBRARY" to "Quiet house full of books",
            "MEADOWS" to "Sunny grassy open fields",
            "MYSTERY" to "Secret waiting to be solved",
            "PENGUIN" to "Tuxedo bird that swims",
            "RAINBOW" to "Seven-color arch after rain"
        ),
        Difficulty.EXPERT to listOf(
            "LABYRINTH" to "Intricate winding maze",
            "SYMPHONY" to "Grand orchestral composition",
            "CHRONICLE" to "Written record of events",
            "ELOQUENT" to "Fluent and persuasive speech",
            "RESILIENCE" to "Strength to bounce back",
            "HORIZON" to "Line where earth meets sky",
            "SCULPTURE" to "Art carved in stone",
            "METAPHOR" to "Poetic figure of speech",
            "SERENITY" to "Deep calm peacefulness",
            "QUANTUM" to "Smallest physics energy unit",
            "ALGORITHM" to "Step-by-step solving recipe",
            "AVALANCHE" to "Thundering mountain snowslide",
            "CARAVAN" to "Travelers crossing a desert",
            "CATALYST" to "Sparks rapid transformation",
            "CHAMELEON" to "Color-shifting lizard",
            "COLOSSAL" to "Monumentally massive size",
            "EPHEMERAL" to "Lasting only a short time",
            "DISCOVERY" to "Finding something brand new",
            "EQUILIBRIUM" to "Perfect steady balance",
            "EXQUISITE" to "Intensely delicate beauty",
            "GARGOYLE" to "Carved stone roof guardian",
            "HIEROGLYPH" to "Ancient picture writing",
            "ILLUSION" to "Trick played on your eyes",
            "MAGNETIC" to "Draws iron toward itself",
            "MARATHON" to "Endurance 26-mile race",
            "MOMENTUM" to "Force of moving mass",
            "NOSTALGIA" to "Warm longing for the past",
            "OBSERVATORY" to "Dome for stargazing",
            "PARADOX" to "Self-contradicting truth",
            "QUICKSAND" to "Wet shifting trap sand"
        )
    )

    // 45 Missing Letters / Hangman / Vowels words
    val missingWords: List<Pair<String, String>> = listOf(
        "SUNSHINE" to "Warm golden daylight",
        "RAINBOW" to "Seven-color arch after rain",
        "MYSTERY" to "A thrilling puzzle to solve",
        "JOURNEY" to "Travel from place to place",
        "LANTERN" to "Portable glowing lamp",
        "COMPASS" to "Points toward magnetic north",
        "VICTORY" to "Winning the grand match",
        "MELODY" to "Sweet sequence of notes",
        "TREASURE" to "Valuable hidden fortune",
        "HORIZON" to "Where sky meets ocean",
        "AVALANCHE" to "Rushing mountain snow",
        "ADVENTURE" to "Bold exciting expedition",
        "BOOKMARK" to "Saves your reading page",
        "BUTTERFLY" to "Painted winged pollinator",
        "CALENDAR" to "Tracks days and months",
        "CHAMPION" to "Tournament title holder",
        "COMET" to "Icy tail streaking through space",
        "DIAMOND" to "Sparkling carbon jewel",
        "DOLPHIN" to "Acrobatic ocean jumper",
        "ELEPHANT" to "Gentle giant with a trunk",
        "EXPLORER" to "Maps uncharted worlds",
        "FIREWORK" to "Night sky sparkle burst",
        "FOOTPRINT" to "Mark left in wet sand",
        "FOUNTAIN" to "Dancing plaza water jet",
        "FRIENDSHIP" to "Bond of loyal companions",
        "GLACIER" to "Slow-moving river of ice",
        "HARMONY" to "Balanced musical chords",
        "IMAGINE" to "Picture worlds in your mind",
        "ISLAND" to "Land ringed by water",
        "JEWELRY" to "Rings, crowns, and gems",
        "KEYBOARD" to "Rows of typing keys",
        "KINGDOM" to "Realm of towers and banners",
        "LIGHTHOUSE" to "Guides ships safely ashore",
        "MOUNTAIN" to "Tall rocky peak in clouds",
        "ORCHESTRA" to "Ensemble of instruments",
        "PARACHUTE" to "Slows a skydiver's drop",
        "PENGUIN" to "Flightless Antarctic swimmer",
        "PYRAMID" to "Ancient triangular tomb",
        "SANCTUARY" to "Safe peaceful haven",
        "SATELLITE" to "Orbits high above Earth",
        "STARLIGHT" to "Soft glow from far suns",
        "SYMPHONY" to "Multi-movement concert piece",
        "TELESCOPE" to "Magnifies distant planets",
        "WATERFALL" to "Cascading river drop",
        "WINDMILL" to "Spins sails in the breeze"
    )

    // 96 Fast Type / Race / Duel words
    val fastTypeWords: List<String> = listOf(
        "SPARK", "LIGHT", "CROWN", "BRAVE", "SWIFT", "CLOUD", "DREAM", "MAGIC", "QUEST", "OCEAN",
        "PLANET", "GARDEN", "PUZZLE", "SILVER", "GOLDEN", "BRIGHT", "BRIDGE", "FRIEND", "ROCKET", "WONDER",
        "HARMONY", "COMPASS", "LANTERN", "JOURNEY", "CRYSTAL", "VICTORY", "DIAMOND", "MELODY", "HORIZON", "EXPLORE",
        "GALAXY", "MYSTERY", "SUNSET", "MEADOW", "FOREST", "CASTLE", "DRAGON", "ANCHOR", "BREEZE", "CANYON",
        "PRISM", "NOBLE", "EMBER", "FOCUS", "GLIDE", "HAVEN", "IVORY", "LUNAR", "MAPLE", "OLIVE",
        "PEARL", "TIGER", "GIANT", "FROST", "BLOOM", "CHESS", "SOLAR", "FLUTE", "BEACH", "CRANE",
        "ORCHARD", "FEATHER", "VOLCANO", "LIBRARY", "KINGDOM", "PENGUIN", "RAINBOW", "EMERALD", "CAPTAIN", "HARVEST",
        "CONCERT", "DOLPHIN", "GIRAFFE", "BALLOON", "BICYCLE", "FOUNTAIN", "CHAMPION", "TREASURE", "STARLIGHT", "WATERFALL",
        "WINDMILL", "CALENDAR", "ISLAND", "COMET", "GLACIER", "PYRAMID", "IMAGINE", "QUANTUM", "SERENITY", "ELOQUENT",
        "SYMPHONY", "MOMENTUM", "PARADOX", "CHRONICLE", "METAPHOR", "DISCOVERY"
    ).distinct()

    // Large offline validation dictionary (1000+ words)
    val validDictionarySet: Set<String> = setOf(
        "ACT", "ADD", "AGE", "AID", "AIM", "AIR", "ANT", "APE", "ARC", "ARE", "ARM", "ART", "ASH", "ASK", "ATE",
        "BAD", "BAG", "BAR", "BAT", "BAY", "BED", "BEE", "BET", "BIG", "BIT", "BOW", "BOX", "BOY", "BUD", "BUG", "BUS", "BUY",
        "CAB", "CAN", "CAP", "CAR", "CAT", "COD", "COP", "COT", "COW", "CRY", "CUB", "CUP", "CUT",
        "DAY", "DEN", "DEW", "DIG", "DIM", "DOG", "DOT", "DRY", "DUE", "DUG", "EAR", "EAT", "EEL", "EGG", "ELF", "ELM", "END", "ERA", "EVE", "EYE",
        "FAN", "FAR", "FED", "FIG", "FIN", "FIR", "FIT", "FLY", "FOG", "FOX", "FRY", "FUN", "FUR",
        "GAP", "GAS", "GEM", "GET", "GOD", "GUM", "GUT", "GYM", "HAD", "HAM", "HAT", "HAY", "HEN", "HER", "HID", "HIP", "HIT", "HOP", "HOT", "HOW", "HUB", "HUG", "HUM", "HUT",
        "ICE", "ICY", "INK", "INN", "ION", "IVY", "JAM", "JAR", "JAW", "JET", "JOG", "JOY", "JUG",
        "KEY", "KID", "KIN", "KIT", "LAB", "LAD", "LAP", "LAW", "LAY", "LED", "LEG", "LET", "LID", "LIP", "LIT", "LOG", "LOT", "LOW",
        "MAD", "MAN", "MAP", "MAT", "MAY", "MEN", "MET", "MIX", "MOB", "MOP", "MUD", "MUG",
        "NAP", "NET", "NEW", "NOD", "NOR", "NOT", "NOW", "NUT", "OAK", "OAR", "OAT", "ODD", "OIL", "OLD", "ONE", "OPT", "ORB", "ORE", "OUT", "OWL", "OWN",
        "PAD", "PAN", "PAR", "PAT", "PAW", "PAY", "PEA", "PEN", "PEP", "PET", "PIE", "PIG", "PIN", "PIT", "POD", "POP", "POT", "PRO", "PUB", "PUN", "PUP", "PUT",
        "RAG", "RAM", "RAN", "RAP", "RAT", "RAW", "RAY", "RED", "RIB", "RID", "RIG", "RIM", "RIP", "ROB", "ROD", "ROT", "ROW", "RUB", "RUG", "RUN", "RYE",
        "SAD", "SAP", "SAT", "SAW", "SAY", "SEA", "SET", "SEW", "SHY", "SIP", "SIR", "SIT", "SIX", "SKI", "SKY", "SLY", "SOB", "SON", "SOW", "SOY", "SPA", "SPY", "SUB", "SUM", "SUN",
        "TAB", "TAG", "TAN", "TAP", "TAR", "TEA", "TEN", "TIE", "TIN", "TIP", "TOE", "TON", "TOP", "TOW", "TOY", "TRY", "TUB", "TUG", "TWO",
        "URN", "USE", "VAN", "VAT", "VET", "VIE", "VOW", "WAG", "WAR", "WAS", "WAX", "WAY", "WEB", "WED", "WET", "WHO", "WHY", "WIG", "WIN", "WIT", "WON", "WOO",
        "YAK", "YAM", "YAP", "YET", "YEW", "YIP", "YOU", "ZAP", "ZEN", "ZIP", "ZOO",
        "ABLE", "AREA", "BARK", "BARN", "BASE", "BEAR", "BEAT", "BELL", "BEST", "BIRD", "BLUE", "BOAT", "BOLD", "BONE", "BOOK", "BOOT", "BORN",
        "CAKE", "CALM", "CAMP", "CARD", "CARE", "CART", "CASE", "CAST", "CHAT", "CITY", "CLAY", "CLIP", "CLUB", "COAL", "COAT", "CODE", "COIN", "COLD", "COMB", "COOL", "COPE", "CORE", "CORN", "COST", "CRAB", "CREW", "CROP", "CUBE",
        "DARE", "DARK", "DART", "DASH", "DATA", "DATE", "DAWN", "DEAL", "DEAR", "DECK", "DEEP", "DEER", "DESK", "DIAL", "DICE", "DINE", "DOOR", "DOVE", "DRAW", "DROP", "DRUM", "DUCK", "DUST",
        "EACH", "EARN", "EAST", "EASY", "EDGE", "EDIT", "EPIC", "EVEN", "EVER", "FACE", "FACT", "FADE", "FAIR", "FALL", "FAME", "FARM", "FAST", "FATE", "FEAR", "FEEL", "FEET", "FILE", "FILL", "FILM", "FIND", "FINE", "FIRE", "FIRM", "FISH", "FIVE", "FLAG", "FLAT", "FLIP", "FLOW", "FOAM", "FOLD", "FOLK", "FOOD", "FOOT", "FORD", "FORK", "FORM", "FORT", "FOUR", "FREE", "FROG", "FROM", "FUEL", "FULL", "FUND",
        "GAME", "GATE", "GAVE", "GAZE", "GEAR", "GIFT", "GIRL", "GIVE", "GLAD", "GLOW", "GLUE", "GOAL", "GOAT", "GOLD", "GOLF", "GONE", "GOOD", "GRAY", "GRID", "GRIN", "GRIP", "GROW",
        "HAIR", "HALF", "HALL", "HAND", "HARD", "HARM", "HATE", "HAVE", "HEAD", "HEAL", "HEAP", "HEAR", "HEAT", "HELD", "HELP", "HERB", "HERO", "HIGH", "HIKE", "HILL", "HINT", "HIRE", "HOLD", "HOLE", "HOME", "HOPE", "HORN", "HOST", "HOUR", "HUGE", "HUNT", "HURT",
        "IDEA", "ICON", "IDLE", "INCH", "INFO", "INTO", "IRON", "ITEM", "JADE", "JAZZ", "JOIN", "JOKE", "JUMP", "JUNE", "JURY", "JUST",
        "KEEN", "KEEP", "KIND", "KING", "KITE", "KNEE", "KNEW", "KNOT", "KNOW", "LACE", "LAKE", "LAMP", "LAND", "LANE", "LAST", "LATE", "LAWN", "LEAD", "LEAF", "LEAN", "LEAP", "LEFT", "LEND", "LENS", "LIFT", "LIKE", "LIME", "LINE", "LINK", "LION", "LIST", "LIVE", "LOAD", "LOCK", "LONG", "LOOK", "LOOP", "LORD", "LOSE", "LOST", "LOUD", "LOVE", "LUCK",
        "MADE", "MAIL", "MAIN", "MAKE", "MALT", "MANY", "MARK", "MASK", "MATE", "MATH", "MAZE", "MEAL", "MEAN", "MEAT", "MEET", "MELT", "MENU", "MILD", "MILE", "MILK", "MILL", "MIND", "MINE", "MINT", "MISS", "MIST", "MODE", "MOOD", "MOON", "MORE", "MOSS", "MOST", "MOVE", "MUCH", "MUST", "MYTH",
        "NAME", "NAVY", "NEAR", "NEAT", "NECK", "NEED", "NEST", "NEWS", "NEXT", "NICE", "NINE", "NODE", "NOON", "NORM", "NOSE", "NOTE",
        "OATS", "ODDS", "ONCE", "ONLY", "OPEN", "ORAL", "ORCA", "OVEN", "OVER", "PACE", "PACK", "PAGE", "PAID", "PAIL", "PAIN", "PAIR", "PALE", "PALM", "PARK", "PART", "PASS", "PAST", "PATH", "PEAK", "PEAR", "PEEL", "PEER", "PETS", "PICK", "PIKE", "PILE", "PINE", "PINK", "PIPE", "PLAN", "PLAY", "PLOT", "PLUG", "PLUM", "POEM", "POET", "POLL", "POND", "POOL", "POOR", "PORT", "POSE", "POST", "POUR", "PRAY", "PURE", "PUSH",
        "QUIZ", "RACE", "RACK", "RAFT", "RAGE", "RAIL", "RAIN", "RAKE", "RANK", "RARE", "RATE", "READ", "REAL", "REEF", "RELY", "RENT", "REST", "RICE", "RICH", "RIDE", "RING", "RIPE", "RISE", "RISK", "ROAD", "ROAR", "ROCK", "ROLE", "ROLL", "ROOF", "ROOM", "ROOT", "ROPE", "ROSE", "RULE", "RUSH", "RUST",
        "SAFE", "SAGE", "SAID", "SAIL", "SALE", "SALT", "SAME", "SAND", "SAVE", "SCAN", "SEAL", "SEAT", "SEED", "SEEK", "SEEM", "SEEN", "SELF", "SELL", "SEND", "SENT", "SHED", "SHIP", "SHOE", "SHOP", "SHOT", "SHOW", "SHUT", "SIDE", "SIGN", "SILK", "SING", "SINK", "SITE", "SIZE", "SKIP", "SLAB", "SLAM", "SLIP", "SLOW", "SNAP", "SNOW", "SOAP", "SOAR", "SOCK", "SOFT", "SOIL", "SOLD", "SOLE", "SOME", "SONG", "SOON", "SORT", "SOUL", "SOUP", "SOUR", "SPAN", "SPIN", "SPOT", "STAR", "STAY", "STEM", "STEP", "STIR", "STOP", "SUIT", "SURE", "SWAN", "SWAP", "SWIM",
        "TACK", "TAIL", "TAKE", "TALE", "TALK", "TALL", "TAME", "TANK", "TAPE", "TASK", "TEAM", "TEAR", "TECH", "TELL", "TEND", "TENT", "TERM", "TEST", "TEXT", "THAN", "THAT", "THEM", "THEN", "THEY", "THIN", "THIS", "TIDE", "TIDY", "TILE", "TILL", "TILT", "TIME", "TINY", "TIRE", "TOAD", "TOLD", "TOLL", "TONE", "TOOK", "TOOL", "TOPS", "TORE", "TORN", "TOUR", "TOWN", "TRAP", "TRAY", "TREE", "TRIM", "TRIO", "TRIP", "TRUE", "TUBE", "TUNE", "TURN", "TWIN", "TYPE",
        "UNIT", "UPON", "USED", "USER", "VALE", "VANE", "VARY", "VASE", "VAST", "VEIL", "VEIN", "VENT", "VERB", "VERY", "VEST", "VIEW", "VINE", "VOID", "VOTE",
        "WADE", "WAIT", "WAKE", "WALK", "WALL", "WAND", "WANT", "WARD", "WARM", "WARN", "WASH", "WASP", "WAVE", "WEAK", "WEAR", "WEEK", "WEEP", "WELL", "WEST", "WHAT", "WHEN", "WHIM", "WHIP", "WIDE", "WIFE", "WILD", "WILL", "WIND", "WINE", "WING", "WINK", "WIRE", "WISE", "WISH", "WITH", "WOLF", "WOOD", "WOOL", "WORD", "WORE", "WORK", "WORM", "WORN", "WRAP",
        "YACHT", "YARD", "YARN", "YEAR", "YELL", "YOUR", "YULE", "ZERO", "ZEST", "ZONE", "ZOOM"
    ) + wordle5Words.toSet() + wordle6Words.toSet() + fastTypeWords.toSet()

    // Delegated expanded banks
    val definitionQuiz: List<QuizItem> get() = QuizBank.definitionQuiz
    val synonymQuiz: List<QuizItem> get() = QuizBank.synonymQuiz
    val antonymQuiz: List<QuizItem> get() = QuizBank.antonymQuiz
    val riddleQuiz: List<QuizItem> get() = QuizBank.riddleQuiz
    val sentenceQuiz: List<QuizItem> get() = QuizBank.sentenceQuiz
    val oddOneOutQuiz: List<QuizItem> get() = QuizBank.oddOneOutQuiz
    val rhymeQuiz: List<QuizItem> get() = QuizBank.rhymeQuiz
    val compoundQuiz: List<QuizItem> get() = QuizBank.compoundQuiz
    val pluralQuiz: List<QuizItem> get() = QuizBank.pluralQuiz
    val singularQuiz: List<QuizItem> get() = QuizBank.singularQuiz
    val phraseQuiz: List<QuizItem> get() = QuizBank.phraseQuiz
    val triviaQuiz: List<QuizItem> get() = QuizBank.triviaQuiz
    val fourPicsPool: List<FourPicsItem> get() = WordBankExtended.fourPicsPool
    val matchDefinitions: List<MatchPairItem> get() = WordBankExtended.matchDefinitions
    val matchSynonyms: List<MatchPairItem> get() = WordBankExtended.matchSynonyms
    val matchAntonyms: List<MatchPairItem> get() = WordBankExtended.matchAntonyms
    val connectionPuzzles: List<List<ConnectionGroup>> get() = WordBankExtended.connectionPuzzles
    val verifiedCrosswords: List<MiniCrossword> get() = WordBankExtended.verifiedCrosswords
    val huntPacks: List<HuntPack> get() = WordBankExtended.huntPacks
    val cipherItems: List<CipherItem> get() = WordBankExtended.cipherItems
    val sentencePacks: List<SentencePack> get() = WordBankExtended.sentencePacks
    val searchThemes: List<WordSearchTheme> get() = WordBankExtended.searchThemes
    val ladderPacks: List<LadderPack> get() = WordBankExtended.ladderPacks

    fun quizForKind(kind: String): List<QuizItem> = QuizBank.quizForKind(kind)
}
