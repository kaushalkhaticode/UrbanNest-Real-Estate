# Privacy controls

UrbanNest is an educational prototype. The controls below show privacy-by-design ideas aligned with the Australian Privacy Principles and the GDPR. They are not a legal opinion and they are not a claim of complete compliance.

| Principle | How the prototype demonstrates it |
| --- | --- |
| Transparency | Screen 1 states what is collected, where it is stored, how it is used, and the service, research, business-partner, government-reporting and advertising purposes that a production notice would cover. The notice version is `1.0`. |
| Consent | The privacy acknowledgement is required. Marketing and research checkboxes are separate and start unchecked. Continuing is blocked, with a Snackbar, until the acknowledgement is checked. |
| Consent records | Each save inserts a `ConsentRecords` row with the choices, an ISO-8601 timestamp and the notice version. Withdrawal inserts a new row with optional consent off. Earlier rows remain as history. The required acknowledgement is not turned off from the consent dialog. |
| Data minimisation | Age is calculated for display and is not a database column. Intents carry ids, category, filters and consent flags rather than the profile. The email intent has a generic subject and no message body. |
| Purpose limitation | Stored data is used to run the request, show the summary, and support access, correction and deletion. The app has no code that uploads the profile. |
| Access | View my data loads the current customer, consent and request from SQLite and shows the decrypted values on screen. |
| Correction | Update my data and the section Edit buttons reopen the relevant screen. Saving writes the corrected row and the summary reloads. |
| Deletion | Delete my data asks for confirmation, then removes the customer, consent rows and requests, clears the in-memory draft and confirmation flag, and returns to a fresh welcome screen. |
| Storage limitation on the device | The database is the normal app-private SQLite file. `allowBackup` is false, and backup / device-transfer rules exclude the database, shared preferences and files. |
| Security of personal information | Name, phone, address, email, licence number and date of birth are encrypted with AES-GCM. The key is generated in the Android Keystore and is not exported. Queries use bound parameters. Internal activities are not exported. Log messages record the exception type only. |
| Collection limitation | The manifest requests no runtime permissions and does not declare `INTERNET`. |
| Accountability in this prototype | `docs/TECHNICAL_DECISIONS.md` records what was and was not implemented. |

Optional consent can be withdrawn without deleting the profile. Deleting the profile is the way to remove the stored acknowledgement and the rest of the customer record.

Registration state and registration date are not encrypted. They are low-sensitivity operational values. The identifying fields listed above are encrypted.

A production service would still need a published privacy policy, a lawful basis for each disclosure, retention rules, and a way to honour access requests if data left the device. This app does not do those things, and the welcome text says so.
