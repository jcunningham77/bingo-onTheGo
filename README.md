# On The Go Bingo

## Overview

On The Go Bingo is a Kotlin Multiplatform mobile app (Android + iOS, shared Compose UI) for playing themed, photo-verified bingo. Users sign in, pick a game theme, and work through a 5x5 grid of real-world tiles, uploading photo evidence to mark tiles complete, with progress and completions synced live via Supabase and shown against other players on a leaderboard.

## Description of Product Use Cases

A user signs in with Google or Facebook, browses available game themes (e.g. an event- or venue-styled bingo pack), and taps one to open a playable card. Nothing is saved until the first tile is completed or given a photo, and a theme with an unfinished card reopens that card instead. Each card is a 5x5 grid of tiles (with a free space) representing tasks or sights to find; completing a tile typically means uploading a photo as proof, which is stored in Supabase Storage and linked to that tile. As tiles fill in, the card tracks percentage completion and flags when a full "bingo" is achieved. From here a user can:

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

Theming is Material3 (`BingoTheme` in [`theme/Theme.kt`](composeApp/src/commonMain/kotlin/com/otg/bingo/theme/Theme.kt), with custom light/dark color schemes and shapes, plus a `BingoTheme.extendedColors` object accessor — mirroring `MaterialTheme`'s own object-plus-function pattern — for semantic colors Material3's `ColorScheme` has no role for, e.g. `positive`). [`AppScaffold.kt`](composeApp/src/commonMain/kotlin/com/otg/bingo/AppScaffold.kt) hosts a bottom `NavigationBar` and the tab content. All navigation state (which tab, which screen or dialog is open) lives on `AppNavigator`, an Application-scoped Koin singleton, so it survives Activity recreation (e.g. rotation), which Composition-scoped state would not (see Navigation below). There's no dedicated state-management library beyond that.

#### Previews & screenshot review

Previews cover two levels, each in light and dark mode plus each meaningful state, as `@Preview` functions in `commonMain` (Compose Multiplatform's unified preview annotation, not the Android-only one):

- **Widgets:** leaf composables such as buttons and tiles (e.g. `CardTileItem`'s default/selected/uploading/done).
- **Screens:** the stateless body of each screen or dialog, showing everything together (e.g. `ViewCardBody` in create, own, other-player and loading states). A stateful wrapper that pulls a ViewModel from Koin can't render in a preview, so it gets split into a thin wrapper plus a stateless body, the way `ViewCardContent`/`ViewCardBody` and `TileDetailDialogContent`/`TileDetailContent` are.

A composite that only arranges widgets (e.g. `CardTileGrid`) gets no previews of its own once a screen preview shows it. Convention: one `<SourceFile>Preview.kt` file per source file, functions named `<Composable>Preview_<State>_<Light|Dark>`, every preview explicitly wrapped in `BingoTheme(darkTheme = ...)` — never call a composable raw under default Material3.

A [Paparazzi](https://github.com/cashapp/paparazzi) snapshot test (one per preview function, reusing the preview itself rather than any reflection/discovery) renders each of these to a PNG, and `./gradlew :composeApp:generatePreviewContactSheet` assembles all of them into one `index.html` at `composeApp/build/preview-contact-sheet/`, so every state can be reviewed side by side instead of bouncing between files in Android Studio:

```shell
./gradlew :composeApp:recordPaparazziDebug         # render/record goldens after changing a preview
./gradlew :composeApp:verifyPaparazziDebug         # fail if a widget's render changed unexpectedly
./gradlew :composeApp:generatePreviewContactSheet  # build the reviewable index.html (implies recordPaparazziDebug)
```

Golden images live under `composeApp/src/androidUnitTest/snapshots/` and are committed, the usual Paparazzi pattern. Paparazzi is pinned to `2.0.0-alpha05` (the stable 1.3.x line doesn't support `compileSdk 36`) and AGP to `8.13.2` (a same-minor-line patch bump from `8.13.0`, needed for a matching `aapt2` artifact) — see `gradle/libs.versions.toml`.

`AppleSignInButton` has a `@Preview` but no Paparazzi test — its icon resource is a raw SVG, which Compose Multiplatform can't rasterize on Android at all (see Proposed Improvements), so it's also expected to fail to render in Android Studio's own preview, not just in this harness. `LeaderboardContent`'s delta-state variants are excluded from both previews and Paparazzi: they compose `AdMrecSlot`, which needs a running Koin DI graph that neither Android Studio's preview renderer nor this test harness provides.

### Repo (Kotlin Flow)

Repositories live in [`shared/src/commonMain/kotlin/com/otg/bingo/repository/`](shared/src/commonMain/kotlin/com/otg/bingo/repository) and expose state as `Flow<Result<...>>`, generally backed by Supabase's realtime (websocket) API:

- [`BingoRepository`](shared/src/commonMain/kotlin/com/otg/bingo/repository/BingoRepository.kt) — the core domain repo: game themes, card CRUD, and per-tile completion
- [`AuthRepository`](shared/src/commonMain/kotlin/com/otg/bingo/repository/AuthRepository.kt) — OAuth/email sign-in, sign-up, session restore, and sign-out
- [`MediaRepository`](shared/src/commonMain/kotlin/com/otg/bingo/repository/MediaRepository.kt) — uploads photo evidence to Supabase Storage and links it to a tile or avatar
- [`RemoteConfigRepository`](shared/src/commonMain/kotlin/com/otg/bingo/repository/RemoteConfigRepository.kt) — exposes the global `app_config` singleton row (feature flags, ad config — see Monetization below)
- [`UserConfigRepository`](shared/src/commonMain/kotlin/com/otg/bingo/repository/UserConfigRepository.kt) — exposes per-user, RLS-scoped config from `user_app_config` (currently just `ads_disabled`, a manual per-user ad-free override)

Internal support lives in [`repository/internal/`](shared/src/commonMain/kotlin/com/otg/bingo/repository/internal) — `SupabaseAuthPlugin`, `SupabaseRealtimeClient`, `AuthTokenStore`, `HttpClientFactory`, `SecureSettings`.

### Dependency Injection

DI is via [Koin](https://insert-koin.io/), not a hand-rolled component:

- [`di/AppModule.kt`](composeApp/src/commonMain/kotlin/com/otg/bingo/di/AppModule.kt) declares every singleton — stores, repositories, the Supabase/websocket `HttpClient`s, `EntitlementRepository`, `AdProvider`, the `AdConfig` `StateFlow`, and ViewModels — as Koin `single { }`/`single<Interface> { }` definitions in one `module { }`
- `initKoin(platformContext)` starts Koin once per process, initializes Firebase, then eagerly resolves `AuthRepository`, `EntitlementRepository`, `AdProvider` (calling `.initialize(...)`), and the `AdConfig` `StateFlow` so they're warm before first use
- Composables inject dependencies with `koinInject<X>()` (from `org.koin.compose`) rather than a `CompositionLocal`; ViewModels still default their composable parameters to a `koinInject()` call

### KMP

#### Areas with platform-specific implementation

Platform differences are isolated behind `expect`/`actual` declarations:

- [`Secrets`](shared/src/commonMain/kotlin/com/otg/bingo/Secrets.kt) — Supabase URL/key, sourced from `BuildConfig` on Android and Info.plist on iOS
- [`Platform`](shared/src/commonMain/kotlin/com/otg/bingo/Platform.kt) / `getPlatform()`
- `SecureSettings` — Android Keystore vs. iOS Keychain
- `HttpClientFactory` — OkHttp vs. Darwin engine, with Android forcing HTTP/1.1 to work around a Supabase Storage upload bug
- Sign-in provider buttons — the shared `App()` root takes them as a parameter, because starting each provider needs a platform SDK: Google One Tap and the Facebook browser flow in `MainActivity` on Android, and Apple and Facebook via Swift handlers on iOS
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
- `./gradlew :composeApp:podInstall`, then open `iosApp/OnTheGoBingo/OnTheGoBingo.xcworkspace` (not the `.xcodeproj`) in Xcode to build and run iOS. The shared `ComposeApp` framework is integrated as a CocoaPods pod (see [`iosApp/OnTheGoBingo/Podfile`](iosApp/OnTheGoBingo/Podfile)), which is also how Firebase and AppLovin get linked into the app; the pod's own build phase compiles the Kotlin framework, so there's no separate Gradle step. Use the Simulator for day-to-day testing: a free Personal Team can't provision this app for a physical device because it uses the Sign In with Apple capability. Physical-device builds go through TestFlight via `ios-release.yml`.

### Navigation

Navigation uses [Navigation 3](https://kotlinlang.org/docs/multiplatform/compose-navigation-3.html), via the Compose Multiplatform artifact `org.jetbrains.androidx.navigation3:navigation3-ui`, so the same code runs on Android and iOS. Routes live in [`nav/Route.kt`](composeApp/src/commonMain/kotlin/com/otg/bingo/nav/Route.kt) as `@Serializable` sealed interfaces implementing `NavKey`. There are two levels of back stack:

- **Root.** [`AppNavigator`](composeApp/src/commonMain/kotlin/com/otg/bingo/nav/AppNavigator.kt) is a Koin singleton that owns the root stack, rendered by a `NavDisplay` in [`App.kt`](composeApp/src/commonMain/kotlin/com/otg/bingo/App.kt). Signed out, it holds the auth flow (`AuthRoute.SignIn`, plus `AuthRoute.EmailSignIn` pushed on top). Signed in, it starts at `MainGraph`, which hosts `AppScaffold`, and `SettingsRoute` → `SubscriptionRoute` (full screens) and the dialog routes are pushed on top: `ViewCardRoute` (a single card, opened from Create, My Cards, or a user's card list) `ViewCardsRoute` (another user's card list, opened from the Leaderboard; a `ViewCardRoute` can stack on top of it), and `TileDetailRoute` (one tile, stacked over its card: tapping a tile opens it, and its Mark complete, photo and Mark incomplete actions are the only way to change a tile). A card opened from Create is `ViewCardRoute(Create)` and unsaved; its first tile action saves it and `AppNavigator.replace` swaps that entry to `ViewOwn` beneath the open tile dialog. Dialog routes render through Nav3's `DialogSceneStrategy`, so the screen behind stays visible. `AppNavigator` also runs session restore and every sign-in attempt for both platforms, swapping the whole stack to `MainGraph` on success and to `AuthRoute.SignIn` on failure or sign-out. Each platform only bridges its SDK callbacks into it: `MainActivity` on Android, and the `MainViewController.kt` functions that Swift calls on iOS.
- **Tabs.** `MainRoute` holds the three bottom-nav tabs (`CreateCard`, `MyCards`, `Leaderboard`) on `AppNavigator.tabBackStack`, rendered by a nested `NavDisplay` in [`AppScaffold.kt`](composeApp/src/commonMain/kotlin/com/otg/bingo/AppScaffold.kt). Switching tabs replaces the stack rather than pushing, so tab switches don't build back history.

Session expiry (the signed-in profile turning `null`, e.g. after a 401) is detected in `AppNavigator` by observing `AuthRepository.currentUser()` directly, not in a composable: `MainGraph` leaves composition while a full-screen route is on top, and a `collectAsState(null)` check there would mistake its first `null` frame for an expired session. System back is handled by `NavDisplay` popping the stack.

Because the back stack lives on a singleton, it survives rotation but not process death: after Android kills the app in the background, it reopens on the default tab.

### Supabase

Supabase (Postgres + Auth + Storage + Realtime) is the entire backend, called directly over Ktor rather than through a Supabase SDK:

- [`SupabaseAuthPlugin`](shared/src/commonMain/kotlin/com/otg/bingo/repository/internal/SupabaseAuthPlugin.kt) — a Ktor client plugin that attaches auth headers and handles token refresh on requests to the Supabase host
- [`HttpClientFactory`](shared/src/commonMain/kotlin/com/otg/bingo/repository/internal/HttpClientFactory.kt) — builds the platform HTTP client (OkHttp/Darwin)
- [`AuthTokenStore`](shared/src/commonMain/kotlin/com/otg/bingo/repository/internal/AuthTokenStore.kt) — persists the session via `SecureSettings`
- [`SupabaseRealtimeClient`](shared/src/commonMain/kotlin/com/otg/bingo/repository/internal/SupabaseRealtimeClient.kt) — a websocket client used by `BingoRepositoryImpl` and `RemoteConfigRepositoryImpl` for live updates

Credentials are build-time injected via `Secrets` — copy [`local.properties.example`](local.properties.example) to `local.properties` and [`iosApp/Configuration/Secrets.xcconfig.example`](iosApp/Configuration/Secrets.xcconfig.example) to `Secrets.xcconfig` before building. Server-side schema and logic live in [`supabase/migrations/*.sql`](supabase/migrations) (leaderboard/progress views, the bingo-completion trigger, the global `app_config` row, the per-user `user_app_config` table, etc.) and [`supabase/functions/moderate-tile-photo/`](supabase/functions/moderate-tile-photo) (an edge function for moderating uploaded tile photos).

### Subscriptions & Entitlements (RevenueCat)

[`EntitlementRepository`](shared/src/commonMain/kotlin/com/otg/bingo/subscription/EntitlementRepository.kt) / [`RevenueCatEntitlementRepository`](shared/src/commonMain/kotlin/com/otg/bingo/subscription/RevenueCatEntitlementRepository.kt) wraps the RevenueCat KMP SDK (`Purchases`) to expose `subscriptionStatus`, `getOfferings()`, `purchase()`, and `restorePurchases()`. `isAdFree` is a 3-way `combine()` of the RevenueCat entitlement, an in-memory `setLocalAdFreeOverride` (session-only, e.g. a "restore purchases" UX moment), and `UserConfigRepository`'s per-user `ads_disabled` flag — so ad-free status can come from a real purchase, a local override, or a manually-flipped Supabase row. [`SubscriptionViewModel`](composeApp/src/commonMain/kotlin/com/otg/bingo/subscription/SubscriptionViewModel.kt) / [`SubscriptionScreen`](composeApp/src/commonMain/kotlin/com/otg/bingo/subscription/SubscriptionScreen.kt) drive the paywall UI, reached via Settings (`onManageSubscription` in `AppScaffold.kt`).

### Ads (AppLovin MAX)

Ads are gated behind [`AdConfig`](shared/src/commonMain/kotlin/com/otg/bingo/model/AdConfig.kt), a platform-agnostic projection of the ad-related columns on `AppConfig` (`ads_enabled`, `banner_ads_enabled`, `mrec_ads_enabled`, `mrec_screens`, and per-platform ad unit IDs), kept warm as a Koin `StateFlow` in `AppModule.kt`. Every field defaults to "off"/empty, so a failed fetch or an unconfigured `app_config` row is a safe no-op.

- [`ads/AdProvider.kt`](composeApp/src/commonMain/kotlin/com/otg/bingo/ads/AdProvider.kt) — `AdProvider` interface + `expect class AppLovinAdProvider` (actuals in `androidMain`/`iosMain`) initializes the AppLovin MAX SDK (Maven on Android, CocoaPods `AppLovinSDK` on iOS) from `Secrets.appLovinSdkKey`, which itself defaults to `""` — ads are non-critical, so a missing key no-ops instead of crashing like other secrets do
- [`ads/AdViews.kt`](composeApp/src/commonMain/kotlin/com/otg/bingo/ads/AdViews.kt) — `expect fun AdBannerView`/`AdMrecView`, wrapping native `MaxAdView` (Android) / `MAAdView` (iOS) with impression/click logging via `AnalyticsLogger`
- [`ads/AdSlots.kt`](composeApp/src/commonMain/kotlin/com/otg/bingo/ads/AdSlots.kt) — `AdBannerSlot`/`AdMrecSlot` composables that gate on `EntitlementRepository.isAdFree` and `AdConfig` before rendering anything; placed as a persistent bottom banner in `AppScaffold.kt`, and as MREC slots in `MyCardsScreen` (owner view only) and `LeaderboardScreen`

Until an AppLovin account/SDK key and real ad unit IDs are configured (locally and in the `app_config` Supabase row), this entire feature stays dormant by design.

### Analytics & Crash Reporting (Firebase)

[`AnalyticsLogger`](shared/src/commonMain/kotlin/com/otg/bingo/analytics/AnalyticsLogger.kt) / [`CrashReporter`](shared/src/commonMain/kotlin/com/otg/bingo/analytics/CrashReporter.kt) are thin interfaces over Firebase Analytics and Crashlytics, implemented via the [GitLive Firebase KMP SDK](https://github.com/GitLiveApp/firebase-kotlin-sdk) (`FirebaseAnalyticsLogger`/`FirebaseCrashReporter`). `Firebase.initialize(platformContext)` runs once from `initKoin()`.

## Proposed Improvements

The codebase used to carry a number of `TODO`/`FIXME` markers. Most have since been addressed directly; the ones below are deliberately left open because fixing them blind — without live device testing or a product/credentials decision — would be guessing:

- **Android 14 top padding** — [`AppScaffold.kt`](composeApp/src/commonMain/kotlin/com/otg/bingo/AppScaffold.kt) has a long-standing note that the Scaffold's top padding looks too large specifically on Android 14. The insets logic reads as correct (the `CenterAlignedTopAppBar` consumes the status bar inset itself, so `paddingValues` shouldn't double-count it), which points at a device/OEM-specific quirk rather than an obvious code bug — it needs to be reproduced and checked on an actual Android 14 device or emulator before changing anything.
- **Tile-label hyphenation on iOS** — [`ViewCardContent.kt`](composeApp/src/commonMain/kotlin/com/otg/bingo/viewcard/ViewCardContent.kt) shrinks long tile-name text to fit rather than using `Hyphens.Auto`, because Compose Multiplatform doesn't support automatic hyphenation on iOS ([JetBrains/compose-multiplatform#4792](https://github.com/JetBrains/compose-multiplatform/issues/4792), tracked upstream as [CMP-4792](https://youtrack.jetbrains.com/issue/CMP-4792)). Still unresolved upstream as of Compose Multiplatform 1.10.3 (this project's version) — revisit once JetBrains ships it.
- **Per-card tile persistence** — [`BingoRepositoryImpl.getCardTilesForCard`](shared/src/commonMain/kotlin/com/otg/bingo/repository/BingoRepositoryImpl.kt) derives a card's tiles from its game theme's shared tile set rather than from tiles persisted per-card, so every card for a given theme currently shows identical tiles (no per-card randomization). Making tiles vary per card would mean a new schema/migration (a `CardTiles`-per-`card_id` table, seeded on `saveCard()`) — a product and backend design decision, not a bug fix.
- **iOS edge-swipe back** — Back is now handled by Nav3's `NavDisplay` popping the stack (the old `SystemBackHandler` expect/actual is gone). That covers Android's system back. On iOS, the pushed full screens (Settings, the subscription paywall) have visible back arrows, so there's no user-facing gap, but whether Compose Multiplatform's `NavDisplay` also provides the iOS edge-swipe gesture hasn't been checked.
- **Back stack doesn't survive process death** — `AppNavigator` keeps both back stacks in memory, so after Android kills the app in the background it reopens on the default tab with no dialog open. Persisting the stack (the routes are already `@Serializable`) would fix it, but restore has to run before session restore swaps the root stack.
- **Google sign-in on iOS** — [`ContentView.swift`](iosApp/OnTheGoBingo/OnTheGoBingo/ContentView.swift)'s `onGoogleSignInRequested` callback is still empty. Apple and Facebook sign-in each have a `*SignInHandler.swift`; a Google equivalent needs the GoogleSignIn-iOS SDK added to the Xcode project, an iOS OAuth client ID from Google Cloud Console, and a matching URL scheme/Info.plist entry — none of which can be wired up without those credentials and a real device/simulator sign-in test.
- **Apple Sign-In icon crashes on Android** — `AppleSignInButton`'s icon resource ([`apple_icon.svg`](composeApp/src/commonMain/composeResources/drawable/apple_icon.svg)) is a raw SVG; Compose Multiplatform's resource loader doesn't support SVG on Android at all (only XML vector or raster formats — compare `google_icon.xml` / `facebook_icon.png` in the same directory), so tapping that button crashes on an Android device today. Surfaced while building out Paparazzi coverage (see Previews & screenshot review above). Fix is to re-export the icon as an XML vector or PNG.
- **Ad slots aren't previewable** — `AdBannerSlot`/`AdMrecSlot` ([`ads/AdSlots.kt`](composeApp/src/commonMain/kotlin/com/otg/bingo/ads/AdSlots.kt)) call `koinInject()` directly rather than taking their dependencies as parameters, so any composable that includes one (currently `LeaderboardContent`'s delta-state variants) can't be rendered outside a running app — not in an Android Studio preview, not in a Paparazzi test. Fixing this would mean accepting the ad-gating state as a parameter (or a preview-only Koin module), which is a product decision about how much of the ad logic should be preview-testable versus kept simple.

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html).
