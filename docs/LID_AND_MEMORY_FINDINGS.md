# Lid compatibility and memory investigation

## SleepManager

On the tested LineageOS Thor, SleepManager 0.8.1 cannot discover the protected input sysfs from its ordinary app domain. Its [LidMonitor](https://github.com/Baggio94/SleepManager/blob/main/app/src/main/java/com/med/sleepmanager/protection/LidMonitor.kt) discovers an event node there, reads it directly, and uses `getevent` for initial state. The Thor's `gpio-keys` event node includes both `SW_LID` and physical key events; making it readable to ordinary apps would expose more than lid state. SELinux was enforcing during the inspection.

Android's sensor service also advertises wakeup and non-wakeup ROHM sensors of vendor type `qti.sensor.hall_effect`, with no declared permission. It is not yet established that their values correspond to the lid, what open and closed values mean, or whether delivery is reliable while asleep. SleepManager does not currently use this interface. A future sensor-based change needs event correlation with the actual lid and an appropriate SleepManager-side implementation. A replacement APK signed by a different key cannot update the installed official app while preserving its normal update identity. Do not disable SELinux or grant apps access to the combined raw input node as a workaround.

## Memory

With the Thor at the launcher, `dumpsys meminfo` measured about 43–49 MiB proportional set size (PSS) for the Thor-Control app and 55 MiB for its root daemon. PSS is an estimate that apportions shared pages; it varies with workload and should not be read as a fixed RAM cost. The app process hosts the persistent accessibility overlay and keyboard integration, while the separate root daemon owns hardware controls. Removing either process without a functional replacement would break features.

The recents overlay releases its image list on normal close. The previous cleanup returned early when no dialog existed, however, allowing a pending decode to finish after cancellation or images to be retained if showing the dialog failed. Fork.10 invalidates pending work and clears the list in these cases. This targets a specific image retention path; no steady-state RAM saving has been measured, and the change does not claim a reduction in normal idle usage.
