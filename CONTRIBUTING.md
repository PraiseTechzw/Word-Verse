# Contributing to WordVerse

Thank you for helping make **WordVerse** even better! Please follow these guidelines when opening issues or submitting pull requests.

## Ways to Contribute
- Add verified word lists, symmetric crosswords, riddles, or trivia questions.
- Improve game animations, visual polish, or accessibility support.
- Report bugs or suggest new game modes using our `.github/ISSUE_TEMPLATE/` forms.
- Help expand documentation and unit/Robolectric tests.

## Development Setup
1. Fork and clone the repository.
2. Open in Android Studio (JDK 11+, `minSdk 24`, `compileSdk 37`).
3. Keep all secrets out of Git. Use `.env.example` / AI Studio's **Secrets panel** for optional keys.
4. Build with `./gradlew :app:assembleDebug` and run JVM tests with `./gradlew :app:testDebugUnitTest`.

## Code & Design Standards
- **Kotlin + Jetpack Compose + Material 3** exclusively for UI.
- **Keep files focused & modular** (target under ~500 lines per file).
- **Theme tokens**: use `MaterialTheme.colorScheme` and tokens from `ui/theme/` instead of raw hardcoded hex colors in composables.
- **Accessibility (required)**:
  - Enforce **48×48 dp** minimum touch targets on every clickable control.
  - Provide meaningful `contentDescription` values on non-decorative icons/images.
  - Add `Modifier.testTag("snake_case_name")` on primary interactive elements.
- **Word Bank Quality**:
  - No duplicate targets within a single difficulty bucket.
  - Every crossword grid must be symmetrically valid.
  - Every Word Hunt solution must be buildable from its wheel letters.
  - Every Word Ladder step must change **strictly 1 letter**.
- **Firebase Safety**:
  - Never commit API keys, keystores, or `local.properties`.
  - Gate all Firestore reads/writes behind Google Sign-In (`Firebase.auth.currentUser != null`).
  - Keep `unlockedBadges.size() <= 30` to remain aligned with `firestore.rules`.

## Pull Request Checklist
- [ ] Changes compile cleanly with `./gradlew :app:assembleDebug`.
- [ ] Existing JVM tests pass (or new tests added for core logic).
- [ ] UI respects edge-to-edge safe drawing insets and dark mode.
- [ ] `CHANGELOG.md` updated for user-facing additions or fixes.
- [ ] Pull request follows `.github/PULL_REQUEST_TEMPLATE.md`.
