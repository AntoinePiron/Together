# Together — Technical Architecture & Implementation Plan

## 1. Product Scope & Design Baseline

**Together** is a native Android application for managing shared apartment life as a couple, built around **5 bottom navigation tabs**:

1. **Home (Dashboard)** — Warm couple header (derived from connected `member1` and `member2` accounts), today's lunch/dinner meals, upcoming synced events, monthly envelope progress bars, idea randomizer teaser, and quick-action FAB (`+ Expense`, `+ Grocery item`, `+ Idea`, `+ Event`).
2. **Meals & Groceries** — 3 segmented sub-tabs:
   - **Groceries**: Real-time, offline-first shopping list grouped by aisle, filterable by store (e.g., supermarket, local market, frozen foods), quick-add, and shortcut to log the receipt in Finance.
   - **Planning**: Weekly **Lunch + Dinner** planner with clickable slots (existing dish picker, free-text meal, inline new dish creation, clear slot) and smart ingredient export to Groceries.
   - **Dishes**: Full CRUD for saved dishes and their key ingredients (name, optional quantity, default aisle).
3. **Calendar** — Shared **Google Calendar** sync with month grid, `All / Together / member1 / member2` filters, agenda view, and event creation.
4. **Idea Box** — Shared activity ideas with **cost tier** (`free`, `< €20`, `€20–50`, `€50+`) and **duration tier** (`< 1h`, `half-day`, `day`, `weekend`), filtered randomizer with **Schedule to Calendar** action, `To do / Done` archive, and Extended FAB for adding ideas.
5. **Finance** — Envelope-based joint budget tracking for a single shared bank account:
   - **Envelopes**: Live balances, transaction feed, quick expense/refund entry, atomic envelope-to-envelope transfers, balance reconciliation adjustment, and 1-click **Month Close**.
   - **Monthly Follow-up**: Computed monthly transfer per member, fixed charges breakdown, funded envelopes, and month-by-month history.
   - **Plan & Prorata**: Versioned salary split plans (e.g. `Plan 1` -> `Plan 2`) preserving past months untouched, fixed/variable/provision items (including 100% single-member items like insurance and multi-month provisions), and one-off shared expenses (`prorata`, `50/50`, or `100%` single member).

> [!NOTE]
> **Public-repo privacy convention:** All documentation, code, and examples avoid personal names, initials, bank/store names, and private spreadsheet references. Household inhabitants are always referred to as `member1` and `member2`, with display names and avatars dynamically derived from the connected accounts.

The visual baseline is the **Warm & Cozy Material 3** theme, supporting both **Light** (*Cream & Sage*) and **Dark** (*Espresso & Moss*) color schemes.

---

## 2. Tech Stack & Android Architecture

- **Language & UI**: Kotlin, Jetpack Compose, Material 3 (`TogetherTheme` + `CompositionLocalProvider(LocalTogetherColors)` for accent roles dynamically bound to the connected `member1` / `member2` accounts and shared household items).
- **Architecture**: Single-activity MVVM + Unidirectional Data Flow (UDF) with Coroutines & `StateFlow`.
- **Navigation**: Phase 0 shell uses a Compose tab state holder (`rememberSaveableStateHolder` + `Crossfade`); type-safe Navigation routes are added as push/detail flows arrive in Phase 1+.
- **Dependency Injection**: Hilt (`@HiltAndroidApp`, `@HiltViewModel`) — added in Phase 1+.
- **Local Preferences**: Jetpack DataStore Preferences (active theme override, active household ID, last selected store/filter) — added in Phase 1+.
- **Build Configuration**: Gradle Kotlin DSL + Version Catalog (`gradle/libs.versions.toml`), `minSdk = 26`, `targetSdk = 36`, `compileSdk = 36`, `jvmToolchain(17)`.
- **Design Tokens**: `RoundedCornerShape(24.dp)` tonal cards with `1.dp` hairline borders, `fontFeatureSettings = "tnum"` on all monetary/date columns, and Material 3 `NavigationBar` with pill indicator.

### Package / Module Structure

Starting as a clean single-module (`:app`) package architecture keeps initial iteration fast while remaining trivial to split into Gradle feature modules later:

```text
app/src/main/kotlin/com/antoinepiron/together/
├── core/
│   ├── designsystem/   # TogetherTheme, Color, Type, Shape, LocalTogetherColors, reusable cards/chips
│   ├── model/          # Domain models (Household, GroceryItem, Dish, MealPlanDay, Idea, BudgetPlan, Envelope, ...)
│   ├── data/           # Repository interfaces & Firebase/Calendar implementations + formatters
│   └── i18n/           # Locale-aware currency/date helpers
├── feature/
│   ├── onboarding/     # Google Sign-In, create/join household via invite code
│   ├── home/           # Dashboard aggregation & Quick Action bottom sheet
│   ├── meals/          # Groceries, Planning (Lunch/Dinner), Dishes CRUD
│   ├── calendar/       # Shared Google Calendar month grid, agenda, event dialog
│   ├── ideas/          # Idea Box list, filters, randomizer, add/edit idea dialog
│   └── finance/        # Envelopes, transfers, month close, reconciliation, monthly view, plans, batch import
├── navigation/         # Type-safe route definitions & 5-tab Scaffold host
└── TogetherApp.kt
```

### High-Level Architecture Diagram

```mermaid
flowchart TD
    UI["Jetpack Compose UI (5 Tabs + Dialogs)"] --> VM["ViewModels (StateFlow + UDF)"]
    VM --> REPO["Repositories (core/data)"]
    REPO --> AUTH["Firebase Auth (Credential Manager)"]
    REPO --> FS["Cloud Firestore (Offline Persistence)"]
    REPO --> GCAL["Google Calendar API (OAuth)"]
    REPO --> DS["DataStore Preferences"]
    FS --> RULES["firestore.rules (memberIds Guard)"]
```

---

## 3. Internationalization (i18n) from Day 1

- **String resources**:
  - `app/src/main/res/values/strings.xml` — English default (all generated strings maintained here first).
  - `app/src/main/res/values-fr/strings.xml` — Complete French translation.
- **Per-app language support (Android 13+)**:
  - `app/src/main/res/xml/locale_config.xml` declaring `en` and `fr`.
  - Registered via `android:localeConfig="@xml/locale_config"` in `AndroidManifest.xml`, wired to `AppCompatDelegate.setApplicationLocales(...)` so users can switch languages inside app settings.
- **Locale-aware formatting**:
  - Currency via `NumberFormat.getCurrencyInstance(locale)` (never hardcoded `"€"` concatenation).
  - Dates & weekday headers via `java.time.format.DateTimeFormatter.ofLocalizedDate(...)` / `DateTimeFormatter.ofPattern(..., locale)`.
  - Zero hardcoded user-facing strings inside Kotlin/Compose files.

---

## 4. Firebase & Multi-Household Data Model

Using a **multi-household** schema from day 1 (`households/{householdId}/...`) adds zero overhead for private couple usage and avoids a migration if the app is opened to other couples later.

### Authentication & Onboarding
- **Firebase Auth** with Google Sign-In via Android **Credential Manager**.
- On first sign-in, a user either:
  - **Creates a household** (generates a unique 6-character invite code and populates default starter envelopes), or
  - **Joins a household** by entering the partner's invite code.

### Firestore Collection Tree

```text
users/{uid}
  displayName, email, photoUrl, activeHouseholdId, preferredLocale, createdAt

households/{householdId}
  name: String                    # e.g. "Our Home"
  memberIds: List<String>         # [member1Uid, member2Uid] — used by firestore.rules
  memberProfiles: Map<uid, { displayName, shortLabel, colorKey }> # derived from connected accounts (member1, member2)
  inviteCode: String
  currencyCode: String            # "EUR"
  sharedCalendarId: String?       # Google Calendar ID for sync
  activeBudgetPlanId: String?
  createdAt: Timestamp

  groceryItems/{itemId}
    name, qty, aisle, store, sourceDishName?, checked, addedByUid, updatedAt

  dishes/{dishId}
    name, tag, ingredients: [{ name, qty, defaultAisle }], updatedAt

  mealPlanDays/{yyyy-MM-dd}
    lunchDishId?, lunchText?, dinnerDishId?, dinnerText?, updatedAt

  ideas/{ideaId}
    title, costTier ("free"|"under20"|"20to50"|"50plus"),
    durationTier ("under1h"|"halfday"|"day"|"weekend"),
    note, authorUid, done, doneAt?, createdAt

  budgetPlans/{planId}
    name, effectiveFromMonth ("yyyy-MM"),
    memberSalariesCents: Map<uid, Long>,
    items: [{
      id, label, kind ("fixed"|"envelope"|"provision"),
      monthlyTotalCents: Long,
      splitMode ("prorata"|"equal"|"single_member"),
      singleMemberUid?: String,
      provisionMonths?: Int,
      envelopeId?: String
    }],
    oneOffExpenses: [{ id, label, amountCents, splitMode, singleMemberUid?, month }]

  envelopes/{envelopeId}
    name, kind ("variable"|"savings"|"provision"),
    balanceCents: Long, monthlyBudgetCents?: Long, targetCents?: Long,
    accentKey, sortOrder

  transactions/{txId}
    date: Timestamp, month ("yyyy-MM"), label,
    envelopeId, amountCents: Long,
    type ("expense"|"income"|"transfer"|"reconcile"|"month_close"),
    transferGroupId?: String, createdByUid, createdAt

  monthlySnapshots/{yyyy-MM}
    planId, expectedTransfersCents: Map<uid, Long>,
    totalExpectedCents: Long,
    fixedItems: [...], fundedEnvelopes: [...],
    closed: Boolean, closedAt?: Timestamp
```

### Monetary & Consistency Guarantees
- **Integer cents (`Long`)** for every amount (`amountCents`, `balanceCents`, `monthlyBudgetCents`) — zero floating-point rounding drift.
- **Offline persistence enabled** in Firestore so groceries work seamlessly in underground supermarkets.
- **Atomic writes (`runTransaction` / `WriteBatch`)**:
  - **Envelope Transfer**: creates paired `-amountCents` / `+amountCents` transactions sharing a `transferGroupId` and updates both `balanceCents` atomically.
  - **1-Click Month Close**: computes positive surpluses on variable envelopes, sweeps them into Savings, creates next-month funding credits for all recurring envelopes/provisions, writes/marks `monthlySnapshots/{yyyy-MM}.closed = true`, all inside a single transaction.
  - **Balance Reconciliation**: computes `delta = realBalanceCents - envelope.balanceCents` and logs a `reconcile` transaction atomically.

### Security Rules (`firestore.rules`)
- Access to every `households/{householdId}/**` document is restricted to authenticated users present in `households/{householdId}.memberIds`.
- Users can only read and write their own `users/{uid}` document.

---

## 5. Google Calendar Sync Strategy

- Store the chosen shared Google Calendar ID in `households/{householdId}.sharedCalendarId`.
- Request OAuth authorization using Google Play Services `Identity.getAuthorizationClient` for scopes:
  - `https://www.googleapis.com/auth/calendar.readonly` (calendar picker)
  - `https://www.googleapis.com/auth/calendar.events` (create/read/edit/delete events)
- Tag events created inside Together with Google Calendar `extendedProperties.private`:
  - `togetherOwner`: `"common"` | `"member1"` | `"member2"` (used for partner color coding & filters).
- Cache fetched monthly windows locally in memory/disk so the Agenda renders instantly offline while refreshing when online.
- Note: **No OAuth client secrets are committed to Git**; Google Cloud Console OAuth Android client IDs are bound to the package name + SHA-1 fingerprint.

---

## 6. Batch Finance Import Strategy (Post-MVP)

Starting from an empty ledger, we will keep an **Import Center** entry point in Finance settings (Phase 4) so historical spreadsheet data can be imported once core dev is complete:

- Supports CSV exports matching the 3 core tabs (`Plan`, `Monthly Follow-up`, `Expense Log`).
- Parses dates (`dd/MM/yyyy`, flagging obvious typos with warnings), locale decimal commas, negative/positive signs, and transfer labels (e.g., `Groceries -> Savings`).
- Shows a **dry-run preview** (row count, detected envelopes, computed ending balances vs. source sheet totals) before committing via chunked Firestore `WriteBatch` (<= 500 writes per batch).

---

## 7. Phased Delivery Plan

| Phase | Deliverable | Verification |
| :--- | :--- | :--- |
| **Phase 0 — Foundation & Shell** | Set up local Android CLI + SDK (and JDK 21 if required by AGP/Gradle), scaffold Android project with `TogetherTheme` (Light & Dark), i18n (`en` + `fr`), and 5-tab Compose shell | `./gradlew assembleDebug` + Compose preview renders |
| **Phase 1 — Firebase & Household** | Firebase project setup (`google-services.json`, gitignored), `firestore.rules`, Google Sign-In, Create/Join Household onboarding | Auth flow + rules check + Firestore read/write |
| **Phase 2 — Meals & Groceries** | Offline-first Groceries list (store filter, aisle groups, check-off), Lunch/Dinner weekly planner, Dish + Ingredients CRUD, smart ingredient export | Unit tests + interactive smoke test on device/emulator |
| **Phase 3 — Idea Box** | Ideas CRUD, cost/duration filters, randomizer, `To do / Done` archive | Unit tests + UI flow check |
| **Phase 4 — Finance** | Versioned prorata plans, Envelopes, atomic transfers, 1-click Month Close, reconciliation, monthly follow-up, batch CSV import | Unit tests on cents/prorata math + Firestore transaction check |
| **Phase 5 — Calendar** | Shared Google Calendar OAuth sync, month grid + partner filters, Idea -> Calendar scheduling | Sync read/write test against shared calendar |
| **Phase 6 — Home Dashboard & Polish** | Live cross-module dashboard aggregation, Quick Action FAB sheet, visual proof screenshots for PRs, optional widgets/FCM later | Full app build + rendered Light/Dark screenshot verification |
