# Technical decisions

## Project shape

The workspace was empty, so this is a new Android Studio Java project. Gradle 8.10.2 and Android Gradle Plugin 8.7.3 target SDK 35 and remain compatible with API 26. View binding is generated from the XML layouts. There is no Compose and no Kotlin source.

## Navigation

The wizard keeps the normal back stack. Next starts the following activity and leaves the current one alive, which preserves typed text when the user presses Back. Edit from the summary starts the same activity with `edit_mode` and finishes after a successful save. Welcome uses `CLEAR_TOP | SINGLE_TOP` when opening Profile, and Listings uses the same flags when opening Summary, so those two screens are not duplicated.

Unfinished text is also copied into `FormDraft` in `onPause`. That covers the case where the current activity is finished and later created again in the same process. If Android kills the process, intent extras and SQLite rows are restored; unsaved text on a screen the user already closed can be lost.

## Filtering

- Suburb matching is case-insensitive and allows a partial name, with `%` and `_` escaped.
- Minimum and maximum price are inclusive. Rent amounts are weekly. Buy and Sell amounts are the total price in AUD.
- Bedrooms match exactly when 1, 2 or 3 is chosen. Any skips that filter.
- Year built, when entered, means the property was built in that year or later.
- Area, when entered, is a minimum size in square metres.
- Land disables bedrooms and year built, and those filters are not applied.
- Changing category or filters clears the selected property when it no longer matches. Changing only the notes does not.

No minimum age is enforced. The licence type is not specified, so the licence field only checks that 4 to 20 letters, numbers, spaces or hyphens were entered.

## Encryption and tests

`CryptoManager` is the production cipher. Unit tests cannot use the Android Keystore under Robolectric, so `UrbanNestApp.setCipherForTests` installs `TestAesGcmCipher`, which is still AES-GCM with a random in-memory key. Production code does not call that setter. The instrumentation test constructs `CryptoManager` directly. It was compiled here and was not executed, because no emulator or device was attached.

## Confirmation without a schema change

The required `PropertyRequests` columns do not include a confirmed flag. The summary stores the confirmed request id in private preferences. Editing that request clears the flag so the customer confirms again. The preference file is covered by the backup exclusion.

## Images

Listing and hero photographs were generated for this project and bundled as JPEG files in `res/drawable-nodpi`. Similar properties share a photograph. The launcher icon is a vector adaptive icon. Nothing is loaded from the network.

## Catalogue size

Thirty-four fictional properties are inserted when the database is created. Searches stay on the main thread because the indexed catalogue is small. A larger catalogue would need a background query.

## Build environment used here

- JDK 17.0.17
- Android SDK platforms 35 and 36, build-tools 35.0.0
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
- Android test APK: `app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk`
