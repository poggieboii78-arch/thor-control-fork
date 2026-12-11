# thor-control-fork

A fork of [thor-control](https://github.com/timklop/thor-control) that aims to bring the AYN Thor on LineageOS closer to stock, fix device quirks, and add useful controls. It combines a Magisk module, a root service, and a bottom-screen control menu in one package. This is an independent, experimental project; it is not affiliated with AYN, LineageOS, or the upstream project.

## What this fork adds

Alongside the original Thor-Control menu and device controls, the fork adds:

- **Per-app and per-game controller choices:** save Xbox or Nintendo layouts and trigger modes for individual apps and supported emulator launches. You can also enable optional L2/R2 vibration.
- **Game mode options:** optional charging separation, GPU scaling, and per-game CPU/GPU cooling presets, with these settings grouped in the Game mode menu.
- **Display controls and fixes:** a 60/120 Hz choice for both screens and a fix for brightness sliders jumping during adjustment.
- **Cocoon compatibility:** a bundled XSU shim for Enhanced Device Access, so a separate XSU module is not needed. The tested patched Home-preview helper is local and is not included in the public release.
- **Fan tuning and bug investigation:** a Quiet fan adjustment for light unplugged use, plus documented heat, charging, and emulator compatibility findings. The full-speed fan safety response remains in place.

Fork.9 is the current release. Some changes remain experimental or need more testing; the details and limitations are below.

## Roadmap

The full [roadmap](https://github.com/poggieboii78-arch/thor-control-fork/blob/codex/signing-migration/docs/ROADMAP.md) separates fixes from new features and records what still needs testing. Current priorities include charging separation, emulator compatibility, fan and heat research, SleepManager lid detection, and memory use. Planned features include controller and touch mapping and investigation of OLED protection. Cocoon's delayed previews and wider Advanced Device Access compatibility are also on the roadmap.

## What's implemented

- **Bottom-screen controls:** open the menu with the AYN button; adjust each screen's brightness, fan profiles, RGB lights, controller routing, and other device options.
- **Display refresh:** choose 60 or 120 Hz in Game mode settings for the built-in screens. The user has confirmed the existing control works on the test device.
- **Game mode:** optional CPU/GPU boosts, GPU scaling, app cleanup, fan selection, and per-game cooling presets. Clock limits and fan settings are restored when the corresponding control is released. Cooling presets are optional and their effectiveness varies by game.
- **Charging separation:** an optional Game mode setting requests a pause in battery charging when Game mode is enabled and USB power is connected. Normal charging is requested when Game mode or the option is disabled, power is disconnected, or the battery falls below 20%. The user confirmed separation worked in fork.9. In that release it can stay active even when no game is open. An untested development change for fork.10 adds a visible-game condition; game detection may also identify a non-game app as a game.
- **Controller settings:** per-app and, for supported emulator launches, per-game Xbox/Nintendo layouts and trigger modes, plus optional L2/R2 vibration. Game-specific detection depends on the emulator's launch information; see the [compatibility matrix](https://github.com/poggieboii78-arch/thor-control-fork/blob/codex/signing-migration/docs/EMULATOR_COMPATIBILITY.md).
- **Other controls:** a dual-screen keyboard, recent apps, USB/Bluetooth gamepad mode, and inherited system memory tweaks. A recents image-cleanup fix in fork.10 has been built but not measured on-device.
- **Cocoon:** the module includes an XSU compatibility shim for Enhanced Device Access. Closing apps and Home previews worked in testing with a locally patched Cocoon 3.12 helper. The public release does **not** contain that patched helper; the stock helper may not produce the same preview. See [Cocoon preview findings](https://github.com/poggieboii78-arch/thor-control-fork/blob/codex/signing-migration/docs/COCOON_HOME_PREVIEW.md).

### Install

Requires an AYN Thor running LineageOS 24 and Magisk. Download the signed Magisk ZIP from [Releases](https://github.com/poggieboii78-arch/thor-control-fork/releases), install it through **Magisk → Modules → Install from storage**, and reboot. Disable a standalone Cocoon XSU module if using this module's shim. The fork uses a different Android package ID from upstream, so keyboard and accessibility selections may need to be switched after migration. Settings are stored in `/data/adb/thorctl/config.json`.

To build from source, configure JDK 17 and the Android SDK, then run `./build-module.sh`. The output is `out/ThorControl-magisk.zip`. Updates require a compatible APK signing key: CI may use a temporary debug key, while the fork's release APKs are signed locally. See [`tools/sign-ci-module.sh`](https://github.com/poggieboii78-arch/thor-control-fork/blob/codex/signing-migration/tools/sign-ci-module.sh).

## What's planned

- Better emulator and in-emulator game detection.
- SleepManager lid compatibility and an investigation of Eden's rotated gyro.
- More research into heat, fan noise, battery behavior, and memory use.
- A controller mapping editor and touch mapping with stock-like functionality.
- Investigate safe OLED protection options on both screens.
- Improve Cocoon's delayed previews and wider Advanced Device Access compatibility.

These are plans, not finished features. Follow the [roadmap](https://github.com/poggieboii78-arch/thor-control-fork/blob/codex/signing-migration/docs/ROADMAP.md) for the current details and status.

## Credits

- **[timklop/thor-control](https://github.com/timklop/thor-control)** and its contributors created the original module, daemon, app, and interface this fork builds on.
- **[poggieboii78-arch](https://github.com/poggieboii78-arch)** maintains the fork and provides device testing, reports, and direction.
- **[LineageOS android_hardware_ayn](https://github.com/LineageOS/android_hardware_ayn)** provides the AYN controller layout, trigger, and calibration interfaces used by the fork.
- **[lineage-cocoon-fix](https://github.com/poggieboii78-arch/lineage-cocoon-fix)** supplies the Cocoon XSU compatibility work bundled here.

## Warnings

**Use at your own risk.** The module runs as root and changes hardware controls and system behavior. Keep a way to disable it through Magisk or recovery, and test changes before relying on them. This is experimental software; keep your device and data backed up.

Fork.9 can keep charging separation active while Game mode is enabled even if no game is open. Fork.10's development changes for charging visibility and recents cleanup have been built and tested automatically but have **not** been tested on the Thor. Charging status and battery telemetry do not by themselves prove the hardware power path. The module retains its existing charging recovery and low-battery protections, but charging behavior still needs physical verification. The full-speed fan safety response remains in place. See the [charging investigation](https://github.com/poggieboii78-arch/thor-control-fork/blob/codex/signing-migration/docs/CHARGING_INVESTIGATION.md) and [thermal findings](https://github.com/poggieboii78-arch/thor-control-fork/blob/codex/signing-migration/docs/THERMAL_FINDINGS.md).

SleepManager lid detection remains unresolved on this LineageOS setup, and touch mapping is not implemented. Per-game matching depends on emulator support and can become stale when changing games inside an emulator. These limitations are tracked in the roadmap.

## LLM assistance

This fork has been researched, written, and debugged with assistance from **OpenAI Codex and other LLM tools**, alongside human direction and device testing. Generated code and conclusions can be wrong and require review and real-device validation.
