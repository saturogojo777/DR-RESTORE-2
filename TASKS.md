# DR-RESTORE — Task List (visible)

Legend: [x] done · [~] in progress · [ ] pending

## Phase 0 — Audit ✅
- [x] Inspect Drive design folder (read-only): README, Layout Spec, Screen Specs, Compose UI Kit
- [x] Visually inspect 00 overview / design system / badge legend + all 13 screen mockups + state frames (S01–S06)
- [x] Audit repo (branch arena/a7f49ed6-dr-restore-2, private GitHub repo exists)
- [x] Audit build environment → local build impossible (network sandbox); adopt GitHub Actions CI strategy
- [x] Create Drive folder "DR-RESTORE - Builds" (id 14Wxv2LWMxKVJGd_MiodlA9YkblK7L9hf)

## Phase 1 — UI-first Compose app ✅ DONE (2026-12-25)
- [x] PLAN.md + this task list
- [x] Gradle project scaffold (wrapper jar fetched via api.github.com)
- [x] Theme: M3 dark + mint/lavender tokens from design system
- [x] Shared components: Confidence+Source badges (FlowRow), item cards, empty/loading/error states, selection bar
- [x] Demo data models + clearly-labeled demo dataset
- [x] Navigation graph with all 13 sections in exact order + bottom nav (Home/Recovered/Settings)
- [x] 01 Splash
- [x] 02 Onboarding — 3 slides (capabilities / limitations / permissions)
- [x] 03 All files access — grant/skip (simulated round trip: denied → granted)
- [x] 04 Home — Photo/SMS/WhatsApp/File Analysis cards + recently recovered
- [x] 05 Scanning progress — live count, bar, cancel (simulated ticker)
- [x] 06 Results — Trash/Hidden/Thumbnail/Cache tabs
- [x] 07 Full-screen preview — zoom/pan, Restore, Share
- [x] 08 Multi-select + Restore confirmation (count/size/destination)
- [x] 09 WhatsApp Notification Access setup
- [x] 10 Recovered messages — chat UI + Deleted labels
- [x] 11 SMS / File Analysis — picker + labeled results
- [x] 12 Settings — permissions, storage, about, privacy
- [x] 13 List-specific empty states (toggle preview in Settings → Demo data)
- [x] README with honest scope, features, evidence, limitations
- [x] GitHub Actions workflow → debug APK build evidence
- [x] Push branch, run CI (runs 51770833171 ✅ 3m26s, 51771504848 ✅ 5m23s)
- [x] Upload APK + SHA256 + build report to Drive "DR-RESTORE - Builds" (versioned, no overwrites)
- [ ] Emulator screenshots vs mockups (deferred to Phase 5 — no local SDK/emulator)

## Phase 2 — Permissions & storage [ ]
- [ ] All-files-access settings flow + Environment.isExternalStorageManager() status on resume
- [ ] Photo/folder picker limited path
- [ ] Notification access verification (enabled component check)

## Phase 3 — Scanning & restore [ ]
- [ ] Readable shared-storage scanner with progress + cancel
- [ ] Safe restore: new destination, collision-safe names, per-item outcomes
- [ ] Restore history persistence

## Phase 4 — WhatsApp + SMS [ ]
- [ ] Notification listener (WhatsApp package only) → local history
- [ ] Deleted = removal heuristic (dismissed may match) — truthful copy
- [ ] SMS backup import/export; inbox write gated on SMS app role

## Phase 5 — QA / release [ ]
- [ ] Emulator screenshots vs mockups
- [ ] TalkBack, font scale 200%, 360 dp checks
- [ ] Signing + AAB preparation
