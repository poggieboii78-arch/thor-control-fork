# thor-control-fork roadmap

This tracks requested work. Features listed here are plans, not claims about the current module.

## Next controller work

- [ ] Expand the per-game controller controls into a Steam Deck-style editor. The existing per-app Xbox/Nintendo layout and trigger mode are the starting point.
- [ ] Add controller button and axis remapping per game, with a clear way to reset a game's changes.
- [ ] Add touch-game mapping with the stock Thor mapper's useful features. Compare stock behavior first, then implement and test each mapping type on-device.
- [ ] Add configurable haptic feedback, including subtle feedback when a trigger is pressed. Check the Thor's haptic device capabilities and keep feedback off unless explicitly enabled.
- [ ] Merge the CocoonFE Advanced Device Control fix from the user's repository after reviewing its code and license. Investigate screenshot support separately.

## Other device issues

- [ ] Make SleepManager detect the lid on this LineageOS setup, if its input access can be fixed without breaking sleep behavior.
- [ ] Investigate Eden's rotated gyro controls without changing the sensor orientation for other apps.
- [ ] Continue fan noise and thermal testing on real hardware, including the new GPU scaling option.
- [ ] Check memory use on the 8 GB model and remove measurable overhead where possible.
- [ ] Restore stock-style OLED protection on LineageOS where feasible: investigate pixel shifting on both screens and a safe pixel refresh or cleanup option. Confirm the panel and display interfaces before implementing either feature.

## Interface idea

- [ ] Consider a modular bottom-screen menu if the control editor makes the current layout hard to navigate. This is optional.

The fork now has a distinct Android package ID for its signing migration. CI artifacts use temporary debug keys; the local signing script uses a persistent fork key without uploading it. A signed module zip has passed archive and APK signature checks. The updated module remains untested on-device.
