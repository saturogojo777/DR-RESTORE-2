# DR-RESTORE — Master Plan

Kotlin · Jetpack Compose · Material 3 · Dark default · Mint/Lavender accents
UI labels: English · Handoff/progress notes: Roman Urdu

## Phase 0 — Reference, repository, build-environment audit ✅ DONE

- **Drive design folder** (read-only): `1Mr9iMAcg5jt0Bjna7W9DIvXY3U86hRo1`
  - Read: `START HERE - README.md`, `Layout Specification.md`, `Screen Specifications.json`,
    `Compose Setup.md`, `Compose_UI_Kit.kt` (full design tokens + components).
  - Visually inspected: `00 - Screen Overview.png`, `00 - Design System.png`,
    `00 - Confidence & Source Legend.png`, `00 - User Flow.png`, `02 - Results - 4 Tabs.png`,
    `04 - Empty States - All Lists.png`, `05 - Loading Error and Permission.png`,
    `06 - Preview and Restore States.png`, `03 - Selection and Confirmation.png`
    plus all 13 screen mockups (01–13) and state frames S01–S06 downloaded to
    `google_drive/` in the workspace.
- **Repository**: `https://github.com/saturogojo777/DR-RESTORE-2` (private),
  branch `arena/a7f49ed6-dr-restore-2`, starts from initial commit `54ce5cd`.
- **Build environment**: no local Java/Android SDK; network sandbox only reaches
  github.com / api.github.com / codeload / npm / pypi — Gradle, Maven Central,
  Google Maven, dl.google.com are all blocked locally.
  **Strategy: GitHub Actions CI** (full network on runners) builds the debug APK;
  artifact downloaded with `gh` and uploaded to Drive folder
  **DR-RESTORE - Builds** (`14Wxv2LWMxKVJGd_MiodlA9YkblK7L9hf`) with versioned names.

## Phase 1 — UI-first Compose app (CURRENT)

All 13 sections in exact order, working navigation, source tabs, previews,
multi-select, confirmation dialogs, empty/loading/error states, **Demo data**
labeled clearly. Deliver: project, README, build/test evidence, debug APK via CI.

1. Splash → 2. Onboarding (3 slides) → 3. All files access → 4. Home →
5. Scanning progress → 6. Results (Trash/Hidden/Thumbnail/Cache tabs) →
7. Full-screen preview (zoom/pan, Restore, Share) → 8. Multi-select + Restore
confirmation (count/size/destination) → 9. WhatsApp Notification Access setup →
10. Recovered messages (chat UI + Deleted labels) → 11. SMS / File Analysis
(picker + labeled results) → 12. Settings → 13. List-specific empty states.

Non-negotiable: **Confidence** (intact/partial/thumbnail-only) + **Source**
(trash/hidden/cache/carved for files; notification/backup/imported for messages
and backups) visible with text+icon+color on every recovered item — results,
preview, selection, analysis, restore history. FlowRow wrapping at large fonts.

## Phase 2 — Real permissions & storage access
All-files-access special settings flow, notification access verification,
photo/folder pickers as limited path, resume-time status refresh.

## Phase 3 — Accessible scanning & safe restore
Readable shared-storage scan, collision-safe restore to new destination,
per-item outcomes, cancel safety. Honest limits enforced (no private-app DB,
no secure-folder bypass, no guaranteed raw recovery).

## Phase 4 — WhatsApp observed history + SMS backup import/export
Notification listener limited to WhatsApp package; Deleted = removal heuristic.
SMS = user-selected backup import/export; inbox write requires SMS app role.

## Phase 5 — QA, device testing, release/AAB
Screenshot runs, TalkBack/font-scale/360dp checks, signing config, AAB prep.

## Assumptions (recorded, not asked)
- App package `com.drrestore.app`, minSdk 26, targetSdk 35.
- Existing GitHub repo `DR-RESTORE-2` is the project repo (already provided).
- Demo counts/filenames mirror the mockups and are labeled "Demo data".
- Privacy policy link placeholder until an app-owned HTTPS URL exists.
- Drive design folder never modified; only reads + downloads.
