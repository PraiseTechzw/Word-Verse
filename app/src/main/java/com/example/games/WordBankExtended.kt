package com.example.games

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*

object WordBankExtended {

    // 15 Four Pics One Word visual clue sets
    val fourPicsPool: List<FourPicsItem> = listOf(
        FourPicsItem(listOf(Icons.Rounded.WbSunny to "Sun", Icons.Rounded.BeachAccess to "Shade", Icons.Rounded.Waves to "Waves", Icons.Rounded.Sailing to "Sail"), "SUMMER", listOf("SUMMER", "WINTER", "FOREST", "OFFICE"), "Warmest season by the coast"),
        FourPicsItem(listOf(Icons.Rounded.MenuBook to "Book", Icons.Rounded.School to "Cap", Icons.Rounded.Edit to "Pen", Icons.Rounded.Science to "Lab"), "STUDY", listOf("STUDY", "SLEEP", "DRIVE", "COOK"), "Learning and reading together"),
        FourPicsItem(listOf(Icons.Rounded.MusicNote to "Note", Icons.Rounded.Piano to "Keys", Icons.Rounded.Headphones to "Audio", Icons.Rounded.GraphicEq to "Wave"), "MUSIC", listOf("MUSIC", "SPORT", "PAINT", "CHESS"), "Rhythm, melody, and sound"),
        FourPicsItem(listOf(Icons.Rounded.RocketLaunch to "Rocket", Icons.Rounded.Public to "Planet", Icons.Rounded.Star to "Star", Icons.Rounded.DarkMode to "Moon"), "SPACE", listOf("SPACE", "OCEAN", "DESERT", "CITY"), "Beyond Earth's atmosphere"),
        FourPicsItem(listOf(Icons.Rounded.Terrain to "Peak", Icons.Rounded.Forest to "Trees", Icons.Rounded.Hiking to "Trail", Icons.Rounded.Cabin to "Cabin"), "NATURE", listOf("NATURE", "ARCADE", "MUSEUM", "HARBOR"), "Wild outdoor landscapes"),
        FourPicsItem(listOf(Icons.Rounded.Flight to "Jet", Icons.Rounded.Luggage to "Bag", Icons.Rounded.Map to "Map", Icons.Rounded.CameraAlt to "Photo"), "TRAVEL", listOf("TRAVEL", "STUDY", "BAKE", "SWIM"), "Exploring new destinations"),
        FourPicsItem(listOf(Icons.Rounded.LocalCafe to "Mug", Icons.Rounded.BakeryDining to "Roll", Icons.Rounded.Alarm to "Wake", Icons.Rounded.WbTwilight to "Dawn"), "MORNING", listOf("MORNING", "MIDNIGHT", "STORM", "AUTUMN"), "Start of a bright new day"),
        FourPicsItem(listOf(Icons.Rounded.AcUnit to "Snow", Icons.Rounded.Fireplace to "Fire", Icons.Rounded.Checkroom to "Coat", Icons.Rounded.HotTub to "Warm"), "WINTER", listOf("WINTER", "SPRING", "DESERT", "JUNGLE"), "Chilly snowy season"),
        FourPicsItem(listOf(Icons.Rounded.Brush to "Brush", Icons.Rounded.Palette to "Paint", Icons.Rounded.ColorLens to "Color", Icons.Rounded.Draw to "Sketch"), "ARTIST", listOf("ARTIST", "PILOT", "CHEF", "DRIVER"), "Creates paintings and drawings"),
        FourPicsItem(listOf(Icons.Rounded.SportsSoccer to "Ball", Icons.Rounded.EmojiEvents to "Cup", Icons.Rounded.Timer to "Clock", Icons.Rounded.Stadium to "Arena"), "SPORTS", listOf("SPORTS", "POETRY", "BAKING", "CODING"), "Athletic games and trophies"),
        FourPicsItem(listOf(Icons.Rounded.Bolt to "Bolt", Icons.Rounded.Thunderstorm to "Cloud", Icons.Rounded.WaterDrop to "Rain", Icons.Rounded.Air to "Wind"), "STORM", listOf("STORM", "DROUGHT", "SUNSET", "MEADOW"), "Dramatic roaring weather"),
        FourPicsItem(listOf(Icons.Rounded.Diamond to "Gem", Icons.Rounded.Castle to "Keep", Icons.Rounded.Key to "Key", Icons.Rounded.Map to "Scroll"), "QUEST", listOf("QUEST", "LUNCH", "CLEAN", "NAP"), "Epic hunt for treasure"),
        FourPicsItem(listOf(Icons.Rounded.Restaurant to "Plate", Icons.Rounded.LocalPizza to "Slice", Icons.Rounded.Cake to "Cake", Icons.Rounded.Cookie to "Treat"), "DINNER", listOf("DINNER", "TRAFFIC", "CLIMB", "FROST"), "Delicious evening feast"),
        FourPicsItem(listOf(Icons.Rounded.Laptop to "Code", Icons.Rounded.Memory to "Chip", Icons.Rounded.Wifi to "Link", Icons.Rounded.SmartToy to "Bot"), "TECH", listOf("TECH", "WOOD", "SILK", "SAND"), "Digital modern hardware"),
        FourPicsItem(listOf(Icons.Rounded.LocalFlorist to "Bloom", Icons.Rounded.Yard to "Leaf", Icons.Rounded.Water to "Dew", Icons.Rounded.Park to "Park"), "GARDEN", listOf("GARDEN", "PRISON", "SUBWAY", "ATTIC"), "Blossoming green outdoor space")
    )

    // 24 Definitions, 24 Synonyms, 24 Antonyms (72 match pairs!)
    val matchDefinitions: List<MatchPairItem> = listOf(
        MatchPairItem("SWIFT", "Very fast"), MatchPairItem("VIVID", "Bright & sharp"),
        MatchPairItem("CALM", "Peaceful"), MatchPairItem("BRAVE", "Courageous"),
        MatchPairItem("KEEN", "Eager & sharp"), MatchPairItem("LUCID", "Crystal clear"),
        MatchPairItem("NOBLE", "High-minded"), MatchPairItem("AGILE", "Quick & nimble"),
        MatchPairItem("SERENE", "Tranquil"), MatchPairItem("CANDID", "Open & honest"),
        MatchPairItem("THRIVE", "Grow strong"), MatchPairItem("VALIANT", "Heroic"),
        MatchPairItem("VAST", "Immense"), MatchPairItem("TIMID", "Shy & fearful"),
        MatchPairItem("APT", "Well-suited"), MatchPairItem("GRIT", "Determination"),
        MatchPairItem("BLISS", "Pure joy"), MatchPairItem("QUEST", "Long search"),
        MatchPairItem("MIRTH", "Cheerfulness"), MatchPairItem("CREST", "Highest top"),
        MatchPairItem("EPOCH", "Era in time"), MatchPairItem("ZEST", "Great energy"),
        MatchPairItem("HAVEN", "Safe harbor"), MatchPairItem("AURA", "Subtle glow")
    )

    val matchSynonyms: List<MatchPairItem> = listOf(
        MatchPairItem("HAPPY", "JOYFUL"), MatchPairItem("SMALL", "TINY"),
        MatchPairItem("BEGIN", "START"), MatchPairItem("SMART", "CLEVER"),
        MatchPairItem("QUIET", "SILENT"), MatchPairItem("FAST", "RAPID"),
        MatchPairItem("LARGE", "HUGE"), MatchPairItem("BRIGHT", "SHINY"),
        MatchPairItem("CALM", "PLACID"), MatchPairItem("BRAVE", "BOLD"),
        MatchPairItem("OLD", "ANCIENT"), MatchPairItem("RICH", "WEALTHY"),
        MatchPairItem("KIND", "GENTLE"), MatchPairItem("RARE", "SCARCE"),
        MatchPairItem("HELP", "ASSIST"), MatchPairItem("BUILD", "CREATE"),
        MatchPairItem("WATCH", "OBSERVE"), MatchPairItem("SPEAK", "UTTER"),
        MatchPairItem("QUICK", "NIMBLE"), MatchPairItem("STRONG", "MIGHTY"),
        MatchPairItem("FUNNY", "AMUSING"), MatchPairItem("WISE", "SAGACIOUS"),
        MatchPairItem("NEAR", "CLOSE"), MatchPairItem("FIX", "MEND")
    )

    val matchAntonyms: List<MatchPairItem> = listOf(
        MatchPairItem("LIGHT", "DARK"), MatchPairItem("EARLY", "LATE"),
        MatchPairItem("EXPAND", "SHRINK"), MatchPairItem("BRAVE", "TIMID"),
        MatchPairItem("STRONG", "WEAK"), MatchPairItem("OPEN", "CLOSE"),
        MatchPairItem("HAPPY", "SAD"), MatchPairItem("FAST", "SLOW"),
        MatchPairItem("HIGH", "LOW"), MatchPairItem("HOT", "COLD"),
        MatchPairItem("WIN", "LOSE"), MatchPairItem("RISE", "FALL"),
        MatchPairItem("PUSH", "PULL"), MatchPairItem("SOFT", "HARD"),
        MatchPairItem("DEEP", "SHALLOW"), MatchPairItem("FULL", "EMPTY"),
        MatchPairItem("TRUE", "FALSE"), MatchPairItem("CLEAR", "CLOUDY"),
        MatchPairItem("ALIVE", "DORMANT"), MatchPairItem("CALM", "STORMY"),
        MatchPairItem("FIRST", "LAST"), MatchPairItem("BOLD", "SHY"),
        MatchPairItem("SWEET", "BITTER"), MatchPairItem("BUY", "SELL")
    )

    // 10 complete 16-word Word Connections puzzles (40 hidden categories!)
    val connectionPuzzles: List<List<ConnectionGroup>> = listOf(
        listOf(
            ConnectionGroup("CELESTIAL BODIES", listOf("COMET", "PLANET", "METEOR", "NEBULA"), 0),
            ConnectionGroup("MUSICAL TERMS", listOf("TEMPO", "CHORD", "SONATA", "OCTAVE"), 1),
            ConnectionGroup("WEATHER WORDS", listOf("BREEZE", "THUNDER", "FROST", "DRIZZLE"), 2),
            ConnectionGroup("BOOK PARTS", listOf("SPINE", "INDEX", "PREFACE", "CHAPTER"), 3)
        ),
        listOf(
            ConnectionGroup("CITRUS FRUITS", listOf("LEMON", "LIME", "ORANGE", "POMELO"), 0),
            ConnectionGroup("BOARD GAMES", listOf("CHESS", "CHECKERS", "BOGGLE", "SCRABBLE"), 1),
            ConnectionGroup("TIME UNITS", listOf("DECADE", "SECOND", "CENTURY", "MINUTE"), 2),
            ConnectionGroup("OCEAN LIFE", listOf("CORAL", "DOLPHIN", "TURTLE", "ANCHOVY"), 3)
        ),
        listOf(
            ConnectionGroup("GEMSTONES", listOf("RUBY", "OPAL", "TOPAZ", "EMERALD"), 0),
            ConnectionGroup("POETRY FORMS", listOf("HAIKU", "SONNET", "BALLAD", "ODE"), 1),
            ConnectionGroup("DANCE STYLES", listOf("WALTZ", "SALSA", "TANGO", "POLKA"), 2),
            ConnectionGroup("TREES", listOf("CEDAR", "MAPLE", "WILLOW", "BIRCH"), 3)
        ),
        listOf(
            ConnectionGroup("COLORS OF BLUE", listOf("COBALT", "INDIGO", "NAVY", "CYAN"), 0),
            ConnectionGroup("KITCHEN TOOLS", listOf("WHISK", "LADLE", "GRATER", "TONGS"), 1),
            ConnectionGroup("BIRD SPECIES", listOf("FALCON", "ROBIN", "TOUCAN", "FINCH"), 2),
            ConnectionGroup("CARD SUITS", listOf("SPADE", "HEART", "CLUB", "DIAMOND"), 3)
        ),
        listOf(
            ConnectionGroup("PALINDROMES", listOf("LEVEL", "RADAR", "KAYAK", "CIVIC"), 0),
            ConnectionGroup("METALS", listOf("COPPER", "SILVER", "BRONZE", "NICKEL"), 1),
            ConnectionGroup("SHAPES", listOf("PRISM", "SPHERE", "CUBE", "CONE"), 2),
            ConnectionGroup("CONTINENTS", listOf("ASIA", "AFRICA", "EUROPE", "OCEANIA"), 3)
        ),
        listOf(
            ConnectionGroup("KEYBOARD KEYS", listOf("SHIFT", "ENTER", "SPACE", "TAB"), 0),
            ConnectionGroup("CAMPING GEAR", listOf("TENT", "TORCH", "ROPE", "CANTEEN"), 1),
            ConnectionGroup("SEASONS", listOf("SPRING", "SUMMER", "AUTUMN", "WINTER"), 2),
            ConnectionGroup("FABRICS", listOf("SILK", "LINEN", "VELVET", "COTTON"), 3)
        ),
        listOf(
            ConnectionGroup("SPICES", listOf("SAFFRON", "CUMIN", "PEPPER", "THYME"), 0),
            ConnectionGroup("STRING INSTRUMENTS", listOf("VIOLIN", "CELLO", "HARP", "BANJO"), 1),
            ConnectionGroup("LANDFORMS", listOf("CANYON", "DELTA", "VALLEY", "RIDGE"), 2),
            ConnectionGroup("OFFICE SUPPLIES", listOf("STAPLE", "FOLDER", "MARKER", "CLIP"), 3)
        ),
        listOf(
            ConnectionGroup("MYTHICAL BEASTS", listOf("DRAGON", "GRIFFIN", "HYDRA", "PHOENIX"), 0),
            ConnectionGroup("PLANETS", listOf("MARS", "VENUS", "SATURN", "JUPITER"), 1),
            ConnectionGroup("FASTENED WITH", listOf("ZIPPER", "BUTTON", "BUCKLE", "LATCH"), 2),
            ConnectionGroup("PASTA TYPES", listOf("PENNE", "FUSILLI", "RAVIOLI", "ORZO"), 3)
        ),
        listOf(
            ConnectionGroup("SPORTS ARENAS", listOf("COURT", "RINK", "PITCH", "TRACK"), 0),
            ConnectionGroup("LITERARY GENRES", listOf("FANTASY", "MYSTERY", "DRAMA", "SCI-FI"), 1),
            ConnectionGroup("FLOWERS", listOf("ORCHID", "TULIP", "DAISY", "LILY"), 2),
            ConnectionGroup("BOAT PARTS", listOf("MAST", "KEEL", "BOW", "STERN"), 3)
        ),
        listOf(
            ConnectionGroup("EMOTIONS", listOf("BLISS", "AWE", "PRIDE", "MIRTH"), 0),
            ConnectionGroup("MATH TERMS", listOf("PRIME", "ANGLE", "RATIO", "GRAPH"), 1),
            ConnectionGroup("COFFEE ORDERS", listOf("LATTE", "MOCHA", "ESPRESSO", "BREW"), 2),
            ConnectionGroup("NIGHT SKY", listOf("LUNAR", "STAR", "ORBIT", "ECLIPSE"), 3)
        ),
        listOf(
            ConnectionGroup("SHONA ANIMALS (MHUKA)", listOf("SHUMBA", "NZOU", "NGWENA", "MBIZI"), 0),
            ConnectionGroup("SHONA FAMILY (MHURI)", listOf("BABA", "AMAI", "SEKURU", "AMBUYA"), 1),
            ConnectionGroup("SHONA FOOD (ZVOKUDYA)", listOf("SADZA", "CHIBAGE", "MUKAKA", "MURIWO"), 2),
            ConnectionGroup("SHONA NATURE (NYIKA)", listOf("GOMO", "MVURA", "ZUVA", "MWEDZI"), 3)
        )
    )

    // 10 Mathematically verified 4x4 word-square / mini-crosswords (every row & column is a real word!)
    val verifiedCrosswords: List<MiniCrossword> = listOf(
        MiniCrossword(
            title = "Stage 1 • Sunlit 4×4",
            size = 4,
            grid = listOf("CARD", "AREA", "REAR", "DART"),
            acrossClues = listOf(1 to "Greeting slip (4)", 2 to "Surface space (4)", 3 to "Back side (4)", 4 to "Thrown arrow (4)"),
            downClues = listOf(1 to "Greeting slip (4)", 2 to "Surface space (4)", 3 to "Back side (4)", 4 to "Thrown arrow (4)")
        ),
        MiniCrossword(
            title = "Stage 2 • Care Square",
            size = 4,
            grid = listOf("CARE", "AREA", "REAR", "EARS"),
            acrossClues = listOf(1 to "Show kindness or concern (4)", 2 to "Surface space (4)", 3 to "Back side (4)", 4 to "Hearing organs (4)"),
            downClues = listOf(1 to "Show kindness or concern (4)", 2 to "Surface space (4)", 3 to "Back side (4)", 4 to "Hearing organs (4)")
        ),
        MiniCrossword(
            title = "Stage 3 • Ball Square",
            size = 4,
            grid = listOf("BALL", "AREA", "LEAD", "LADY"),
            acrossClues = listOf(1 to "Round bouncy toy (4)", 2 to "Zone or region (4)", 3 to "Guide in front (4)", 4 to "Polite noblewoman (4)"),
            downClues = listOf(1 to "Round bouncy toy (4)", 2 to "Zone or region (4)", 3 to "Guide in front (4)", 4 to "Polite noblewoman (4)")
        ),
        MiniCrossword(
            title = "Stage 4 • Heart Square",
            size = 4,
            grid = listOf("STAR", "TIME", "AMEN", "RENT"),
            acrossClues = listOf(1 to "Twinkling sky dot (4)", 2 to "Ticking hours (4)", 3 to "Closing word (4)", 4 to "Monthly lease fee (4)"),
            downClues = listOf(1 to "Twinkling sky dot (4)", 2 to "Ticking hours (4)", 3 to "Closing word (4)", 4 to "Monthly lease fee (4)")
        ),
        MiniCrossword(
            title = "Stage 5 • Glow Square",
            size = 4,
            grid = listOf("GLOW", "LOVE", "OVEN", "WENT"),
            acrossClues = listOf(1 to "Soft warm shine (4)", 2 to "Deep affection (4)", 3 to "Baking chamber (4)", 4 to "Past tense of go (4)"),
            downClues = listOf(1 to "Soft warm shine (4)", 2 to "Deep affection (4)", 3 to "Baking chamber (4)", 4 to "Past tense of go (4)")
        ),
        MiniCrossword(
            title = "Stage 6 • East Square",
            size = 4,
            grid = listOf("EAST", "AREA", "SEAT", "TATS"),
            acrossClues = listOf(1 to "Direction of sunrise (4)", 2 to "Floor space (4)", 3 to "Chair or spot (4)", 4 to "Short for ink art (4)"),
            downClues = listOf(1 to "Direction of sunrise (4)", 2 to "Floor space (4)", 3 to "Chair or spot (4)", 4 to "Short for ink art (4)")
        ),
        MiniCrossword(
            title = "Stage 7 • Life Square",
            size = 4,
            grid = listOf("LIFE", "IDEA", "FEAR", "EARS"),
            acrossClues = listOf(1 to "Living existence (4)", 2 to "Bright thought (4)", 3 to "Scary feeling (4)", 4 to "Hearing organs (4)"),
            downClues = listOf(1 to "Living existence (4)", 2 to "Bright thought (4)", 3 to "Scary feeling (4)", 4 to "Hearing organs (4)")
        ),
        MiniCrossword(
            title = "Stage 8 • Play Square",
            size = 4,
            grid = listOf("STEP", "TIDE", "EDEN", "PENS"),
            acrossClues = listOf(1 to "One stair or stride (4)", 2 to "Ocean wave rise (4)", 3 to "Mythical garden (4)", 4 to "Writing tools (4)"),
            downClues = listOf(1 to "One stair or stride (4)", 2 to "Ocean wave rise (4)", 3 to "Mythical garden (4)", 4 to "Writing tools (4)")
        ),
        MiniCrossword(
            title = "Stage 9 • Calm Square",
            size = 4,
            grid = listOf("CALM", "AREA", "LEAP", "MAPS"),
            acrossClues = listOf(1 to "Still and peaceful (4)", 2 to "Region or space (4)", 3 to "Bold jump forward (4)", 4 to "Folded route guides (4)"),
            downClues = listOf(1 to "Still and peaceful (4)", 2 to "Region or space (4)", 3 to "Bold jump forward (4)", 4 to "Folded route guides (4)")
        ),
        MiniCrossword(
            title = "Stage 10 • Hero Square",
            size = 4,
            grid = listOf("PART", "AREA", "REAR", "TARS"),
            acrossClues = listOf(1 to "Piece or role (4)", 2 to "Open zone (4)", 3 to "Behind side (4)", 4 to "Paving black liquids (4)"),
            downClues = listOf(1 to "Piece or role (4)", 2 to "Open zone (4)", 3 to "Behind side (4)", 4 to "Paving black liquids (4)")
        )
    )

    // 12 Rich 7-letter Word Hunt / Builder / Boggle packs
    val huntPacks: List<HuntPack> = listOf(
        HuntPack("Planet Letters", "PLANETS", listOf("PLANET", "PLANETS", "PLANTS", "PLATES", "PLANES", "SLATE", "PLATE", "PLANE", "PLANT", "PASTE", "PETAL", "PANEL", "LEAST", "STALE", "STEAL", "SLANT", "LATE", "PALE", "SALE", "SALT", "SEAL", "SEAT", "STEP", "TALE", "TAPE", "NEAT", "NEST", "LANE", "LAST", "LEAN", "LEAP", "PANT", "PAST", "PEAT", "PEST", "PLAN", "SNAP", "SPAN", "ANT", "APE", "APT", "ATE", "LAP", "LET", "NAP", "NET", "PAN", "PAT", "PEA", "PEN", "PET", "SAT", "SEA", "SET", "SPA", "TAN", "TAP", "TEA", "TEN")),
        HuntPack("Stream Letters", "STREAMS", listOf("STREAM", "STREAMS", "MASTER", "SMART", "STEAM", "STARE", "SEAMS", "TEAMS", "TERMS", "MEATS", "MATES", "RATES", "ASTER", "ARMS", "ARTS", "EAST", "EATS", "MARE", "MARS", "MAST", "MATE", "MEAT", "MESS", "RATE", "REST", "SAME", "SEAM", "SEAR", "SEAT", "SETS", "STAR", "STEM", "TAME", "TEAM", "TEAR", "TERM", "TRAM", "ARE", "ARM", "ART", "ATE", "EAR", "EAT", "ERA", "MAT", "MET", "RAM", "RAT", "SAT", "SEA", "SET", "TAR", "TEA")),
        HuntPack("Garden Letters", "GARDENS", listOf("GARDEN", "GARDENS", "DANGER", "GANDER", "RANGED", "GRADE", "GRAND", "RANGE", "SANER", "SNARE", "AGED", "DARE", "DARN", "DEAR", "DRAG", "EARN", "EARS", "GEAR", "NEAR", "NERD", "RAGE", "RANG", "READ", "SAGE", "SAND", "SANG", "SEAR", "SEND", "AGE", "AND", "ARE", "DEN", "EAR", "END", "ERA", "RAG", "RAN", "RED", "SAD", "SEA")),
        HuntPack("Bright Letters", "BRIGHTS", listOf("BRIGHT", "BRIGHTS", "BIRTHS", "RIGHTS", "SHIRT", "SIGHT", "BIRTH", "RIGHT", "GIRTH", "GRIT", "GRITS", "THIS", "STIR", "BRIT", "BIT", "BIG", "HIT", "RIB", "RIG", "SIR", "SIT", "HIS")),
        HuntPack("Silver Letters", "SILVERS", listOf("SILVER", "SILVERS", "SLIVER", "LIVES", "RISE", "RISES", "EVIL", "LIES", "VEIL", "LIVE", "SIR", "LIE", "IRE", "VIE", "REV")),
        HuntPack("Castle Letters", "CASTLES", listOf("CASTLE", "CASTLES", "CLEATS", "SCALE", "SLATE", "STALE", "STEAL", "LEAST", "TALES", "SEATS", "CASE", "CAST", "CATS", "LACE", "LAST", "LATE", "LESS", "SALE", "SALT", "SEAL", "SEAT", "TALE", "ACT", "ALE", "ATE", "CAT", "EAT", "LET", "SAT", "SEA", "SET", "TEA")),
        HuntPack("Forest Letters", "FORESTS", listOf("FOREST", "FORESTS", "FOSTER", "SOFTER", "STORE", "STORES", "FORTS", "FROST", "RESTS", "ROSES", "SORTS", "FORT", "REST", "ROSE", "SOFT", "SORE", "SORT", "TORE", "TOSS", "FOR", "ORE", "ROT", "SET", "TOE")),
        HuntPack("Orbits Letters", "ORBITAL", listOf("ORBITAL", "ORBIT", "TRAIL", "TRIAL", "RATIO", "LABOR", "BOLT", "BOAT", "BLOT", "RAIL", "ROIL", "TAIL", "TOIL", "ORAL", "LIAR", "AIR", "ART", "BAT", "BIT", "LAB", "LIT", "LOT", "OAR", "OAT", "OIL", "ORB", "RAT", "RIB", "ROT", "TAB", "TAR")),
        HuntPack("Marvel Letters", "MARVELS", listOf("MARVEL", "MARVELS", "MARE", "MARES", "REALM", "SLAVE", "SAVER", "LAMES", "MEALS", "RAVES", "ARMS", "EARS", "LAME", "MALE", "MARS", "MEAL", "RAVE", "REAL", "SALE", "SAME", "SAVE", "SEAL", "SLAM", "VASE", "ALE", "ARE", "ARM", "EAR", "ELM", "ERA", "RAM", "SEA")),
        HuntPack("Wonder Letters", "WONDERS", listOf("WONDER", "WONDERS", "OWNERS", "DOWN", "DONE", "DOES", "DRONE", "OWNER", "ROWED", "SWORN", "WORDS", "NEWS", "NODE", "NOSE", "ONES", "ORES", "OWNS", "RODE", "ROSE", "ROWS", "SEND", "SNOW", "SORE", "WORD", "WORN", "DEN", "DEW", "END", "NEW", "NOD", "NOR", "NOW", "ODE", "ONE", "ORE", "OWE", "OWN", "RED", "ROD", "ROW", "SEW", "SON", "SOW", "WED", "WON")),
        HuntPack("Sparkle Set", "SPARKLE", listOf("SPARKLE", "SPARK", "SPEAK", "PEARL", "LARKS", "PARKS", "PARSE", "RAKES", "EARLS", "APES", "EARL", "LAKE", "LARK", "LEAK", "LEAP", "PALE", "PARK", "PEAR", "PEAS", "RAKE", "REAL", "SAKE", "SALE", "SEAL", "SEAR", "SLAP", "ALE", "APE", "ARE", "ARK", "ASK", "EAR", "ELK", "ERA", "LAP", "LEA", "PAL", "PAR", "PEA", "RAP", "SAP", "SEA", "SPA")),
        HuntPack("Harmony Set", "HARMONY", listOf("HARMONY", "MAYOR", "MANOR", "ROMAN", "HORNY", "HARM", "HORN", "MANY", "MOAN", "NORM", "ROAM", "YARN", "ARM", "HAM", "HAY", "MAN", "MAR", "MAY", "NAY", "NOR", "OAR", "RAM", "RAN", "RAY", "YAM"))
    )

    // 20 Secret Cipher / Hidden Message words
    val cipherItems: List<CipherItem> = listOf(
        CipherItem("KNOWLEDGE", "Power gained through learning", 3),
        CipherItem("ADVENTURE", "An exciting bold journey", 2),
        CipherItem("TREASURE", "Hidden chest of gold", 4),
        CipherItem("DISCOVER", "Find something for the first time", 3),
        CipherItem("STARLIGHT", "Soft glow from distant suns", 5),
        CipherItem("WORDVERSE", "The ultimate 2027 word collection", 2),
        CipherItem("COURAGE", "Strength in facing fear", 3),
        CipherItem("CHAMPION", "Winner of the grand arena", 2),
        CipherItem("KINGDOM", "Realm ruled with wisdom", 4),
        CipherItem("HORIZON", "Line where sky meets earth", 1),
        CipherItem("MYSTERY", "Puzzle waiting to unfold", 3),
        CipherItem("HARMONY", "Perfect musical agreement", 2),
        CipherItem("VICTORY", "Joyous triumph over rivals", 5),
        CipherItem("LANTERN", "Warm guide in the dark", 1),
        CipherItem("COMPASS", "Always points to north", 3),
        CipherItem("CRYSTAL", "Sparkling geometric stone", 2),
        CipherItem("MELODY", "Sweet flowing tune", 4),
        CipherItem("GALAXY", "Swirling city of stars", 1),
        CipherItem("RAINBOW", "Arc of seven sky colors", 3),
        CipherItem("RESILIENT", "Bounces back stronger", 2)
    )

    // 15 Sentence & AI Word Story Packs
    val sentencePacks: List<SentencePack> = listOf(
        SentencePack("Bright minds turn daily puzzles into lifelong joy", listOf("LANTERN", "WHISPER", "JOURNEY")),
        SentencePack("Every hidden clue guides a brave explorer forward", listOf("COMPASS", "MEADOW", "SPARK")),
        SentencePack("Great stories blend sharp words with vivid wonder", listOf("GALAXY", "MELODY", "CROWN")),
        SentencePack("Steady practice builds a mighty vocabulary over time", listOf("HARBOR", "SILVER", "PUZZLE")),
        SentencePack("Golden sunrise painted calm waves across the quiet bay", listOf("HORIZON", "FEATHER", "ORCHID")),
        SentencePack("Clever players spot secret patterns hiding in plain sight", listOf("CRYSTAL", "SHADOW", "KEY")),
        SentencePack("Curious readers travel far without leaving a cozy chair", listOf("BOOKMARK", "CASTLE", "BREEZE")),
        SentencePack("Kind words spark bright smiles on even cloudy days", listOf("RAINBOW", "EMBER", "BRIDGE")),
        SentencePack("Ancient maps reveal buried gems beneath tall cedar trees", listOf("ISLAND", "TREASURE", "MAP")),
        SentencePack("Swift thinkers race the clock to climb the leaderboard", listOf("TROPHY", "LIGHTNING", "STAGE")),
        SentencePack("Warm lanterns glow softly along the misty village path", listOf("VILLAGE", "STARLIGHT", "ECHO")),
        SentencePack("Playful dolphins leap gracefully through sparkling blue surf", listOf("CORAL", "DOLPHIN", "TIDE")),
        SentencePack("Bold dreamers write new chapters full of magic and grit", listOf("CHAPTER", "MAGIC", "QUILL")),
        SentencePack("Sweet music drifts gently across the sunny summer park", listOf("PIANO", "SUMMER", "MELODY")),
        SentencePack("Team spirit helps every friend reach higher together", listOf("BANNER", "SUMMIT", "UNITY"))
    )

    // 12 Word Search themed grids
    val searchThemes: List<WordSearchTheme> = listOf(
        WordSearchTheme("Nature Trail", listOf("RIVER", "OAK", "FERN", "CLOUD", "WIND")),
        WordSearchTheme("Sky & Space", listOf("STAR", "MOON", "ORBIT", "MARS", "SUN")),
        WordSearchTheme("Word Arcade", listOf("PLAY", "CLUE", "QUIZ", "HINT", "GOLD")),
        WordSearchTheme("Ocean Breeze", listOf("WAVE", "CORAL", "SAND", "REEF", "TIDE")),
        WordSearchTheme("Royal Castle", listOf("CROWN", "MOAT", "TOWER", "FLAG", "KEEP")),
        WordSearchTheme("Music Hall", listOf("SONG", "NOTE", "FLUTE", "CHORD", "DRUM")),
        WordSearchTheme("Sweet Bakery", listOf("CAKE", "TART", "BREAD", "FLOUR", "HONEY")),
        WordSearchTheme("Winter Frost", listOf("SNOW", "SLED", "PINE", "FROST", "ICE")),
        WordSearchTheme("Garden Bloom", listOf("ROSE", "LILY", "SEED", "PETAL", "ROOT")),
        WordSearchTheme("Pirate Quest", listOf("MAP", "CHEST", "SHIP", "COINS", "SAIL")),
        WordSearchTheme("City Lights", listOf("ROAD", "PARK", "CAFE", "TRAIN", "PLAZA")),
        WordSearchTheme("Brain Lab", listOf("MIND", "LOGIC", "CODE", "THINK", "IDEA"))
    )

    // 10 Verified single-letter Word Ladders
    val ladderPacks: List<LadderPack> = listOf(
        LadderPack("COLD", "WARM", listOf("COLD", "CORD", "WORD", "WARD", "WARM")),
        LadderPack("HEAD", "TAIL", listOf("HEAD", "HEAL", "TEAL", "TELL", "TALL", "TAIL")),
        LadderPack("LOVE", "HATE", listOf("LOVE", "LAVE", "LATE", "HATE")),
        LadderPack("CAT", "DOG", listOf("CAT", "COT", "DOT", "DOG")),
        LadderPack("LEAD", "GOLD", listOf("LEAD", "LOAD", "GOAD", "GOLD")),
        LadderPack("HARD", "WORK", listOf("HARD", "CARD", "CORD", "WORD", "WORK")),
        LadderPack("FINE", "LOVE", listOf("FINE", "LINE", "LIVE", "LOVE")),
        LadderPack("DARK", "DAWN", listOf("DARK", "DARN", "DAWN")),
        LadderPack("WORD", "CODE", listOf("WORD", "WORE", "CORE", "CODE")),
        LadderPack("SHIP", "DROP", listOf("SHIP", "SHOP", "CHOP", "CROP", "DROP"))
    )
}
