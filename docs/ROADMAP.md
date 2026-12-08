# thor-control-fork roadmap

This tracks requested work. Features listed here are plans, not claims about the current module.

## Next controller work

- [ ] Expand the per-game controller controls into a Steam Deck-style editor. Named ARMSX2 file-launch rules for Xbox/Nintendo layout and trigger mode are the starting point; detect in-emulator game switches as well.
- [ ] Add controller button and axis remapping per game, with a clear way to reset a game's changes.
- [ ] Add touch-game mapping with the stock Thor mapper's useful features. Compare stock behavior first, then implement and test each mapping type on-device.
- [ ] Add configurable haptic feedback, including subtle feedback when a trigger is pressed. Check the Thor's haptic device capabilities and keep feedback off unless explicitly enabled.
- [ ] Merge the CocoonFE Advanced Device Control fix from the user's repository after reviewing its code and license. Investigate screenshot support separately.

## Other device issues

- [ ] Make SleepManager detect the lid on this LineageOS setup. Its 0.8.1 code cannot read the ROM's protected input sysfs and device nodes; investigate an Android hall-sensor fallback or a narrowly scoped bridge.
- [ ] Investigate Eden's rotated gyro controls without changing the sensor orientation for other apps.
- [ ] Continue fan noise and thermal testing on real hardware, including the new GPU scaling option.
- [ ] Check memory use on the 8 GB model and remove measurable overhead where possible.
- [ ] Restore stock-style OLED protection on LineageOS where feasible: investigate pixel shifting on both screens and a safe pixel refresh or cleanup option. Confirm the panel and display interfaces before implementing either feature.

## Interface idea

- [ ] Consider a modular bottom-screen menu if the control editor makes the current layout hard to navigate. This is optional.

The fork has a distinct Android package ID. CI artifacts use temporary debug keys; the local signing script uses a persistent fork key without uploading it. Version `2.3.0-fork.3` was installed; DMC3 game-file detection and the menu were checked on-device. Later changes require another build and test.
