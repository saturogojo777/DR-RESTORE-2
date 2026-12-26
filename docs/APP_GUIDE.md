# DR-RESTORE — App guide (release candidate)

This guide explains each screen and tool: what it does, how the user reaches it,
what the user does, and what happens. Roman Urdu is used for explanation; UI labels are English.

## Honest scope (read first)

- DR-RESTORE recovers only what Android still lets an app read: shared storage, the
  system trash (MediaStore), gallery photos and videos, and backups the user picks.
- It does not read private app data, does not bypass secure folders, does not carve raw
  storage, and does not scan for deleted SMS. Android does not allow that.
- WhatsApp messages are only the notifications the app saw after notification access was
  turned on. Nothing is guaranteed to be recovered from WhatsApp history.
- "Deleted" in Messages is a heuristic: a notification that was removed afterwards.
- Every item shows a confidence badge (`intact`, `partial`, `thumbnail-only`) and a source
  badge (`trash`, `hidden`, `cache`, `gallery`, `carved`, `notification`, `backup`, `imported`).
- Nothing is uploaded. Restores copy files; originals are never changed or deleted.

## Flow: first run to first restore

1. **Splash** — app opens. If startup fails, "We couldn't start" with Retry.
2. **Onboarding (3 slides, first launch only)** — what the app does and what it does not do. Skip is allowed. Later launches go straight to Home.
3. **Storage access** — the user grants access. Sideload build asks for *All files access*
   (Settings page). Play build asks for *photos and videos* only. Nothing is granted
   automatically; the status row shows what is really granted. The old "Pick photos" and
   "Pick a folder" buttons were removed: they did not feed the scan.
4. **Home** — four tools and the last restored file.
5. **Scan** (Photo Recovery) → **Recovered** list → **Preview** → select → **Restore**.

## Tools

### 1. Home
- **Where:** bottom nav "Home" (start screen after onboarding).
- **Shows:** Photo Recovery status ("Last scan · <real time>" and "N items found" from the last
  real scan, or "Not scanned yet"); SMS backup status; WhatsApp access and count of observed
  messages; File Analysis; last restored file (or "Nothing restored yet").
- **User does:** taps a card to go to that tool.
- **Limit:** counts are real. No demo numbers.

### 2. Photo Recovery — Scanning (S05/S06)
- **Where:** Home → Photo Recovery card.
- **User does:** starts the scan, can cancel.
- **What happens:** the scanner reads:
  - MediaStore trash ("Recently deleted", Android 11+) → source `trash`;
  - gallery photos and videos (MediaStore, not trashed) → source `gallery`;
  - sideload build only: folder walk of readable shared storage → `trash` (trash folders),
    `hidden` (dot-files and dot-folders), `cache` (cache folders), thumbnails → `cache` with
    confidence `thumbnail-only`.
  - Progress is real (directories done). Cancel keeps nothing partial.
  - If access is missing, the screen says so and returns to Storage access.
- **Limits:** gallery items are existing files, shown for review. Gallery files are not
  byte-verified (only size is checked), so their confidence is `intact` when non-empty.

### 3. Recovered (Results)
- **Where:** bottom nav "Recovered", or after a scan.
- **Tabs:** Trash, Hidden, Thumbnail, Cache, Gallery. Each tab has its own empty copy. Photo rows show a real thumbnail; videos show an icon.
- **Grouping:** items are grouped by date (TODAY / EARLIER), then by category
  (VIDEOS, PHOTOS, OTHER FILES).
- **User does:** taps an item to preview; taps the select button in the top bar to select several items;
  taps Restore.
- **What happens on Restore:** selected files are copied to `Download/DR-RESTORE` with a
  progress dialog, then a result dialog (copied, failed, and why). A manifest CSV is written
  next to the copies. Originals stay untouched.
- **Empty state:** "No deleted files found", "No hidden files found", etc. — copy explains
  what was checked.

### 4. Preview
- **Where:** tap any item in Recovered or on Home.
- **Images:** decoded from the real file (large photos are scaled down to 2048 px). Pinch to zoom.
- **Videos:** play in the built-in player with controls.
- **Info (i button):** location, modified date, size, badges.
- **Share:** system share sheet with the real file (through FileProvider).
- **Restore:** same flow as Recovered.
- **If the file cannot be shown:** partial or thumbnail-only files show "Preview isn't
  available" with the reason. A file that no longer exists shows "This item is no longer available."

### 5. WhatsApp Recovery — setup
- **Where:** Home → WhatsApp Recovery card, or Settings → permission row.
- **User does:** opens system notification access and enables DR-RESTORE.
- **What happens:** after that, the listener records WhatsApp notifications only. Other apps
  are ignored. Only notifications that arrive after setup are recorded.
- **Honest copy:** says that history before this is not available.

### 6. Messages (WhatsApp)
- **Where:** WhatsApp Recovery → "See observed messages".
- **Shows:** conversation threads from observed notifications, with confidence and source badges.
- **Thread:** list of messages in the conversation. "Share as text" sends the conversation to the
  system share sheet. If the thread no longer exists, it says so.
- **Empty state:** "no observed messages yet" when the listener is on but nothing was seen.

### 7. Analysis — SMS
- **Where:** Home → SMS Recovery, or Analysis → "SMS backup" tab.
- **User does:** "Choose backup file" and picks an XML SMS backup from their device.
- **What happens:** the file is parsed. Messages are listed with confidence badges (`backup`
  source). "Export these messages (XML)" writes the imported messages to a file the user chooses.
- **Limits:** only XML backups. CSV and JSON are not supported yet. No SMS inbox is read.
- **Persistence:** the imported backup is kept in the app's private storage, so Home and Analysis still show it after a restart.
- **Empty state:** "No SMS backup imported" with the supported format.

### 8. Analysis — File check
- **Where:** Home → File Analysis, or Analysis → "File analysis" tab.
- **User does:** "Choose file" and picks any file.
- **What happens:** the file is copied to the app's temporary cache (limit 512 MB), its header
  and end marker are checked, and the copy is deleted. The result shows the detected type,
  whether the header matches the name, and whether the end marker is present.
- **Badge:** source `imported`; confidence `intact` only when the type is known and checks pass,
  otherwise `partial`.

### 9. Settings
- **Where:** bottom nav "Settings".
- **Shows:**
  - permission status (All files access / photos and videos / notification access), live;
  - storage used by restored copies and by the app's temporary cache (real numbers);
    "Clear temporary files" deletes only the app's own cache, never restored copies;
  - restore history (newest first), with verified SHA-256 prefix where available;
  - About (version) and privacy note ("nothing leaves this device").
- **Empty state:** "Nothing restored yet".

## Build flavors

- **sideload** — full folder walk (needs All files access). Debug-signed in CI.
- **play** — no All files access request. MediaStore trash and gallery only.

## Test status

What was checked, and how.

| Area | Check | Status |
|---|---|---|
| Build (both flavors) | `:app:assembleSideloadDebug`, `:app:assemblePlayDebug` in CI | Passed (CI) |
| Unit tests | `FileSignatureTest`, `RestorerTest`, `FormatTest`, `ResultGroupingTest` | Passed (CI) |
| Gallery scan | MediaStore query code | Compiles; **not run on a device** |
| Video playback / image preview | VideoView and BitmapFactory code | Compiles; **not run on a device** |
| Share | FileProvider + ACTION_SEND | Compiles; **not run on a device** |
| Restore flow | Restorer + dialogs | Unit test covers the copy logic; **UI not run on a device** |
| Notification listener | WhatsAppListener | **Not run on a device** |
| Play Protect | Signing | **Not solved**: CI builds are debug-signed |

**Manual test on a real device is still required** before release. Checklist:

1. Fresh install: splash → onboarding → storage access → Home. Counts show "Not scanned yet", not numbers.
2. Grant All files access (sideload). Scan. Recovered shows TODAY/EARLIER with VIDEOS/PHOTOS groups.
3. Gallery tab lists photos and videos. Tap a photo: it appears. Tap a video: it plays.
4. Select 2 items, Restore: progress dialog, result dialog, files appear in Download/DR-RESTORE, originals still there.
5. Preview → Share: share sheet opens with the picture.
6. Analysis → Choose file (a JPG, then a random .bin): types and badges match.
7. Analysis → SMS: import an XML backup; export works.
8. WhatsApp setup → enable notification access → send yourself a WhatsApp message → Messages shows it.
9. Settings: storage numbers change after restore; "Clear temporary files" leaves restored copies.
10. Rotate, set font to 200%, use a 360 dp wide screen: badges stay visible.

## Not in this build

- Sort and filter controls, text search in Messages, deleted-SMS scanning, CSV/JSON SMS import,
  picking files or folders outside the scan, and a privacy-policy page. These were removed rather than left as
  placeholder buttons.
- Release signing (a keystore is needed for a trusted signature and fewer Play Protect warnings).

## Release signing

- Key: kept **locally only** in `signing/` (ignored by git, never committed). Files: `signing/dr-restore-release.p12` (PKCS12, alias `dr-restore`, RSA 2048) and `signing/keystore.properties` (password).
- Certificate SHA-256 (rotated key): `44:9A:91:4E:70:35:06:ED:EF:57:FA:83:70:66:A9:A9:B3:42:69:9C:30:73:07:A5:92:94:A5:A7:A2:C0:21:4F`
- Keep an offline backup of both files. If they are lost, future updates cannot be signed with the same key.
- The key was rotated because the old key was committed to git. Builds signed with the old key (for example run 30) cannot be updated in place by the new key: Android sees a different signer and asks to uninstall first.
- CI builds do not have the key (GitHub secrets cannot be set from this sandbox), so CI APKs use the default debug key. Release APKs are built locally with the key in `signing/`.
- A self-made key is not a trusted store certificate. Play Protect can still warn "unknown developer"; the warning is about the signer, not the code.

## Get the build and check its signer

- Latest APK: branch `apk-artifacts` in this repo (file `DR-RESTORE-debug-v0.1.0+run<N>-<date>.apk`, plus `.sha256.txt`).
- Verified on run 30 (old key, now retired): APK sha256 `a90ce276cb046ffcded59ce25c4f15366d34c93f90b79aac87172e3c826fbf80`.
- To check yourself: `unzip -p app.apk META-INF/CERT.RSA | openssl pkcs7 -inform DER -print_certs | openssl x509 -noout -fingerprint -sha256`.
