# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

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

**Charles Proxy (Android):** Set `charles.host` and `charles.port` in `local.properties` to route traffic through Charles.

## Architecture

This is a **Kotlin Multiplatform** project with two Gradle modules:

- **`shared/`** — Business logic, data models, repositories, and networking. No UI code. Shared across all platforms.
- **`composeApp/`** — Compose Multiplatform UI. Depends on `shared`. Platform-specific entry points in `androidMain`/`iosMain`.

Within each module, source sets follow KMP conventions: `commonMain`, `androidMain`, `iosMain`.

### Dependency Injection

Manual DI — no Hilt/Koin. `AppComponent` (interface) declares all singletons; `AppComponentImpl` creates them as `lazy val`s. The component is passed into the `App()` composable and propagated via `LocalAppComponent` (a `CompositionLocal`). ViewModels and screens access dependencies via `LocalAppComponent.current`.

### Navigation

No Jetpack Navigation. Screen state is tracked with `mutableStateOf<Screen>` in `AppScaffold`. The `Screen` sealed class has three variants: `CreateCard`, `MyCards`, `Leaderboard`. Overlay flows (Settings, ViewCard dialog) are managed with additional `mutableStateOf` flags in `AppScaffold`.

### ViewModels

Plain Kotlin classes (not AndroidX `ViewModel`). Created as lazy singletons in `AppComponentImpl` and injected via `LocalAppComponent`. They use Kotlin coroutines and `Flow` for async state.

### Networking & Backend

- **Supabase** (PostgreSQL + Auth) is the backend, accessed directly via Ktor HTTP client with raw REST calls. The URL and anon key are injected at build time via `Secrets` (see `local.properties.example` / `Secrets.xcconfig.example`).
- `SupabaseAuthPlugin` is a Ktor client plugin that automatically injects the API key and Bearer token on every Supabase request.
- `HttpClientFactory` is platform-specific (`androidMain` uses OkHttp, `iosMain` uses Darwin engine).
- Auth tokens are persisted in `AuthTokenStore` (backed by platform-specific `SecureSettings` — Android Keystore / iOS Keychain).

### Authentication

Google Sign-In (OAuth) flow:
- Android: `GoogleIdTokenAndroid` handles the One Tap UI and extracts the ID token, which is exchanged with Supabase via `AuthRepository.signIn()`.
- iOS: equivalent flow in `iosMain`.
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

### Image Loading

Coil 3 (`coil-compose` + `coil-network`) with a singleton `ImageLoader` configured in `App.kt`.
