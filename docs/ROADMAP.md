# thor-control-fork roadmap

This tracks requested work. Features listed here are plans, not claims about the current module. The original item numbers are retained as references; grouping does not change their priority.

## Fixes and compatibility

### Current checks

- [x] Verify the installed Game mode 60/120 Hz toggle. User reports it is good.
- [ ] Check charging separation's low-battery, unplug, and reboot behavior. The user reports the initial visible-game and return-Home test worked in fork.11; a later plugged-in sample showed positive battery current and an increasing charge counter. See [fixes investigation](FIXES_INVESTIGATION.md).
- [x] Check the brightness slider fix. User reports it is good.

### 1. Emulator compatibility

- [ ] Test menu matching with ARMSX2, AzaharPlus, Eden Nightly/Duo, and WatermelonDS. All five installed packages are in the existing detector, and the documented Azahar and melonDS frontend contracts were reviewed. Android task URIs were verified for the first four; in-app launches may expose no current game URI. Keep app defaults when no reliable game ID is exposed.
- [ ] Detect in-emulator game switches where an emulator exposes a reliable active title. The fork.12 test build labels the detected game as a launch title that may be out of date; a reliable current-title interface has not yet been identified.

### 2. Heat and fan noise

- [x] Review [LineageOS issue #816: Thor fan remains loud under light load](https://github.com/LineageOS/issues/issues/816). Its USB thermistor fan trips and cooling-state mappings are documented in [fixes investigation](FIXES_INVESTIGATION.md); preserve thermal protections when assessing changes.
- [ ] Test fork.12's sensor-read fail-safe. Missing or implausible CPU/GPU or USB readings no longer count as cool: kernel control stays active if already selected, otherwise the custom controller requests full fan. Automated tests cover sensor-read validation; do not fault real thermal sensors merely to test it.
- [ ] Test fork.12's experimental Quiet-mode filter for isolated CPU/GPU temperature spikes below 80 °C. USB fan overrides and the original high-temperature safety checks remain unchanged. A plugged-in sample showed the USB 43 °C override holding PWM 51, so this filter will not quiet that case.
- [ ] Compare stock AYN and LineageOS fan behavior: investigate which CPU or GPU sensors stock uses for custom curves, how it filters brief temperature spikes, fan slowdown and hysteresis, and behavior while charging. A supplied report suggests hotspot readings can spike rapidly, but its claims and stock's sensor selection need verification. Preserve existing thermal protections; do not simply replace hotspot readings with averages.
- [x] Measure idle, DMC3, Kirby, Mario, and BOTW temperatures, GPU/CPU clocks, fan PWM, and spot battery current; record the readings in [thermal findings](THERMAL_FINDINGS.md).
- [ ] Check fork.5's Quiet fan change on-device, including its sound at PWM 40 versus 51, and whether GPU scaling reduces heat without hurting games.
- [x] Test CPU Mild in BOTW: the caps applied, FPS fell, and hotspot temperature stayed near 94°C. Leave it optional; do not recommend stronger caps for BOTW from this result.
- [ ] Compare stock fan-control sensor and curve with LineageOS before changing the full-speed safety response. A hotspot reading differs from the CPU subsystem reading.

### 3. Device fixes and efficiency

- [ ] Investigate independent display refresh rates: keep the bottom screen at 60 Hz while the existing toggle selects 60 or 120 Hz for the top screen. Both panels advertise both modes, but a temporary per-display 60 Hz preference did not switch the bottom panel from 120 Hz. SurfaceFlinger reports the bottom as a follower of the top; AOSP's follower-mode selection suggests a scheduler constraint. See [fixes investigation](FIXES_INVESTIGATION.md). Verify actual active modes and sleep/reboot behavior before implementing.
- [x] Verify Cocoon launch, close-app controls, and the personal Home preview patch with the bundled XSU helper. The preview delay and wider compatibility remain in items 11 and 12.
- [ ] Make SleepManager detect the lid on this LineageOS setup. Its 0.8.1 code cannot read the ROM's protected input sysfs and device nodes; investigate an Android hall-sensor fallback or a narrowly scoped bridge.
- [ ] Continue testing fork.11's optional closed-lid wake guard: the user reports the initial charger-and-lid test worked; repeated wakes and docked use still need checks. The guard reads Thor-Control's root-only switch; SleepManager still needs its own compatible lid-detection solution. Preserve intentional wake, charging, and thermal protections.
- [ ] Investigate Eden's rotated gyro controls without changing the sensor orientation for other apps. Public Eden source rotates X/Y for landscape display rotations, while this Thor reports landscape-native rotation 0; this is a possible mismatch, not a confirmed fix. Physical axis checks and a compatible Eden-side change are still needed.
- [ ] Check memory use on the 8 GB model and remove measurable overhead where possible. A launcher-time fork.11 sample measured about 40.6 MiB app PSS and 53.9 MiB daemon PSS; this is not a controlled comparison. A fork.10 change prevents pending recents images being retained after a failed or cancelled overlay; its RAM effect still needs measurement.

### 11. Cocoon — delayed application snapshots

- [ ] Investigate the delayed appearance of the last rendered game frame when pressing Home.
- [ ] Investigate Android's Task Snapshot system, Starting Windows, application freezing, and Cocoon's snapshot retrieval mechanism.
- [ ] Determine whether the delay originates from Android, LineageOS, or Cocoon.
- [ ] Identify and implement a suitable fix if possible.

### 12. Cocoon — full Advanced Device Access compatibility

- [ ] Research the complete Enhanced Device Access feature set. Cocoon's 3.1 announcements and the installed helper were reviewed; see the partial [capability matrix](FIXES_INVESTIGATION.md#cocoon-enhanced-device-access). Other or newer capabilities remain unknown.
- [ ] Closing applications and displaying application screenshots currently work, but other capabilities may be missing.
- [ ] Identify all supported, partially supported, broken, and missing features.
- [ ] Investigate and implement safe compatibility improvements without weakening Android's security protections.

## Features and enhancements

### Current features

- [x] Add an optional Game mode charging separation toggle. User reports it works in fork.9.
- [x] Add a clear way to reset a game's or app's saved layout and trigger choices (built in fork.5; menu check still needed).
- [x] Add optional L2/R2 vibration. User verified it works on the Thor.

### 3. Controller and device features

- [x] Improve Game mode fan preset selection. The fork.11 test build moves the selector into Heat and battery, adds Auto and custom profiles, and keeps the selected normal profile as the default for new settings. The user reports the initial preset test worked; previously saved choices are preserved.
- [ ] Expand per-game controls into a Steam Deck-style editor with button and axis remapping.
- [ ] Add touch-game mapping with the stock Thor mapper's useful features. Compare stock behavior first, then implement and test each mapping type on-device.
- [ ] Restore stock-style OLED protection on LineageOS where feasible: investigate pixel shifting on both screens and a safe pixel refresh or cleanup option. Confirm the panel and display interfaces before implementing either feature.

### Interface idea

- [ ] Consider a modular bottom-screen menu if the control editor makes the current layout hard to navigate. This is optional.

## Project notes

The fork has a distinct Android package ID. CI artifacts use temporary debug keys; the local signing script uses a persistent fork key without uploading it. Version `2.3.0-fork.11-test-cocoon-local` is installed with the local Cocoon preview patch. Wider emulator detection and reset controls are built but still need menu checks. See the [emulator compatibility matrix](EMULATOR_COMPATIBILITY.md).

### CocoonFE integration

Thor-Control now packages the [Cocoon XSU compatibility helper](https://github.com/poggieboii78-arch/lineage-cocoon-fix). Cocoon discovers the executable at `/product/bin/xsu` and passes a single dispatcher command. The dispatcher launches Cocoon’s bundled device access helper and reports its operation status back to Cocoon. Magisk still handles the root authorization.

The user verified game launch, close-app controls, and the Home thumbnail with the local helper bundled into Thor-Control. The public release contains the XSU shim. The patched Cocoon helper remains local. The thumbnail appears after a delay; see item 11.

Cocoon 3.12’s Home preview uses a separate task-frame operation. During an ARMSX2 reproduction, the XSU helper received the `frame` request and returned `ok: true, frame: false`. Android independently cached a real ARMSX2 task snapshot. The helper can return no frame when the task is still visible and the capture conditions are unmet, or when no acceptable snapshot is available during its wait. The trace did not distinguish those branches. A later test should correlate task visibility and snapshot time with the request’s freshness value. The XSU wrapper already launches the request successfully.

A read-only probe on the Thor reproduced the failure directly in Cocoon 3.12’s bundled `storedSnapshot` method. It returned null for the cached ARMSX2 task. The installed framework exposes `IActivityTaskManager.getTaskSnapshotManager()` and `ITaskSnapshotManager.getTaskSnapshot(int, long, int)`, while Cocoon searches the old task-manager interface for the legacy snapshot methods. A second probe verified that the new API returns the same real cached frame with the task ID, a zero capture-time cutoff, and `RESOLUTION_ANY` (3). The cutoff is compared with the snapshot capture time. The old helper still returned null in the same probe. Cocoon’s visible-task capture also needs the new `takeTaskSnapshot(int, boolean, boolean, boolean)` interface. A locally patched snapshot reader produced a working thumbnail in Cocoon. The remaining preview delay is tracked in item 11.

See the [Cocoon Home preview findings](COCOON_HOME_PREVIEW.md) for the verified bitmap and JPEG path.
