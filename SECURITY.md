# Security Policy

## Supported Versions

| Version | Supported |
| :---: | :---: |
| `1.3.x` | ✅ |
| `1.2.x` | ✅ |
| `< 1.2` | ❌ |

## Security Architecture

- **Zero-Trust Cloud Firestore**: All reads and writes require verified Google Sign-In via Jetpack Credential Manager. Anonymous authentication is disabled and unused.
- **Rule Enforcement**: `firestore.rules` validates document ownership, field types, and bounded array sizes (e.g., `unlockedBadges.size() <= 30`).
- **App Check Protection**: `configureAppCheck(this, intent)` runs in `MainActivity.onCreate()` before Firebase operations initialize.
- **Secret Hygiene**: No API keys, service secrets, or private keystores are hardcoded in source code. Optional keys are managed via `.env.example` / the **AI Studio Secrets panel**.
- **Minimal Permissions**: WordVerse does not request sensitive storage, camera, microphone, or location permissions.

## Reporting a Vulnerability

Please **do not** open a public GitHub issue for security vulnerabilities.
Instead, report concerns privately to the maintainers with steps to reproduce and potential impact. We will acknowledge reports promptly and prioritize fixes for supported releases.
