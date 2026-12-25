# WordVerse Architecture

WordVerse follows an **offline-first MVVM + Repository** architecture built entirely with Kotlin, Jetpack Compose, Material Design 3, Room v3, and Firebase.

## High-Level Diagram

```mermaid
flowchart TD
    UI[Jetpack Compose Screens\nHome · Library · Arena · Profile · ActiveGameHost]
    ANIM[Celebration & Motion Layer\nSunburst · StarBurst · StageTransition · Confetti · 3D Stickers]
    VM[WordVerseViewModel\nStateFlows · Rewards · Level-Up Detection]
    REPO[WordVerseRepository\nUnified Local + Cloud Coordinator]
    ROOM[(Room Database v3\nStats · GameProgress · StageProgress · Matches)]
    AUTH[Firebase Auth\nGoogle Sign-In via Credential Manager]
    FS[(Cloud Firestore\nProfiles & Live Global Leaderboard)]
    AI[Firebase AI Logic\nSmart Hints · AI Word Master · Word Story]

    UI --> ANIM
    UI --> VM
    VM --> REPO
    REPO --> ROOM
    REPO -. Signed-in only .-> FS
    UI --> AUTH
    UI -. Signed-in only .-> AI
```

## Module Responsibilities

### 1. Presentation Layer (`com.example.ui`)
- **`screens/`**:
  - `AuthScreen.kt` — Google Sign-In via Jetpack Credential Manager + offline Guest Mode.
  - `HomeScreen.kt` — Greeting, streak/coin pills, `XpLevelBar`, pulsing Lucky Wheel & Daily Gift cards, 900-Stage Campaign summary, interactive 3D Sticker Shelf, Daily Quests, and category shortcuts.
  - `LibraryScreen.kt` — Real-time search across all 90 games with category chips, stage completion pills, and star counts.
  - `StagePickerDialog.kt` — 10-stage sequential unlock grid, star ratings, inline **Difficulty Level Switcher**, and pulsing recommended stage tile.
  - `ActiveGameHostScreen.kt` — Hosts all 14 game mechanics with `AnimatedContent` slide/fade transitions, brief `StageTransitionOverlay` interstitials, live timer, AI hint banner, and victory/mastery handling.
  - `LeaderboardScreen.kt` — Daily ranked shortcut, top-3 **Winners Podium** with rotating golden sunburst, and real-time Cloud Firestore rankings.
  - `ProfileScreen.kt` — Profile editor, stats grid, XP bar, 3D Sticker Album launcher, dark mode/sound toggles, 20 achievement badges, and match history.
- **`components/`**:
  - `CelebrationAnimations.kt` — `GoldenSunburstBackdrop`, `AnimatedStarBurstRow`, `AnimatedCounterText`, `StageTransitionOverlay`, `LevelUpCelebrationDialog`, and `rememberPulseScale`.
  - `InteractiveStickers.kt` — `Interactive3DStickerCard` (drag-to-tilt perspective + holographic sheen), `AnimatedWordMascotIllustration`, `ConfettiBurstOverlay`, and `XpLevelBar`.
  - `GamificationHub.kt` — `DailyLuckyWheelDialog`, `StickerAlbumDialog`, and `InteractiveQuestsCard`.
- **`games/`**:
  - 5 modular files implementing all **14 reusable mechanics** plus `GameResultOverlay.kt` (live score-bump header & animated victory card).

### 2. State Management (`WordVerseViewModel`)
- Exposes immutable `StateFlow` streams via `stateIn(..., SharingStarted.WhileSubscribed(5000L), ...)`.
- Emits `pendingLevelUp: StateFlow<Int?>` when out-of-game XP rewards (Daily Gift, Daily Quests, Lucky Wheel) cross a level threshold (`XP_PER_LEVEL = 250`).
- Returns `GameFinishSummary` from `recordGameFinished(...)` so the victory screen renders exact earned score/coins/XP, level-up transitions, newly unlocked 3D stickers, and newly unlocked badges with zero race conditions.

### 3. Data & Persistence (`com.example.data`)
- **Offline-first Room Database (v3)**:
  - `LocalPlayerStats`: display name, coins, points, streak, XP, spin date, daily claim date, unlocked badges CSV, unlocked stickers CSV, claimed daily quests CSV, theme/sound preferences.
  - `LocalGameProgress`: per-game best score, plays, wins, completion flag.
  - `LocalStageProgress`: composite `(gameNumber, stageNumber)` key storing stage stars (0–3), best score, plays, and cleared flag.
  - `LocalMatchHistory`: timestamped recent match entries.
- **Cloud Firestore (Zero-Trust)**:
  - All Firestore reads/writes are strictly gated behind Google Sign-In (`Firebase.auth.currentUser != null`).
  - Anonymous auth is never used.
  - Security rules live in `firestore.rules` and enforce schema validation and `unlockedBadges.size() <= 30`.

### 4. Game Content & Verification (`com.example.games`)
- `GameCatalog.kt` defines all 90 games, 8 categories, 14 mechanics, `STAGES_PER_GAME = 10`, `MAX_TOTAL_STARS = 2700`, and 20 badges.
- `GamificationCatalog.kt` defines 8 stickers (5 glossy 3D images + 3 vector emblems), 8 Lucky Wheel slices, 3 Daily Quests, and XP rank titles.
- `WordBank.kt`, `WordBankExtended.kt`, and `QuizBank.kt` contain verified puzzle sets (symmetric crosswords, valid hunt words, single-letter word ladders).
