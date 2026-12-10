# Database ERD

Database file: `urbannest.db`, created by `DatabaseHelper` in the application sandbox. Foreign keys are enabled in `onConfigure`. Version 1 creates the four tables below and seeds `Properties`.

```mermaid
erDiagram
    Customers ||--o{ PropertyRequests : places
    Customers ||--o{ ConsentRecords : records
    Properties ||--o{ PropertyRequests : "may be selected"

    Customers {
        integer customer_id PK
        text full_name
        text phone
        text address
        text email
        text licence_number
        text registration_state
        text date_of_birth
        text registration_date
    }

    Properties {
        integer property_id PK
        text property_name
        text category
        text property_type
        text suburb
        integer price
        integer bedrooms
        integer year_built
        integer area
        text image_resource
        text description
    }

    PropertyRequests {
        integer request_id PK
        integer customer_id FK
        integer property_id FK
        text selected_category
        text property_type
        text suburb
        integer min_price
        integer max_price
        integer bedrooms
        integer year_built
        integer area
        text additional_notes
        text created_at
    }

    ConsentRecords {
        integer consent_id PK
        integer customer_id FK
        integer privacy_acknowledged
        integer marketing_consent
        integer research_consent
        text consent_timestamp
        text privacy_policy_version
    }
```

## Constraints

- `privacy_acknowledged` must be 1. Optional consent columns are 0 or 1.
- Property `category` is `Buy`, `Sell` or `Rent`. Property `property_type` is `House`, `Unit/Apartment` or `Land`.
- `min_price` cannot exceed `max_price`.
- `PropertyRequests.customer_id` and `ConsentRecords.customer_id` reference `Customers` with `ON DELETE CASCADE`.
- `PropertyRequests.property_id` is nullable and uses `ON DELETE RESTRICT` so a catalogue row cannot disappear while a request points at it.
- The delete path also deletes child rows explicitly inside a transaction, so removal does not depend only on the cascade.
- Search indexes cover property category, type and price, plus customer ids on requests and consent.

Sensitive customer columns are ciphertext produced by AES-GCM. Because each value has a random IV, email uniqueness cannot be enforced with a SQL unique index. `CustomerRepository.findByEmail` decrypts stored emails and updates the existing row instead of inserting a second customer.

`PropertySeeder` inserts 34 fictional listings: 12 Buy, 10 Sell and 12 Rent, covering houses, units and land. Sell rows are comparable sale listings. Queries are built with `?` placeholders only.
