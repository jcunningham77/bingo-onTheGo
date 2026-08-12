# On The Go Bingo

## Overview

On The Go Bingo is a Kotlin Multiplatform mobile app (Android + iOS, shared Compose UI) for playing themed, photo-verified bingo. Users sign in, pick a game theme, and work through a 5x5 grid of real-world tiles, uploading photo evidence to mark tiles complete, with progress and completions synced live via Supabase and shown against other players on a leaderboard.

## Description of Product Use Cases

A user signs in with Google or Facebook, browses available game themes (e.g. an event- or venue-styled bingo pack), and starts a card for one. Each card is a 5x5 grid of tiles (with a free space) representing tasks or sights to find; completing a tile typically means uploading a photo as proof, which is stored in Supabase Storage and linked to that tile. As tiles fill in, the card tracks percentage completion and flags when a full "bingo" is achieved. From here a user can:

- Revisit their own cards (`ViewCardMode.ViewOwn`) to keep progress
- View other players' cards read-only (`ViewCardMode.ViewOther`) from the leaderboard
- Check the leaderboard, which ranks players by card count, completed cards, and average progress

## Technical Overview

### View (Compose)

The UI is built entirely in Compose Multiplatform, living under [`composeApp/src/commonMain/kotlin/com/otg/bingo/`](composeApp/src/commonMain/kotlin/com/otg/bingo) and organized by feature:

- [`auth/`](composeApp/src/commonMain/kotlin/com/otg/bingo/auth)
- [`cards/`](composeApp/src/commonMain/kotlin/com/otg/bingo/cards)
- [`createcard/gamethemes/`](composeApp/src/commonMain/kotlin/com/otg/bingo/createcard/gamethemes)
- [`leaderboard/`](composeApp/src/commonMain/kotlin/com/otg/bingo/leaderboard)
- [`viewcard/`](composeApp/src/commonMain/kotlin/com/otg/bingo/viewcard)
- [`media/`](composeApp/src/commonMain/kotlin/com/otg/bingo/media)

Theming is Material3 (`BingoTheme` in [`theme/Theme.kt`](composeApp/src/commonMain/kotlin/com/otg/bingo/theme/Theme.kt), with custom light/dark color schemes and shapes). [`AppScaffold.kt`](composeApp/src/commonMain/kotlin/com/otg/bingo/AppScaffold.kt) hosts a bottom `NavigationBar`; its screen/dialog state (which tab, which dialog is open) lives on [`AppScaffoldViewModel`](composeApp/src/commonMain/kotlin/com/otg/bingo/AppScaffoldViewModel.kt) rather than a bare `remember { mutableStateOf(...) }`, since the ViewModel is an Application-scoped singleton that survives Activity recreation (e.g. rotation) while Composition-scoped state does not. There's no dedicated state-management library beyond that. Overlay flows like Settings and the create/view card dialog are simple conditional composition over the scaffold, with [`ViewCardDialog`](composeApp/src/commonMain/kotlin/com/otg/bingo/viewcard/ViewCardDialog.kt) rendered as a full-screen Compose `Dialog`.

### Repo (Kotlin Flow)

Repositories live in [`shared/src/commonMain/kotlin/com/otg/bingo/repository/`](shared/src/commonMain/kotlin/com/otg/bingo/repository) and expose state as `Flow<Result<...>>`, generally backed by Supabase's realtime (websocket) API:

- [`BingoRepository`](shared/src/commonMain/kotlin/com/otg/bingo/repository/BingoRepository.kt) — the core domain repo: game themes, card CRUD, and per-tile completion
- [`AuthRepository`](shared/src/commonMain/kotlin/com/otg/bingo/repository/AuthRepository.kt) — OAuth/email sign-in, sign-up, session restore, and sign-out
- [`MediaRepository`](shared/src/commonMain/kotlin/com/otg/bingo/repository/MediaRepository.kt) — uploads photo evidence to Supabase Storage and links it to a tile or avatar
- [`RemoteConfigRepository`](shared/src/commonMain/kotlin/com/otg/bingo/repository/RemoteConfigRepository.kt) — exposes remote feature-flag/config data

Internal support lives in [`repository/internal/`](shared/src/commonMain/kotlin/com/otg/bingo/repository/internal) — `SupabaseAuthPlugin`, `SupabaseRealtimeClient`, `AuthTokenStore`, `HttpClientFactory`, `SecureSettings`.

### Dependency Injection

DI is manual — no Hilt/Koin/Dagger:

- [`di/AppComponent.kt`](composeApp/src/commonMain/kotlin/com/otg/bingo/di/AppComponent.kt) is an interface declaring all singleton stores, repositories, and ViewModels
- [`di/AppComponentImpl.kt`](composeApp/src/commonMain/kotlin/com/otg/bingo/di/AppComponentImpl.kt) is the sole implementation, wiring dependencies as `by lazy {}`
- [`di/LocalAppComponent.kt`](composeApp/src/commonMain/kotlin/com/otg/bingo/di/LocalAppComponent.kt) exposes the component as a `CompositionLocal`, and composables default their ViewModel parameters to `LocalAppComponent.current.xViewModel`

### KMP

#### Areas with platform-specific implementation

Platform differences are isolated behind `expect`/`actual` declarations:

- [`Secrets`](shared/src/commonMain/kotlin/com/otg/bingo/Secrets.kt) — Supabase URL/key, sourced from `BuildConfig` on Android and Info.plist on iOS
- [`Platform`](shared/src/commonMain/kotlin/com/otg/bingo/Platform.kt) / `getPlatform()`
- `SecureSettings` — Android Keystore vs. iOS Keychain
- `HttpClientFactory` — OkHttp vs. Darwin engine, with Android forcing HTTP/1.1 to work around a Supabase Storage upload bug
- `SystemBackHandler` / `NavigateToSignIn` (see [`navigation/NavUtils.kt`](composeApp/src/commonMain/kotlin/com/otg/bingo/navigation/NavUtils.kt)) — `SystemBackHandler` is a real Android `BackHandler` on Android but a no-op on iOS (see Proposed Improvements)
- `MediaPicker`
- `CardIcon.toPainter()`
- `defaultAvatarPainter()`

The Google sign-in button art (`sign_in_w_google_light`) is a shared, non-`expect`/`actual` resource in `commonMain/composeResources/drawable/`, used directly from both platforms. Google sign-in itself is not yet wired up on iOS (see Proposed Improvements).

#### Targets (Gradle tasks)

The project has two modules:

- [`:shared`](shared) — business logic, models, repositories, networking; no UI
- [`:composeApp`](composeApp) — Compose UI, depends on `:shared`

Each targets `androidTarget()` plus `iosArm64()`/`iosSimulatorArm64()` (no Intel iOS simulator target). Common tasks:

- `./gradlew :composeApp:assembleDebug` / `:installDebug` — build/install the Android app
- `./gradlew test` or `:shared:testDebugUnitTest` — run tests
- `./gradlew ktlintCheck` / `ktlintFormat` — check/fix style
- Open [`/iosApp`](iosApp) in Xcode to build and run iOS

### Navigation

There's no navigation library. [`nav/Screen.kt`](composeApp/src/commonMain/kotlin/com/otg/bingo/nav/Screen.kt) is a sealed class with exactly three variants — `CreateCard`, `MyCards`, `Leaderboard` — mapped 1:1 to bottom nav tabs and rendered by a `when (currentScreen)` in [`AppScaffold.kt`](composeApp/src/commonMain/kotlin/com/otg/bingo/AppScaffold.kt). Settings and the create/view card dialog aren't part of `Screen` at all; they're separate overlay flows driven by their own state on `AppScaffoldViewModel` (`profileAvatarClicked`, `activeDialogMode: ViewCardMode?`) that conditionally compose over the scaffold.

### Supabase

Supabase (Postgres + Auth + Storage + Realtime) is the entire backend, called directly over Ktor rather than through a Supabase SDK:

- [`SupabaseAuthPlugin`](shared/src/commonMain/kotlin/com/otg/bingo/repository/internal/SupabaseAuthPlugin.kt) — a Ktor client plugin that attaches auth headers and handles token refresh on requests to the Supabase host
- [`HttpClientFactory`](shared/src/commonMain/kotlin/com/otg/bingo/repository/internal/HttpClientFactory.kt) — builds the platform HTTP client (OkHttp/Darwin)
- [`AuthTokenStore`](shared/src/commonMain/kotlin/com/otg/bingo/repository/internal/AuthTokenStore.kt) — persists the session via `SecureSettings`
- [`SupabaseRealtimeClient`](shared/src/commonMain/kotlin/com/otg/bingo/repository/internal/SupabaseRealtimeClient.kt) — a websocket client used by `BingoRepositoryImpl` and `RemoteConfigRepositoryImpl` for live updates

Credentials are build-time injected via `Secrets` — copy [`local.properties.example`](local.properties.example) to `local.properties` and [`iosApp/Configuration/Secrets.xcconfig.example`](iosApp/Configuration/Secrets.xcconfig.example) to `Secrets.xcconfig` before building. Server-side schema and logic live in [`supabase/migrations/*.sql`](supabase/migrations) (leaderboard/progress views, the bingo-completion trigger, etc.) and [`supabase/functions/moderate-tile-photo/`](supabase/functions/moderate-tile-photo) (an edge function for moderating uploaded tile photos).

## Proposed Improvements

The codebase used to carry a number of `TODO`/`FIXME` markers. Most have since been addressed directly; the ones below are deliberately left open because fixing them blind — without live device testing or a product/credentials decision — would be guessing:

- **Android 14 top padding** — [`AppScaffold.kt`](composeApp/src/commonMain/kotlin/com/otg/bingo/AppScaffold.kt) has a long-standing note that the Scaffold's top padding looks too large specifically on Android 14. The insets logic reads as correct (the `CenterAlignedTopAppBar` consumes the status bar inset itself, so `paddingValues` shouldn't double-count it), which points at a device/OEM-specific quirk rather than an obvious code bug — it needs to be reproduced and checked on an actual Android 14 device or emulator before changing anything.
- **Tile-label hyphenation on iOS** — [`ViewCardContent.kt`](composeApp/src/commonMain/kotlin/com/otg/bingo/viewcard/ViewCardContent.kt) shrinks long tile-name text to fit rather than using `Hyphens.Auto`, because Compose Multiplatform doesn't support automatic hyphenation on iOS ([JetBrains/compose-multiplatform#4792](https://github.com/JetBrains/compose-multiplatform/issues/4792), tracked upstream as [CMP-4792](https://youtrack.jetbrains.com/issue/CMP-4792)). Still unresolved upstream as of Compose Multiplatform 1.9.2 (this project's version) — revisit once JetBrains ships it.
- **Per-card tile persistence** — [`BingoRepositoryImpl.getCardTilesForCard`](shared/src/commonMain/kotlin/com/otg/bingo/repository/BingoRepositoryImpl.kt) derives a card's tiles from its game theme's shared tile set rather than from tiles persisted per-card, so every card for a given theme currently shows identical tiles (no per-card randomization). Making tiles vary per card would mean a new schema/migration (a `CardTiles`-per-`card_id` table, seeded on `saveCard()`) — a product and backend design decision, not a bug fix.
- **iOS system back gesture** — [`SystemBackHandler`](composeApp/src/iosMain/kotlin/com/otg/bingo/navigation/NavUtils.kt) is a no-op on iOS (there's no `UINavigationController` push/pop stack to hook into; the whole app is one `ComposeUIViewController`). Its only remaining caller, [`SettingsScreen.kt`](composeApp/src/commonMain/kotlin/com/otg/bingo/auth/SettingsScreen.kt), already has a visible back-arrow `IconButton` that closes it, so there's no current user-facing gap. A real fix (e.g. an edge-swipe-to-dismiss gesture) would need `SystemBackHandler`'s signature to wrap content rather than being a bare side-effect call, which is a small API redesign worth doing deliberately rather than as a drive-by.
- **Google sign-in on iOS** — [`ContentView.swift`](iosApp/OnTheGoBingo/OnTheGoBingo/ContentView.swift)'s `onGoogleSignInRequested` callback is still empty. Apple and Facebook sign-in each have a `*SignInHandler.swift`; a Google equivalent needs the GoogleSignIn-iOS SDK added to the Xcode project, an iOS OAuth client ID from Google Cloud Console, and a matching URL scheme/Info.plist entry — none of which can be wired up without those credentials and a real device/simulator sign-in test.

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html).
