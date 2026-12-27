package com.example.games

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.*

enum class Difficulty(val label: String, val pointsMultiplier: Int, val timeSeconds: Int) {
    BEGINNER("Beginner", 1, 90),
    INTERMEDIATE("Intermediate", 2, 65),
    EXPERT("Expert", 3, 45)
}

enum class GameCategory(
    val id: String,
    val title: String,
    val shortTitle: String,
    val description: String,
    val accent: Color,
    val container: Color,
    val icon: ImageVector
) {
    CLASSIC(
        id = "classic",
        title = "Classic Word Games",
        shortTitle = "Classic",
        description = "Timeless grids, jumbles, crosswords & letter hunts",
        accent = CobaltPrimary,
        container = CobaltContainer,
        icon = Icons.Rounded.GridView
    ),
    BRAIN(
        id = "brain",
        title = "Brain-Training Games",
        shortTitle = "Brain",
        description = "Deduction, Wordle, riddles & clever connections",
        accent = AccentViolet,
        container = AccentVioletContainer,
        icon = Icons.Rounded.Psychology
    ),
    SPEED(
        id = "speed",
        title = "Speed & Time-Based",
        shortTitle = "Speed",
        description = "60-second sprints, fast typing & rapid spelling",
        accent = CoralError,
        container = CoralContainer,
        icon = Icons.Rounded.Timer
    ),
    VOCAB(
        id = "vocab",
        title = "Vocabulary & Learning",
        shortTitle = "Vocab",
        description = "Definitions, spelling bees, synonyms & grammar",
        accent = EmeraldTertiary,
        container = EmeraldContainer,
        icon = Icons.Rounded.MenuBook
    ),
    CREATIVE(
        id = "creative",
        title = "Creative Word Games",
        shortTitle = "Creative",
        description = "Stories, word chains, ciphers & detective clues",
        accent = MarigoldSecondary,
        container = MarigoldContainer,
        icon = Icons.Rounded.AutoFixHigh
    ),
    MULTIPLAYER(
        id = "multiplayer",
        title = "Competitive & Arena",
        shortTitle = "Arena",
        description = "Battles, tournaments, bingo & leaderboard duels",
        accent = AccentCoral,
        container = AccentCoralContainer,
        icon = Icons.Rounded.EmojiEvents
    ),
    ADVANCED(
        id = "advanced",
        title = "Advanced 2027 Lab",
        shortTitle = "2027 AI",
        description = "AI Word Master, Kingdom quests & escape rooms",
        accent = AccentCyan,
        container = AccentCyanContainer,
        icon = Icons.Rounded.AutoAwesome
    ),
    BONUS(
        id = "bonus",
        title = "Bonus Collection",
        shortTitle = "Bonus",
        description = "Hangman, Boggle, ladders, rhymes & memory match",
        accent = AccentTeal,
        container = AccentTealContainer,
        icon = Icons.Rounded.Stars
    )
}

enum class GameMechanic {
    WORDLE,
    SCRAMBLE,
    WORD_SEARCH,
    HANGMAN_MISSING,
    WORD_HUNT_WHEEL,
    CROSSWORD,
    QUIZ_CHOICE,
    MATCH_PAIRS,
    WORD_CONNECTIONS,
    FAST_TYPE,
    WORD_CHAIN_LADDER,
    CIPHER_DECODE,
    SENTENCE_STORY,
    AI_MASTER
}

data class GameDefinition(
    val number: Int,
    val title: String,
    val description: String,
    val category: GameCategory,
    val mechanic: GameMechanic,
    val modeTag: String,
    val icon: ImageVector,
    val isTimed: Boolean = false,
    val supportsAi: Boolean = false,
    val quizKind: String = "definition",
    val timerOverrideSeconds: Int? = null
)

enum class AchievementTier(
    val label: String,
    val accent: Color,
    val accentSoft: Color,
    val metallicEnd: Color,
    val rankOrder: Int
) {
    BRONZE("Bronze", Color(0xFFB4692E), Color(0xFFFDF2E9), Color(0xFFE09D64), 0),
    SILVER("Silver", Color(0xFF4769A6), Color(0xFFEDF4FF), Color(0xFF9FB8E3), 1),
    GOLD("Gold", Color(0xFFD98A00), Color(0xFFFFF6DB), Color(0xFFF7C948), 2),
    DIAMOND("Diamond", Color(0xFF7C3AED), Color(0xFFF3EBFF), Color(0xFF06B6D4), 3)
}

enum class AchievementGroup(val label: String) {
    ALL("All"),
    UNLOCKED("Unlocked"),
    VICTORIES("Victories"),
    CAMPAIGN("Campaign"),
    STARS("Stars"),
    MASTERY("Mastery")
}

data class AchievementBadge(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color,
    val tier: AchievementTier = AchievementTier.BRONZE,
    val group: AchievementGroup = AchievementGroup.VICTORIES,
    val target: Int = 1,
    val xpReward: Int = 50,
    val unitLabel: String = ""
)

enum class StageTier(
    val id: String,
    val label: String,
    val rangeLabel: String,
    val startStage: Int,
    val endStage: Int,
    val difficulty: Difficulty,
    val multiplierText: String,
    val scoreMultiplier: Double,
    val baseTimeSeconds: Int,
    val accent: Color,
    val container: Color
) {
    WARM_UP("warm_up", "Warm-Up", "1–15", 1, 15, Difficulty.BEGINNER, "1×", 1.0, 108, EmeraldTertiary, EmeraldContainer),
    RISING("rising", "Rising", "16–35", 16, 35, Difficulty.BEGINNER, "1.5×", 1.5, 92, AccentCyan, AccentCyanContainer),
    SKILLED("skilled", "Skilled", "36–60", 36, 60, Difficulty.INTERMEDIATE, "2×", 2.0, 76, CobaltPrimary, CobaltContainer),
    MASTER("master", "Master", "61–85", 61, 85, Difficulty.EXPERT, "2.5×", 2.5, 62, AccentViolet, AccentVioletContainer),
    LEGEND("legend", "Legend", "86–100", 86, 100, Difficulty.EXPERT, "3×", 3.0, 48, MarigoldSecondary, MarigoldContainer)
}

object GameCatalog {
    const val STAGES_PER_GAME: Int = 100
    const val TOTAL_GAMES: Int = 90
    const val TOTAL_STAGES: Int = TOTAL_GAMES * STAGES_PER_GAME
    const val MAX_TOTAL_STARS: Int = TOTAL_STAGES * 3

    fun stageTierFor(stageNumber: Int): StageTier {
        val safe = stageNumber.coerceIn(1, STAGES_PER_GAME)
        return StageTier.entries.firstOrNull { safe in it.startStage..it.endStage } ?: StageTier.LEGEND
    }

    fun difficultyForStage(stageNumber: Int): Difficulty = stageTierFor(stageNumber).difficulty

    fun scoreMultiplierForStage(stageNumber: Int): Double = stageTierFor(stageNumber).scoreMultiplier

    fun timeLimitForStage(stageNumber: Int, gameOverrideSeconds: Int? = null): Int {
        val safe = stageNumber.coerceIn(1, STAGES_PER_GAME)
        val tier = stageTierFor(safe)
        val base = gameOverrideSeconds ?: tier.baseTimeSeconds
        val withinTier = (safe - tier.startStage).coerceAtLeast(0)
        // Smooth gentle clock tightening within each tier so every single stage feels progressively sharper
        return (base - (withinTier / 2)).coerceAtLeast(30)
    }

    fun isTierPromotion(fromStage: Int, toStage: Int): Boolean =
        toStage > fromStage && stageTierFor(toStage) != stageTierFor(fromStage)

    val badges: List<AchievementBadge> = listOf(
        AchievementBadge("welcome", "First Step", "Joined WordVerse 2027", Icons.Rounded.WavingHand, CobaltPrimary, AchievementTier.BRONZE, AchievementGroup.MASTERY, target = 1, xpReward = 50, unitLabel = "step"),
        AchievementBadge("first_win", "Word Winner", "Won your first word game", Icons.Rounded.EmojiEvents, MarigoldSecondary, AchievementTier.BRONZE, AchievementGroup.VICTORIES, target = 1, xpReward = 75, unitLabel = "win"),
        AchievementBadge("five_wins", "Rising Scholar", "Won 5 games total", Icons.Rounded.School, EmeraldTertiary, AchievementTier.SILVER, AchievementGroup.VICTORIES, target = 5, xpReward = 150, unitLabel = "wins"),
        AchievementBadge("twenty_wins", "Lexicon Hero", "Won 20 games total", Icons.Rounded.WorkspacePremium, AccentViolet, AchievementTier.GOLD, AchievementGroup.VICTORIES, target = 20, xpReward = 350, unitLabel = "wins"),
        AchievementBadge("played_50", "Dedicated Player", "Played 50 rounds total", Icons.Rounded.SportsEsports, CobaltPrimaryDark, AchievementTier.GOLD, AchievementGroup.VICTORIES, target = 50, xpReward = 400, unitLabel = "rounds"),
        AchievementBadge("explorer_10", "Curious Mind", "Tried 10 different games", Icons.Rounded.Explore, AccentCyan, AchievementTier.SILVER, AchievementGroup.MASTERY, target = 10, xpReward = 180, unitLabel = "games"),
        AchievementBadge("explorer_30", "Arcade Master", "Completed 30 different games", Icons.Rounded.Diamond, AccentRose, AchievementTier.DIAMOND, AchievementGroup.MASTERY, target = 30, xpReward = 600, unitLabel = "games"),
        AchievementBadge("all_categories", "World Traveler", "Cleared a game in all 8 categories", Icons.Rounded.Public, AccentTeal, AchievementTier.DIAMOND, AchievementGroup.MASTERY, target = 8, xpReward = 550, unitLabel = "categories"),
        AchievementBadge("stages_10", "Stage Climber", "Cleared 10 campaign stages", Icons.Rounded.Stairs, EmeraldTertiary, AchievementTier.BRONZE, AchievementGroup.CAMPAIGN, target = 10, xpReward = 100, unitLabel = "stages"),
        AchievementBadge("stages_50", "Trailblazer", "Cleared 50 campaign stages", Icons.Rounded.Flag, MarigoldSecondary, AchievementTier.SILVER, AchievementGroup.CAMPAIGN, target = 50, xpReward = 250, unitLabel = "stages"),
        AchievementBadge("stages_100", "Century Sage", "Cleared 100 campaign stages", Icons.Rounded.Shield, AccentViolet, AchievementTier.GOLD, AchievementGroup.CAMPAIGN, target = 100, xpReward = 450, unitLabel = "stages"),
        AchievementBadge("stages_300", "Kingdom Knight", "Cleared 300 campaign stages", Icons.Rounded.Castle, CobaltPrimary, AchievementTier.DIAMOND, AchievementGroup.CAMPAIGN, target = 300, xpReward = 800, unitLabel = "stages"),
        AchievementBadge("stars_25", "Star Collector", "Earned 25 campaign stars", Icons.Rounded.Star, MarigoldBright, AchievementTier.BRONZE, AchievementGroup.STARS, target = 25, xpReward = 120, unitLabel = "stars"),
        AchievementBadge("stars_100", "Constellation", "Earned 100 campaign stars", Icons.Rounded.AutoAwesome, MarigoldSecondary, AchievementTier.GOLD, AchievementGroup.STARS, target = 100, xpReward = 380, unitLabel = "stars"),
        AchievementBadge("stars_300", "Galaxy Crown", "Earned 300 campaign stars", Icons.Rounded.Stars, AccentRose, AchievementTier.DIAMOND, AchievementGroup.STARS, target = 300, xpReward = 900, unitLabel = "stars"),
        AchievementBadge("streak_3", "On Fire", "3-day play streak", Icons.Rounded.LocalFireDepartment, AccentCoral, AchievementTier.BRONZE, AchievementGroup.MASTERY, target = 3, xpReward = 100, unitLabel = "days"),
        AchievementBadge("streak_7", "Weekly Spark", "7-day play streak", Icons.Rounded.Whatshot, CoralError, AchievementTier.SILVER, AchievementGroup.MASTERY, target = 7, xpReward = 250, unitLabel = "days"),
        AchievementBadge("points_1000", "Kilopoint Club", "Earned 1,000+ total points", Icons.Rounded.Bolt, MarigoldBright, AchievementTier.SILVER, AchievementGroup.VICTORIES, target = 1000, xpReward = 200, unitLabel = "pts"),
        AchievementBadge("points_5000", "Grand Champion", "Earned 5,000+ total points", Icons.Rounded.MilitaryTech, CobaltPrimaryDark, AchievementTier.GOLD, AchievementGroup.VICTORIES, target = 5000, xpReward = 500, unitLabel = "pts"),
        AchievementBadge("ai_challenger", "AI Challenger", "Played AI Word Master", Icons.Rounded.Psychology, AccentCyan, AchievementTier.SILVER, AchievementGroup.MASTERY, target = 1, xpReward = 150, unitLabel = "match")
    )

    val allGames: List<GameDefinition> = listOf(
        // 1. Classic word games (1-10)
        GameDefinition(1, "Word Search", "Find hidden words in a grid of letters.", GameCategory.CLASSIC, GameMechanic.WORD_SEARCH, "Grid", Icons.Rounded.Search),
        GameDefinition(2, "Word Hunt", "Find as many words as possible before time runs out.", GameCategory.CLASSIC, GameMechanic.WORD_HUNT_WHEEL, "Timed", Icons.Rounded.Radar, isTimed = true),
        GameDefinition(3, "Word Scramble", "Rearrange mixed-up letters to make correct words.", GameCategory.CLASSIC, GameMechanic.SCRAMBLE, "Tiles", Icons.Rounded.Shuffle),
        GameDefinition(4, "Word Jumble", "Unscramble a collection of letters to discover hidden words.", GameCategory.CLASSIC, GameMechanic.SCRAMBLE, "Jumble", Icons.Rounded.SortByAlpha),
        GameDefinition(5, "Crossword Puzzle", "Fill in missing words using across and down clues.", GameCategory.CLASSIC, GameMechanic.CROSSWORD, "Puzzle", Icons.Rounded.GridOn),
        GameDefinition(6, "Word Fill", "Complete empty spaces with the correct letters.", GameCategory.CLASSIC, GameMechanic.HANGMAN_MISSING, "Fill", Icons.Rounded.Edit),
        GameDefinition(7, "Missing Letters", "Find the letters missing from each target word.", GameCategory.CLASSIC, GameMechanic.HANGMAN_MISSING, "Letters", Icons.Rounded.Spellcheck),
        GameDefinition(8, "Word Match", "Match words with their correct meanings.", GameCategory.CLASSIC, GameMechanic.MATCH_PAIRS, "Match", Icons.Rounded.CompareArrows),
        GameDefinition(9, "Word Builder", "Create as many words as possible using given letters.", GameCategory.CLASSIC, GameMechanic.WORD_HUNT_WHEEL, "Build", Icons.Rounded.Construction),
        GameDefinition(10, "Word Maze", "Follow a path of letters to discover hidden words.", GameCategory.CLASSIC, GameMechanic.WORD_SEARCH, "Maze", Icons.Rounded.Route),

        // 2. Brain-training word games (11-20)
        GameDefinition(11, "Wordle Challenge", "Guess the secret five-letter word in six tries.", GameCategory.BRAIN, GameMechanic.WORDLE, "Daily Hit", Icons.Rounded.ViewWeek, supportsAi = true),
        GameDefinition(12, "Daily Word Puzzle", "Solve a fresh word puzzle crafted for today.", GameCategory.BRAIN, GameMechanic.WORDLE, "Daily", Icons.Rounded.Today, supportsAi = true),
        GameDefinition(13, "Guess the Word", "Use sharp clues to identify the mystery word.", GameCategory.BRAIN, GameMechanic.QUIZ_CHOICE, "Clues", Icons.Rounded.HelpOutline, quizKind = "clue", supportsAi = true),
        GameDefinition(14, "Four Pics One Word", "Study four visual clues and find the connecting word.", GameCategory.BRAIN, GameMechanic.QUIZ_CHOICE, "Visual", Icons.Rounded.Dashboard, quizKind = "fourpics"),
        GameDefinition(15, "Word Riddle", "Solve witty riddles to discover hidden words.", GameCategory.BRAIN, GameMechanic.QUIZ_CHOICE, "Riddle", Icons.Rounded.Lightbulb, quizKind = "riddle", supportsAi = true),
        GameDefinition(16, "Missing Word Challenge", "Complete sentences using the exact right word.", GameCategory.BRAIN, GameMechanic.QUIZ_CHOICE, "Sentence", Icons.Rounded.ShortText, quizKind = "sentence"),
        GameDefinition(17, "Odd Word Out", "Spot the one word that doesn't belong in the group.", GameCategory.BRAIN, GameMechanic.QUIZ_CHOICE, "Logic", Icons.Rounded.FilterTiltShift, quizKind = "odd"),
        GameDefinition(18, "Word Connections", "Group 16 words into four hidden categories.", GameCategory.BRAIN, GameMechanic.WORD_CONNECTIONS, "Groups", Icons.Rounded.Hub),
        GameDefinition(19, "Synonym Challenge", "Pick words that share similar meanings.", GameCategory.BRAIN, GameMechanic.QUIZ_CHOICE, "Similar", Icons.Rounded.SyncAlt, quizKind = "synonym"),
        GameDefinition(20, "Antonym Challenge", "Pick words with exact opposite meanings.", GameCategory.BRAIN, GameMechanic.QUIZ_CHOICE, "Opposite", Icons.Rounded.Contrast, quizKind = "antonym"),

        // 3. Speed and time-based games (21-30)
        GameDefinition(21, "60-Second Word Hunt", "Find as many words as possible in one minute.", GameCategory.SPEED, GameMechanic.WORD_HUNT_WHEEL, "60s", Icons.Rounded.Timer, isTimed = true, timerOverrideSeconds = 60),
        GameDefinition(22, "Fast Fingers", "Type the correct word before the timer ends.", GameCategory.SPEED, GameMechanic.FAST_TYPE, "Blitz", Icons.Rounded.Keyboard, isTimed = true, timerOverrideSeconds = 45),
        GameDefinition(23, "Word Race", "Outpace a rival wordsmith to finish first.", GameCategory.SPEED, GameMechanic.FAST_TYPE, "Race", Icons.Rounded.DirectionsRun, isTimed = true, timerOverrideSeconds = 50),
        GameDefinition(24, "Rapid Spelling", "Unscramble and spell words as fast as you can.", GameCategory.SPEED, GameMechanic.SCRAMBLE, "Speed", Icons.Rounded.Bolt, isTimed = true, timerOverrideSeconds = 45),
        GameDefinition(25, "Letter Rush", "Forge words rapidly from shimmering letter banks.", GameCategory.SPEED, GameMechanic.WORD_HUNT_WHEEL, "Rush", Icons.Rounded.FlashOn, isTimed = true, timerOverrideSeconds = 45),
        GameDefinition(26, "Word Explosion", "Blast words together before the countdown finishes.", GameCategory.SPEED, GameMechanic.WORD_HUNT_WHEEL, "Blast", Icons.Rounded.Whatshot, isTimed = true, timerOverrideSeconds = 40),
        GameDefinition(27, "Speed Crossword", "Complete a mini crossword against the ticking clock.", GameCategory.SPEED, GameMechanic.CROSSWORD, "Clock", Icons.Rounded.Speed, isTimed = true, timerOverrideSeconds = 90),
        GameDefinition(28, "Quick Word Match", "Pair words with meanings at lightning speed.", GameCategory.SPEED, GameMechanic.MATCH_PAIRS, "Quick", Icons.Rounded.ElectricBolt, isTimed = true, timerOverrideSeconds = 45),
        GameDefinition(29, "Last Letter Challenge", "Chain a new word starting with the last letter.", GameCategory.SPEED, GameMechanic.WORD_CHAIN_LADDER, "Chain", Icons.Rounded.Link, isTimed = true, timerOverrideSeconds = 60),
        GameDefinition(30, "Word Marathon", "Keep discovering words for as long as possible.", GameCategory.SPEED, GameMechanic.WORD_HUNT_WHEEL, "Endurance", Icons.Rounded.AllInclusive, isTimed = true, timerOverrideSeconds = 90),

        // 4. Vocabulary and educational games (31-40)
        GameDefinition(31, "Spelling Bee", "Master tricky spellings with clear clues.", GameCategory.VOCAB, GameMechanic.SCRAMBLE, "Spell", Icons.Rounded.Mic),
        GameDefinition(32, "Learn a New Word", "Discover rich vocabulary words and master meanings.", GameCategory.VOCAB, GameMechanic.QUIZ_CHOICE, "Study", Icons.Rounded.AutoStories, quizKind = "definition"),
        GameDefinition(33, "Vocabulary Builder", "Practice advanced words and sharpen expression.", GameCategory.VOCAB, GameMechanic.QUIZ_CHOICE, "Build", Icons.Rounded.TrendingUp, quizKind = "synonym"),
        GameDefinition(34, "Definition Detective", "Identify the exact word from its definition.", GameCategory.VOCAB, GameMechanic.QUIZ_CHOICE, "Detect", Icons.Rounded.Plagiarism, quizKind = "definition"),
        GameDefinition(35, "Complete the Sentence", "Choose the best word to finish every sentence.", GameCategory.VOCAB, GameMechanic.QUIZ_CHOICE, "Grammar", Icons.Rounded.FormatQuote, quizKind = "sentence"),
        GameDefinition(36, "Word Categories", "Sort tricky words into the right theme groups.", GameCategory.VOCAB, GameMechanic.WORD_CONNECTIONS, "Sort", Icons.Rounded.Category),
        GameDefinition(37, "Synonym Matching", "Connect words with their closest synonyms.", GameCategory.VOCAB, GameMechanic.MATCH_PAIRS, "Pairs", Icons.Rounded.JoinInner),
        GameDefinition(38, "Antonym Matching", "Connect words with their sharpest opposites.", GameCategory.VOCAB, GameMechanic.MATCH_PAIRS, "Pairs", Icons.Rounded.SwapHoriz),
        GameDefinition(39, "English Master", "Test your command of English usage and idioms.", GameCategory.VOCAB, GameMechanic.QUIZ_CHOICE, "Quiz", Icons.Rounded.School, quizKind = "trivia"),
        GameDefinition(40, "Dictionary Challenge", "Decode the meaning of unfamiliar words.", GameCategory.VOCAB, GameMechanic.QUIZ_CHOICE, "Lexicon", Icons.Rounded.LibraryBooks, quizKind = "definition"),

        // 5. Creative word games (41-50)
        GameDefinition(41, "Word Story", "Weave a mini-story using random target words with AI review.", GameCategory.CREATIVE, GameMechanic.SENTENCE_STORY, "AI Story", Icons.Rounded.HistoryEdu, supportsAi = true),
        GameDefinition(42, "Make a Sentence", "Arrange shuffled word tiles into meaningful sentences.", GameCategory.CREATIVE, GameMechanic.SENTENCE_STORY, "Arrange", Icons.Rounded.Subject),
        GameDefinition(43, "Word Chain", "Build a continuous chain of linked words.", GameCategory.CREATIVE, GameMechanic.WORD_CHAIN_LADDER, "Chain", Icons.Rounded.LinearScale),
        GameDefinition(44, "Letter Connect", "Connect letter tiles to spin hidden words.", GameCategory.CREATIVE, GameMechanic.WORD_HUNT_WHEEL, "Connect", Icons.Rounded.Gesture),
        GameDefinition(45, "Hidden Message", "Crack Caesar-shifted secret messages.", GameCategory.CREATIVE, GameMechanic.CIPHER_DECODE, "Cipher", Icons.Rounded.LockOpen),
        GameDefinition(46, "Word Detective", "Uncover hidden meanings inside clever clues.", GameCategory.CREATIVE, GameMechanic.QUIZ_CHOICE, "Mystery", Icons.Rounded.FindInPage, quizKind = "clue"),
        GameDefinition(47, "Picture Word Challenge", "Identify the word linked to illustrated symbol tiles.", GameCategory.CREATIVE, GameMechanic.QUIZ_CHOICE, "Visual", Icons.Rounded.ImageSearch, quizKind = "fourpics"),
        GameDefinition(48, "Word Association", "Pick the strongest concept connected to the prompt.", GameCategory.CREATIVE, GameMechanic.QUIZ_CHOICE, "Link", Icons.Rounded.AccountTree, quizKind = "synonym"),
        GameDefinition(49, "Complete the Word", "Fill in the missing characters to finish the word.", GameCategory.CREATIVE, GameMechanic.HANGMAN_MISSING, "Complete", Icons.Rounded.FactCheck),
        GameDefinition(50, "Create Your Own Word", "Combine letters freely to discover valid English words.", GameCategory.CREATIVE, GameMechanic.WORD_HUNT_WHEEL, "Forge", Icons.Rounded.Create),

        // 6. Multiplayer and competitive games (51-60)
        GameDefinition(51, "1 vs 1 Word Battle", "Go head-to-head against a live speed challenger.", GameCategory.MULTIPLAYER, GameMechanic.FAST_TYPE, "Duel", Icons.Rounded.SportsMma, isTimed = true, timerOverrideSeconds = 50),
        GameDefinition(52, "Team Word Challenge", "Contribute high-scoring words to beat the team goal.", GameCategory.MULTIPLAYER, GameMechanic.FAST_TYPE, "Co-op", Icons.Rounded.Groups, isTimed = true, timerOverrideSeconds = 55),
        GameDefinition(53, "Online Word Tournament", "Climb tournament rounds and post your best score.", GameCategory.MULTIPLAYER, GameMechanic.FAST_TYPE, "Tourney", Icons.Rounded.EmojiEvents, isTimed = true, timerOverrideSeconds = 45),
        GameDefinition(54, "Word Championship", "Play high-stakes rapid rounds for championship points.", GameCategory.MULTIPLAYER, GameMechanic.FAST_TYPE, "Champ", Icons.Rounded.MilitaryTech, isTimed = true, timerOverrideSeconds = 45),
        GameDefinition(55, "Guess My Word", "Crack a rival's secret five-letter word before they crack yours.", GameCategory.MULTIPLAYER, GameMechanic.WORDLE, "Versus", Icons.Rounded.QuestionAnswer),
        GameDefinition(56, "Word Auction", "Bid your longest valid word to win the round.", GameCategory.MULTIPLAYER, GameMechanic.WORD_HUNT_WHEEL, "Longest", Icons.Rounded.Gavel, isTimed = true, timerOverrideSeconds = 60),
        GameDefinition(57, "Word Bingo", "Match clue words fast to clear your bingo board.", GameCategory.MULTIPLAYER, GameMechanic.MATCH_PAIRS, "Bingo", Icons.Rounded.Apps),
        GameDefinition(58, "Word Trivia", "Answer rapid vocabulary and language trivia rounds.", GameCategory.MULTIPLAYER, GameMechanic.QUIZ_CHOICE, "Trivia", Icons.Rounded.Quiz, quizKind = "trivia"),
        GameDefinition(59, "Daily Leaderboard Challenge", "Set today's top score and climb the global board.", GameCategory.MULTIPLAYER, GameMechanic.FAST_TYPE, "Ranked", Icons.Rounded.Leaderboard, isTimed = true, timerOverrideSeconds = 60),
        GameDefinition(60, "Global Word Hunt", "Hunt high-value words in the ranked global arena.", GameCategory.MULTIPLAYER, GameMechanic.WORD_HUNT_WHEEL, "Global", Icons.Rounded.Public, isTimed = true, timerOverrideSeconds = 60),

        // 7. Advanced and unique 2027 games (61-70)
        GameDefinition(61, "AI Word Master", "Duel an intelligent Gemini word opponent turn by turn.", GameCategory.ADVANCED, GameMechanic.AI_MASTER, "Gemini AI", Icons.Rounded.AutoAwesome, supportsAi = true),
        GameDefinition(62, "Mystery Word Adventure", "Solve story-driven clues to unlock the next chapter.", GameCategory.ADVANCED, GameMechanic.QUIZ_CHOICE, "Quest", Icons.Rounded.Explore, quizKind = "riddle", supportsAi = true),
        GameDefinition(63, "Word Kingdom", "Build kingdom points by conquering vocabulary challenges.", GameCategory.ADVANCED, GameMechanic.QUIZ_CHOICE, "Kingdom", Icons.Rounded.Castle, quizKind = "definition"),
        GameDefinition(64, "Word Treasure Hunt", "Uncover hidden treasure words inside the grid.", GameCategory.ADVANCED, GameMechanic.WORD_SEARCH, "Treasure", Icons.Rounded.Map),
        GameDefinition(65, "Escape the Word Room", "Crack cipher clues before time expires to escape.", GameCategory.ADVANCED, GameMechanic.CIPHER_DECODE, "Escape", Icons.Rounded.Key, isTimed = true, timerOverrideSeconds = 90),
        GameDefinition(66, "Word Puzzle Adventure", "Complete varied word missions to earn stars.", GameCategory.ADVANCED, GameMechanic.QUIZ_CHOICE, "Mission", Icons.Rounded.Flag, quizKind = "clue", supportsAi = true),
        GameDefinition(67, "Infinite Word Challenge", "Endless generated five-letter word rounds.", GameCategory.ADVANCED, GameMechanic.WORDLE, "Endless", Icons.Rounded.AllInclusive, supportsAi = true),
        GameDefinition(68, "Word Detective Mystery", "Crack AI-generated mysteries using word clues.", GameCategory.ADVANCED, GameMechanic.QUIZ_CHOICE, "AI Case", Icons.Rounded.Fingerprint, quizKind = "riddle", supportsAi = true),
        GameDefinition(69, "Daily Brain Booster", "Sharpen focus with a daily mixed brain puzzle.", GameCategory.ADVANCED, GameMechanic.WORDLE, "Booster", Icons.Rounded.WbSunny, supportsAi = true),
        GameDefinition(70, "Ultimate Word Master", "Mix trivia, riddles, synonyms, and definitions in one run.", GameCategory.ADVANCED, GameMechanic.QUIZ_CHOICE, "Ultimate", Icons.Rounded.WorkspacePremium, quizKind = "ultimate", supportsAi = true),

        // 8. Bonus games (71-90)
        GameDefinition(71, "Hangman", "Guess letters before your six lives disappear.", GameCategory.BONUS, GameMechanic.HANGMAN_MISSING, "Classic", Icons.Rounded.AccessibilityNew),
        GameDefinition(72, "Boggle", "Spot as many words as possible from a letter matrix.", GameCategory.BONUS, GameMechanic.WORD_HUNT_WHEEL, "Matrix", Icons.Rounded.Grid4x4, isTimed = true, timerOverrideSeconds = 60),
        GameDefinition(73, "Scrabble", "Craft high-value words using scored letter tiles.", GameCategory.BONUS, GameMechanic.WORD_HUNT_WHEEL, "Points", Icons.Rounded.ViewModule),
        GameDefinition(74, "Word Ladder", "Transform one word into another step by step.", GameCategory.BONUS, GameMechanic.WORD_CHAIN_LADDER, "Ladder", Icons.Rounded.Stairs),
        GameDefinition(75, "Anagrams", "Rearrange letters to reveal hidden twin words.", GameCategory.BONUS, GameMechanic.SCRAMBLE, "Swap", Icons.Rounded.SwapCalls),
        GameDefinition(76, "Alphabet Race", "Type swift target words before the timer drops.", GameCategory.BONUS, GameMechanic.FAST_TYPE, "Race", Icons.Rounded.FastForward, isTimed = true, timerOverrideSeconds = 45),
        GameDefinition(77, "Rhyming Words", "Pick the crispest word that rhymes with the prompt.", GameCategory.BONUS, GameMechanic.QUIZ_CHOICE, "Rhyme", Icons.Rounded.MusicNote, quizKind = "rhyme"),
        GameDefinition(78, "Word Pyramid", "Climb from short 3-letter words to 6-letter giants.", GameCategory.BONUS, GameMechanic.WORD_HUNT_WHEEL, "Climb", Icons.Rounded.ChangeHistory),
        GameDefinition(79, "Word Snake", "Trace twisting words hidden in the grid.", GameCategory.BONUS, GameMechanic.WORD_SEARCH, "Snake", Icons.Rounded.Timeline),
        GameDefinition(80, "Secret Code Words", "Decrypt shifted alphabet messages to reveal secrets.", GameCategory.BONUS, GameMechanic.CIPHER_DECODE, "Code", Icons.Rounded.Password),
        GameDefinition(81, "Missing Vowels", "Restore the dropped vowels to complete each word.", GameCategory.BONUS, GameMechanic.HANGMAN_MISSING, "Vowels", Icons.Rounded.TextFields),
        GameDefinition(82, "Letter Swap", "Untangle swapped characters into real English words.", GameCategory.BONUS, GameMechanic.SCRAMBLE, "Swap", Icons.Rounded.Compare),
        GameDefinition(83, "Compound Word Challenge", "Combine two words into one seamless compound word.", GameCategory.BONUS, GameMechanic.QUIZ_CHOICE, "Compound", Icons.Rounded.Extension, quizKind = "compound"),
        GameDefinition(84, "Plural Challenge", "Choose the correct plural form for tricky nouns.", GameCategory.BONUS, GameMechanic.QUIZ_CHOICE, "Plural", Icons.Rounded.Filter2, quizKind = "plural"),
        GameDefinition(85, "Singular Challenge", "Spot the accurate singular root of plural nouns.", GameCategory.BONUS, GameMechanic.QUIZ_CHOICE, "Singular", Icons.Rounded.Filter1, quizKind = "singular"),
        GameDefinition(86, "Word Association Race", "Pick rapid linked words under pressure.", GameCategory.BONUS, GameMechanic.QUIZ_CHOICE, "Rapid", Icons.Rounded.FlashAuto, isTimed = true, quizKind = "synonym", timerOverrideSeconds = 45),
        GameDefinition(87, "Finish the Phrase", "Complete beloved English idioms and sayings.", GameCategory.BONUS, GameMechanic.QUIZ_CHOICE, "Idioms", Icons.Rounded.ChatBubbleOutline, quizKind = "phrase"),
        GameDefinition(88, "Spelling Challenge", "Spell tough everyday and scholar words cleanly.", GameCategory.BONUS, GameMechanic.SCRAMBLE, "Spell", Icons.Rounded.Verified),
        GameDefinition(89, "Word Memory Match", "Flip and match related word pairs from memory.", GameCategory.BONUS, GameMechanic.MATCH_PAIRS, "Memory", Icons.Rounded.Style),
        GameDefinition(90, "Hidden Word Pictures", "Track hidden themed words across a busy board.", GameCategory.BONUS, GameMechanic.WORD_SEARCH, "Hidden", Icons.Rounded.Visibility)
    )

    fun byNumber(number: Int): GameDefinition = allGames.firstOrNull { it.number == number } ?: allGames.first()

    fun byCategory(category: GameCategory): List<GameDefinition> = allGames.filter { it.category == category }

    fun dailyGame(dayOfYear: Int): GameDefinition {
        val pool = listOf(11, 12, 18, 1, 5, 15, 3, 21, 61, 41)
        return byNumber(pool[dayOfYear % pool.size])
    }
}
