<div align="center">

<img src="app/src/main/res/drawable/img_word_hero.jpg" alt="WordVerse Banner" width="100%" />

# WordVerse — 90-Game Word Puzzle Collection

**A modern Android word game suite built with Kotlin, Jetpack Compose, Material Design 3, Room, and Firebase.**

![Android](https://img.shields.io/badge/Android-API%2024%E2%80%9337-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Compose%20M3-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-Auth%20%7C%20Firestore%20%7C%20AI-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)
![Games](https://img.shields.io/badge/Games-90%20Unique-2B59FF?style=for-the-badge)
![Stages](https://img.shields.io/badge/Campaign-900%20Stages-F59E0B?style=for-the-badge)
![License](https://img.shields.io/badge/License-MIT-0EA5E9?style=for-the-badge)

</div>

---

## Overview

**WordVerse** brings together **90 curated word games** across **8 themed collections**, **900 progressive stages** (10 per game), and **3 difficulty levels** (`Beginner 1×`, `Intermediate 2×`, `Expert 3×`) — totaling **2,700 unique level × stage challenges** and **2,700 earnable stars**.

Play completely **offline** with automatic local Room persistence, or sign in with **Google** via Jetpack Credential Manager to sync your progress, climb the live **Global Leaderboard Podium**, and unlock **AI smart hints** and the **AI Word Master** powered by Firebase AI Logic.

---

## Screenshots & Preview Gallery

> *High-fidelity UI preview illustrations showcasing WordVerse's core screens, winner celebrations, and interactive gamification systems.*

| Home Hub & 3D Sticker Shelf | 90-Game Library & Stage Picker |
| :---: | :---: |
| <img src="docs/screenshots/01_home_hub.jpg" alt="WordVerse Home Hub preview" width="260" /> | <img src="docs/screenshots/02_games_library.jpg" alt="WordVerse Games Library and Stage Picker preview" width="260" /> |
| *XP level bar, animated mascot, Lucky Wheel, 3D Stickers shelf, and Daily Quests* | *Searchable 90-game catalog with category filters and 10-stage progress picker* |

| Victory & Stage Clear Celebration | Lucky Spin Wheel & 3D Sticker Album |
| :---: | :---: |
| <img src="docs/screenshots/03_victory_celebration.jpg" alt="WordVerse Victory Celebration preview" width="260" /> | <img src="docs/screenshots/04_wheel_stickers.jpg" alt="WordVerse Lucky Wheel and Sticker Album preview" width="260" /> |
| *Rotating golden sunburst, staggered 3-star burst, confetti, level-up badge & reward tickers* | *8-slice fortune wheel with free daily spins and drag-to-tilt glossy 3D stickers* |

---

## Key Features

### 🎮 90 Word Games Across 8 Collections
| Category | # Range | Highlights |
| :--- | :---: | :--- |
| **Classic Word Games** | #1–10 | Word Search, Word Hunt, Word Scramble, Jumble, Mini Crossword, Word Fill, Missing Letters, Word Match, Word Builder, Word Maze |
| **Brain-Training Games** | #11–20 | Wordle Challenge, Daily Word Puzzle, Guess the Word, Four Pics One Word, Word Riddle, Odd Word Out, Word Connections, Synonyms, Antonyms |
| **Speed & Time-Based** | #21–30 | 60-Second Word Hunt, Fast Fingers, Word Race, Rapid Spelling, Letter Rush, Word Explosion, Speed Crossword, Quick Word Match, Last Letter, Marathon |
| **Vocabulary & Learning** | #31–40 | Spelling Bee, Learn a New Word, Vocab Builder, Definition Detective, Complete the Sentence, Categories, Synonym & Antonym Match, Dictionary Challenge |
| **Creative Word Games** | #41–50 | Word Story (AI-powered), Make a Sentence, Word Chain, Letter Connect, Hidden Message Cipher, Word Detective, Word Association, Create Your Own Word |
| **Competitive & Arena** | #51–60 | 1v1 Word Battle, Team Challenge, Tournament, Championship, Word Auction, Word Bingo, Word Trivia, Daily Ranked Leaderboard |
| **Advanced 2027 AI Lab** | #61–70 | AI Word Master (live Gemini duel), Mystery Word Adventure, Word Kingdom, Treasure Hunt, Escape the Word Room, Infinite Challenge |
| **Bonus Collection** | #71–90 | Hangman, Word Ladder, Boggle, Rhymes, Memory Match & expanded themed challenges |

### 🚀 Progression, Animations & Gamification
- **900 Numbered Stages** — Sequential unlocking (10 stages per game) with 1–3 star ratings and a quick **Difficulty Switcher** right inside the Stage Picker.
- **Stage & Level Transitions** — Smooth horizontal `AnimatedContent` slide/fade transitions with a sleek circular **Stage Launch Interstitial** when advancing between stages, games, or difficulty levels.
- **Winner & Victory Celebrations**:
  - Rotating **golden sunburst rays** behind the victor's floating 3D sticker (`Crown`, `Treasure Chest` for Stage 10 mastery, or encouraging `Owl`)
  - **Staggered 3-star spring burst** with golden expanding spark rings
  - **Animated numeric count-ups** for Points, Coins, and XP
  - Full-screen **confetti particle burst** on wins, wheel spins, daily rewards, and quest claims
  - Inline **Level-Up banner**, **New 3D Sticker**, and **Badge Unlocked** reveals directly on the victory screen
  - **Grand Mastery CTA** after Stage 10 to jump straight into the next difficulty level (`Beginner → Intermediate → Expert`)
- **Interactive 3D Stickers** — 8 collectible stickers (5 glossy generated 3D die-cut artworks + 3 holographic vector emblems) with **drag-to-tilt 3D perspective**, sweeping holographic sheen, and spring bounce.
- **Live Interactive Mascot Illustration** — Tap-reactive Compose `Canvas` mascot with orbiting glowing word sparks and shockwave ripples.
- **Daily Lucky Spin Wheel** — 8-slice spinning wheel with deceleration easing, 1 free daily spin, 50-coin bonus re-spins, jackpot prizes, and mystery sticker unlocks.
- **Daily Quests & Streaks** — Live progress tracking, coin/XP rewards, and global **Level-Up Celebration Dialog** whenever out-of-game XP crosses a threshold.
- **20 Achievement Badges** — Milestone badges covering streaks, stages cleared, stars earned, AI challenges, and total score.
- **Global Arena Podium** — Top-3 champions displayed on an elevated animated golden sunburst podium synced live via Cloud Firestore.

### ♿ Accessibility & Adaptive Layout
- Edge-to-edge rendering with `WindowInsets.safeDrawing` and gesture bar padding
- Minimum **48×48 dp** touch targets across all interactive controls
- Full **TalkBack** `contentDescription` labels and Compose `testTag` hooks
- Adaptive navigation switching from bottom `NavigationBar` (phones) to side `NavigationRail` (tablets/foldables `>= 600.dp`)
- Bundled local Google Fonts (`Fraunces`, `Plus Jakarta Sans`, `JetBrains Mono`) and light/dark Material 3 themes

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Kotlin |
| **UI Framework** | Jetpack Compose + Material Design 3 |
| **Architecture** | MVVM (`ViewModel`, `StateFlow`, `collectAsStateWithLifecycle`) + Repository pattern |
| **Local Storage** | Room Database v3 (offline-first progress, stage stars, match history, XP, stickers, quests) |
| **Cloud Backend** | Firebase Authentication (Google Sign-In via Credential Manager), Cloud Firestore, App Check |
| **Cloud AI** | Firebase AI Logic (`Firebase.ai`) for smart hints, AI Word Master, and Word Story |
| **Image Loading** | Coil 2 (`AsyncImage`) with inspection-mode preview support |
| **Concurrency** | Kotlin Coroutines & Flow |
| **Build System** | Gradle Kotlin DSL (`build.gradle.kts`) with Version Catalog (`libs.versions.toml`) |

---

## Project Structure

```text
├── app/src/main/
│   ├── AndroidManifest.xml
│   ├── java/com/example/
│   │   ├── MainActivity.kt              # Edge-to-edge root, Auth gate, adaptive NavBar/Rail & dialogs
│   │   ├── data/
│   │   │   ├── WordVerseRepository.kt   # Unified offline/cloud repository & GameFinishSummary
│   │   │   └── local/                   # Room v3 DB, entities & DAO
│   │   ├── firebase/                    # Google Auth, App Check, Firestore & Firebase AI Logic
│   │   ├── games/
│   │   │   ├── GameCatalog.kt           # 90 games, 8 categories, 14 mechanics, 20 badges
│   │   │   ├── GamificationCatalog.kt   # 8 stickers, 8 wheel slices, Daily Quests, XP/Rank math
│   │   │   ├── WordBank.kt              # Verified 5/6-letter Wordle, scramble & dictionary banks
│   │   │   ├── WordBankExtended.kt      # Verified crosswords, hunt packs, ciphers & 1-letter ladders
│   │   │   └── QuizBank.kt              # 166 curated vocabulary, trivia & riddle questions
│   │   ├── ui/
│   │   │   ├── WordVerseViewModel.kt    # StateFlows, rewards & level-up detection
│   │   │   ├── components/
│   │   │   │   ├── CelebrationAnimations.kt  # Sunburst, star burst, tickers, stage splash, level-up dialog
│   │   │   │   ├── GamificationHub.kt        # Lucky Spin Wheel, 3D Sticker Album, Daily Quests
│   │   │   │   └── InteractiveStickers.kt    # Drag-to-tilt 3D cards, animated mascot, confetti, XP bar
│   │   │   ├── games/                   # 14 playable game mechanics + animated GameResultOverlay
│   │   │   ├── screens/                 # Auth, Home, Library, Arena/Leaderboard, Profile, StagePicker, ActiveGameHost
│   │   │   └── theme/                   # Material 3 colors, typography & theme tokens
│   │   └── util/SoundFeedback.kt        # Haptics & audio feedback
│   └── res/
│       ├── drawable/                    # Hero banners & 5 glossy 3D sticker drawables
│       └── font/                        # Fraunces, Plus Jakarta Sans & JetBrains Mono
├── docs/screenshots/                    # High-fidelity UI preview mockups for README
├── .github/                             # Issue templates & PR template
├── ARCHITECTURE.md                      # Detailed system & data flow architecture
├── CHANGELOG.md                         # Release history
├── CONTRIBUTING.md                      # Contribution & game-authoring guide
├── CODE_OF_CONDUCT.md                   # Community standards
├── SECURITY.md                          # Security & Firestore zero-trust rules overview
├── firestore.rules                      # Cloud Firestore security rules
├── firebase-blueprint.json              # Firestore schema blueprint
└── LICENSE                              # MIT License
```

---

## Getting Started

### Prerequisites
- **Android Studio** (latest stable with AGP support matching `gradle/libs.versions.toml`)
- **JDK 11+**
- **Android SDK** (`compileSdk 37`, `minSdk 24`)
- *(Optional)* A **Firebase project** with Authentication (Google Sign-In), Cloud Firestore, App Check, and Firebase AI Logic enabled for cloud sync and AI features. Offline play works out of the box without sign-in.

### Build & Run
1. **Clone the repository**
   ```bash
   git clone https://github.com/<your-username>/wordverse.git
   cd wordverse
   ```
2. **Environment & Secrets**
   - Review `.env.example` for optional third-party configuration placeholders.
   - In Google AI Studio, configure any required keys in the **Secrets panel** rather than hardcoding secrets or committing `.env`.
   - For Firebase features outside AI Studio, connect your Firebase app configuration (`app/google-services.json`) and deploy `firestore.rules`.
3. **Compile & Run**
   ```bash
   ./gradlew :app:assembleDebug
   ```
   Or open the project in Android Studio and press **Run**.

### Local Tests
```bash
./gradlew :app:testDebugUnitTest
```

### CI/CD, Tags & Automated Releases
WordVerse ships with ready-to-use GitHub Actions workflows in `.github/workflows/`:
- **Android CI (`ci.yml`)** — Runs unit tests and builds a downloadable Debug APK on every push and pull request.
- **Android Release (`release.yml`)** — Triggers automatically on version tags (`v*`) or manual dispatch to build APKs/AABs, generate `SHA256SUMS.txt`, extract release notes from `CHANGELOG.md` (+ auto-generated commit notes via `.github/release.yml`), and publish a **GitHub Release**.
- **Create Version Tag (`auto-tag.yml`)** — Manual workflow to bump `patch`/`minor`/`major` (or set a custom tag) and push the tag.

To cut a release from your terminal:
```bash
git tag -a v1.3.0 -m "WordVerse v1.3.0"
git push origin v1.3.0
```

> **Optional Signed Release Secrets** (Repository Settings → Secrets and variables → Actions):
> - `RELEASE_KEYSTORE_BASE64`, `STORE_PASSWORD`, `KEY_PASSWORD` — enables signed `release.apk` and `release.aab` outputs (alias: `upload`). Without these, releases still publish the ready-to-install `debug.apk`.
> - `GOOGLE_SERVICES_JSON_BASE64` — optionally restores `app/google-services.json` during CI/Release builds.

---

## Verified Word Bank Highlights

All puzzle datasets are programmatically validated for fairness and solvability:
- **150** unique 5-letter Wordle words & **70** unique 6-letter Wordle words
- **90** unique scramble puzzles & **96** fast-type challenges
- **1,123** unique dictionary words
- **166** curated quiz, trivia, synonym/antonym & riddle questions
- **10** verified symmetric 4×4 mini crosswords
- **12** Word Hunt packs (**421** verified valid words)
- **10** verified single-letter-step Word Ladders
- **20** cipher puzzles, **15** Four-Pics puzzles, **15** sentence/story packs, **12** Word Search themes, **10** Connections boards (40 groups), and **72** match pairs

---

## Documentation

- [Architecture Guide](ARCHITECTURE.md) — MVVM layers, Room v3 schema, Firebase sync & animation engine
- [Changelog](CHANGELOG.md) — Version history and feature milestones
- [Contributing Guide](CONTRIBUTING.md) — How to add new games, stages, and animations
- [Code of Conduct](CODE_OF_CONDUCT.md) — Community guidelines
- [Security Policy](SECURITY.md) — Zero-trust Firestore rules & secret handling

---

## License

Released under the [MIT License](LICENSE).
