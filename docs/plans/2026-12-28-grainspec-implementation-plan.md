# GrainSpec Bespoke Commercial Implementation Plan

**Goal:** Build and ship **GrainSpec** (`com.northfield.grainspec`) end-to-end as a bespoke commercial Google Play Android app with 100% green cloud CI, 13-locale parity, 3 KVM Maestro E2E flows, and verified signed Play Release AAB.

**Architecture:** Single-flavor Play-first MVVM Compose app (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`) with offline-first Room + DataStore persistence, pure-Kotlin 86-species xylarium & EMC movement/defect engines, custom `Canvas` end-grain simulator, CameraX Macro Loupe + Share Target + Glance Widget, Google Play Billing v8 (`8.0.0`), Gemini 2.5 Flash multimodal AI (`firebase-ai`), and optional multi-tenant Firebase Auth (`grain-spec-6x5bc`) + named Cloud Firestore (`grain-spec`).

**Tech Stack:** Kotlin 2.2.21, Compose BOM 2024.12.01, Material 3, Room 2.6.1, DataStore 1.1.1, CameraX 1.4.2, Glance 1.1.1, Play Billing 8.0.0, Firebase BoM 34.0.0, Robolectric 4.14.1, Spotless (ktlint 1.2.1), Detekt 1.23.8.

**Spec:** `docs/APP_SPEC.md` and `docs/DESIGN_IDENTITY.md`.

## Global Constraints
- Zero starter template copying; zero local Gradle/emulator runs on Windows PC.
- `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, `versionCode = 10000`, `versionName = "1.0.0"`.
- 100% 13-locale parity passing `scripts/validate_i18n.py grain-spec --fix-percent`.
- `Modifier.semantics { testTagsAsResourceId = true }` on root Scaffold + every ModalBottomSheet/AlertDialog root.

---

### Milestone 1 (`feat/bespoke-app` -> PR #1)
- [x] Branch `feat/bespoke-app`, copy Gradle wrapper binaries, bundle `Lora` & `IBM Plex Mono` TTFs.
- [ ] Author Gradle build system, Detekt config, ProGuard/R8 rules, `robolectric.properties`, and `.github/scripts/*`.
- [ ] Build pure-Kotlin domain layer: 86-species Xylarium catalog, Macroscopic Dichotomous Key matcher, EMC & Wood Movement engine, Board-Defect Triage atlas, CSV/JSON/PDF exporters.
- [ ] Build Room database (lumber lots, moisture logs, AI/inspection audits) + DataStore preferences + Play Billing v8 repository + Firebase AI (`gemini-2.5-flash`) & Tenant Auth/Named Firestore sync repositories.
- [ ] Build bespoke Material 3 theme (`Color.kt`, `Type.kt`, `Theme.kt`), `EndGrainMovementCanvas`, CameraX Macro Loupe Reticle + Share Target, Atlas + Species Monograph, Movement Simulator, Shop Log + Defect Triage, Pro Paywall, Settings, Glance Widget, and App Shortcuts.
- [ ] Extract all UI strings to `values/strings.xml`, generate genuine native translations across 12 `values-*` locales, 13 Fastlane locales, `LICENSE`, `README.md`, `PRIVACY_POLICY.md`, and 24 `docs/i18n/*` files; pass `validate_i18n.py`.
- [ ] Add comprehensive JVM unit tests + Robolectric Compose UI tests; push `feat/bespoke-app`, open PR #1, reach 100% green `compile-check` & `release-gate`, and merge to `main`.

### Milestone 2 (`feat/qa-release-e2e` -> PR #2)
- [ ] Branch `feat/qa-release-e2e`, run 1-pass adversarial QA audit (`Model="flash"`), fix any blockers.
- [ ] Author `.maestro/01-offline-species-key-and-movement.yaml`, `.maestro/02-board-defect-triage-log.yaml`, and `.maestro/03-pro-ai-grain-id-and-spec-pdf.yaml`.
- [ ] Push `feat/qa-release-e2e`, open PR #2, verify Stage 1 + Stage 2 (R8 full mode, 16KB alignment, 3 KVM Maestro E2E flows, 0-crash `logcat`) + `release-gate` 100% green, and merge to `main`.
- [ ] Trigger `play-publish.yml` (`mode=build_only`), verify signed Play Release AAB + R8 mapping artifact.
