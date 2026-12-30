# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

For product context (what the app does, use cases) and a fuller technical overview (View/Repo/DI/KMP/Navigation/Supabase), read [README.md](./README.md) first; known gaps and deferred work are in [PROPOSED_IMPROVEMENTS.md](./PROPOSED_IMPROVEMENTS.md). This file covers the operational specifics Claude Code needs day to day: build/test/lint commands and implementation details not spelled out in the README.

**Keeping README.md in sync:** Whenever a change in this session touches something README.md describes — DI, a repository, a Supabase table/column, a new feature area (e.g. ads, subscriptions, analytics), navigation, or anything else under its Technical Overview — check whether that section is still accurate and update it as part of the same piece of work, not as an afterthought. Don't wait to be asked.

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

**Preview/screenshot review** (see README.md's "Previews & screenshot review" for the full convention):
```shell
./gradlew :composeApp:recordPaparazziDebug         # record goldens after adding/changing a @Preview
./gradlew :composeApp:verifyPaparazziDebug         # fail if a widget's render changed unexpectedly
./gradlew :composeApp:generatePreviewContactSheet  # build composeApp/build/preview-contact-sheet/index.html
```

**iOS:** Run `./gradlew :composeApp:podInstall` (needs `LANG=en_US.UTF-8`), then build the **workspace**, not the project:
```shell
xcodebuild -workspace iosApp/OnTheGoBingo/OnTheGoBingo.xcworkspace -scheme OnTheGoBingo \
  -configuration Debug -destination 'platform=iOS Simulator,name=iPhone 17 Pro' build
```
Building `OnTheGoBingo.xcodeproj` directly fails at link time (Firebase/AppLovin symbols missing). The shared `ComposeApp` framework is a CocoaPods pod (see `iosApp/OnTheGoBingo/Podfile`), which is also how Firebase and AppLovin get linked; the pod's build phase compiles the Kotlin framework, so there's no separate Gradle step. There's no Intel iOS simulator target. Local testing is Simulator-only: a free Personal Team can't provision the app for a physical device because it uses Sign In with Apple, so physical devices get builds via TestFlight (`ios-release.yml`).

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

[Koin](https://insert-koin.io/). `di/AppModule.kt` declares every singleton — repositories, `EntitlementRepository`, `AdProvider`, ViewModels, etc. — in one `module { }`. `initKoin()` starts Koin and eagerly resolves a few dependencies that need to be warm at launch (`AuthRepository`, `EntitlementRepository`, `AdProvider`, the `AdConfig` `StateFlow`). Composables and ViewModels pull dependencies with `koinInject<X>()`, not a `CompositionLocal`.

### Navigation

Navigation 3, via the Compose Multiplatform artifact (`org.jetbrains.androidx.navigation3:navigation3-ui`), not Android-only Jetpack Navigation. Routes are `@Serializable` `NavKey` sealed interfaces in `nav/Route.kt`; the tabs are `MainRoute.CreateCard`/`MyCards`/`Leaderboard`. `AppNavigator` (commonMain, Koin singleton) owns both back stacks: the root stack rendered in `App.kt` (auth routes, `MainGraph`, and `SettingsRoute`/`SubscriptionRoute`/`ViewCardRoute`/`ViewCardsRoute`/`TileDetailRoute` pushed on top), and `tabBackStack` rendered by the nested `NavDisplay` in `AppScaffold`. Open screens with `navigator.push(...)`, close them with `navigator.pop()`, and switch tabs with `selectTab()`, which replaces the tab stack and logs `screen_view`. Dialog-style routes use `DialogSceneStrategy.dialog(...)` metadata so the screen behind stays visible. Don't add `mutableStateOf` overlay flags for new screens; add a route. When adding a route, mark it `@Serializable` (iOS has no reflection-based serialization).

### ViewModels

Plain Kotlin classes (not AndroidX `ViewModel`). Created as Koin singletons in `AppModule.kt` and injected via `koinInject()`. They use Kotlin coroutines and `Flow` for async state.

### Networking & Backend

- **Supabase** (PostgreSQL + Auth) is the backend, accessed directly via Ktor HTTP client with raw REST calls. The URL and anon key are injected at build time via `Secrets` (copy `local.properties.example` → `local.properties` and `iosApp/Configuration/Secrets.xcconfig.example` → `Secrets.xcconfig` before building).
- `SupabaseAuthPlugin` is a Ktor client plugin that automatically injects the API key and Bearer token on every Supabase request.
- `HttpClientFactory` is platform-specific (`androidMain` uses OkHttp, `iosMain` uses Darwin engine).
- Auth tokens are persisted in `AuthTokenStore` (backed by platform-specific `SecureSettings` — Android Keystore / iOS Keychain).

### Authentication

Two OAuth flows are supported: Google and Facebook.
- Android: `GoogleIdTokenAndroid` / `FacebookOAuthAndroid` handle platform UI and extract tokens, which `MainActivity` hands to `AppNavigator`.
- iOS: `AppleSignInHandler.swift` / `FacebookSignInHandler.swift` call the top-level functions in `MainViewController.kt` (`signInWithApple`, `signInWithFacebookOAuthCallback`, …), which forward to `AppNavigator`. Keep those function names stable; Swift calls them.
- Session restore on launch: each platform entry point calls `AppNavigator.restoreSession()` (idempotent, so Activity recreation is safe), which wraps `AuthRepository.tryRestoreSession()`.
- `AppNavigator` runs session restore and all sign-in attempts, and swaps the root stack between `AuthRoute.SignIn` and `MainGraph`. Platform code only starts provider SDK flows and forwards results to it; don't call `AuthRepository.signIn` or swap screens from platform code.
- Sign-out (Settings) and session expiry both end in `AppNavigator.onSignedOut()`, which replaces the root stack and resets tabs. Expiry is detected inside `AppNavigator` by observing `AuthRepository.currentUser()`. Don't move it back into a composable: `MainGraph` leaves composition while full screens are pushed, and a `collectAsState(null)` check would read its first `null` frame as an expired session.

### Key Screens & Components

| Feature | Screen / ViewModel |
|---|---|
| Game theme picker (create card flow) | `GameThemeScreen` / `GameThemesViewModel` |
| View/Create/Edit a bingo card | `ViewCardDialogContent` (via `ViewCardRoute`) / `ViewCardViewModel` |
| One tile: complete, photo, un-complete | `TileDetailDialogContent` (via `TileDetailRoute`) / `ViewCardViewModel` |
| Another user's card list | `ViewCardsDialogContent` (via `ViewCardsRoute`) / `ViewCardsViewModel` |
| My saved cards | `MyCardsScreen` / `MyCardsViewModel` |
| Leaderboard | `LeaderboardScreen` / `LeaderboardViewModel` |
| Settings / sign out | `SettingsScreen` / `SettingsViewModel` |
| Subscription paywall | `SubscriptionScreen` / `SubscriptionViewModel` |

`ViewCardMode` controls the behavior of `ViewCardDialogContent`: `Create(gameTheme)`, `ViewOwn(cardId)`, `ViewOther(cardId)`. `Create` is a playable but unsaved card: `ViewCardViewModel.startCard` saves it on the first tile completion or photo (never the free space), and rolls the save back if that first action fails. `ViewCardViewModel` is a singleton holding the one open card (tiles, marks, uploads), which both the card dialog and the tile dialog read.

`UIState` (`views/UIState.kt`) is the common sealed class for async state across ViewModels — use it for loading/success/error.

### Image Loading

Coil 3 (`coil-compose` + `coil-network`) with a singleton `ImageLoader` configured in `App.kt`.

### Release

iOS releases to TestFlight are automated via `.github/workflows/ios-release.yml`, triggered on version tags (`v*.*.*`) or manual dispatch. It runs `podInstall`, archives the workspace, signs, and uploads via App Store Connect API. Required GitHub secrets are documented in the workflow file, including `GOOGLE_SERVICE_INFO_PLIST_BASE64` (Firebase's iOS config; without it the app crashes at launch).
