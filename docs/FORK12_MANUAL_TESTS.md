# fork.12 test checklist

This build retains the fork.11 changes already reported working. It adds a fan sensor-read fail-safe and a Quiet-mode filter for isolated low-temperature spikes; no new fix is claimed for independent display rates, SleepManager, or Eden gyro. Install only when requested, then check the following under ordinary use.

CI built and passed unit tests at `b00f003`. Both APKs were signed with the existing local fork key; the local Cocoon helper was included and the ZIP and SHA-256 checksum verified. The revised local archive is `out/ThorControl-fork.12-fan-test-cocoon-local.zip`; it has not been installed.

1. Select Quiet and compare short fan surges under the same game and power conditions. The experimental filter only affects the normal Quiet curve for brief CPU/GPU spikes below 80 °C; the original unfiltered and filtered emergency checks, USB-temperature overrides, and other profiles are unchanged. Sustained heat and the powered USB 43 °C override can still make the fan loud, so no change is expected in those cases. If the fan unexpectedly stays at full speed, note the situation and daemon log; do not disconnect or alter thermal sensors to reproduce it.
2. With the optional closed-lid guard enabled, repeat the charger wake and lid-open test. If an external display is available, check that intentional docked use is not put to sleep. Check repeated closed-lid wakes without blocking emergency or normal power controls.
3. While charging and using a game, check charging separation during the game and actual battery current or charge-counter recovery after returning Home. If convenient, test an unplug/reconnect and reboot; do not deliberately drain the battery below 20%. Android's Charging label alone does not confirm actual battery current.
4. From Cocoon, launch different games for the installed emulators and check the shown game and saved controller profile. Where practical, switch games inside the same emulator and note whether the name/profile updates or remains stale.
5. In an Eden game that uses motion, compare pitch and roll to the expected on-screen response; both installed variants were reported affected. This build does not alter gyro orientation.
6. In Cocoon, check game launch, Home preview delay, resume, close, companion-app closure, and moving a running game between screens. Record which work; the local preview helper is version-pinned.

Independent 120 Hz top / 60 Hz bottom and SleepManager lid support are not implemented in this build. Do not treat the displayed panel preference as proof of the active refresh rate.
