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

## Phase 2 — Real permissions & storage access
- [x] Manifest: READ_EXTERNAL_STORAGE (≤32), READ_MEDIA_IMAGES/VIDEO (33+), MANAGE_EXTERNAL_STORAGE
- [x] AccessStatus: real checks — Environment.isExternalStorageManager (11+), media runtime grants, notification-listener enabled (own package only)
- [x] Settings intents: MANAGE_APP_ALL_FILES_ACCESS_PERMISSION (11+) with app-details fallback; notification listener settings
- [x] Live refresh on ON_RESUME (rememberAccessSnapshot) — returning from Settings updates UI
- [x] Runtime media permission request (RequestMultiplePermissions), denied state handled
- [x] Limited path: photo picker (PickVisualMedia multi) + folder picker (OpenDocumentTree, persistable grant, persisted)
- [x] Home banner, Settings permission rows, WhatsApp setup button now use real status (DemoState.storageAccessLevel removed)
- [x] CI build green for Phase 2 commit — run 51799153242 (build + publish SUCCESS, commit cc5e0da)
- [x] Phase 2 APK + SHA-256 + build report uploaded to Drive "DR-RESTORE - Builds" (versioned, no overwrites)
- [ ] Device verification (emulator) — deferred to Phase 5; not yet run
- [ ] Known gap: notification listener service is Phase 4; notification access shows "Not enabled" until then
- [ ] Known gap: Android 14+ partial photo selection (READ_MEDIA_VISUAL_USER_SELECTED) reports as not granted; picker path covers it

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

## Phase 3 — Accessible scanning & safe restore (code written; CI verification pending)
- [x] ScanEngine: breadth-first walk of shared storage (needs All files access); skips Android/data and Android/obb; symlinks not followed; limits 300k files / 30k dirs with honest "limit reached" flag
- [x] Classification: trash (trash folders, .trashed-*), hidden (dot files/folders), cache (cache folders), thumbnail-only (thumbnail folders). Carved source is NOT implemented.
- [x] Confidence: intact (bytes readable), partial (zero bytes), thumbnail-only (thumbnail file)
- [x] Live progress (StateFlow): candidates, photos, unreadable count, current path, honest dir-based fraction
- [x] Cancel safety: cancelling the Scanning screen cancels the coroutine; nothing is committed
- [x] ScanStore: latest real scan drives Results tabs, counts and the title; demo data remains only when no real scan exists (labeled)
- [x] Restorer: copies to Download/DR-RESTORE, collision-safe names (name (1).ext), .part file + byte-count check before rename, deletes .part on failure/cancel, never overwrites or moves the original
- [x] Restore needs All files access; demo items are refused with an explicit message
- [x] Results restore confirm and Preview Restore both call the real Restorer
- [ ] CI build green for Phase 3 commit
- [ ] Device verification (scan on a real phone, restore, cancel) — Phase 5
- [ ] Gap: per-item outcome list is summarized as counts only; restore history (Settings) still shows demo entries
- [ ] Gap: picked folders (Phase 2 SAF grants) are not scanned yet; scanning uses the filesystem root
- [ ] Gap: MediaStore-only (photo/video) scanning under the media-only permission is not implemented; scan requires All files access
- [ ] Gap: pre-Android 11 restore needs the legacy write permission; the runtime request is part of the media group, device not tested

## Phase 4 — WhatsApp observed history + SMS backup import/export (code written; CI verification pending)
- [x] WhatsAppListener (NotificationListenerService): ignores every package except com.whatsapp and com.whatsapp.w4b; skips group summaries and "Checking for new messages"
- [x] Deleted heuristic: only a user dismissal (REASON_CANCEL) marks a message "removed from notifications"; reading a chat does not
- [x] ObservedStore: app-private JSON, capped at 500, dedupes by key and by repost within 2 s, Partial confidence for removed items
- [x] Messages + Thread screens use real observed data when the listener is on or data exists; demo otherwise (labeled)
- [x] WhatsApp setup and Home show real listener status; button label changes after access is enabled
- [x] SMS: user-selected XML backup import (SMS Backup & Restore layout), 25 MB and 50k message limits, skipped-row count
- [x] SMS: export of the imported messages to a file the user chooses (never reads the inbox)
- [x] Analysis SMS section shows the imported file; demo only when nothing was imported
- [x] CI build green for Phase 4 commit (run 51815310408 on c41d94a; APK publish run12 on apk-artifacts 2824bed)
- [ ] Device verification: enable notification access, send a WhatsApp message, dismiss it — Phase 5
- [ ] Gap: no in-app control to clear observed messages yet
- [ ] Gap: CSV and JSON backup import not implemented (XML only, stated in the UI)
- [ ] Gap: SMS inbox read/write NOT implemented; writing needs the default SMS app role, which is not requested
- [ ] Gap: file analysis (carved) is still demo data

## Pro upgrade (after comparison with open-source recovery apps)
- [x] MediaStore system trash (Android 11+), deduped with folder walk (see docs/SECTION_COMPARISON.md)
- [x] Magic-byte signature: detected type, name/contents mismatch, end-marker truncation heuristic
- [x] Restore: free-space preflight, SHA-256 per restored file, mtime restored, partial history on cancel
- [x] Persisted restore history (replaces demo rows in Settings when real restores exist)
- [x] CSV manifest per restore run in Download/DR-RESTORE/
- [ ] Gap: Home recent restore still demo; file analysis (section 11) still demo
- [ ] Gap: orphan-thumbnail detection, duplicate finder, SAF-picked folder scan
- [ ] Gap: none of the above verified on a device (Phase 5)

## Round 3 — Play edition
- [x] Flavors: sideload (full) and play (no MANAGE_EXTERNAL_STORAGE via manifest overlay)
- [x] Play scan: MediaStore trash only, no folder walk
- [x] Play restore: MediaStore Downloads, read-back verify, delete row on failure
- [x] CI compiles both flavors; publishes sideload APK
- [ ] Gap: Play-edition behaviour on device (trash visibility, MediaStore restore, free space)
- [ ] Gap: Play APK not published or verified; Onboarding still lists All files access
