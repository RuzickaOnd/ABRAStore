# Google Play release notes

## Artifact
- Release artifact: **AAB** (`./gradlew bundleRelease`). R8 full mode is on, and the mapping file is at `app/build/outputs/mapping/release/mapping.txt`. Upload it to Play Console.
- Signing: upload key from environment variables (`ABRA_KEYSTORE_PATH`, `ABRA_KEYSTORE_PASSWORD`, `ABRA_KEY_ALIAS`, `ABRA_KEY_PASSWORD`). Use Play App Signing.
- targetSdk 37 meets Play's requirement (API 36+ since 31 Aug 2026).
- Native libraries: ML Kit barcode-scanning (bundled) ships native `.so` files. **TODO:** before upload, check 16 KB page-size alignment in the APK Analyzer or with `zipalign -c -P 16`.

## Data safety form (inputs)
| Question | Answer |
|---|---|
| Does the app collect or share user data? | **Collected: Yes** (sent to the customer's own ABRA server, not to the developer). **Shared with third parties: No.** |
| Data types | **Personal info → User IDs** (ABRA username). **App info → Other**: warehouse documents and store card data read from the user's ABRA server. |
| Purpose | App functionality (authentication against the user's ABRA Gen server). |
| Processed ephemerally? | Server data is shown only and not stored on the device (no offline cache in v1). |
| Stored on device | Server URL, username, password (encrypted with Android Keystore / Tink AES-GCM), theme. |
| Encrypted in transit | **No for the DEMO server** (HTTP only, see D-004). **TODO: use HTTPS in production**, then answer "Yes". |
| Can users request deletion? | Yes: sign-out deletes the stored password and session, and uninstalling removes all local data. Account data lives in the customer's ABRA system. |
| Camera | Frames are processed on the device by ML Kit to read barcodes. Nothing is stored or transmitted. |
| Analytics / crash reporting / ads | None. **TODO before production:** if added, update this form and ask for consent before collection (GDPR). |

## Permissions
| Permission | Why |
|---|---|
| `INTERNET` | Communication with the ABRA Gen REST API. |
| `CAMERA` | Scanning EAN barcodes of store cards. Requested only when the user opens the scanner, with a rationale screen. Optional: the camera is declared `required="false"`. |

## Privacy policy
- **TODO:** publish a privacy policy URL. Content:
  - The app connects only to the ABRA server the user enters.
  - Credentials are stored encrypted on the device.
  - Camera frames are processed on the device.
  - No analytics.
  - Contact details.

## Account deletion
- The app does not create accounts. Users are managed in the customer's ABRA Gen system.
- **TODO:** if Play requires an account-deletion path, document "contact your ABRA administrator" on the web page together with the privacy policy.

## Store listing drafts

### English
- **App name:** ABRAStore
- **Short description (≤ 80 chars):** Warehouse receipts and store card lookup for ABRA Gen, with EAN scanning.
- **Full description:**
  ABRAStore brings your ABRA Gen warehouse to an Android phone or rugged terminal.
  - Sign in to your company's ABRA Gen API connection.
  - See receipts waiting to be stocked, with document number, date and supplier.
  - Open a receipt to check the store, article, quantity and product images.
  - Find any store card by name, code or EAN, or scan the barcode with the camera or the terminal's built-in scanner.
  - Check stock per store and packaging units at a glance.
  - English and Czech, light and dark theme, works on phones, tablets and in split-screen.

  Requires access to an ABRA Gen REST API server.

### Čeština
- **Název aplikace:** ABRAStore
- **Krátký popis (≤ 80 znaků):** Příjemky a vyhledávání skladových karet v ABRA Gen se skenováním EAN.
- **Úplný popis:**
  ABRAStore zpřístupní váš sklad v ABRA Gen na telefonu i průmyslovém terminálu.
  - Přihlaste se ke spojení ABRA Gen API vaší firmy.
  - Prohlédněte si příjemky čekající na naskladnění s číslem dokladu, datem a dodavatelem.
  - Otevřete příjemku a zkontrolujte sklad, artikl, množství i obrázky zboží.
  - Najděte skladovou kartu podle názvu, kódu nebo EAN, případně naskenujte čárový kód kamerou nebo čtečkou terminálu.
  - Na první pohled uvidíte zásobu podle skladů i balení.
  - Čeština a angličtina, světlý i tmavý motiv, funguje na telefonech, tabletech i v rozdělené obrazovce.

  Vyžaduje přístup k serveru ABRA Gen REST API.
