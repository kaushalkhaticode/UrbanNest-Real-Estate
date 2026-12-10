# Data flow

Personal profile fields are written to SQLite and read back by customer id. Later screens do not put the name, phone, address, email, licence number or date of birth into intent extras.

```mermaid
flowchart LR
    welcome[WelcomeActivity]
    profile[ProfileActivity]
    category[CategoryActivity]
    criteria[CriteriaActivity]
    listings[ListingsActivity]
    summary[SummaryActivity]
    draft[In-memory FormDraft]
    db[(Private SQLite)]
    keystore[Android Keystore]

    welcome -->|consent flags, timestamp, policy version, customer id| profile
    profile -->|customer id and request id| category
    category -->|customer id, request id, category| criteria
    criteria -->|ids plus property filters| listings
    listings -->|customer id, request id, property id, filters| summary
    welcome <-->|unfinished checkboxes| draft
    profile <-->|unfinished form text| draft
    category <-->|selected category| draft
    criteria <-->|unfinished filters| draft
    profile -->|encrypt then insert or update| db
    profile -->|consent row| db
    criteria -->|insert or update request| db
    listings -->|store selected property id| db
    listings -->|read matching properties| db
    summary -->|read customer, consent, request, property| db
    keystore -->|AES-GCM key never leaves the keystore| profile
```

## What each intent carries

| From | To | Extras |
| --- | --- | --- |
| Welcome | Profile | Privacy acknowledgement, optional consent flags, consent timestamp, policy version, and any existing customer or request id |
| Profile | Category | `customer_id`, `request_id` |
| Category | Criteria | `customer_id`, `request_id`, `selected_category` |
| Criteria | Listings | Those ids, `property_id` when one is still valid, and the filter extras |
| Listings | Summary | `customer_id`, `request_id`, `property_id`, and the same filters |
| Summary edit | Matching screen | The same ids plus `edit_mode=true` |

Activities read these values with `getIntent().getExtras()`. `FLAG_ACTIVITY_CLEAR_TOP` and `FLAG_ACTIVITY_SINGLE_TOP` are used when Welcome reopens Profile and when Listings opens Summary, so those screens are not stacked twice. `onNewIntent` replaces the current extras before the screen reloads.

## What is stored

- **Customers:** encrypted name, phone, address, email, licence number and date of birth. Registration state and registration date are stored as operational values.
- **ConsentRecords:** a new row each time consent is saved, so withdrawal does not erase the earlier choice. The summary shows the latest row.
- **PropertyRequests:** the selected category, filters, notes and chosen property. `property_id` is null until a listing is selected, and it is cleared when the property no longer matches changed filters.
- **Properties:** the seeded fictional catalogue. Deleting a customer does not delete the catalogue.
- **Confirmation:** only the confirmed request id, in a private preferences file. It is cleared when that request changes or the customer is deleted.

Age is calculated with `Period.between` when a screen needs it. There is no age column.

## Deletion

Delete my data runs one transaction that removes consent rows, property requests and the customer row. The in-memory draft and confirmation flag are cleared, the summary text is emptied, and Welcome is started with `FLAG_ACTIVITY_CLEAR_TASK`. Java `String` values cannot be overwritten in place; the app drops its references to them.
