# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

For product context (what the app does, use cases) and a fuller technical overview (View/Repo/DI/KMP/Navigation/Supabase, plus known TODOs), read [README.md](./README.md) first. This file covers the operational specifics Claude Code needs day to day: build/test/lint commands and implementation details not spelled out in the README.

## Build Commands

**Android:**
```shell
./gradlew :composeApp:assembleDebug      # build debug APK
./gradlew :composeApp:installDebug       # build and install on connected device
```

**Tests:**
```shell
./gradlew test                           # all tests
./gradlew :shared:testDebugUnitTest      # shared module tests only
```

**iOS:** Open `/iosApp` in Xcode and run, or use the Android Studio run configuration.

**Lint:**
```shell
./gradlew ktlintCheck    # check code style
./gradlew ktlintFormat   # auto-fix code style
```

**Formatting rule:** Always run `./gradlew ktlintFormat` before committing any Kotlin changes. This applies to both `shared` and `composeApp` modules — a single root-level invocation covers both. A `Stop` hook in `.claude/settings.json` runs this automatically after each turn where `.kt` files were modified.

**Charles Proxy (Android):** Set `charles.host` and `charles.port` in `local.properties` to route traffic through Charles.

## Architecture

This is a **Kotlin Multiplatform** project with two Gradle modules — `shared/` (business logic, data models, repositories, networking; no UI) and `composeApp/` (Compose Multiplatform UI, depends on `shared`) — following standard KMP source sets (`commonMain`, `androidMain`, `iosMain`). See [README.md](./README.md) for the full architecture writeup; the sections below add Claude Code-specific implementation detail on top of it.

### Dependency Injection

Manual DI — no Hilt/Koin. `AppComponent` (interface) declares all singletons; `AppComponentImpl` creates them as `lazy val`s. The component is passed into the `App()` composable and propagated via `LocalAppComponent` (a `CompositionLocal`). ViewModels and screens access dependencies via `LocalAppComponent.current`.

### Navigation

No Jetpack Navigation. Screen state is tracked with `mutableStateOf<Screen>` in `AppScaffold`. The `Screen` sealed class has three variants: `CreateCard`, `MyCards`, `Leaderboard`. Overlay flows (Settings, ViewCard dialog) are managed with additional `mutableStateOf` flags in `AppScaffold`.

### ViewModels

Plain Kotlin classes (not AndroidX `ViewModel`). Created as lazy singletons in `AppComponentImpl` and injected via `LocalAppComponent`. They use Kotlin coroutines and `Flow` for async state.

### Networking & Backend

- **Supabase** (PostgreSQL + Auth) is the backend, accessed directly via Ktor HTTP client with raw REST calls. The URL and anon key are injected at build time via `Secrets` (copy `local.properties.example` → `local.properties` and `iosApp/Configuration/Secrets.xcconfig.example` → `Secrets.xcconfig` before building).
- `SupabaseAuthPlugin` is a Ktor client plugin that automatically injects the API key and Bearer token on every Supabase request.
- `HttpClientFactory` is platform-specific (`androidMain` uses OkHttp, `iosMain` uses Darwin engine).
- Auth tokens are persisted in `AuthTokenStore` (backed by platform-specific `SecureSettings` — Android Keystore / iOS Keychain).

### Authentication

Two OAuth flows are supported: Google and Facebook.
- Android: `GoogleIdTokenAndroid` / `FacebookOAuthAndroid` handle platform UI and extract tokens, which are exchanged with Supabase via `AuthRepository.signIn()`.
- iOS: equivalent flows via `iosMain` / `AppleSignInHandler.swift` / `FacebookSignInHandler.swift`.
- Session restoration on launch is handled by `AuthRepository.tryRestoreSession()`.
- Sign-out navigates back to the sign-in screen via the platform-specific `NavigateToSignIn()` composable expect/actual.

### Key Screens & Components

| Feature | Screen / ViewModel |
|---|---|
| Game theme picker (create card flow) | `GameThemeScreen` / `GameThemesViewModel` |
| View/Create/Edit a bingo card | `ViewCardDialog` (reusable dialog) / `ViewCardViewModel` |
| My saved cards | `MyCardsScreen` / `MyCardsViewModel` |
| Leaderboard | `LeaderboardScreen` / `LeaderboardViewModel` |
| Settings / sign out | `SettingsScreen` / `SettingsViewModel` |

`ViewCardMode` controls the behavior of `ViewCardDialog`: `Create(gameThemeId)`, `ViewOwn(cardId)`, `ViewOther(cardId)`.

`UIState` (`views/UIState.kt`) is the common sealed class for async state across ViewModels — use it for loading/success/error.

### Image Loading

Coil 3 (`coil-compose` + `coil-network`) with a singleton `ImageLoader` configured in `App.kt`.

### Release

iOS releases to TestFlight are automated via `.github/workflows/ios-release.yml`, triggered on version tags (`v*.*.*`) or manual dispatch. It builds the KMP iOS framework, signs, and uploads via App Store Connect API. Required GitHub secrets are documented in the workflow file.
