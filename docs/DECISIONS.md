# Decisions

Short log of decisions that are not obvious from `AGENTS.md`. Format: context → decision → reason.

## D-001 — Template replaced by a single `:app` module
- **Context:** The repository contained a generated multi-module template (Hilt, RxJava, LiveData, ConstraintLayout, detekt 2.0.0-alpha).
- **Decision:** Removed it (approved by the owner) and built a single `:app` module (package-by-feature) plus `:baselineprofile`.
- **Reason:** `AGENTS.md` §4 and §9 forbid all of those libraries and ask for a single module unless the brief requires more.

## D-002 — Networking: Retrofit + OkHttp
- **Context:** The ABRA Gen API is REST-like (`GET /{connection}/{collection}?select=&where=&orderby=`), with no streaming and no KMP plans.
- **Decision:** Retrofit 3 + OkHttp 5 + the official kotlinx.serialization converter.
- **Reason:** `AGENTS.md` §3.1 makes Retrofit the default. None of the Ktor criteria apply.

## D-003 — Runtime base URL and auth via one OkHttp interceptor
- **Context:** The user enters the API connection URL (e.g. `http://82.202.105.112:81/DEMO`) on the login screen. The API uses HTTP Basic auth on every request.
- **Decision:**
  - Retrofit uses a placeholder base URL.
  - `AbraInterceptor` rewrites scheme, host, port and path prefix to the active connection and adds `Authorization: Basic …`.
  - During login, the connection under verification is passed as a Retrofit `@Tag`, so no global state is mutated before success.
- **Reason:** One Retrofit instance serves any server, and the credentials are verified before a session exists.

## D-004 — Cleartext HTTP allowed only for the DEMO host (deviation from AGENTS.md §8a)
- **Context:** The provided API runs only on `http://82.202.105.112:81` (no TLS). `AGENTS.md` forbids cleartext traffic in release.
- **Decision:**
  - `network_security_config.xml` sets `cleartextTrafficPermitted="false"` globally.
  - A single `domain-config` exception is added for `82.202.105.112`.
  - Every other server must use `https://`. A blocked request is reported as `DataError.CleartextNotPermitted` with a clear message.
- **Reason:** Without the exception the app cannot reach the required API. Approved by the owner. **Remove the exception before production and use HTTPS.**

## D-005 — Password at rest: Tink AEAD with an Android Keystore key
- **Context:** Basic auth needs the password for every request, and the session must survive process death (`AGENTS.md` §6).
- **Decision:**
  - The password is encrypted with Tink `AndroidKeystore` AES-256-GCM. A single Keystore key is used, with associated data `serverUrl|username`.
  - The ciphertext (Base64) is stored in the `session` Preferences DataStore. Server URL and username are stored in plain text.
  - Logout deletes the session but keeps the last URL and username to prefill the form.
- **Reason:** This is the owner's choice. It avoids the deprecated `EncryptedSharedPreferences` and Tink's `AndroidKeysetManager` (which uses SharedPreferences).
- **Notes:**
  - The session file is excluded from backup and device transfer, because the Keystore key cannot be restored on another device.
  - If decryption fails, the user is logged out.

## D-006 — EAN scanning: CameraX + ML Kit (bundled model), not Google Code Scanner
- **Context:** The app may run on rugged warehouse terminals (Zebra, Honeywell) without Google Play services.
- **Decision:**
  - Scanning uses CameraX (`camera-compose` `CameraXViewfinder`), `camera-mlkit-vision` `MlKitAnalyzer` and `com.google.mlkit:barcode-scanning` (bundled model, works without GMS).
  - The `CAMERA` permission is requested at the point of use, with a rationale screen and a "denied permanently" screen.
  - The camera is declared `required="false"`.
  - The search field also handles keyboard-wedge hardware scanners: the IME action / Enter runs an exact code/EAN lookup.
- **Reason:** Chosen by the owner (option 2). It works on non-GMS devices.

## D-007 — Persistence: DataStore only, no Room
- **Context:** Offline caching is explicitly out of scope for v1.
- **Decision:** Preferences DataStore holds `session` (connection + encrypted password) and `settings` (theme). The language is stored by AppCompat (`autoStoreLocales`).
- **Reason:** Room would add KSP and a schema with nothing to store. Add it later together with offline caching.

## D-008 — ABRA API usage
- **Context:** The OpenAPI documentation requires authentication, and the field names had to be verified against the live DEMO connection.
- **Decision (verified with real requests):**
  - **Receipts:** `GET receiptcards?where=pmstate_id eq '1200000101'&select=id,displayname,createdat$date,firm_id.name&orderby=createdat$date desc`. The list shows document number (`displayname`), creation date (`createdat$date`, as the brief says "datum vytvoření") and company.
  - **First row:** `GET receiptcards/{id}/rows?select=…store_id.code,store_id.name,storecard_id.code,storecard_id.name,quantity,qunit&orderby=posindex&take=1`.
  - **Images ("all images from store cards"):**
    - Picture IDs come from `storecards/{id}` (`picture_id`, the main picture) plus `storecards/{id}/pictures` (the collection), deduplicated.
    - Each picture is then loaded via `GET pictures/{id}?select=id,picturedata`.
    - `picturedata` is the clean Base64 image. `blobdata` carries a Delphi `TPicture` class-name prefix and is not used.
    - Loading images is best effort: if it fails, the row/detail is still shown.
    - At most 20 images per card.
  - **Store card search:** `where=(name like '*q*' or code like '*q*' or ean eq 'q') and hidden eq false`. The `*` wildcard is case-insensitive. Quotes are escaped by doubling.
  - **Barcode lookup:** `where=ean eq 'x' or code eq 'x'`.
  - **Store card detail:** detail fields, `storecards/{id}/storeunits` (packaging units with their EANs) and `storesubcards?where=storecard_id eq 'id'` (stock per store).
  - **Credential check during login:** `GET pmstates?select=id&take=1`. 401 means wrong credentials, 404 means an unknown connection.
- **Known limitation:** EANs of secondary packaging units (`storeunits.storeeans`) cannot be filtered server-side (collections are not allowed in `where`). Scanning such an EAN therefore reports "not found". The units and their EANs are shown in the card detail.

## D-009 — Screens without a ViewModel
- **Context:** `ActivitySelectionScreen` only offers two choices: Receipt navigates, Issue is a passive button (per the brief).
- **Decision:** A stateless screen without a ViewModel, UiState or Effect.
- **Reason:** It has no state or logic, so an MVI wrapper would be ceremony only (`AGENTS.md` §1 "pragmatic over dogmatic").

## D-010 — `TextFieldState` in ViewModels
- **Context:** `AGENTS.md` §6 requires state-based text fields, and state must survive process death.
- **Decision:**
  - `LoginViewModel` and `StoreCardSearchViewModel` own their `TextFieldState`s, saved via `SavedStateHandle.saveable(TextFieldState.Saver)`.
  - The password field is intentionally **not** saved to the saved-state bundle.
  - The search query is observed with `snapshotFlow` + debounce.
- **Reason:** A single source of truth, no value/onValueChange round-trips, and state survives configuration change and process death.

## D-011 — Icons: `material-icons-extended`
- **Context:** The Compose BOM no longer manages Material icons. The last stable artifact is 1.7.8.
- **Decision:** The dependency is used with an explicit version in the catalog. R8 removes unused icons in release.
- **Reason:** It is an official AndroidX artifact, stable, and avoids hand-drawn vectors.

## D-012 — Debug-only credential prefill
- **Context:** Testing against DEMO means typing the credentials over and over.
- **Decision:** **Debug builds only:** `abra.demo.username` / `abra.demo.password` from `local.properties` (or the env vars `ABRA_DEMO_USERNAME` / `ABRA_DEMO_PASSWORD`) go into `BuildConfig.PREFILL_*` and prefill the login form. Release builds always get empty strings, so the release login form never contains a password.
  - The server URL and username prefill with the last used values, or the configured defaults.
  - The prefill password is offered **only when the prefilled username equals `abra.demo.username`**. Another user (for example `abra` after the easter egg) gets an empty password field.
  - The stored session password (Keystore-encrypted) is never put into the form, in any build.
- **Reason:** Convenience without committing secrets. The values never appear in tracked files, and nobody gets someone else's password prefilled.

## D-013 — Baseline Profile journey limited to startup
- **Context:** Every screen after login needs real credentials.
- **Decision:** The generator covers cold start up to the login screen only.
- **Reason:** Automating login would require storing credentials in the test APK. Extend the journey if a test account is provided through instrumentation arguments.

## D-014 — Analytics / crash reporting: none
- **Context:** The brief says none for now, but these are important before production.
- **Decision:** No SDKs are included. A TODO is recorded in `docs/PLAY_RELEASE.md` and `README.md`: add crash reporting (and analytics, if needed) with consent before collection (GDPR) before the production release.

## D-015 — Receipt detail: the row first, images separately
- **Context:** A store card image can be large (one DEMO image is about 1.5 MB as Base64 JSON). Waiting for the images delayed the whole receipt detail by up to 30 s on a slow network.
- **Decision:** `ReceiptDetailViewModel` loads the first row through `ReceiptRepository` and shows it at once. It then loads the images through `StoreCardImageRepository` into a separate `StoreImagesUi` state (Loading / Failed / Loaded) with its own retry. While loading, placeholder tiles show the pulsing app icon. The same tile sits behind every gallery image while Coil decodes it. `GetReceiptFirstRowDetailUseCase` was removed: without combining the two results it would only pass calls through (§4).
- **Reason:** The row is the main information. Images are best effort and should never block it.

## D-016 — Easter egg (hidden assignment subtask)
- **Context:** One of the DEMO store card images contains a hidden subtask: after signing in with `abra` / `abra`, show a white screen with the ABRA logo and confetti for 5 seconds, then return to the login screen.
- **Decision:**
  - `LoginUseCase` recognizes the credentials before validation and before any API call (username case-insensitive, password exact). It returns `LoginResult.EasterEgg`. No session is created and the password field is cleared.
  - `feature/easteregg` has an `EasterEggScreen`: a white background in both themes with dark system-bar icons, the logo, and a `Confetti` Canvas component from the design system. Only the draw phase animates, so nothing recomposes.
  - `EasterEggViewModel` owns the 5-second timer, so rotation does not restart it. The screen has no UI state, only a `Finished` effect. Back also returns to login.
  - The logo (`drawable-nodpi/easter_egg_abra_logo.webp`) is cut from that assignment image.
- **Reason:** The behavior follows the assignment. The credentials are an intentional, non-secret constant, not a real account.
