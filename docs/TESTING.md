# Testing checklist and results

Commands run in this workspace on 10 December 2026:

```bat
gradlew.bat test
gradlew.bat assembleDebug
gradlew.bat assembleDebugAndroidTest
```

`test` executed the debug and release unit-test suites. Both finished with 26 tests, 0 failures and 0 errors. `assembleDebug` and `assembleDebugAndroidTest` succeeded. `adb devices` showed no connected emulator or phone, so `connectedDebugAndroidTest` was not run. The instrumentation tests are compiled and were not executed on a device.

No screenshots were captured. The activity tests below are Robolectric tests, not a manual pass on a handset.

## Unit tests that passed

| Check | Result |
| --- | --- |
| Privacy acknowledgement blocks Start and shows the required message | Passed. `WorkflowActivityTest.privacyAcknowledgementIsRequired` |
| Start sends consent extras and does not send email, phone or licence fields | Passed. `startPassesConsentExtrasAndNotPersonalFields` |
| Welcome checkboxes survive activity recreation | Passed. `welcomeRestoresAcknowledgementAfterRecreation` |
| Invalid phone and email do not open the next screen | Passed. `invalidProfileDoesNotAdvance` |
| Valid profile stores an encrypted name, registration date `2026-12-10`, research consent, and passes only the customer id | Passed. `validProfileSavesEncryptedCustomerAndPassesOnlyTheId` |
| Age from 15 May 1990 on 10 December 2026 is 36; a birthday the next day is still 35 | Passed. `AgeAndDateTest` |
| Registration date follows the injected system date | Passed. `AgeAndDateTest.registrationDateUsesTheInjectedSystemDate` |
| Customer table SQL has no age column | Passed |
| Category is required, Sell is passed to criteria, and Back finishes the activity | Passed. `categoryIsRequiredAndIsPassedForward`, `backFromCategoryReturnsWithoutStartingAnotherScreen` |
| Website intent is `ACTION_VIEW` for Service NSW. Email intent is `ACTION_SENDTO` with a mailto URI and no body | Passed. `externalLinksUseImplicitIntentsWithoutPersonalData` |
| A missing browser handler shows a Toast and returns false | Passed. `missingExternalAppShowsAMessage` |
| Required text, email, Australian phone, licence length, future date of birth, and minimum price above maximum | Passed. `ValidatorsTest` |
| Catalogue has at least 30 records and all three categories | Passed. 34 seeded records |
| Buy / Bondi / house / 3 bedrooms / $2m–$3m returns Harbour Light House | Passed |
| Unknown suburb returns no properties | Passed |
| Land search ignores bedroom and year filters | Passed |
| Rent match uses a weekly price | Passed |
| SQLite foreign keys are on, seeded search agrees with `PropertyMatcher`, ciphertext does not contain the customer name, update changes the phone, consent withdrawal adds a second row, and deleting the customer removes the request and consent while keeping properties | Passed. `DatabaseRepositoryTest` |

The first run of `privacyAcknowledgementIsRequired` failed because the Snackbar is posted to the main looper and the assertion ran before it was attached. The test now idles the looper. The rerun passed. That was a test timing issue, not an app crash.

## Instrumentation tests

| Check | Result |
| --- | --- |
| Espresso: Start on the welcome screen shows the privacy message | Compiled in `WelcomeInstrumentedTest`. Not executed. No device was attached. |
| On-device Keystore round trip, catalogue search, and cascade delete | Compiled in `DatabaseInstrumentedTest`. Not executed. No device was attached. |

The Keystore behaviour itself is implemented in `CryptoManager`. The JVM tests cover the same repository behaviour with an AES-GCM test cipher because Robolectric cannot use the Android Keystore.

## Not verified on a device

These paths are implemented and covered indirectly by the repository and activity tests above. They were not tapped through on an emulator or phone in this workspace:

- Date picker interaction, state dropdown, and land fields being disabled on screen
- RecyclerView selection highlight and the empty-results button
- Summary chart, edit buttons, view / update / delete, consent withdrawal, and the email button
- Rotation of every screen and a full six-step manual demonstration
- Behaviour when a real browser or email app is absent on a particular phone, beyond the unit test that forces `ActivityNotFoundException`

## Known limitations

- Unsaved text is kept in memory for the current process. After the process is killed, saved SQLite rows remain and unsaved text on a screen that was already closed can be gone.
- Java strings cannot be wiped in place. Deletion drops references and deletes the database rows.
- Registration state and registration date are stored unencrypted. Name, phone, address, email, licence number and date of birth are encrypted.
- Suburb search is a partial, case-insensitive match. Year built means “in or after”. Area means a minimum size.
- Sell listings are the 10 seeded comparable sales, not the Buy catalogue.
- The app does not upload data, and it does not claim full legal compliance.
