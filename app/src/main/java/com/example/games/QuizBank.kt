package com.example.games

object QuizBank {
    val definitionQuiz: List<QuizItem> = listOf(
        QuizItem("A person who loves and collects books", "Vocabulary", "BIBLIOPHILE", listOf("BIBLIOPHILE", "CARTONER", "OPTICIAN", "MARINER"), "Root 'biblio' = book"),
        QuizItem("Able to express ideas fluently and persuasively", "Vocabulary", "ELOQUENT", listOf("ELOQUENT", "FRAGILE", "DORMANT", "OBSCURE"), "Graceful speech"),
        QuizItem("Lasting for a very short period of time", "Vocabulary", "EPHEMERAL", listOf("EPHEMERAL", "ETERNAL", "MASSIVE", "RIGID"), "Like morning mist"),
        QuizItem("Existing everywhere at the same time", "Vocabulary", "UBIQUITOUS", listOf("UBIQUITOUS", "SOLITARY", "ANCIENT", "TIMID"), "Think smartphones today"),
        QuizItem("Calm, peaceful, and untroubled", "Vocabulary", "SERENE", listOf("SERENE", "FRANTIC", "BRITTLE", "HARSH"), "Like a still lake"),
        QuizItem("Quick to recover from difficulties", "Vocabulary", "RESILIENT", listOf("RESILIENT", "HESITANT", "STUBBORN", "HOLLOW"), "Bounces back"),
        QuizItem("Clear and easy to understand", "Vocabulary", "LUCID", listOf("LUCID", "MUDDY", "CRYPTIC", "BLUNT"), "Crystal clear"),
        QuizItem("Extremely happy or delighted", "Vocabulary", "ECSTATIC", listOf("ECSTATIC", "WEARY", "CYNICAL", "GLUM"), "Overjoyed!"),
        QuizItem("Showing great care for tiny details", "Vocabulary", "METICULOUS", listOf("METICULOUS", "CARELESS", "HASTY", "VAGUE"), "Watchmaker precision"),
        QuizItem("A lucky unexpected discovery", "Vocabulary", "SERENDIPITY", listOf("SERENDIPITY", "CATASTROPHE", "MONOTONY", "PARADOX"), "Happy accident"),
        QuizItem("Open, honest, and straightforward", "Vocabulary", "CANDID", listOf("CANDID", "SECRETIVE", "CRUEL", "VAGUE"), "Speaking truthfully"),
        QuizItem("To make something less severe or painful", "Vocabulary", "ALLEVIATE", listOf("ALLEVIATE", "WORSEN", "DELAY", "PROVOKE"), "Think pain relief"),
        QuizItem("Having great wisdom and good judgment", "Vocabulary", "SAGACIOUS", listOf("SAGACIOUS", "RECKLESS", "TIMID", "FOOLISH"), "Very wise"),
        QuizItem("A brief memorable witty saying", "Vocabulary", "EPIGRAM", listOf("EPIGRAM", "NOVEL", "LEDGER", "MANUAL"), "Short clever line"),
        QuizItem("Relentless energy and determination", "Vocabulary", "TENACITY", listOf("TENACITY", "APATHY", "LEISURE", "DOUBT"), "Refusing to quit"),
        QuizItem("Delicately beautiful and finely crafted", "Vocabulary", "EXQUISITE", listOf("EXQUISITE", "CLUMSY", "COARSE", "DRAB"), "Museum-grade beauty"),
        QuizItem("Glowing with gentle inner light", "Vocabulary", "LUMINOUS", listOf("LUMINOUS", "SHADOWY", "HOLLOW", "DULL"), "Shining softly"),
        QuizItem("Curiosity and eagerness to learn", "Vocabulary", "INQUISITIVE", listOf("INQUISITIVE", "BORED", "SILENT", "CLOSED"), "Always asking why"),
        QuizItem("Able to bend easily without breaking", "Vocabulary", "FLEXIBLE", listOf("FLEXIBLE", "BRITTLE", "STIFF", "FIXED"), "Elastic and adaptable"),
        QuizItem("A quiet safe place of refuge", "Vocabulary", "SANCTUARY", listOf("SANCTUARY", "ARENA", "VOLCANO", "MARKET"), "Peaceful shelter")
    )

    val synonymQuiz: List<QuizItem> = listOf(
        QuizItem("Synonym for BRAVE", "Pick closest meaning", "VALIANT", listOf("VALIANT", "TIMID", "FRAGILE", "LAZY"), "Heroic knights"),
        QuizItem("Synonym for SWIFT", "Pick closest meaning", "RAPID", listOf("RAPID", "SLUGGISH", "HOLLOW", "STALE"), "High speed"),
        QuizItem("Synonym for VIVID", "Pick closest meaning", "BRIGHT", listOf("BRIGHT", "FADED", "QUIET", "DRAB"), "Intense color"),
        QuizItem("Synonym for ANCIENT", "Pick closest meaning", "ARCHAIC", listOf("ARCHAIC", "MODERN", "FRESH", "TINY"), "Distant past"),
        QuizItem("Synonym for GENEROUS", "Pick closest meaning", "CHARITABLE", listOf("CHARITABLE", "GREEDY", "STERN", "HARSH"), "Gives freely"),
        QuizItem("Synonym for CLEVER", "Pick closest meaning", "ASTUTE", listOf("ASTUTE", "NAIVE", "CLUMSY", "BLAND"), "Sharp mind"),
        QuizItem("Synonym for HUGE", "Pick closest meaning", "COLOSSAL", listOf("COLOSSAL", "PETITE", "MODEST", "NARROW"), "Monumental size"),
        QuizItem("Synonym for CALM", "Pick closest meaning", "TRANQUIL", listOf("TRANQUIL", "STORMY", "NOISY", "ANXIOUS"), "Quiet & peaceful"),
        QuizItem("Synonym for HAPPY", "Pick closest meaning", "JUBILANT", listOf("JUBILANT", "SOMBER", "WEARY", "CROSS"), "Celebrating joy"),
        QuizItem("Synonym for BEGIN", "Pick closest meaning", "COMMENCE", listOf("COMMENCE", "CONCLUDE", "HALT", "VANISH"), "To start"),
        QuizItem("Synonym for HONEST", "Pick closest meaning", "SINCERE", listOf("SINCERE", "SLY", "DECEIT", "SHY"), "Genuine heart"),
        QuizItem("Synonym for STRONG", "Pick closest meaning", "ROBUST", listOf("ROBUST", "FRAIL", "MEEK", "TINY"), "Sturdy & tough"),
        QuizItem("Synonym for WEIRD", "Pick closest meaning", "PECULIAR", listOf("PECULIAR", "COMMON", "PLAIN", "USUAL"), "Unusual"),
        QuizItem("Synonym for PROTECT", "Pick closest meaning", "SHIELD", listOf("SHIELD", "EXPOSE", "IGNORE", "BREAK"), "Keep safe"),
        QuizItem("Synonym for SHINE", "Pick closest meaning", "GLEAM", listOf("GLEAM", "FADE", "HIDE", "BLUR"), "Catch the light"),
        QuizItem("Synonym for TIRED", "Pick closest meaning", "WEARY", listOf("WEARY", "FRESH", "ALERT", "SPRY"), "Ready to rest"),
        QuizItem("Synonym for EAGER", "Pick closest meaning", "KEEN", listOf("KEEN", "ALOOF", "DULL", "COLD"), "Enthusiastic"),
        QuizItem("Synonym for FIX", "Pick closest meaning", "REPAIR", listOf("REPAIR", "SHATTER", "DROP", "TEAR"), "Restore to working")
    )

    val antonymQuiz: List<QuizItem> = listOf(
        QuizItem("Antonym for OPTIMISTIC", "Pick opposite", "PESSIMISTIC", listOf("PESSIMISTIC", "HOPEFUL", "BRIGHT", "EAGER"), "Expecting the worst"),
        QuizItem("Antonym for SCARCE", "Pick opposite", "ABUNDANT", listOf("ABUNDANT", "RARE", "EMPTY", "MEAGER"), "Plenty available"),
        QuizItem("Antonym for EXPAND", "Pick opposite", "CONTRACT", listOf("CONTRACT", "STRETCH", "WIDEN", "ENLARGE"), "Shrink smaller"),
        QuizItem("Antonym for TRANSPARENT", "Pick opposite", "OPAQUE", listOf("OPAQUE", "CLEAR", "GLASSY", "LUCID"), "Blocks light"),
        QuizItem("Antonym for PERMANENT", "Pick opposite", "TEMPORARY", listOf("TEMPORARY", "ENDLESS", "LASTING", "SOLID"), "Short duration"),
        QuizItem("Antonym for VICTORY", "Pick opposite", "DEFEAT", listOf("DEFEAT", "TRIUMPH", "GLORY", "PRIZE"), "Opposite of winning"),
        QuizItem("Antonym for COURAGE", "Pick opposite", "COWARDICE", listOf("COWARDICE", "BRAVERY", "VALOR", "GRIT"), "Lack of bravery"),
        QuizItem("Antonym for ANCIENT", "Pick opposite", "MODERN", listOf("MODERN", "OLD", "ANTIQUE", "AGED"), "Present era"),
        QuizItem("Antonym for GENEROUS", "Pick opposite", "STINGY", listOf("STINGY", "KIND", "LAVISH", "WARM"), "Unwilling to share"),
        QuizItem("Antonym for ASCEND", "Pick opposite", "DESCEND", listOf("DESCEND", "CLIMB", "SOAR", "RISE"), "Move downward"),
        QuizItem("Antonym for HARMONY", "Pick opposite", "DISCORD", listOf("DISCORD", "UNITY", "PEACE", "CHORD"), "Clashing disagreement"),
        QuizItem("Antonym for FRAGILE", "Pick opposite", "STURDY", listOf("STURDY", "BRITTLE", "SOFT", "WEAK"), "Hard to break"),
        QuizItem("Antonym for PROSPER", "Pick opposite", "DECLINE", listOf("DECLINE", "THRIVE", "BLOOM", "GROW"), "Fall behind"),
        QuizItem("Antonym for VAGUE", "Pick opposite", "PRECISE", listOf("PRECISE", "FUZZY", "BLURRY", "DIM"), "Exact & clear"),
        QuizItem("Antonym for HUMBLE", "Pick opposite", "ARROGANT", listOf("ARROGANT", "MODEST", "QUIET", "MEEK"), "Overly proud"),
        QuizItem("Antonym for SILENT", "Pick opposite", "BOISTEROUS", listOf("BOISTEROUS", "STILL", "HUSHED", "CALM"), "Loud & lively")
    )

    val riddleQuiz: List<QuizItem> = listOf(
        QuizItem("I have cities, but no houses; mountains, but no trees; water, but no fish.", "Riddle", "MAP", listOf("MAP", "GLOBE", "DESERT", "BOOK"), "Folded on road trips"),
        QuizItem("The more you take away from me, the bigger I become.", "Riddle", "HOLE", listOf("HOLE", "SHADOW", "CLOUD", "SECRET"), "Dug in the ground"),
        QuizItem("I speak without a mouth and hear without ears. Wind brings me alive.", "Riddle", "ECHO", listOf("ECHO", "WHISPER", "BELL", "SONG"), "Shout in a canyon"),
        QuizItem("What has keys that open no locks?", "Riddle", "PIANO", listOf("PIANO", "DOOR", "LOCKER", "COMPASS"), "Makes music"),
        QuizItem("I have hands, but I cannot clap.", "Riddle", "CLOCK", listOf("CLOCK", "STATUE", "ROBOT", "GLOVE"), "Shows the time"),
        QuizItem("What has to be broken before you can use it?", "Riddle", "EGG", listOf("EGG", "GLASS", "SEAL", "STICK"), "Breakfast staple"),
        QuizItem("What runs all around a backyard, yet never moves?", "Riddle", "FENCE", listOf("FENCE", "HOSE", "PATH", "DOG"), "Wood or iron border"),
        QuizItem("I get wetter the more I dry.", "Riddle", "TOWEL", listOf("TOWEL", "SPONGE", "SOAP", "CLOUD"), "Used after a bath"),
        QuizItem("I have a neck, but no head. I wear a cap, but have no hair.", "Riddle", "BOTTLE", listOf("BOTTLE", "SHIRT", "GUITAR", "SNAKE"), "Holds cold water"),
        QuizItem("Forward I am heavy, backward I am not.", "Riddle", "TON", listOf("TON", "ICE", "SUN", "MAP"), "Spell it in reverse!"),
        QuizItem("What has many teeth, yet cannot bite?", "Riddle", "COMB", listOf("COMB", "ZIPPER", "SHARK", "GEAR"), "Tidy your hair"),
        QuizItem("What goes up, but never comes down?", "Riddle", "AGE", listOf("AGE", "BALLOON", "SMOKE", "KITE"), "Changes every birthday"),
        QuizItem("What has one eye, but cannot see?", "Riddle", "NEEDLE", listOf("NEEDLE", "STORM", "POTATO", "FISH"), "Used with thread"),
        QuizItem("The more of this there is, the less you see.", "Riddle", "DARKNESS", listOf("DARKNESS", "SUNLIGHT", "MIRROR", "SNOW"), "Arrives after sunset"),
        QuizItem("What belongs to you, yet others use it more than you do?", "Riddle", "NAME", listOf("NAME", "PHONE", "JACKET", "PEN"), "Called when greeting you"),
        QuizItem("I am full of holes, yet I still hold water.", "Riddle", "SPONGE", listOf("SPONGE", "BUCKET", "NET", "BOWL"), "Found by the kitchen sink")
    )

    val sentenceQuiz: List<QuizItem> = listOf(
        QuizItem("The explorer carried a ___ to find north in the mist.", "Complete", "COMPASS", listOf("COMPASS", "LADDER", "KETTLE", "PILLOW"), "Navigation tool"),
        QuizItem("Her ___ speech inspired the entire auditorium to cheer.", "Complete", "ELOQUENT", listOf("ELOQUENT", "FRAGILE", "SILENT", "DULL"), "Graceful with words"),
        QuizItem("After hiking three hours, we reached the misty mountain ___.", "Complete", "SUMMIT", listOf("SUMMIT", "CELLAR", "HARBOR", "POCKET"), "Highest peak"),
        QuizItem("Every great puzzle begins with a single ___ clue.", "Complete", "CLEVER", listOf("CLEVER", "BROKEN", "EMPTY", "SLEEPY"), "Insightful"),
        QuizItem("The orchestra played in perfect ___ under the starlight.", "Complete", "HARMONY", listOf("HARMONY", "CHAOS", "DUST", "SILENCE"), "Musical unity"),
        QuizItem("Morning dew sparkled like ___ across the green meadow.", "Complete", "DIAMONDS", listOf("DIAMONDS", "BRICKS", "SHADOWS", "FEATHERS"), "Twinkling gems"),
        QuizItem("A ___ lighthouse beam guided the ship past the reef.", "Complete", "BRIGHT", listOf("BRIGHT", "HEAVY", "DARK", "COLD"), "Shining strongly"),
        QuizItem("He kept a ___ notebook to sketch every bird he spotted.", "Complete", "POCKET", listOf("POCKET", "ANCHOR", "MARBLE", "IRON"), "Small enough to carry"),
        QuizItem("The desert night was surprisingly ___ beneath clear stars.", "Complete", "CHILLY", listOf("CHILLY", "HUMID", "TROPIC", "MELTING"), "Cool temperature"),
        QuizItem("Their ___ teamwork turned a tough challenge into victory.", "Complete", "SEAMLESS", listOf("SEAMLESS", "RAGGED", "FROZEN", "LONELY"), "Smooth and united"),
        QuizItem("A curious squirrel ___ quickly up the tallest oak.", "Complete", "SCURRIED", listOf("SCURRIED", "SANK", "MELTED", "SNORED"), "Moved in a hurry"),
        QuizItem("The ancient library smelled faintly of cedar and ___.", "Complete", "PARCHMENT", listOf("PARCHMENT", "GASOLINE", "ICE", "SOAP"), "Old paper pages")
    )

    val oddOneOutQuiz: List<QuizItem> = listOf(
        QuizItem("Which word does NOT belong?", "Odd One Out", "QUARTZ", listOf("MANGO", "ORCHARD", "APPLE", "QUARTZ"), "Three relate to fruit"),
        QuizItem("Which word does NOT belong?", "Odd One Out", "VIOLIN", listOf("ORBIT", "COMET", "PLANET", "VIOLIN"), "Three belong in space"),
        QuizItem("Which word does NOT belong?", "Odd One Out", "ANCHOR", listOf("SONNET", "HAIKU", "STANZA", "ANCHOR"), "Three are poetry terms"),
        QuizItem("Which word does NOT belong?", "Odd One Out", "CACTUS", listOf("WALTZ", "SALSA", "TANGO", "CACTUS"), "Three are dances"),
        QuizItem("Which word does NOT belong?", "Odd One Out", "PENCIL", listOf("OAK", "CEDAR", "MAPLE", "PENCIL"), "Three are trees"),
        QuizItem("Which word does NOT belong?", "Odd One Out", "HAMMER", listOf("COBALT", "CRIMSON", "INDIGO", "HAMMER"), "Three are colors"),
        QuizItem("Which word does NOT belong?", "Odd One Out", "GLACIER", listOf("WHISPER", "SHOUT", "MURMUR", "GLACIER"), "Three are ways to speak"),
        QuizItem("Which word does NOT belong?", "Odd One Out", "TOASTER", listOf("FALCON", "EAGLE", "HAWK", "TOASTER"), "Three are birds of prey"),
        QuizItem("Which word does NOT belong?", "Odd One Out", "VOLCANO", listOf("CELLO", "VIOLA", "HARP", "VOLCANO"), "Three are string instruments"),
        QuizItem("Which word does NOT belong?", "Odd One Out", "BANANA", listOf("SQUARE", "CIRCLE", "TRIANGLE", "BANANA"), "Three are shapes"),
        QuizItem("Which word does NOT belong?", "Odd One Out", "SPOON", listOf("MARS", "VENUS", "SATURN", "SPOON"), "Three are planets"),
        QuizItem("Which word does NOT belong?", "Odd One Out", "BREEZE", listOf("RUBY", "TOPAZ", "OPAL", "BREEZE"), "Three are gemstones")
    )

    val rhymeQuiz: List<QuizItem> = listOf(
        QuizItem("Rhymes best with BRIGHT?", "Rhyme", "STARLIGHT", listOf("STARLIGHT", "BRIDGE", "BRING", "BREAD"), "Ends in -ight"),
        QuizItem("Rhymes best with DREAM?", "Rhyme", "STREAM", listOf("STREAM", "BREAD", "DRAMA", "CROWN"), "Ends in -eam"),
        QuizItem("Rhymes best with CROWN?", "Rhyme", "RENOWN", listOf("RENOWN", "GROW", "GROWN", "CLOUD"), "Ends in -own"),
        QuizItem("Rhymes best with FLAME?", "Rhyme", "ACCLAIM", listOf("ACCLAIM", "CALM", "CRANE", "CLIMB"), "Ends in -ame"),
        QuizItem("Rhymes best with GLIDE?", "Rhyme", "STRIDE", listOf("STRIDE", "GRID", "GLAD", "GILD"), "Ends in -ide"),
        QuizItem("Rhymes best with SPARK?", "Rhyme", "EMBARK", listOf("EMBARK", "SHARP", "SPEAK", "SMART"), "Ends in -ark"),
        QuizItem("Rhymes best with GLOW?", "Rhyme", "SHADOW", listOf("SHADOW", "GLOVES", "GLASS", "GROWL"), "Ends in -ow sound"),
        QuizItem("Rhymes best with WAVE?", "Rhyme", "BRAVE", listOf("BRAVE", "WAIST", "WATER", "WALL"), "Ends in -ave"),
        QuizItem("Rhymes best with CLOUD?", "Rhyme", "PROUD", listOf("PROUD", "CLAD", "CLUE", "COULD"), "Ends in -oud"),
        QuizItem("Rhymes best with STONE?", "Rhyme", "THRONE", listOf("THRONE", "STORM", "DONE", "GONE"), "Ends in long -one"),
        QuizItem("Rhymes best with GOLD?", "Rhyme", "BEHOLD", listOf("BEHOLD", "GOOD", "GOAL", "GLAD"), "Ends in -old"),
        QuizItem("Rhymes best with MOON?", "Rhyme", "LAGOON", listOf("LAGOON", "MORN", "MIND", "MOVE"), "Ends in -oon")
    )

    val compoundQuiz: List<QuizItem> = listOf(
        QuizItem("SUN + ___ = compound word", "Compound", "FLOWER", listOf("FLOWER", "CHAIR", "QUIZ", "MELT"), "Golden garden bloom"),
        QuizItem("MOON + ___ = compound word", "Compound", "LIGHT", listOf("LIGHT", "TABLE", "GLASS", "CRANE"), "Night sky glow"),
        QuizItem("BOOK + ___ = compound word", "Compound", "MARK", listOf("MARK", "FLUTE", "WIND", "PINE"), "Saves your page"),
        QuizItem("RAIN + ___ = compound word", "Compound", "BOW", listOf("BOW", "FORK", "KNOT", "SALT"), "Seven-colored arch"),
        QuizItem("KEY + ___ = compound word", "Compound", "BOARD", listOf("BOARD", "LEAF", "CLOUD", "DROP"), "Used for typing"),
        QuizItem("STAR + ___ = compound word", "Compound", "FISH", listOf("FISH", "BELL", "SHOE", "CAKE"), "Ocean five-arm creature"),
        QuizItem("FOOT + ___ = compound word", "Compound", "PRINT", listOf("PRINT", "SPOON", "CLOUD", "FLUTE"), "Mark in wet sand"),
        QuizItem("WATER + ___ = compound word", "Compound", "FALL", listOf("FALL", "CHAIR", "DESK", "PEN"), "Cascading cliff stream"),
        QuizItem("WIND + ___ = compound word", "Compound", "MILL", listOf("MILL", "SHOE", "LAMP", "CUP"), "Breeze-powered sails"),
        QuizItem("SNOW + ___ = compound word", "Compound", "FLAKE", listOf("FLAKE", "BRICK", "WIRE", "COIN"), "Tiny winter crystal"),
        QuizItem("FIRE + ___ = compound word", "Compound", "FLY", listOf("FLY", "RUG", "HAT", "POT"), "Glowing summer bug"),
        QuizItem("LIGHT + ___ = compound word", "Compound", "HOUSE", listOf("HOUSE", "SOCK", "PEN", "FORK"), "Coastal ship beacon")
    )

    val pluralQuiz: List<QuizItem> = listOf(
        QuizItem("Plural of CACTUS?", "Plural", "CACTI", listOf("CACTI", "CACTES", "CACTUSS", "CACTEN"), "Latin -i ending"),
        QuizItem("Plural of GOOSE?", "Plural", "GEESE", listOf("GEESE", "GOOSES", "GOOSEY", "GOSEN"), "Vowel shift"),
        QuizItem("Plural of ANALYSIS?", "Plural", "ANALYSES", listOf("ANALYSES", "ANALYSISES", "ANALYSI", "ANALYSA"), "Ends in -es"),
        QuizItem("Plural of PHENOMENON?", "Plural", "PHENOMENA", listOf("PHENOMENA", "PHENOMENONS", "PHENOMENI", "PHENOMEN"), "Greek -a ending"),
        QuizItem("Plural of LEAF?", "Plural", "LEAVES", listOf("LEAVES", "LEAFS", "LEAVEN", "LEAFES"), "f → ves"),
        QuizItem("Plural of OX?", "Plural", "OXEN", listOf("OXEN", "OXES", "OXI", "OXS"), "Old English -en"),
        QuizItem("Plural of KNIFE?", "Plural", "KNIVES", listOf("KNIVES", "KNIFES", "KNIVEN", "KNIFI"), "fe → ves"),
        QuizItem("Plural of CHILD?", "Plural", "CHILDREN", listOf("CHILDREN", "CHILDS", "CHILDA", "CHILDE"), "Irregular classic"),
        QuizItem("Plural of FOOT?", "Plural", "FEET", listOf("FEET", "FOOTS", "FOOTEN", "FEETS"), "oo → ee"),
        QuizItem("Plural of WOLF?", "Plural", "WOLVES", listOf("WOLVES", "WOLFS", "WOLVEN", "WOLFI"), "f → ves"),
        QuizItem("Plural of THESIS?", "Plural", "THESES", listOf("THESES", "THESISES", "THESI", "THESA"), "is → es"),
        QuizItem("Plural of SHEEP?", "Plural", "SHEEP", listOf("SHEEP", "SHEEPS", "SHOOP", "SHEEPEN"), "Unchanged!")
    )

    val singularQuiz: List<QuizItem> = listOf(
        QuizItem("Singular of CRITERIA?", "Singular", "CRITERION", listOf("CRITERION", "CRITERI", "CRITER", "CRITERIUM"), "Greek -on"),
        QuizItem("Singular of MICE?", "Singular", "MOUSE", listOf("MOUSE", "MICEY", "MOUS", "MOUSEN"), "Tiny rodent"),
        QuizItem("Singular of INDICES?", "Singular", "INDEX", listOf("INDEX", "INDIC", "INDICA", "INDE"), "Book reference"),
        QuizItem("Singular of FUNGI?", "Singular", "FUNGUS", listOf("FUNGUS", "FUNGE", "FUNG", "FUNGA"), "Mushroom"),
        QuizItem("Singular of TEETH?", "Singular", "TOOTH", listOf("TOOTH", "TEET", "TOOTHE", "TEETHY"), "ee → oo"),
        QuizItem("Singular of OCTOPI?", "Singular", "OCTOPUS", listOf("OCTOPUS", "OCTO", "OCTOPE", "OCTOPI"), "Eight arms"),
        QuizItem("Singular of DATA?", "Singular", "DATUM", listOf("DATUM", "DAT", "DATO", "DATEN"), "Latin singular"),
        QuizItem("Singular of MEN?", "Singular", "MAN", listOf("MAN", "MENS", "MENE", "MENY"), "Simple vowel shift"),
        QuizItem("Singular of LOAVES?", "Singular", "LOAF", listOf("LOAF", "LOAVE", "LOF", "LOAFS"), "ves → f"),
        QuizItem("Singular of GEESE?", "Singular", "GOOSE", listOf("GOOSE", "GEES", "GOS", "GOOS"), "ee → oo"),
        QuizItem("Singular of CACTI?", "Singular", "CACTUS", listOf("CACTUS", "CACTE", "CACT", "CACTO"), "Desert plant"),
        QuizItem("Singular of WOMEN?", "Singular", "WOMAN", listOf("WOMAN", "WOMANE", "WOM", "WOMENS"), "a replaces e")
    )

    val phraseQuiz: List<QuizItem> = listOf(
        QuizItem("Idiom: Break a ___", "Phrases", "LEG", listOf("LEG", "CUP", "PEN", "CLOCK"), "Theater good luck"),
        QuizItem("Idiom: Once in a blue ___", "Phrases", "MOON", listOf("MOON", "CLOUD", "SKY", "RIVER"), "Very rare"),
        QuizItem("Idiom: A piece of ___", "Phrases", "CAKE", listOf("CAKE", "GOLD", "STONE", "WOOD"), "Super easy"),
        QuizItem("Idiom: Hit the nail on the ___", "Phrases", "HEAD", listOf("HEAD", "FLOOR", "WALL", "DESK"), "Exactly right"),
        QuizItem("Idiom: Spill the ___", "Phrases", "BEANS", listOf("BEANS", "JUICE", "SUGAR", "FLOUR"), "Reveal a secret"),
        QuizItem("Idiom: Think outside the ___", "Phrases", "BOX", listOf("BOX", "HOUSE", "MAP", "ROOM"), "Creative thinking"),
        QuizItem("Idiom: Better late than ___", "Phrases", "NEVER", listOf("NEVER", "EARLY", "ALWAYS", "SOON"), "Still arrived!"),
        QuizItem("Idiom: Actions speak louder than ___", "Phrases", "WORDS", listOf("WORDS", "BELLS", "DRUMS", "WIND"), "What you do matters"),
        QuizItem("Idiom: Time flies when having ___", "Phrases", "FUN", listOf("FUN", "RAIN", "LUNCH", "WORK"), "Enjoyable moments"),
        QuizItem("Idiom: Keep your chin ___", "Phrases", "UP", listOf("UP", "LOW", "IN", "OUT"), "Stay positive"),
        QuizItem("Idiom: Every cloud has a silver ___", "Phrases", "LINING", listOf("LINING", "SHOWER", "FLOOR", "WIND"), "Hidden bright side"),
        QuizItem("Idiom: Two heads are better than ___", "Phrases", "ONE", listOf("ONE", "NONE", "FIVE", "TEN"), "Teamwork wins")
    )

    val triviaQuiz: List<QuizItem> = listOf(
        QuizItem("Longest common single-word English palindrome?", "Trivia", "RACECAR", listOf("RACECAR", "LEVEL", "RADAR", "KAYAK"), "7 letters"),
        QuizItem("Most frequently used letter in English?", "Trivia", "E", listOf("E", "A", "T", "S"), "Over 12% of text"),
        QuizItem("A sentence using every letter of the alphabet is a...", "Trivia", "PANGRAM", listOf("PANGRAM", "ANAGRAM", "EPIGRAM", "ACRONYM"), "Quick brown fox"),
        QuizItem("Rearranging letters of one word into another?", "Trivia", "ANAGRAM", listOf("ANAGRAM", "SYNONYM", "PREFIX", "SUFFIX"), "LISTEN → SILENT"),
        QuizItem("Word with all 5 vowels in alphabetical order?", "Trivia", "FACETIOUS", listOf("FACETIOUS", "EDUCATION", "DIALOGUE", "SEQUOIA"), "A-E-I-O-U"),
        QuizItem("Word that reads the same forwards & backwards?", "Trivia", "PALINDROME", listOf("PALINDROME", "HOMOPHONE", "METAPHOR", "ONOMATOPOEIA"), "MADAM / CIVIC"),
        QuizItem("The dot above a lowercase 'i' or 'j' is called a...", "Trivia", "TITTLE", listOf("TITTLE", "BRACKET", "SERIF", "GLYPH"), "Tiny typography mark"),
        QuizItem("Words that sound alike but differ in meaning?", "Trivia", "HOMOPHONES", listOf("HOMOPHONES", "SYNONYMS", "ANTONYMS", "VERBS"), "FLOWER / FLOUR"),
        QuizItem("The shortest complete sentence in English is...", "Trivia", "GO!", listOf("GO!", "HEY!", "HI!", "RUN FAST!"), "Implied subject 'you'"),
        QuizItem("Approximately how many letters are in the English alphabet?", "Trivia", "26", listOf("26", "24", "28", "30"), "A through Z"),
        QuizItem("Word naming a sound like 'BUZZ' or 'SPLASH'?", "Trivia", "ONOMATOPOEIA", listOf("ONOMATOPOEIA", "ALLITERATION", "HYPERBOLE", "OXYMORON"), "Sound-imitating word"),
        QuizItem("Repeating starting consonant sounds in a phrase?", "Trivia", "ALLITERATION", listOf("ALLITERATION", "METAPHOR", "SYNONYM", "PALINDROME"), "Peter Piper picked...")
    )

    fun quizForKind(kind: String): List<QuizItem> = when (kind) {
        "synonym" -> synonymQuiz
        "antonym" -> antonymQuiz
        "riddle" -> riddleQuiz
        "clue" -> riddleQuiz + definitionQuiz
        "sentence" -> sentenceQuiz
        "odd" -> oddOneOutQuiz
        "rhyme" -> rhymeQuiz
        "compound" -> compoundQuiz
        "plural" -> pluralQuiz
        "singular" -> singularQuiz
        "phrase" -> phraseQuiz
        "trivia" -> triviaQuiz
        "ultimate" -> definitionQuiz.take(3) + synonymQuiz.take(3) + riddleQuiz.take(3) + triviaQuiz.take(3)
        else -> definitionQuiz
    }
}
