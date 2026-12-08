# CocoonFE 3.12 Home preview on LineageOS 24

On the AYN Thor running Android 17, launch a game from CocoonFE with Enhanced Device Access enabled, then press Home during gameplay. With the Magisk XSU compatibility helper, Cocoon returns Home and can close the game. The last-frame preview stays blank.

The frame request reached Cocoon's helper and returned `ok: true, frame: false`. Android independently cached a real 1920×1080 ARMSX2 task snapshot. A device probe then compared the legacy and current capture paths against that same task.

| Path | Observed result |
| --- | --- |
| Cocoon's bundled `storedSnapshot` | Returned null |
| `IActivityTaskManager.getTaskSnapshotManager().getTaskSnapshot(taskId, 0L, 3)` | Returned the real cached snapshot |
| Cocoon's bundled JPEG encoder with the new API's snapshot | Returned no frame because `TaskSnapshot.getHardwareBuffer()` returns null on this ROM |
| `TaskSnapshot.wrapToBitmap()`, software bitmap copy, then JPEG encoding | Produced a 134,258-byte JPEG in memory |

A Cocoon fix can select the new snapshot manager when present and retain the legacy path for older Android versions. The new reader compares its cutoff against the snapshot capture time. Adapt the freshness check to that time base instead of feeding it the legacy snapshot ID threshold. For the image, use `wrapToBitmap()` and release the snapshot buffer when finished.

The visible-task capture used by the Home animation also needs the new snapshot manager. The installed framework exposes `takeTaskSnapshot(int, boolean, boolean, boolean)` and `TaskSnapshot.setBufferToSurface()`. Those interfaces were identified on the device. Their use in the full Home animation still needs testing.

The XSU wrapper continues to dispatch Cocoon's helper under Magisk authorization. The fixes above belong in the code that retrieves and encodes the preview.

## Local helper prototype

A personal prototype rebuilt only Cocoon 3.12's embedded helper DEX with the cached snapshot reader and bitmap changes. On the Thor, the patched helper's existing `writeTaskFrame` produced a 1920×1080 JPEG of 134,258 bytes. The isolated test used the existing ARMSX2 snapshot and removed the temporary frame afterward. The original signed APK and app data stayed in place.

The patched DEX stays local. Integration still needs a version-specific launcher that selects the replacement for Cocoon's frame operation and leaves other requests on the original helper. Validate that routing and the full Home preview before treating the prototype as a fix.

A follow-up test used Magisk BusyBox to bind-mount the patched DEX over a temporary copy of the original inside a private mount namespace. The helper generated the same 1920×1080 JPEG, and the original DEX still had its original SHA-256 outside that namespace. This verifies the replacement mechanism. The live XSU entry point still needs validation against Cocoon’s generated dispatcher and request files.

## Live result

The local frame-only route worked in Cocoon 3.12. Canonicalizing the request and helper directories resolved the path checks on the live device. Launch and tracking used the original helper. After Home, the first patched frame request returned false and the retry returned true. The user confirmed that the thumbnail appeared. The patched DEX remains local to the Thor's standalone XSU setup. An end-to-end migration to the bundled Thor-Control XSU helper remains untested.
