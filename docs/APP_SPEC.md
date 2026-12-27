# SaponiLab (`saponi-lab`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #7 of 150 (Wave 1 · Position #7/30)
- **Package ID:** `com.northfield.saponilab`
- **Google Play Title (`<= 30` chars):** `SaponiLab: Soap & Lye Calc`
- **Cluster & Pillar:** `A4` — Artisan Production, Culinary Business, CNC/Shop & Micro-Ag Operations (Pillar A — Field Trade & Solo-Business Estimators/Inspectors)
- **Research Rubric Score:** **93/100**
- **Firebase Blaze Project:** `fleet-02-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `saponi-lab-4km8q`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `saponi-lab`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#saponi-lab`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Precision lye saponification, candle fragrance load & batch COGS without recipe caps.
- **Competitor Gap Verified:** Play Store incumbents (SoapCalc wrappers, CandleMate) cap free local recipes at 3-5 formulas, force monthly subscriptions for basic storage/PDF export, cram dense oil tables onto cluttered single screens, and impose generic wax temperature defaults that clash with real soy/paraffin supplier specs.
- **Primary ASO Keyword:** `soap lye calculator`
- **Secondary ASO Keywords:** `candle fragrance calculator`, `cold process soap recipe`, `lye saponification cost`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Dual-Pane Formulation Ledger & Live Safety Gauge Deck**
- **Design Archetype:** Botanical Apothecary Editorial
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#FAF7F0` · Dark Surface: `#181612`
  - Primary Accent: `#5C7352` · Secondary Accent: `#B86B4B`
- **Typography Pairing:** Fraunces (Display) + Plus Jakarta Sans (Body) + JetBrains Mono (Weights) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive 6-axis Soap Bar Quality & Candle Melt-Pool Radar Canvas with live draggable superfat/fragrance slider handles
- **Native Android Superpower:** Glance Home Screen Widget showing active soap cure-rack countdowns & candle cure dates with Quick Settings Tile to launch a fresh batch timer
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Deterministic dual-mode formulation engine: (1) Cold/Hot-Process Soap calculates exact NaOH/KOH weights from fatty-acid saponification values across 80+ oils with superfat (0-20%), water-as-%-of-oils or lye concentration, dual-lye hybrid blends, and INS/hardness/cleansing/conditioning bar profile scoring; (2) Candle mode computes net wax vs fragrance oil mass by % load (W = T / (1 + f)), multi-vessel scaling, pour-temp reminders per wax family, and unit COGS + wholesale/retail margin pricing.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline unlimited local recipe storage with zero login wall and zero ads
- Full NaOH/KOH saponification, superfat & candle fragrance-load calculator with bar quality radar
- Batch COGS unit-cost breakdown & cure/burn-test countdown tracker
- Plain-text & CSV formula recipe card share for bench printing

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`saponilab_pro_monthly`): `$3.99/mo`
  - Annual Subscription (`saponilab_pro_yearly`): `$24.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`saponilab_pro_lifetime`): `$49.99`
- **Pro Features:**
- Gemini 2.5 Flash IFRA/SDS fragrance sheet & supplier invoice photo-to-JSON importer
- Multi-device cloud backup & studio sync via Google Sign-In & Cloud Firestore
- Branded studio batch sheet & cosmetic/candle INCI label PDF export
- Multi-batch cost comparison matrix, custom wax/oil library & supplier price history
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Multimodal supplier SDS/IFRA fragrance sheet & oil invoice photo parser via Gemini 2.5 Flash returning structured JSON (max skin-safe IFRA load %, flashpoint, cost/g) directly into the batch builder.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`soap_candle_batches`, `custom_oils_waxes`, `cogs_cost_profiles`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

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
- `.maestro/01-soap-lye-formulation.yaml`
- `.maestro/02-candle-fragrance-cogs.yaml`
- `.maestro/03-pro-preview-pdf-export.yaml`
