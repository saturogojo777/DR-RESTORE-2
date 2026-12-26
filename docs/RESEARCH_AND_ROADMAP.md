# Research, audit and roadmap (pro level)

Date: 2026-12-25. Scope stays the same: non-root recovery of files that still
exist on shared storage. No raw-block or deleted-flash recovery.

## 1. Research (sources)

**MediaStore trash (Android 11+).** MediaStore hides trashed rows by default.
`QUERY_ARG_MATCH_TRASHED = MATCH_ONLY` returns only them. The trash is kept
about 30 days, and `DATE_EXPIRES` gives the expiry. Sources:
- https://developer.android.com/reference/android/provider/MediaStore
- https://www.xda-developers.com/android-11-hidden-recycle-bin-trashed-photos-videos/

**Google Play policy for `MANAGE_EXTERNAL_STORAGE` (All files access).**
Permitted uses are file managers, backup and restore, anti-virus, document
management, on-device search, encryption and device migration. The permission
must be the app's core function and must be declared in the Play Console.
Media-file access and manual file-selection use cases are NOT permitted. The
Play Console recommends SAF or MediaStore first. Sources:
- https://developer.android.com/training/data-storage/manage-all-files
- https://support.google.com/googleplay/android-developer/answer/16558241?hl=en-GB
- https://support.google.com/googleplay/android-developer/answer/10467955?hl=en

**Forensic handling (secondary summaries, read NIST primary before relying on them).**
- Hash at acquisition with SHA-256, then re-hash and compare later ("two-hash" protocol).
- A hash match proves consistency, not provenance. Chain of custody is a separate record.
- Write blocking is required for physical media. It is not required for our file copies.
- Sources used: NIST SP 800-86 as summarized at
  https://legalclarity.org/write-blockers-preserving-digital-evidence-in-forensics/ and
  https://www.custodytrack.io/blog/chain-of-custody-best-practices-law-enforcement

**Open-source comparators.** See docs/SECTION_COMPARISON.md. Code read: rescata
(MediaStore trash, all-ID check), android-file-recovery (free-space preflight,
`.part` plus rename, mtime). Partial read: Mo3ta integrity analyzer.

## 2. Audit of what we had (before this round)

| Area | Finding | Severity |
|---|---|---|
| Tests | 0 unit tests, although junit was declared | High |
| CI | Build only. No test step, no lint. | High |
| Restore | Hash was computed while reading the source, but the destination was never re-read | High (integrity claim was unproven) |
| Play policy | `MANAGE_EXTERNAL_STORAGE` is in the only build, which is sideload-only | High for Play release |
| Strings | UI text is hardcoded in Kotlin (strings.xml has 2 entries) | Medium (localization blocker) |
| Accessibility | 54 `contentDescription = null` and 20 explicit labels. Not reviewed per icon. | Medium |
| Lists | Only 2 `LazyColumn` uses. Results may need paging for 100k+ items. | Medium |
| Scan | Runs in the foreground screen only. Leaving the screen cancels it. | Medium |

## 3. Done in this round

- Read-back verification: after rename, the destination is re-hashed and compared with the copy-time SHA-256. A mismatch deletes only our own copy. The result is stored as `verified`.
- Manifest CSV gets a `verified` column.
- Unit tests (JVM): `FileSignatureTest` (9 cases: JPEG ok/truncated, PNG mismatch, non-media extension, unknown bytes, tiny file, HEIC, MP4, ZIP) and `RestorerTest` (SHA-256 NIST vector, collision naming).
- CI runs `:app:testDebugUnitTest` before `:app:assembleDebug`, and both logs go to build.log for annotations.

## 4. Next (ordered by impact)

1. **Store-safe Play flavor.** Build a `play` flavor without `MANAGE_EXTERNAL_STORAGE`. It uses MediaStore trash, SAF folder picks and `MediaStore` reads only. The sideload flavor keeps full scan. This avoids the policy block for the Play track.
2. **Compose UI tests and screenshot tests** for the 13 sections, including font scale 200% and TalkBack labels.
3. **Accessibility pass.** Review every icon `contentDescription`, check touch targets of 48dp, and check contrast of mint/lavender on dark.
4. **Long scans as a foreground service** with a notification and a cancel action, so leaving the screen does not lose the scan.
5. **Paging and virtualization** for results above 10k items.
6. **Strings resources** for all UI text (English first, Roman Urdu second).
7. **Release engineering.** Signed AAB, R8 and resource shrinking, baseline profile, Play pre-launch report, and a device matrix (Android 8 to 15, Samsung, Pixel, Xiaomi).
8. **Forensic-style evidence file.** Signed run manifest (hash of the manifest itself), tool version, device model, UTC start and end. Separate chain-of-custody form. Not a claim of forensic imaging.

## 5. Honest limits

- No device test has been run. CI proves that the code compiles and the unit tests pass.
- Play approval for `MANAGE_EXTERNAL_STORAGE` is not guaranteed. It needs a declaration and a review.
- Data that the OS already erased cannot be recovered without root.

## 6. Round 3: Play edition (roadmap item 1)

- Two flavors from one codebase (`distribution` dimension):
  - `sideload`: unchanged full edition with `MANAGE_EXTERNAL_STORAGE`. CI publishes this APK.
  - `play`: `app/src/play/AndroidManifest.xml` removes `MANAGE_EXTERNAL_STORAGE` (`tools:node="remove"`). `BuildConfig.PLAY_STORE = true`.
- Play edition scanning: the folder walk is skipped. Only the MediaStore system-trash query runs. Access needs photo/video permission. Whether Android returns other apps' trashed rows without All-files access is NOT verified and must be tested on a device. The list may be empty.
- Play edition restore: `PlayRestore` copies through MediaStore Downloads (`Download/DR-RESTORE/`). It uses a pending row, SHA-256 copy, read-back compare, then clears IS_PENDING. On failure the row is deleted. The manifest CSV goes the same way.
- Play edition restore has no free-space preflight yet. MediaStore returns an error if space runs out.
- Storage access screen shows "Not used in this edition" for All-files access in the Play build.
- Not verified: the Play APK itself. CI compiles `assemblePlayDebug`, but only the sideload APK is published.

## 7. Round 4: align UI with Drive design reference

Source: Drive folder `DR-RESTORE - UI Screens` (read-only). Read: START HERE README, UI Specification (PDF, text layer), Layout Specification.md, Screen Specifications.json, Screen Index.csv, screen_manifest.json, Compose_UI_Kit.kt, RecoveryResultsScreen.kt, Compose Setup.md.

Not read: the PNG mockups and layout boards, and the 74 MB Complete UI Package ZIP. The connector returns file bytes into the chat context, so these could not be saved into the workspace. The PDF text and the middle parts of the Specification/JSON were also truncated by the tool. Visual pixel-level comparison is therefore NOT done.

Changes this round (CI compile only, no device run):
- S04 restore progress dialog: "Restoring X of Y", determinate bar, not dismissable by tapping outside. `Restorer.restoreIds` now reports progress per item (sideload and Play paths).
- S05 restore result dialog: counts, destination, SHA-256 note, and each failed item with its reason. Shown for both the Results and Preview restore paths. Replaces the one-line snackbar.
- Selection bar copy: "Save to <destination> as new files. Originals stay untouched." (spec wording).
- S06 scan error: shared storage not mounted, or the scan throws. Shows "Storage unavailable" with Retry and Back. No false success, no committed results.
- Splash: start check failure shows "We couldn't start" with Retry. Tagline and "On-device · Private by design" footer updated to spec wording.

Already present before this round (checked against the spec text): 13-screen order, Material 3 dark tokens, confidence/source badges, list-specific empty states, loading skeletons, Results tabs with counts, "Source = origin · Confidence = usability" note, onboarding slide counter, All-files access reason screen, and the Compose badge/card/message components.

Still open against the spec: exact pixel match to PNG mockups (not checked), Results empty copy per tab, S03 denied-state layout check, and device testing of every state.

## 8. Round 5: per-tab Results empty states

- Results empty state now follows the spec per tab: Trash, Hidden, Thumbnail and Cache each have their own title and body.
- It triggers whenever the selected tab has zero items (real scan or demo), and stays separate from the error state (S02).
- Still open: the "Scan again" action on the empty state fires a demo note, not a real scan start. Wiring it to Home → scan is a follow-up.
- Still open: Home "Recently recovered" and the file-analysis counts are demo data.

## 9. Round 6: real results on device

Based on the user's device screenshots (Oppo, 0.1.0).

- Home: removed hardcoded "48 items found" and "Last scan · Today, 10:24". Counts now come from the last real scan (`ScanStore.totalCount()`, `lastScanLabel()`). Demo chip is hidden once a real scan exists. WhatsApp count uses `ObservedStore.totalCount()` only.
- Results: each date group (TODAY / EARLIER) is split by category (VIDEOS, PHOTOS, OTHER FILES).
- Preview: found images decode from the real file (downsampled to 2048 px); found videos play in a `VideoView` with media controls. Partial or thumbnail-only files show an honest "preview isn't available" note.
- Share: sends the real file through `FileProvider` (`res/xml/file_paths.xml`) using `ACTION_SEND`.
- Not done: normal gallery files (DCIM, Pictures, Movies) are still not walked by `ScanEngine`. Play Protect warnings are not fixed in code. The sideload APK is debug-signed and requests `MANAGE_EXTERNAL_STORAGE` and notification access. A release keystore is needed for a trusted signature.
