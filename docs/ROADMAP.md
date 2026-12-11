# thor-control-fork roadmap

This tracks requested work. Features listed here are plans, not claims about the current module.
## Next session

- [ ] Add a two-position frame rate toggle for 60 and 120 on LineageOS. Menu placement is open. Investigate why the current selection appears stuck at 120 FPS. Check the actual display refresh rate and FPS readout separately, and verify that both selections take effect and persist after reboot.
- [ ] Add an optional battery bypass toggle. Check whether the Thor's charging hardware and LineageOS support powering the device from USB without charging the battery. Verify the behavior on-device before exposing the toggle.

## 1. Emulator compatibility

- [ ] Review each emulator's source or documented frontend contract first; then test fork.5's menu matching with ARMSX2, AzaharPlus, Eden Nightly/Duo, and WatermelonDS. Android task URIs were verified for the first four. WatermelonDS documents external ROM intents; in-app launches may expose no task URI. Keep app defaults when no reliable game ID is exposed.
- [ ] Detect in-emulator game switches where an emulator exposes a reliable active title. Show the detected title clearly so a stale launch URI is visible.
- [x] Add a clear way to reset a game's or app's saved layout and trigger choices (built in fork.5; menu check still needed).

## 2. Heat and fan noise

- [x] Measure idle, DMC3, Kirby, Mario, and BOTW temperatures, GPU/CPU clocks, fan PWM, and spot battery current; record the readings in [thermal findings](THERMAL_FINDINGS.md).
- [ ] Check fork.5's Quiet fan change on-device, including its sound at PWM 40 versus 51, and whether GPU scaling reduces heat without hurting games.
- [x] Test CPU Mild in BOTW: the caps applied, FPS fell, and hotspot temperature stayed near 94°C. Leave it optional; do not recommend stronger caps for BOTW from this result.
- [ ] Compare stock fan-control sensor and curve with LineageOS before changing the full-speed safety response. A hotspot reading differs from the CPU subsystem reading.

## 3. Remaining controller and device features

- [ ] Expand per-game controls into a Steam Deck-style editor with button and axis remapping.
- [ ] Add touch-game mapping with the stock Thor mapper's useful features. Compare stock behavior first, then implement and test each mapping type on-device.
- [ ] Build and verify the optional L2/R2 vibration toggle on the Thor. The source change uses Android’s short tick and defaults to off.
- [ ] Verify Cocoon Enhanced Device Access on a build that bundles the XSU helper. Trace the screenshot shortcut separately.

- [ ] Make SleepManager detect the lid on this LineageOS setup. Its 0.8.1 code cannot read the ROM's protected input sysfs and device nodes; investigate an Android hall-sensor fallback or a narrowly scoped bridge.
- [ ] Investigate Eden's rotated gyro controls without changing the sensor orientation for other apps.
- [ ] Check memory use on the 8 GB model and remove measurable overhead where possible.
- [ ] Restore stock-style OLED protection on LineageOS where feasible: investigate pixel shifting on both screens and a safe pixel refresh or cleanup option. Confirm the panel and display interfaces before implementing either feature.

## Interface idea

- [ ] Consider a modular bottom-screen menu if the control editor makes the current layout hard to navigate. This is optional.

The fork has a distinct Android package ID. CI artifacts use temporary debug keys; the local signing script uses a persistent fork key without uploading it. Version `2.3.0-fork.5` is installed. Wider emulator detection and reset controls are built but still need menu checks. See the [emulator compatibility matrix](EMULATOR_COMPATIBILITY.md).

## CocoonFE integration

Thor-Control now packages the [Cocoon XSU compatibility helper](https://github.com/poggieboii78-arch/lineage-cocoon-fix). Cocoon discovers the executable at `/product/bin/xsu` and passes a single dispatcher command. The dispatcher launches Cocoon’s bundled device access helper and reports its operation status back to Cocoon. Magisk still handles the root authorization.

After installing a build containing the helper, disable the separate Cocoon XSU module and reboot. Verify Enhanced Device Access and a shortcut with Thor-Control as the sole provider before removing the old module. Screenshot capture and saving through Cocoon still need a separate check. Android’s capture command succeeded on both physical displays in the current setup.

Cocoon 3.12’s Home preview uses a separate task-frame operation. During an ARMSX2 reproduction, the XSU helper received the `frame` request and returned `ok: true, frame: false`. Android independently cached a real ARMSX2 task snapshot. The helper can return no frame when the task is still visible and the capture conditions are unmet, or when no acceptable snapshot is available during its wait. The trace did not distinguish those branches. A later test should correlate task visibility and snapshot time with the request’s freshness value. The XSU wrapper already launches the request successfully.

A read-only probe on the Thor reproduced the failure directly in Cocoon 3.12’s bundled `storedSnapshot` method. It returned null for the cached ARMSX2 task. The installed framework exposes `IActivityTaskManager.getTaskSnapshotManager()` and `ITaskSnapshotManager.getTaskSnapshot(int, long, int)`, while Cocoon searches the old task-manager interface for the legacy snapshot methods. A second probe verified that the new API returns the same real cached frame with the task ID, a zero capture-time cutoff, and `RESOLUTION_ANY` (3). The cutoff is compared with the snapshot capture time. The old helper still returned null in the same probe. Cocoon’s visible-task capture also needs the new `takeTaskSnapshot(int, boolean, boolean, boolean)` interface. End-to-end preview behavior still needs verification in Cocoon. The bundled XSU helper only launches Cocoon’s code, so fixing the preview requires a compatible snapshot reader.

See the [Cocoon Home preview findings](COCOON_HOME_PREVIEW.md) for the verified bitmap and JPEG path.
