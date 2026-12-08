# thor-control-fork

A single Magisk module that brings the AYN Thor on LineageOS closer to stock, fixes bugs, and adds optional controls. Based on [timklop/thor-control](https://github.com/timklop/thor-control) for the AYN Thor on LineageOS 24 (Android 17). It is a **Magisk module**: the zip installs a root daemon and a system APK that draws the bottom-screen menu. This fork is experimental and is not affiliated with AYN, LineageOS, or the upstream project.

## What it does

- Opens a control menu on the bottom screen with the AYN button.
- Controls top and bottom brightness separately, controller routing, RGB stick lights, and fan profiles.
- Provides Game mode, recent apps, a dual-screen keyboard, and USB/Bluetooth gamepad mode.
- Applies the upstream memory-saving system tweaks, including zram compression and stopping unused services.
- Offers per-app and per-game **Xbox or Nintendo button layout** and **Both, Analog, or Digital triggers** in the Controller page when a supported emulator exposes a game-file URI. App defaults apply when a game has no override. Rules use LineageOS AynParts' joystick nodes and restore the previous settings when you leave an app. See the [emulator compatibility matrix](docs/EMULATOR_COMPATIBILITY.md).
- Offers **Allow GPU to scale** in the Game mode page. This releases a forced maximum GPU *minimum* clock when Game mode is not boosting. It does not cap the maximum GPU clock. The previous minimum is saved and restored when the option or module is disabled.
- Keeps CPU and GPU full-speed boosts opt-in on fresh installs. Existing saved settings are respected.
- Offers optional per-game **Mild** and **Strong** cooling choices for CPU, GPU, or both. These cap maximum clocks for the selected game or app, restore prior ceilings when it leaves, and start disabled. CPU Mild was verified to apply in BOTW, but it lowered FPS without much temperature benefit. A pending menu change moves these choices from Controller to Game mode settings.

## Fan and heat

Auto gives fan control to LineageOS. Quiet, Smart, Sport, Max, and custom curves drive the fan through Thor-Control. The 90°C full-speed safety response remains active. A heavy emulator can still reach high temperatures and make the fan loud on Quiet; use Auto or Smart for demanding games and reduce the emulator's workload if needed. The GPU scaling option can reduce heat when another service has unnecessarily pinned the GPU to its highest clock, but its effect depends on the game.

An unplugged idle check found Quiet forcing the fan to PWM 51/255 because the USB sensor reached 43°C, even though the CPU/GPU sensors were below Quiet's first curve point. Fork.5 raises that USB override threshold while unplugged and retains the powered and full-speed safety thresholds. See the [thermal findings](docs/THERMAL_FINDINGS.md); its sound reduction still needs a direct device check.

In BOTW on Eden Duo, the CPU reached 94.7°C and the existing 90°C full-speed fan response ran at PWM 255. CPU Mild reduced FPS but left the hotspot near 94°C, so it is not recommended as a BOTW cooling fix. The stock fan-control sensor and curve still need comparison before revising this fork's fan behavior.

## Controller notes

On this Thor, LineageOS exposes layout as `xbox` or `nintendo` and trigger mode as `both`, `analog`, or `digital`. If an app ignores L2/R2, try Both. If an emulator's menus move by themselves, check the idle stick and trigger readings and run **LineageOS Settings → Gamepad → Joystick calibration**. The Controller page links to those settings. Changing calibration may leave old axis values cached until you move and release the controls once.

The lid switch is present as `SW_LID` on `gpio-keys`, and Android also exposes a hall-effect sensor. Thor-Control can read the switch as root. **SleepManager lid detection is not fixed by this fork yet**: SleepManager 0.8.1 checks sysfs and `/dev/input`, which this ROM's SELinux policy blocks for ordinary apps. A compatible fix needs a sensor-service fallback in SleepManager or a narrowly scoped bridge; granting every app access to raw input devices is not an acceptable default. Eden's rotated gyro controls are also an Eden-side issue; changing the Thor-wide sensor orientation would affect other apps.

Per-game detection uses the game file URI in an emulator's Android launch task. It works for games launched through a file intent (as observed with CocoonFE and DMC3). Switching games entirely inside an existing emulator task may leave that launch URI unchanged, so confirm the displayed game name before relying on its automatic rule. The expanded emulator matches in fork.5 still need menu checks.

Touch-game button mapping is not implemented yet.

## Install and update

Requires an AYN Thor with LineageOS 24, Magisk, and a compatible signed build. Build this fork with JDK 17 and the Android SDK:

```sh
./build-module.sh
```

This produces `out/ThorControl-magisk.zip`. Once its APK signature is compatible with your installation, install it from **Magisk → Modules → Install from storage**, then reboot. The AYN button opens the menu. Thor Keyboard can be selected in Android keyboard settings. The module keeps its settings in `/data/adb/thorctl/config.json`.

The [GitHub Actions build](.github/workflows/build-module.yml) produces a downloadable Magisk zip as a workflow artifact. The fork uses the Android package ID `io.github.poggieboii78arch.thorcontrol`, separate from the original `com.thorctl`, because the original APK's signing key is unavailable. The Magisk module ID and `/data/adb/thorctl/config.json` stay the same. Android keyboard and accessibility selections will need to be switched to the fork app after migration.

CI currently falls back to a temporary debug signing key. Its artifact is a **test build**, not an install-ready update: later CI runs would use different keys and could not update it. A persistent fork key is kept locally and is not uploaded to GitHub. The CI zip can be re-signed locally with [`tools/sign-ci-module.sh`](tools/sign-ci-module.sh), which signs and verifies both APKs using that key. Back up the key and password; losing them prevents future updates under this package ID. Fork version `2.3.0-fork.5` is installed on the user's Thor.

To remove the fork, disable or remove it in Magisk and reboot. The module restores saved fan trips, clock settings, controller overrides, and stopped services as it exits.

## Useful controls

| Shortcut | Action |
|---|---|
| AYN | Open or close the bottom-screen menu |
| AYN + D-pad up/down | Route controller to top/bottom screen |
| AYN + D-pad left/right | Follow focus |
| AYN + B/X | Move app down/up |
| AYN + Y | Toggle Game mode |
| AYN + L1/R1 | Bottom brightness |
| AYN + L2/R2 | Top brightness |
| Hold Home | Recent apps |

See [How it works](docs/HOW-IT-WORKS.md) for implementation details inherited from upstream. Logs are in `/data/adb/thorctl/daemon.log` and `logcat -s thorctld`.

## Status and risk

This fork changes hardware controls and system behavior with root privileges. **Use it at your own risk**, keep a way to disable the module from Magisk/recovery, and test changes before relying on them. The current source builds in GitHub Actions, and the locally signed zip passes signature and archive checks. It has **not been installed or tested on-device** as an updated module.

Development and analysis of this fork were assisted by **OpenAI Codex and other LLM tools**. Code, behavior, and device safety still require human review and real-device testing.

## Credits

- **[timklop/thor-control](https://github.com/timklop/thor-control)** and its contributors created the original Magisk module, daemon, app, and interface that this fork builds on.
- **[poggieboii78-arch](https://github.com/poggieboii78-arch)** maintains this fork and supplied the device testing, bug reports, and feature direction.
- **[LineageOS android_hardware_ayn](https://github.com/LineageOS/android_hardware_ayn)** provides the AYN controller layout, trigger, and calibration interface used by the per-app controls.
- **OpenAI Codex/LLM-assisted development** helped research and implement the fork changes. These tools are not the upstream author or a substitute for testing.

## CocoonFE on LineageOS

The release bundles the XSU shim for Cocoon's Enhanced Device Access. Magisk handles root authorization. Disable a standalone Cocoon XSU module before rebooting with Thor-Control as the sole provider.

The Cocoon 3.12 Home thumbnail uses an optional locally patched helper. If you have the tested patched DEX, run `tools/package-cocoon-preview.sh release.zip helper-patched.dex personal.zip` to put it in the same installable Magisk ZIP. The release does not distribute the patched DEX. See the [preview findings](docs/COCOON_HOME_PREVIEW.md).
