# LumaPlay 3.3.0 (recovery build)

LumaPlay is an Android-native media catalog and player prototype built with Kotlin, Jetpack Compose and Media3.

## Included in this package

- Five-section Compose navigation and the Aura-style editorial home screen.
- Android 12+ Material You dynamic color, with a persisted enable/disable setting.
- Light, dark and system theme modes.
- TVBox/FongMi JSON `sites` catalog recognition and native CMS HTTP API browsing/search.
- Emby HTTPS login, library browsing, artwork, details and playback entry points.
- Local media selection/playback and locally stored playback resume positions.
- Media3 playback with HTTP request headers for local media entries.
- Reusable modular foundations: `SourceLoader`, concurrent `TvBoxAggregator`, `AppSettings`, `PlaybackBridge`, `PlaybackReporter`, `EmbyRemoteClient`, `DanmakuClient`, `DanmakuOverlay`, and Material You theme wrapper.
- Unit tests for TVBox JSON/Base64 parsing and input-size validation.
- Conservative extension handling: CSP, Spider/JAR and JavaScript entries are recognized but never executed.
- GitHub Actions workflow for unit tests and debug APK builds on pushes, pull requests and manual dispatch.

## Security changes in this recovery build

- Emby login requires HTTPS.
- TV source/config requests require HTTPS and reject embedded URL credentials.
- Redirects are not followed automatically.
- Source responses are capped at 4 MiB and use connection/read timeouts.
- Android cleartext traffic remains disabled.
- Unknown source-provided scripts, JARs and extension code are not executed.

Only add source URLs you trust. HTTPS protects transport but does not make a source's content trustworthy.

## Build requirements

- JDK 17
- Android SDK Platform 35
- Gradle 8.9

From the project root:

```bash
gradle testDebugUnitTest
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Important recovery note

This is a recovery and reconstruction build, not a verbatim restoration of the earlier 32 source files. The supplied archives contain the main UI in `MainActivity.kt` and `EditorialHome.kt`; the additional modular files in this package are newly reconstructed foundations. They are not all wired into the existing screen flow yet. In particular, Emby progress reporting, remote-session commands and danmaku retrieval/rendering are available as reusable modules but are not yet automatically invoked by the current player UI. The Emby remote client and danmaku API require a valid server/token or developer credentials respectively.

The original 32-file project outline is preserved in `docs/RECOVERY_STATUS.md` as a reconstruction checklist. The Android build has not been run in this environment because a local Android SDK/Gradle toolchain is not available. GitHub Actions is configured to run the build after upload. Treat the CI result as the authoritative compile check.
