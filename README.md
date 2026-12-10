# UrbanNest Real Estate

Native Android application for the ICT372 Mobile Computing assessment. Customers register on the device, choose to buy, sell or rent, filter a local catalogue, and review the request before confirming it.

The app is an educational prototype. It demonstrates privacy controls drawn from the Australian Privacy Principles and the GDPR. It does not claim complete legal compliance.

## Open and run

1. Install Android Studio with Android SDK 35 and JDK 17.
2. Open this folder. Android Studio creates `local.properties` with your SDK path.
3. Let Gradle sync, then run the `app` configuration on an emulator or device running Android 8.0 (API 26) or newer.
4. The first screen is the privacy notice. The acknowledgement checkbox is required. Marketing and research consent stay off unless you turn them on.

A debug APK is produced by:

```bat
gradlew.bat assembleDebug
```

The file is written to `app/build/outputs/apk/debug/app-debug.apk`. Install it with:

```bat
adb install -r "app\build\outputs\apk\debug\app-debug.apk"
```

## Stack

- Java only, XML layouts, Material 3 components
- Explicit intents between six activities
- SQLite through `SQLiteOpenHelper`
- AES-GCM encryption with an Android Keystore key
- Minimum SDK 26, compile and target SDK 35

Kotlin, Jetpack Compose, Flutter, React Native and Firebase are not used.

## Package map

| Package | Role |
| --- | --- |
| `activities` | Welcome, profile, category, criteria, listings, summary |
| `adapters` | Property listing cards |
| `models` | Customer, property, request, consent, search filters, in-memory draft |
| `database` | Schema, helper, seed catalogue, repositories |
| `security` | Keystore AES-GCM cipher |
| `utils` | Validation, age, intents, matching, external links |
| `ui` | Completion chart |

## Screens

1. Welcome and privacy consent
2. Customer profile and registration
3. Buy, Sell or Rent
4. Property criteria
5. Matching listings from SQLite
6. Summary, confirmation, data rights and consent management

The toolbar menu and the summary screen open Service NSW, NSW Government, NSW Fair Trading, AUSTRAC and NSW SES in a browser. The summary screen has a floating button that opens an email app with a generic property-enquiry subject. Personal information is not attached.

## Tests

```bat
gradlew.bat test
gradlew.bat assembleDebugAndroidTest
```

`test` runs the JVM unit tests, including Robolectric coverage of the database and the welcome, profile and category screens. `assembleDebugAndroidTest` compiles the instrumentation tests. Running them on a device also requires:

```bat
gradlew.bat connectedDebugAndroidTest
```

See `docs/TESTING.md` for the results from this workspace.

## Documentation

- `docs/SITEMAP.md`
- `docs/DATA_FLOW.md`
- `docs/DATABASE_ERD.md`
- `docs/PRIVACY_CONTROLS.md`
- `docs/TECHNICAL_DECISIONS.md`
- `docs/TESTING.md`

## Demonstration data

Property listings are fictional Australian records seeded into the private database. Customer details entered during a demonstration stay on that device until they are deleted from the summary screen.
