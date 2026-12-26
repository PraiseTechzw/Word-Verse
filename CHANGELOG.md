# Changelog

All notable changes to **WordVerse** are documented in this file.
The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [1.4.0] — 2026-12-26
### Added
- **Coin Shop & Backpack**: spend earned coins on Smart Hints, +20s Time Boosts, 2× XP/Coins Boosters, Streak Freezes, and 3D Stickers.
- **Redesigned Gameplay Across All 14 Modes**: crisp 3D beveled tiles, flip animations, Bezier connectors, enhanced Word Search/Hunt banks with progressive difficulty, and live streak counters.
- **Complete 8-Section Settings Suite**: smart in-app Update Hub (Stable/Beta channels & changelog timeline), Feedback & Rating dialogs, Privacy Policy, Terms & Licenses, Fair Play Anti-Cheat Shield, daily reminder scheduling, progress export, and local reset controls.
- **Developer Credit Card**: added Praise Masunga (PraiseTechZW) contact card with WhatsApp and Gmail (`praisetechzw@gmail.com`) actions.

### Fixed
- Upgraded GitHub Actions CI and Release workflows to **JDK 21** (required for Robolectric SDK 36) and fixed `setup-android` SDK package installation (`platform-tools`).
- Resolved `default_web_client_id` dynamically in `AuthHelpers.kt` so CI builds succeed cleanly even when `google-services.json` is absent.
- Replaced deprecated `VolumeUp` and `ExitToApp` icons in `SettingsScreen.kt` with `AutoMirrored` variants.
- Automated GitHub Releases on pushes to `main`/`master` with tags, release notes, and public APK/AAB downloads.

## [1.3.0] — 2026-12-25
### Added
- **Winner & Level-Up Celebration Suite** (`CelebrationAnimations.kt`):
  - Rotating **golden sunburst rays** backdrop behind victor crowns, chests, and top-1 podiums.
  - **Staggered 3-star spring burst** with golden expanding spark rings.
  - **Animated numeric count-ups** for Points, Coins, and XP on the victory card.
  - Global **Level-Up Celebration Dialog** triggered when Daily Gifts, Daily Quests, or the Lucky Wheel push you to a new level.
  - **Stage Launch Interstitial Splash** (`StageTransitionOverlay`) when advancing stages, games, or difficulty levels.
  - Inline **Newly Unlocked 3D Sticker** & **Badge Unlocked** reveal pills driven by `GameFinishSummary`.
- **Stage 10 Mastery & Next-Level Progression** — Clearing Stage 10 unlocks a bold **Level Up → Intermediate / Expert** button directly on the victory screen.
- **Smooth Screen & Stage Transitions** — Added `AnimatedContent` slide/fade transitions between stages/games/levels and fade transitions between bottom tabs.
- **Stage Picker Difficulty Switcher** — Switch between `Beginner`, `Intermediate`, and `Expert` inside `StagePickerDialog`, with a gentle breathing pulse on the next recommended unlocked stage.
- **Arena Winners Podium** — Elevated animated top-3 podium banner with golden crown sunburst on `LeaderboardScreen`.
- **Live Game Header Motion** — Spring score-bump pop when points increase and urgency pulse when the countdown timer drops to 10 seconds or below.
- **Professional Repository Documentation & Previews**:
  - `README.md` with badges, feature catalog, verified counts, and showcase screenshot gallery (`docs/screenshots/`).
  - `ARCHITECTURE.md`, `CONTRIBUTING.md`, `CODE_OF_CONDUCT.md`, `SECURITY.md`, `LICENSE`, and `.github/` issue/PR templates.

## [1.2.0] — 2026-12-24
### Added
- **5 Glossy 3D Die-Cut Stickers** (`sticker_3d_crown`, `sticker_3d_owl`, `sticker_3d_rocket`, `sticker_3d_flame`, `sticker_3d_chest`).
- **Interactive 3D Sticker Album** with drag-to-tilt perspective, sweeping holographic sheen, and spring bounce.
- **Interactive Canvas Mascot Illustration** inside the XP Level Bar with tap-to-spin orbiting word sparks and shockwave ripples.
- **Daily Lucky Spin Wheel** (8 slices, 1 free daily spin, 50-coin re-spins, mystery sticker unlocks).
- **Daily Quests Card** with live progress bars and Claim buttons.
- **Confetti Burst Overlay** on wins, wheel spins, daily rewards, and quest claims.
- Upgraded Room Database to **v3** to persist XP, spin dates, unlocked stickers, and claimed quests.

## [1.1.0] — 2026-12-24
### Added
- Expanded campaign to **900 numbered stages** (10 stages per game across all 90 games) and **2,700 earnable stars**.
- Added `StagePickerDialog` with sequential unlocking and star badges.
- Expanded achievement milestones to **20 badges**.
- Audited and fixed word banks (replaced duplicate `SILVER` with `SUMMIT`, replaced Stage 7 crossword with symmetric square, removed impossible Word Hunt entries, replaced multi-letter Word Ladders with verified 1-letter ladders).

## [1.0.0] — 2026-12-23
### Added
- Initial release of **WordVerse**: 90 word games across 8 categories and 14 reusable game mechanics.
- Offline-first Room persistence plus optional Google Sign-In, Cloud Firestore sync, global leaderboard, App Check, and Firebase AI Logic smart hints & AI Word Master.
- Custom adaptive launcher icon, bundled local Google Fonts (`Fraunces`, `Plus Jakarta Sans`, `JetBrains Mono`), and light/dark Material 3 themes.
