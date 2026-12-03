# ABRAStore

Android warehouse app (Kotlin, Jetpack Compose) for the **ABRA Gen REST API**. It was built as an ABRA hiring test assignment.

All data comes from the live API (by default the DEMO connection `http://82.202.105.112:81/DEMO`). The app contains no static or sample data.

## Features
- **Sign-in**
  - Server URL (API connection), username and password.
  - The credentials are verified against the API.
  - Clear errors for wrong credentials, an unknown connection, an unreachable server and an invalid URL.
- **Main menu** with two tiles:
  - **Select activity:** Receipt / Issue (Issue is a passive button).
    - Receipt → list of receipts in state *K naskladnění* (`PMState_ID = 1200000101`): number, creation date, company.
    - Receipt detail → first row: store, article, quantity (shown at once) and all images of the store card (loaded separately with placeholders).
  - **Warehouse information:**
    - Find a store card by name, code or EAN.
    - Scan an EAN with the camera (CameraX + ML Kit, works without Google Play services) or with a hardware scanner (keyboard wedge into the search field).
    - The detail shows images, basic data, stock per store and packaging units with their EANs.
- **Sign-out** returns to the login screen and clears the stored session.
- **Easter egg:** signing in with `abra` / `abra` shows the ABRA logo with confetti for 5 seconds, then returns to the login screen (D-016).
- **Settings:** language (System / English / Čeština) and theme (System / Light / Dark).
- Every data screen handles loading, content, empty, error and offline states with retry. Lists support pull-to-refresh.

## Download APK / AAB
- **Releases:** every tag `v*` (e.g. `v1.0.0`) publishes a GitHub Release with `ABRAStore-debug.apk`, `ABRAStore-release(.apk|-unsigned.apk)`, `ABRAStore-release.aab` and the R8 `mapping.txt`.
- **On demand:** Actions → **Build APK & AAB** → *Run workflow*. The files are under the run's *Artifacts*.
- **Which file to install:** `ABRAStore-debug.apk` installs on any device (sideloading). The release APK/AAB is signed only when the repository secrets `ABRA_KEYSTORE_BASE64`, `ABRA_KEYSTORE_PASSWORD`, `ABRA_KEY_ALIAS` and `ABRA_KEY_PASSWORD` are set. Without them it is unsigned and cannot be installed.
- CI builds never contain the DEMO credentials. The login form starts with only the server URL filled in (D-012).

## Build & run
Requirements: JDK 21 (the Gradle toolchain), Android SDK with platform **37.1**, internet access to Google Maven and Maven Central.

```bash
./gradlew assembleDebug                  # debug APK: app/build/outputs/apk/debug/
./gradlew installDebug                   # install on a connected device
./gradlew assembleDebug lint testDebugUnitTest   # what CI runs
./gradlew bundleRelease                  # release AAB (R8 full mode)
./gradlew :app:connectedDebugAndroidTest # Compose UI smoke test (device needed)
./gradlew :app:generateReleaseBaselineProfile    # Baseline Profile (device API 28+)
```

### Local configuration (`local.properties`, never committed)
```properties
sdk.dir=/path/to/Android/sdk
# Optional, DEBUG BUILDS ONLY: prefills the login form (the password only for this username).
# Release builds never prefill credentials (D-012).
abra.demo.username=...
abra.demo.password=...
```

### Release signing (environment variables)
`ABRA_KEYSTORE_PATH`, `ABRA_KEYSTORE_PASSWORD`, `ABRA_KEY_ALIAS`, `ABRA_KEY_PASSWORD`. Without them the release artifact is built unsigned.

Version code and name are set in one place: `gradle/libs.versions.toml` (`appVersionCode`, `appVersionName`).

## Tech stack
Kotlin 2.5 (K2), AGP 9.5, Compose BOM 2026.12 (Material 3), Navigation 3, Koin 4, Retrofit 3 + OkHttp 5, kotlinx.serialization, DataStore, Tink (Keystore AEAD), CameraX + ML Kit barcode, Coil 3, coroutines/Flow, kotlinx-datetime, Baseline Profiles. compileSdk 37.1, targetSdk 37, minSdk 26.

The reasons behind these choices are in [`docs/DECISIONS.md`](docs/DECISIONS.md).

## Project structure
```
app/src/main/kotlin/eu/demo/abrastore/
  App.kt, MainActivity.kt, AppViewModel.kt   # Koin start, StrictMode (debug), splash, theme, start destination
  core/
    common/        AppResult, DataError, DispatcherProvider
    network/       Retrofit/OkHttp factory, AbraInterceptor (base URL + Basic auth), safeApiCall (error boundary), AbraQuery
    session/       domain: Session, SessionRepository · data: DataStore + Tink cipher
    picture/       shared store-card image repository (domain + data)
    designsystem/  theme (M3, dynamic color, light/dark), Dimens, components, preview annotations
    ui/            UiText, DataError → message mapping, locale-aware formatters
    di/            coreModule
  feature/
    auth/          login (domain LoginUseCase, ui MVI)
    home/          main menu + logout
    receipt/       activity selection, receipt list, receipt detail (data · domain · ui)
    easteregg/     hidden ABRA logo + confetti screen
    storecard/     search, EAN scanner, store card detail (data · domain · ui)
    settings/      language + theme
  navigation/      NavKeys (@Serializable) + NavDisplay
baselineprofile/   startup Baseline Profile generator
docs/              DECISIONS.md, PLAY_RELEASE.md
```
Dependency rule: `ui → domain ← data`. Domain code is pure Kotlin. Only Koin modules know the implementations.

## Adding a new feature (checklist)
1. `feature/<name>/domain/`: immutable models, a `XRepository` interface, and use cases only when they hold real logic (`operator fun invoke`).
2. `feature/<name>/data/`:
   - `remote/XApi` (Retrofit) + `@Serializable` DTOs.
   - `mapper/` with `XDto.toDomain()`.
   - `XRepositoryImpl` that wraps every call in `safeApiCall(json) { … }` and uses `dispatchers.io`.
3. `feature/<name>/ui/`:
   - `XContract.kt` with `XUiState`, `XIntent` and `XEffect`.
   - `XViewModel` exposing `val state: StateFlow<XUiState>` with an explicit backing field, plus an effects `Channel` and `onIntent()`.
   - `XRoute` (`koinViewModel()`, `collectAsStateWithLifecycle`, collects effects) and a stateless `XScreen(state, onIntent)`.
   - `@AppPreviews` for every state: loading, content, empty, error.
4. `feature/<name>/<Name>Module.kt`: `singleOf(::XRepositoryImpl) { bind<XRepository>() }`, `factoryOf(::XUseCase)`, `viewModelOf(::XViewModel)`. Register the module in `App.kt`.
5. Add a `@Serializable` key in `navigation/NavKeys.kt` and an `entry<XKey>` in `AppNavigation`.
6. Add strings to **both** `values/strings.xml` and `values-cs/strings.xml` (key format: `feature_screen_element`).
7. Tests: a ViewModel test with fakes (`app/src/test/.../testutil/Fakes.kt`) and a repository test with `MockWebServer`.
8. Run `./gradlew assembleDebug lint testDebugUnitTest`.

## Before production (TODO)
- Remove the cleartext exception for `82.202.105.112` and use HTTPS (D-004).
- Add crash reporting / analytics **only with user consent** (GDPR). Today the app has none (D-014).
- Replace the placeholder launcher, monochrome and splash artwork.
- Write the privacy policy (see `docs/PLAY_RELEASE.md`).
- Generate the Baseline Profile on a real device and commit it.
