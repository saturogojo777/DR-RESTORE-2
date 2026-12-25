# DR-RESTORE vs open-source Android recovery apps — section comparison

Scope: non-root recovery of data that still exists as files on shared storage.
No app can read erased flash blocks without root. Android 10+ file-based
encryption and TRIM remove that option on stock phones. Every claim below is
limited to what the code actually does.

## What was read

| Project | What was read | Depth |
|---|---|---|
| nandobaeza97/rescata (Kotlin) | `MediaIndex.kt` (MediaStore trash query, all-ID orphan check), README (SHA-256 CSV report, `.pending-`, thumbnails) | Code read for MediaIndex; README for the rest |
| eslamfaisal/android-file-recovery | `RecoveryRepositoryImpl.kt` (free-space preflight, `.part` + rename, mtime restore, parallel copy), README (source table) | Code read |
| MahmoudMabrok/Recover (Mo3ta) | `FileIntegrityAnalyzer.kt` header (magic bytes, extension mismatch, end-marker and box-walk checks), file tree | Partial code read |
| miftahyassine/RecuvaMobile | README (trash, confidence, SAF restore) | README only |
| AlirezaBolhasani-creator/PhoenixRecover | README (CSV report, duplicate finder, activity history, carving) | README only. Its carving and root imaging are out of scope for us. |

## Section by section

| # | Section | Open-source practice | DR-RESTORE before | DR-RESTORE now |
|---|---|---|---|---|
| 1–3 | Splash, onboarding, storage grant | Scope stated up front (rescata, Mo3ta) | Honest scope already | Unchanged |
| 4 | Home | Recent activity from real history (Phoenix) | Recent restore was demo | Still demo on Home (**gap**). Settings is now real. |
| 5 | Scanning | MediaStore trash query plus folder walk (rescata, Mo3ta) | Folder walk only. Trash items inside MediaStore were never seen. | Adds MediaStore trash rows (Android 11+), deduped with the walk. Each item gets a signature check. |
| 6 | Results | Type detection and integrity (Mo3ta), confidence (Recuva) | Confidence from size and folder only | Confidence becomes Partial when the end marker is missing. Type and mismatch shown in the detail line. |
| 7 | Preview | Metadata and type shown (Recuva, Phoenix) | Size, date, path | Type and integrity line added to metadata. |
| 8 | Selection and restore confirmation | Free-space check before copy (eslam) | No free-space check | Free-space check (size + 5% margin) before the run starts. |
| 9 | WhatsApp setup | Notification access with honest scope (Phoenix) | Done in Phase 4 | Unchanged this round. |
| 10 | Messages | — (none of the reviewed apps do this) | Done in Phase 4 | Unchanged. |
| 11 | Analysis (SMS and file) | Integrity and mismatch analysis (Mo3ta) | SMS import done. File analysis still demo. | SMS unchanged. File analysis is still demo (**gap**). |
| 12 | Settings and restore history | Persisted history plus CSV report (rescata, Phoenix) | Demo history | Real history, persisted, with SHA-256 per restored file. Demo is labeled and shown only when no real restore exists. |
| 13 | Empty states | — | Labeled | Unchanged. Empty states now follow real data when it exists. |

## What changed in code (this round)

- **MediaStore trash query** (`scan/MediaTrash.kt`): `QUERY_ARG_MATCH_TRASHED = MATCH_ONLY`, Android 11+. Rows are deduped against the folder walk by absolute path.
- **Magic-byte signature** (`scan/FileSignature.kt`): reads a 64-byte header. Detects JPEG, PNG, GIF, WebP, WAV, PDF, ZIP, MP4, HEIC, MP3, OGG, FLAC and SQLite. Reports extension mismatch only for media extensions, so `.tmp`, `.part` and `.dat` are never flagged. End-marker check on JPEG, PNG and PDF inside the last 16 KB. A missing marker is reported as "possibly truncated". It is a heuristic and not proof.
- **Restore** (`restore/Restorer.kt`): free-space preflight (size + 5%), SHA-256 of the bytes written, mtime restored, `.part` removed on failure or cancel, and partial history saved on cancel.
- **Restore history** (`restore/RestoreHistory.kt`): app-private JSON, newest first, capped at 500. Failed attempts are recorded too.
- **CSV manifest**: every run writes `Download/DR-RESTORE/manifest-<UTC time>.csv` with original path, source, confidence, size, SHA-256 and detail. The file is never overwritten.

## Honest gaps (not done)

- Raw block carving and root imaging are not implemented. They need root and are not possible on a stock non-root device.
- Android/data and Android/obb are not readable on Android 11+ without adb.
- Orphan thumbnails (thumbnail ID not in MediaStore) are not detected yet. The thumbnail folder is still labeled thumbnail-only.
- Duplicate finder and high-confidence bulk select (Phoenix style) are not done.
- SAF-picked folders are still not scanned as a separate source.
- Home still shows demo recent restore. File analysis (section 11) is still demo.
- None of this is verified on a device yet. Phase 5 covers that.
