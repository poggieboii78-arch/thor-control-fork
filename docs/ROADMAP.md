# thor-control-fork roadmap

This tracks requested work. Features listed here are plans, not claims about the current module.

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
- [ ] Add configurable haptic feedback, including subtle feedback when a trigger is pressed. Check the Thor's haptic device capabilities and keep feedback off unless explicitly enabled.
- [ ] Merge the CocoonFE Advanced Device Control fix from the user's repository after reviewing its code and license. Investigate screenshot support separately.

- [ ] Make SleepManager detect the lid on this LineageOS setup. Its 0.8.1 code cannot read the ROM's protected input sysfs and device nodes; investigate an Android hall-sensor fallback or a narrowly scoped bridge.
- [ ] Investigate Eden's rotated gyro controls without changing the sensor orientation for other apps.
- [ ] Check memory use on the 8 GB model and remove measurable overhead where possible.
- [ ] Restore stock-style OLED protection on LineageOS where feasible: investigate pixel shifting on both screens and a safe pixel refresh or cleanup option. Confirm the panel and display interfaces before implementing either feature.

## Interface idea

- [ ] Consider a modular bottom-screen menu if the control editor makes the current layout hard to navigate. This is optional.

The fork has a distinct Android package ID. CI artifacts use temporary debug keys; the local signing script uses a persistent fork key without uploading it. Version `2.3.0-fork.5` is installed. Wider emulator detection and reset controls are built but still need menu checks. See the [emulator compatibility matrix](EMULATOR_COMPATIBILITY.md).
