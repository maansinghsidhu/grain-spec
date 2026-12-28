# GrainSpec (`grain-spec`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #75 of 150 (Wave 3 · Position #15/30)
- **Package ID:** `com.northfield.grainspec`
- **Google Play Title (`<= 30` chars):** `GrainSpec: Wood Species ID`
- **Cluster & Pillar:** `B3` — Home Defect, Mechanical, Agronomy, Weld & Surface AI Visual Troubleshooters (Pillar B — Multimodal AI Scanner, Vision, Audio & Document Studios)
- **Research Rubric Score:** **89/100**
- **Firebase Blaze Project:** `fleet-04-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `grain-spec-6x5bc`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `grain-spec`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#grain-spec`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Identify hardwood end-grain, board defects, Janka hardness, and moisture movement offline.
- **Competitor Gap Verified:** Existing Play wood-ID apps either mandate $100+ external 24x clip-on macro lenses (Xylorix) or place banner ads and scan-credit paywalls over shallow ML guesses without Janka hardness, seasonal EMC wood-movement math, or milling-defect guidance.
- **Primary ASO Keyword:** `wood species identifier`
- **Secondary ASO Keywords:** `lumber defect guide`, `janka hardness chart`, `end grain wood id`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Macro Loupe & Taxonomy Atlas**
- **Design Archetype:** Fine Woodworking Bench & Botanical Xylarium
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#FAF5EE` · Dark Surface: `#19130F`
  - Primary Accent: `#8C4A27` · Secondary Accent: `#2E6F5E`
- **Typography Pairing:** Lora (Species Monograph Titles) + IBM Plex Mono (Janka lbf, SG & Shrinkage %) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive End-Grain Pore & Seasonal Movement Simulator (toggle ring-porous/diffuse-porous anatomy and scrub EMC% slider to preview tangential/radial board expansion in mm)
- **Native Android Superpower:** CameraX Torch-Assisted Macro Loupe Reticle (10x Digital Zoom + mm Scale Bar) & Share Target ('Inspect Lumber Photo')
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
Offline xylarium database of 85+ domestic and exotic woods with macroscopic end-grain/face-grain key (ring-porous vs. diffuse-porous, tyloses, medullary ray width, silica/sensitizer flags), Janka hardness, tangential/radial shrinkage % moisture-movement calculator, and board-defect triage (end-check, wane, windshake, case-hardening, powderpost exit holes).

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 85+ species offline hardwood & exotic lumber xylarium with macroscopic pore/ray dichotomous key and zero ads
- Interactive Equilibrium Moisture Content (EMC%) seasonal wood-movement & Janka/density comparator calculator
- Board-defect visual triage atlas covering checking, cup/bow, case-hardening, and insect damage
- Single-shop lumber lot log with plain-text & CSV species spec export and zero login requirement

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`grainspec_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`grainspec_pro_yearly`): `$29.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`grainspec_pro_lifetime`): `$59.99`
- **Pro Features:**
- Gemini 2.5 Flash multimodal end-grain & face-grain photo identification with botanical lookalike comparison and dust-toxicity warnings
- Multi-device workshop backup & sync via Firebase Auth (Google Sign-In) and Cloud Firestore
- Client-ready Timber Specification & Defect Audit PDF sheet with Janka, shrinkage allowance, and finish notes
- Unlimited lumber-lot moisture tracking with custom kiln/acclimation history and side-by-side species comparison matrix
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Gemini 2.5 Flash multimodal end-grain & face-grain photo analyzer identifying candidate lumber species, sensitizer/toxicity alerts, and milling defect severity.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`users/{uid}/lumber_lots`, `users/{uid}/species_notes`, `users/{uid}/defect_audits`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `android-release-aso`
- `marketplace-review-checklists`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-offline-species-key-and-movement.yaml`
- `.maestro/02-board-defect-triage-log.yaml`
- `.maestro/03-pro-ai-grain-id-and-spec-pdf.yaml`
