# fork.12 test checklist

This build retains the fork.11 changes already reported working. It adds a fan sensor-read fail-safe; no new fix is claimed for independent display rates, SleepManager, or Eden gyro. Install only when requested, then check the following under ordinary use.

CI built and passed the unit tests at `a8e235d`. Both APKs were signed with the existing local fork key; the local Cocoon helper was included and the ZIP and SHA-256 checksum verified. The module has not been installed.

1. Open the bottom menu and check the lid sensor status, normal controls, and fan presets. With valid sensor readings the new fail-safe should not alter the selected curve. If the fan unexpectedly stays at full speed, note the situation and daemon log; do not disconnect or alter thermal sensors to reproduce it.
2. With the optional closed-lid guard enabled, repeat the charger wake and lid-open test. If an external display is available, check that intentional docked use is not put to sleep. Check repeated closed-lid wakes without blocking emergency or normal power controls.
3. While charging and using a game, check charging separation during the game and actual battery current or charge-counter recovery after returning Home. If convenient, test an unplug/reconnect and reboot; do not deliberately drain the battery below 20%. Android's Charging label alone does not confirm actual battery current.
4. From Cocoon, launch different games for the installed emulators and check the shown game and saved controller profile. Where practical, switch games inside the same emulator and note whether the name/profile updates or remains stale.
5. In an Eden game that uses motion, compare pitch and roll to the expected on-screen response; both installed variants were reported affected. This build does not alter gyro orientation.
6. In Cocoon, check game launch, Home preview delay, resume, close, companion-app closure, and moving a running game between screens. Record which work; the local preview helper is version-pinned.

Independent 120 Hz top / 60 Hz bottom and SleepManager lid support are not implemented in this build. Do not treat the displayed panel preference as proof of the active refresh rate.
