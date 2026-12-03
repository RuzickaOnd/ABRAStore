# Android Project Rules

These rules apply to every task in this repository. Read this file fully before writing code.
If a rule conflicts with the user's explicit instruction, follow the user and note the deviation in `docs/DECISIONS.md`.

## 1. Guiding principles
- Pragmatic over dogmatic: the simplest solution that keeps clean separation of concerns. No pattern for its own sake.
- Prefer official Google / AndroidX / JetBrains (kotlinx) libraries. Allowed third-party exceptions: Koin, Retrofit + OkHttp, Ktor, Coil 3. Any other dependency requires asking first.
- Stable versions only. No alpha/beta/RC unless this file explicitly allows it.
- Every decision that is not obvious from these rules goes into `docs/DECISIONS.md` (one short entry: context, decision, reason).

## 2. Toolchain (minimum versions — use latest stable if you can verify it)
| Item | Version / rule |
|---|---|
| Kotlin | 2.4.20+ (K2 only; Compose compiler plugin `org.jetbrains.kotlin.plugin.compose` same version) |
| Compose BOM | `2026.11.01`+ (Compose 1.13, Material 3 1.5) |
| AGP | 9.1.1+ |
| compileSdk / targetSdk | compileSdk 37 (minor 37.1 required by BOM 2026.11.01 — verify DSL syntax for minor SDK in current AGP); targetSdk 37 |
| minSdk | 26 unless the brief says otherwise |
| Gradle | Kotlin DSL (`*.gradle.kts`) + version catalog `gradle/libs.versions.toml`. No hardcoded versions in module build files. |
| Annotation processing | KSP only, never kapt |
| JVM toolchain | 21 |

Do NOT add these obsolete Compose compiler flags: `StrongSkipping`, `IntrinsicRemember`, `OptimizeNonSkippingGroups`, `PausableComposition` (defaults are correct; flags are deprecated/erroring).

## 3. Stack
| Concern | Library |
|---|---|
| UI | Jetpack Compose + Material 3 (never Material 2) |
| Navigation | Navigation 3 (`androidx.navigation3`) with type-safe `@Serializable` keys |
| DI | Koin 4.x, DSL modules (no Koin annotations), `koinViewModel()` in Compose |
| Networking | Retrofit + OkHttp **by default**; Ktor client only by the rule in §3.1 |
| Serialization | kotlinx.serialization (Retrofit: official `converter-kotlinx-serialization`) |
| Local DB | Room (KSP) for structured data |
| Key-value | DataStore (Preferences or typed) — never SharedPreferences |
| Background work | WorkManager |
| Images | Coil 3 (only if images are loaded from network/disk) |
| Async | Coroutines + Flow; `kotlinx-coroutines-test` for tests |
| Date/time | `kotlin.time` / kotlinx-datetime — never `java.util.Date` / `Calendar` |
| IDs | `kotlin.uuid.Uuid` — not `java.util.UUID` |
| Performance | Baseline Profile module + `androidx.profileinstaller`; R8 full mode in release |

### 3.1 Retrofit vs Ktor decision
Use **Ktor** only if at least one applies, otherwise **Retrofit**:
- Kotlin Multiplatform is planned or likely.
- Heavy use of WebSockets / SSE / streaming.
- The API is not REST-like and Retrofit's interface model adds friction.
Record the choice and reason in `docs/DECISIONS.md`. If the app has no backend, add neither.

## 4. Architecture
- Single `:app` module, **package-by-feature**, unless the brief asks for multi-module. (Optional `:baselineprofile` module is fine.)
- Package layout:
  ```
  <base.package>/
    core/            # shared: ui theme, designsystem, network, database, util, di
    feature/<name>/
      data/          # repository impl, remote (api/dto), local (dao/entity), mappers
      domain/        # models, repository interfaces, use cases (only if they add logic)
      ui/            # Screen, ViewModel, UiState, Intent, Effect
    navigation/      # NavKeys, NavDisplay setup
    App.kt, MainActivity.kt
  ```
- Use cases only when they contain real logic or are shared; do not create pass-through use cases.
- DTOs / entities never leave the data layer; map to domain models.
- Repositories expose `Flow` for observable data and `suspend` functions for one-shot operations; return `Result`-like sealed type for failures (define one `AppResult` / `DataError` in `core`).

### 4.0 Clean Architecture rules (mandatory)
**Dependency rule:** `ui → domain ← data`. Dependencies point inward to `domain`; `domain` depends on nothing else.

| Layer | May depend on | Must NOT depend on |
|---|---|---|
| `domain` | Kotlin stdlib, kotlinx-coroutines (Flow), `kotlin.time`, `kotlin.uuid`, `core` domain types (`AppResult`, `DataError`) | `android.*`, `androidx.*`, Compose, Retrofit, OkHttp, Ktor, Room, DataStore, Koin, kotlinx.serialization annotations, `data` or `ui` packages |
| `data` | `domain`, framework/IO libraries | `ui` |
| `ui` | `domain`, Compose/AndroidX, `core/designsystem` | `data` (no DTOs, entities, DAOs, API services, repository impls) |

**Domain layer**
- Pure Kotlin: domain models are immutable `data class`/`sealed interface` without framework annotations (`@Entity`, `@Serializable`, `@SerialName`, `@Parcelize`, …).
- Repository **interfaces** live in `domain`; implementations in `data`.
- Use cases: one responsibility, `operator fun invoke(...)`, verb+noun naming (`GetTasksUseCase`, `CompleteTaskUseCase`), stateless, constructor-injected repositories only. Business rules (validation, calculations, combining sources) belong here, not in ViewModels or repositories.

**Data layer**
- Repository is the single entry point to data; data sources (`XRemoteDataSource`, `XLocalDataSource` / API service, DAO) are internal to `data`.
- Offline-capable features: local DB is the single source of truth; remote only refreshes it.
- Mapping via extension functions in `data/mapper` (`XDto.toDomain()`, `XEntity.toDomain()`, `X.toEntity()`).
- Error boundary: catch `IOException`, HTTP and serialization exceptions here and map to `DataError`. Exceptions never cross the data → domain boundary. Never swallow `CancellationException` (rethrow it).

**UI layer**
- ViewModels depend on use cases or domain repository interfaces — never on API services, DAOs, DataStore or repository implementations.
- Domain models may be mapped to UI models (`XUi`) when formatting/presentation logic is needed; formatting lives in UI mappers, not in domain.

**Feature boundaries**
- A feature must not import another feature's `data` or `ui`. Shared code moves to `core`; cross-feature navigation goes through NavKeys only; cross-feature data access goes through a domain interface.

**DI wiring**
- Only Koin module files know concrete implementations: one module per feature (`featureXModule`) + `coreModule`. Bind to interfaces: `singleOf(::TaskRepositoryImpl) bind TaskRepository::class`, `factoryOf(::GetTasksUseCase)`, `viewModelOf(::TaskListViewModel)`.

**Testability**
- `domain` must be testable with plain JUnit (no Robolectric, no Android). Repositories tested with fake data sources; ViewModels with fake repositories/use cases.

### 4.1 MVI per screen
```kotlin
data class XUiState(...)                 // immutable, single source of truth
sealed interface XIntent { ... }         // user actions
sealed interface XEffect { ... }         // one-off events (navigation, snackbar)

class XViewModel(...) : ViewModel() {
    val state: StateFlow<XUiState>
        field = MutableStateFlow(XUiState())     // explicit backing field (Kotlin 2.4)

    private val _effects = Channel<XEffect>(Channel.BUFFERED)
    val effects: Flow<XEffect> = _effects.receiveAsFlow()

    fun onIntent(intent: XIntent) { ... }
}
```
- Screen = stateful `XRoute` (gets ViewModel via `koinViewModel()`, collects with `collectAsStateWithLifecycle()`, handles effects) + stateless `XScreen(state, onIntent)` that is fully previewable.
- ViewModels never touch `Context` or string resources; use a `UiText` sealed type (`StringRes(id, args)`, `Plural(...)`, `Dynamic(String)`) resolved in UI.

## 5. Kotlin rules (2.4)
- Explicit backing fields instead of `_x` / `x` property pairs.
- Context parameters: allowed sparingly (e.g. logger, scope-like dependencies); never as a replacement for DI.
- No `!!`. No `lateinit` in ViewModels. Prefer `val`, immutable collections, `data class`/`sealed interface`.
- `isSorted()` & co. from stdlib instead of hand-written checks.
- Coroutines: inject dispatchers via Koin (no hardcoded `Dispatchers.IO` in repositories); `viewModelScope` only in ViewModels.

## 6. Compose rules (1.13)
- Text input: state-based `BasicTextField` / M3 `TextField` with `TextFieldState`. Never value-based overloads. Use `InputTransformation` / `OutputTransformation`, never `VisualTransformation`.
- Layout: `FlexBox` instead of `FlowRow`/`FlowColumn`; `Grid` when appropriate. Never `ConstraintLayout`/`MotionLayout` for Compose.
- Visibility tracking: `Modifier.onVisibilityChanged()` (not `onFirstVisible`).
- Derived state: `computedStateOf` for cheap conditions from fast-changing values; `derivedStateOf` only for expensive, cache-worthy computations.
- Lazy lists: always stable `key`s and `contentType`; cache window configured on the lazy composable (not the state holder).
- Reuse `ImageVector` instances (enables shared raster cache).
- Do not call `playSoundEffect` manually for clicks — `Modifier.clickable` handles it.
- Effects: remember that `SideEffect` runs before `LaunchedEffect`/`DisposableEffect`.
- Edge-to-edge always (`enableEdgeToEdge()`), handle insets; support predictive back.
- Adaptive layout (mandatory with targetSdk 37 — on screens ≥ sw600dp orientation locks and resizability restrictions are ignored, no opt-out):
  - Never lock orientation (`screenOrientation`, `setRequestedOrientation`), never set `resizeableActivity=false` / aspect ratio limits.
  - Every screen works in portrait, landscape, split-screen and free-form windows: `WindowSizeClass`-based branching (keep it minimal), max-width constraints on content (`widthIn(max = …)`), vertical scroll where content can overflow.
  - State survives configuration change and process death (`rememberSaveable`, `SavedStateHandle` in ViewModels).
- Material 3 theme in `core/designsystem`: dynamic color on Android 12+, light + dark scheme, typography, shapes. No hardcoded colors/dimens in feature screens.
- **Previews are mandatory** for every composable where they make sense:
  - Always: every stateless `XScreen`, every reusable component in `core/designsystem` and every non-trivial feature component.
  - Skip only for: `XRoute` (stateful, needs ViewModel), thin wrappers/one-liners, composables that only make sense with real runtime dependencies (camera, map, WebView). Note `// No preview: <reason>` where skipped.
  - Previews take hardcoded fake data from `PreviewParameterProvider` or a `XPreviewData` object in the same feature's `ui` package (never real repositories/ViewModels).
  - Cover meaningful states: loading, content, empty, error (one preview per `UiState` variant that looks different).
  - One shared `@PreviewWrapper` theme wrapper + a custom `@MultiPreview` annotation (e.g. `@AppPreviews`) for light/dark and EN/CZ (`locale = "cs"`); use it on screens. Components may use a single light preview if dark/locale adds nothing.
  - Previews are `private`, named `XScreenPreview` / `XScreenErrorPreview`, placed at the bottom of the same file.

## 7. Localization (mandatory: English + Czech)
- No hardcoded user-facing strings anywhere (Kotlin, Compose, notifications, errors). Lint `HardcodedText` must pass.
- `res/values/strings.xml` = English (default), `res/values-cs/strings.xml` = Czech. Both files must always contain the same keys.
- Czech plurals via `<plurals>` with `one`, `few`, `many`, `other`.
- Per-app language: `androidResources { generateLocaleConfig = true }` + `res/resources.properties` (`unqualifiedResLocale=en`), switching via `AppCompatDelegate.setApplicationLocales`. Provide an in-app language picker in Settings (System / English / Čeština).
- Formatting of dates, numbers, currency via locale-aware formatters.
- String keys: `feature_screen_element` (e.g. `login_button_submit`).

## 8. Quality
- Debug-only tooling (logging interceptors, StrictMode, debug menus) wrapped in `BuildConfig.DEBUG` guards.
- Unit tests for ViewModels and repositories (fakes over mocks). Compose UI tests use the v2 testing APIs (StandardTestDispatcher semantics — advance time explicitly).
- R8 rules for kotlinx.serialization / Retrofit are verified with a release build.
- Before reporting a task done, run and fix: `./gradlew assembleDebug lint testDebugUnitTest`.

## 8a. Platform, security & release readiness
**Accessibility**
- Every icon/image has a localized `contentDescription` (or `null` if purely decorative); touch targets ≥ 48 dp; meaningful `semantics` (headings, roles, merged descendants for list items).
- UI must work at font scale 200 % and with TalkBack; add one `fontScale = 2f` preview per screen. Colors meet WCAG AA contrast.

**App shell**
- SplashScreen API (`androidx.core:core-splashscreen`); Koin started in `Application`.
- Adaptive launcher icon incl. **monochrome** layer (themed icons); placeholder art is fine, mark as TODO.
- Light/dark theme follows system by default, with override in Settings.

**Security & privacy**
- `network_security_config.xml`: cleartext traffic disabled (debug-only exceptions allowed). Certificate transparency is on by default for targetSdk 37 — don't disable it.
- Secrets/API keys never committed: read from `local.properties` / environment into `BuildConfig` via Gradle; `local.properties` stays in `.gitignore`.
- Sensitive local data: DataStore/Room + encryption via Android Keystore (Tink) only when the data is truly sensitive; keep Keystore key count minimal. No deprecated `EncryptedSharedPreferences`.
- Backup: `data_extraction_rules.xml` + `full_backup_content` defined explicitly; exclude tokens and sensitive data.
- No PII or tokens in logs; logging only through a small wrapper that is silent in release.

**Permissions**
- Request at point of use via `ActivityResultContracts`, with rationale UI and a graceful denied state. Declare only what is used.
- Prefer permission-less APIs: Photo Picker instead of storage permissions, system-mediated device pickers instead of `ACCESS_LOCAL_NETWORK`, `POST_NOTIFICATIONS` only if the app notifies.
- Foreground services only with a correct `foregroundServiceType`; prefer WorkManager.

**Robustness**
- Every data-driven screen handles loading / content / empty / error / offline states, with retry. Observe connectivity only if the feature needs it.
- Debug builds: `StrictMode` (thread + VM policy) in `BuildConfig.DEBUG`.

**Release & Google Play**
- Release artifact is an AAB; signing config from environment/Gradle properties, keystore never in repo.
- `versionCode`/`versionName` defined in one place (version catalog or `gradle.properties`).
- R8 enabled with mapping file kept for upload; verify release build runs.
- targetSdk satisfies Play's requirement (new apps & updates must target API 36+ since Aug 31 2026; we target 37). Native libs (if any) must be 16 KB page-size compatible.
- GDPR (EU users): no analytics, crash reporting or ads SDK without asking first; if added, consent before collection.
- Generate `docs/PLAY_RELEASE.md`: data collected (for the Data safety form), permissions and why, privacy policy TODO, account deletion path (if the app has accounts), store listing texts in EN + CZ.

**CI**
- `.github/workflows/android.yml`: on push/PR run `assembleDebug lint testDebugUnitTest` with Gradle caching.

## 9. Don'ts (quick list)
orientation locks · non-resizable activities · secrets in repo · cleartext HTTP in release · analytics without consent ·
framework imports in `domain` · `ui` importing `data` · feature-to-feature `data`/`ui` imports · exceptions leaking out of `data` · kapt · Material 2 · SharedPreferences · LiveData · Gson/Moshi · Hilt/Dagger · ConstraintLayout for Compose · value-based TextField · VisualTransformation · FlowRow for new code · hardcoded strings · hardcoded versions · `!!` · GlobalScope · alpha/beta deps without approval.
