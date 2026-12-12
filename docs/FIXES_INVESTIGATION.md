# Fixes and compatibility investigation

## Charging separation

With fork.11 installed, the Thor was connected to external power and no game was confirmed active. Read-only samples showed `charging_enabled=1`, `restrict_chg=0`, battery status Charging and positive reported battery current (roughly 2.9–4.3 A); the charge counter rose across the short sample. This supports recovery in that observed state, but it does not replace a controlled game-to-Home transition, a physical unplug/reconnect, a reboot test while separation was active, or a below-20% test. Automated fake-control tests cover ownership and restore decisions. No charging controls were written during this investigation.

## Emulator profiles

The installed packages inspected include ARMSX2 Nightly, Eden Nightly, Eden Duo, AzaharPlus (`io.github.lime3ds.android`), and WatermelonDS (`me.magnum.melondualds`). The current mapping already recognizes all five. [melonDS's documented frontend contract](https://github.com/rafaelvcaetano/melonDS-android#integration-with-third-party-frontends) uses a game URI in intent data or legacy `uri`/`PATH` extras; the existing parser supports those. [Azahar's documented frontend launch](https://github.com/azahar-emu/azahar/issues/736) also supplies an `EmulationActivity` URI. Android task launch data can remain stale when a title is changed inside an existing emulator activity. No general public current-title API was identified; do not infer a new title from a stale URI. Physical game-launch and in-app-switch checks remain necessary. See [the compatibility matrix](EMULATOR_COMPATIBILITY.md).

## Fan and heat

[LineageOS issue #816](https://github.com/LineageOS/issues/issues/816) and its linked device tree report USB thermistor trips at 43/45 °C and high cooling states. Its stock-firmware comparisons are contributor observations rather than proof of the particular stock build's filtering, hysteresis, or fan RPM. Thor-Control's existing custom profile filters the hottest discovered CPU/GPU fan-bound readings and separately considers USB temperature; it has distinct behavior when USB power is present. Stock sensor selection, filtering, and hysteresis remain unresolved without matching stock firmware or controlled stock captures.

A fail-safe was added to the development build: an empty, unreadable, or implausible CPU/GPU or USB sensor set is no longer treated as 0 °C. If the kernel is already controlling the fan, the daemon leaves it in control; if Thor-Control is driving the fan, it requests full speed until readings recover. The guard does not change thermal trips or curve thresholds. Existing custom fan profiles do temporarily adjust fan-bound kernel trip points and drive PWM; CPU/GPU throttling trips are separate. The guard has not been tested by faulting real hardware sensors.

A later plugged-in, roughly 55-second read-only sample showed fan PWM changing from 0 to 51 when USB temperature crossed 43 °C; fan-bound CPU/GPU readings were roughly 44–47 °C. This is consistent with the existing powered USB override; it does not identify the source of the connector heat. Fork.12 keeps that override unchanged. It experimentally filters isolated single-sample CPU/GPU spikes only for Quiet's normal curve while both the raw and original filtered readings are below 80 °C. At 80 °C or above the original curve input applies, and the original full-speed emergency checks, USB override, and missing-sensor fail-safe remain independent. This does not claim to make a sustained USB-override or high-temperature workload quieter. Inspired by a [separate Thor fan-controller experiment](https://github.com/lucker6/ayn-thor-gki/blob/main/device/baseline/FINDINGS.md), but not established as stock behavior.

## Independent refresh rates

The Thor advertises 60/120 Hz modes for both screens. A temporary bottom 60 Hz user preference was recognized but did not change its active 120 Hz mode with the top at 120 Hz. `dumpsys SurfaceFlinger` identifies the top panel as pacesetter and the bottom as follower. [AOSP's follower-mode selection](https://android.googlesource.com/platform/frameworks/native/+/58bca588b79f339a2ae26f4348b88ac93084e038/services/surfaceflinger/Scheduler/RefreshRateSelector.cpp) prefers matching the pacesetter, which is a plausible explanation; the exact installed build's complete scheduling path has not been proved. A preference is not evidence that the physical panel switched. No undocumented forced display commands or persistent changes were applied.

## Lid and SleepManager

Fork.11's optional root-side wake guard passed the initial user test. Repeated wakes and an external display still need physical checks. SleepManager's official app searches protected sysfs and input event devices, and its separately published helper protocol does not expose a lid-state command. Granting it the Thor's combined key/lid event node would expose unrelated input. An Android hall-sensor fallback needs app-side work and physical correlation with lid movements; a locally rebuilt app cannot update the official installation with a different signing key. See [lid findings](LID_AND_MEMORY_FINDINGS.md).

## Eden gyro

The current public Eden Android source reads `display.rotation`, changes its motion-orientation flag only for ROTATION_90 and ROTATION_270, and then swaps the X/Y sensor axes in both branches. The Thor reports a landscape-native display with logical rotation 0 and install orientation ROTATION_90. This mismatch is a plausible contributor, not a confirmed diagnosis of either installed Eden variant. Applying a system-wide sensor rotation would affect other apps. Fixing Eden's app-side transform and validating the expected physical axes needs a compatible Eden build and physical movement tests; no global sensor changes were made.

## Memory

A read-only launcher-time `dumpsys meminfo` sample of installed fork.11 reported approximately 40.6 MiB PSS for the app and 53.9 MiB for its root daemon, with about 4.85 GiB system memory available at the time. PSS apportions shared pages and changes with workload, so this is not a controlled comparison with fork.9. The app hosts the accessibility overlay while the separate daemon controls hardware. The existing Recents image-cleanup fix has not been measured under a controlled before/after workload; no baseline process was removed.

## Cocoon Enhanced Device Access

Cocoon's [official 3.1 notes](https://cocoon-shell.com/news/cocoon-3-1/) describe suspend/resume, Home navigation, closing games and companion apps, and swapping screens. The user previously confirmed game launch, close controls, and a Home preview with the local patched helper; the complete suspend/resume, companion-app closure, and swap-screen behavior have not been independently verified in this investigation. The installed Cocoon reports version 3.13; its bundled `assets/enhanced-access/classes.dex` has SHA-256 `e7a433adc75f649d63d6e5c8b11971e34567625fa93396b952cb6d54c92b2d98`, matching the wrapper's expected original helper. Recent logs show `observe`, `snapshot`, and `quit_confirmed` being sent to the original helper. This confirms routing, not that every feature succeeds.

| Capability | Evidence and status |
| --- | --- |
| Launch and Home navigation | Previously reported working by the user; no new run was initiated. |
| Last-frame preview | Previously reported working with the locally patched helper; first request failed before a retry succeeded, so delayed appearance remains unresolved. The 3.13 APK currently embeds the same original helper hash, but end-to-end behavior after its update has not been checked. |
| Close running game | Previously reported working; `quit_confirmed` was routed with process exit 0 during this investigation. Exit status alone does not verify the close result. |
| Companion-app closure | Described by Cocoon; not independently validated on this Thor. |
| Suspend/resume and Home-to-game | Described by Cocoon; actual process-freeze semantics and end-to-end behavior have not been established here. |
| Swap screens | Described by Cocoon; the helper contains display-move operations, but this path has not been verified on this Thor. |
| Other or future operations | Unknown. Unrecognized operations are delegated to Cocoon's original dispatcher; routing alone does not prove compatibility. |

For preview delay, the previous trace found the first frame request returned false and a retry returned true. The cached-snapshot API mismatch and bitmap conversion were fixed in the personal patched helper, but the trace does not establish whether delay comes from Android snapshot timing, Cocoon's retry policy, capture conditions, or application state. The personal DEX is version-pinned and stays local; do not distribute it or claim other capabilities work without testing.
