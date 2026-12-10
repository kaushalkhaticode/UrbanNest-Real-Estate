# Application sitemap

UrbanNest is a single-task wizard. Forward navigation uses an explicit `Intent`. The Back button finishes the current activity and returns to the activity still on the stack. Edit actions opened from the summary finish back to the summary, which reloads from SQLite in `onResume`.

```mermaid
flowchart TD
    welcome[1 Welcome and privacy]
    profile[2 Customer profile]
    category[3 Category]
    criteria[4 Property criteria]
    listings[5 Property listings]
    summary[6 Summary and review]
    browser[Browser]
    email[Email app]

    welcome -->|Start after acknowledgement| profile
    profile -->|Next| category
    category -->|Next| criteria
    criteria -->|Next| listings
    listings -->|Next| summary
    profile -->|Back| welcome
    category -->|Back| profile
    criteria -->|Back| category
    listings -->|Back or Modify filters| criteria
    summary -->|Back| listings
    summary -->|Edit profile or Update my data| profile
    summary -->|Edit category| category
    summary -->|Edit criteria| criteria
    summary -->|Edit property| listings
    summary -->|Start new request| category
    summary -->|Delete my data| welcome
    welcome -->|Resources menu| browser
    summary -->|Official resource buttons| browser
    summary -->|Email button| email
```

Dialogs on the summary screen, rather than extra activities, cover viewing stored data, managing privacy consent, withdrawing optional consent, confirming deletion and starting a new request. That keeps the assessment flow to the six required screens.

The resources menu is on every screen and opens:

- https://www.service.nsw.gov.au/
- https://www.nsw.gov.au/
- https://www.nsw.gov.au/departments-and-agencies/fair-trading
- https://www.austrac.gov.au/
- https://www.ses.nsw.gov.au/

Only `WelcomeActivity` is exported. The other five activities are `android:exported="false"` and have no intent filters.
