# DR-RESTORE

**A second chance for your data.** — Android data-recovery app UI built with
**Kotlin · Jetpack Compose · Material 3** (dark default, mint/lavender accents).
UI labels are English; handoff notes are in Roman Urdu.

> **Status: Phase 1 — UI-first demo build.**
> All 13 screens, navigation, tabs, previews, selection, dialogs and
> empty/loading/error states are implemented with **clearly labeled demo
> data**. The real recovery engine arrives in Phases 2–4. Nothing in this
> build claims functionality it does not have.

## The 13 sections (exact order)

| # | Section | Where |
|---|---------|-------|
| 1 | Splash | `screens/SplashScreen.kt` |
| 2 | Onboarding — capabilities / limitations / permissions | `screens/OnboardingScreen.kt` |
| 3 | All files access — grant / skip | `screens/StorageAccessScreen.kt` |
| 4 | Home — Photo / SMS / WhatsApp / File Analysis | `screens/HomeScreen.kt` |
| 5 | Scanning progress — live count, bar, cancel | `screens/ScanningScreen.kt` |
| 6 | Results — Trash / Hidden / Thumbnail / Cache tabs | `screens/ResultsScreen.kt` |
| 7 | Full-screen preview — zoom/pan, Restore, Share | `screens/PreviewScreen.kt` |
| 8 | Multi-select + Restore confirmation (count/size/destination) | `screens/ResultsScreen.kt` (selection mode + dialog) |
| 9 | WhatsApp Notification Access setup | `screens/WhatsAppSetupScreen.kt` |
| 10 | Recovered messages — chat UI + Deleted labels | `screens/MessagesScreen.kt`, `ThreadScreen` |
| 11 | SMS / File Analysis — picker + labeled results | `screens/AnalysisScreen.kt` |
| 12 | Settings — permissions, storage, about, privacy | `screens/SettingsScreen.kt` |
| 13 | List-specific empty states | in each list + Settings → Demo data previews |

## The non-negotiable rule — confidence + source

Every recovered item shows **two badges, always together**:

- **Confidence** (usability): `intact` · `partial` · `thumbnail-only`
- **Source** (provenance): files → `trash` · `hidden` · `cache` · `carved`;
  messages → `notification`; selected backups → `backup`; picked files → `imported`

Text + icon + color together, `FlowRow` wrapping at large font scales, visible
in results, preview, selection, analysis and restore history. Message and
backup provenance is truthful — file-source labels are never forced onto
messages (see `ui/components/Components.kt`).

## Honest recovery scope

- ✅ Accessible **shared-storage scanning** and **safe restore** where Android
  permits it (new destination, collision-safe names, originals untouched).
- ❌ No private-app database access, no secure-folder bypass, no guaranteed
  raw-storage recovery on non-rooted devices, no overwritten-file guarantees,
  no general deleted-SMS scan.
- **WhatsApp** = notifications observed *after* access is enabled. The
  `Deleted` label is a notification-removal heuristic — a dismissed
  notification can match too.
- **SMS** = user-selected backup import/export. Writing to the inbox may
  require the Android SMS app role.

## Build & evidence

- **Project location:** `/home/user/DR-RESTORE-2` (branch
  `arena/a7f49ed6-dr-restore-2`)
- **GitHub:** https://github.com/saturogojo777/DR-RESTORE-2 (private)
- **CI:** `.github/workflows/build.yml` — runs
  `51770833171` ✅ 3m26s and `51771504848` ✅ 5m23s (JDK 17, Gradle 8.9,
  `:app:assembleDebug` exit 0). APKs are also published additively on the
  `apk-artifacts` branch (fetchable via git).
- **Phase 3 build:** CI run `51814219530` ✅ (commit `fe0c2bd`, compiled first try).
  APK `DR-RESTORE-debug-v0.1.0+run10-20261225.apk`, SHA-256
  `959739f0b2d5faea70a3280eb577a677982097321ad1c01bf9f7e535ab31abc8`.
  Real scanner and restore are compile-verified; device runs are Phase 5.
- **Phase 2 build:** CI run `51799153242` ✅ (build + publish). APK
  `DR-RESTORE-debug-v0.1.0+run8-20261225.apk`, SHA-256
  `f419f01ebb4fb958204e1d899978209e4cfa6a00b3c872358e90771c180538f4`.
  Phase 2 is compile-verified only; runtime behaviour on a device is not yet tested (Phase 5).
- **APK (Drive, Phase 1):**
  [DR-RESTORE-debug-v0.1.0+run2-20261225.apk](https://drive.google.com/file/d/18O9llTD-DNmbKVxlKnV8vFuDOLVKcbj_/view)
  — 16,976,770 bytes, SHA-256
  `581d04264a64c1934b721aa4be30282dc82dbd64749f5d70115d31a690704c34`
- **Drive folder (versioned artifacts):**
  [DR-RESTORE - Builds](https://drive.google.com/drive/folders/14Wxv2LWMxKVJGd_MiodlA9YkblK7L9hf)
  (APK + SHA256 + build report)
- **Integrity:** ZIP test OK, 117 entries, `AndroidManifest.xml`,
  `classes.dex`, `resources.arsc` present.
- **Local build note:** this sandbox can only reach github.com / npm / pypi —
  Gradle, Maven Central, Google Maven and dl.google.com are blocked, so the
  APK is produced by CI and fetched from `apk-artifacts` (documented
  limitation, not a claim of local build).

### Build commands (any machine with JDK 17)

```bash
./gradlew :app:assembleDebug     # debug APK → app/build/outputs/apk/debug/
./gradlew :app:testDebugUnitTest # unit tests
```

## Demo vs real

| Label | Meaning |
|-------|---------|
| **Demo data** | Sample filenames/counts/threads rendered from `data/DemoData.kt` |
| **Simulated** | Scanning ticker, storage-grant round trip, restore action → snackbar |
| **Real (Phase 1)** | Navigation, tabs, selection math, dialogs, empty/error previews, zoom/pan |
| **Ships in Phases 2–4** | Real permissions, scanner, restore, notification listener, SMS import |

Settings → **DEMO DATA** toggles: *Preview empty lists* (section 13 states)
and *Preview error state* (S02).

## Design reference

Built from the read-only Drive package
[`DR-RESTORE - UI Screens`](https://drive.google.com/drive/folders/1Mr9iMAcg5jt0Bjna7W9DIvXY3U86hRo1)
(README, UI Specification, layout boards, mockups, state frames — visually
inspected). Design tokens live in `ui/theme/Theme.kt` and the shared badge
kit in `ui/components/Components.kt`.

## Phases

- **Phase 0** ✅ reference / repo / build-environment audit
- **Phase 1** ✅ UI-first app — this repository
- **Phase 2** real permissions & storage access
- **Phase 3** accessible scanning & safe restore
- **Phase 4** WhatsApp observed history + SMS backup import/export
- **Phase 5** QA, device testing, release/AAB
