# HearthCycle (`hearth-cycle`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #88 of 150 (Wave 3 · Position #28/30)
- **Package ID:** `com.northfield.hearthcycle`
- **Google Play Title (`<= 30` chars):** `HearthCycle: Home Maintenance`
- **Cluster & Pillar:** `C4` — Personal Wealth Modeling, Tax/Freelance Ops, Home Lifecycle & Travel Planning (Pillar C — High-Habit Prosumer, Study, Mastery & Creator Workbenches)
- **Research Rubric Score:** **94/100**
- **Firebase Blaze Project:** `fleet-04-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `hearth-cycle-3o7zw`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `hearth-cycle`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hearth-cycle`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Seasonal home maintenance, HVAC/anode lifespan timers & appliance serial binder
- **Competitor Gap Verified:** Home maintenance apps (HomeZada, Residely, Oply) gate basic appliance/manual storage behind $30-$100+/yr subscriptions, force tedious manual model/serial entry, and Centriq's sudden shutdown left homeowners with lost maintenance logs. HearthCycle is local-first with full CSV/PDF portability and CameraX nameplate OCR.
- **Primary ASO Keyword:** `home maintenance schedule app`
- **Secondary ASO Keywords:** `hvac filter reminder tracker`, `appliance serial number log`, `seasonal home checklist`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Seasonal Dial & System-Zone Kanban with CameraX Nameplate Spec Sheet**
- **Design Archetype:** Craftsman Homeowner Almanac — warm terracotta & cedar sage palette with tactile seasonal cards and clear component gauges
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#FAF7F2` · Dark Surface: `#171412`
  - Primary Accent: `#C2410C` · Secondary Accent: `#2D6A4F`
- **Typography Pairing:** Bitter (Almanac Headings) + Manrope (UI) + JetBrains Mono (Model/Filter Specs) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Radial Seasonal Home-Care Wheel paired with Component Remaining-Useful-Life Progress Bars (HVAC, Anode Rod, Roof)
- **Native Android Superpower:** Notification Action Buttons ("Mark Done" / "Snooze 7d") + Glance Next-3-Tasks Home Widget
- **Permissions Policy:** `android.permission.CAMERA`, `android.permission.POST_NOTIFICATIONS`

## 3. Core Pure-Kotlin Domain Engine
Preventive home lifecycle scheduler tracking seasonal tasks, consumable specs (e.g., MERV filter dimensions, anode rod size), and equipment remaining-useful-life curves (HVAC, water heater, roof, sump pump) with offline local notifications and zero cloud dependency.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline single-home seasonal maintenance checklist & consumable spec binder with zero ads
- HVAC filter, water heater anode-rod & major-appliance remaining-lifespan gauges
- Actionable local reminders with exact filter/part sizes in notification body
- Full maintenance history & appliance serial CSV backup export

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`hearthcycle_pro_monthly`): `$3.99/mo`
  - Annual Subscription (`hearthcycle_pro_yearly`): `$27.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`hearthcycle_pro_lifetime`): `$54.99`
- **Pro Features:**
- Gemini 2.5 Flash CameraX appliance rating-plate & filter label OCR extractor
- Multi-property & household-member sync via Firebase Auth & Cloud Firestore
- Buyer/Resale-Ready Branded PDF Home Service & System Dossier export
- Multi-property CapEx replacement-forecast timeline & cost ledger
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Gemini 2.5 Flash Appliance Rating-Plate & Filter Label Scanner: reads furnace, water heater, or breaker panel stickers via CameraX into structured make, model, serial number, manufacture date, and replacement part dimensions.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`properties`, `home_systems`, `maintenance_tasks`, `service_events`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `android-release-aso`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-seasonal-task-checklist.yaml`
- `.maestro/02-hvac-lifespan-timer.yaml`
- `.maestro/03-appliance-binder-export.yaml`
