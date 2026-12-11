# Thor charging investigation

## Scope and live state

Read-only investigation on 2026-12-11, AYN Thor `odin2thor`, LineageOS 24 / Android 17, kernel `5.15.223-g5646ff2f4a18`. The current Android build fingerprint is spoofed, so it is not evidence of stock firmware. Wireless ADB was already enabled. No charging settings were changed during this investigation.

The charger reported USB PD, roughly 8.86 V and 0.82 A (7.2 W) in the final snapshot, with a reported input current limit of 2.77 A. Battery capacity was 56%, voltage 3.979 V, temperature 31°C, status `Charging`, current 0 µA, and charge counter 3,462,538 µAh. Framework thermal severity was 0 at the baseline. The charge counter decreased from 3,464,392 to 3,462,538 µAh across earlier observations, but the samples used different workloads and do not establish an average charging or discharge rate.

The live restriction controls read `charging_enabled=1`, `restrict_chg=0`, and `restrict_cur=9000000`. The stock AYN setting `is_charging_separation` was absent. LineageOS's charging controller reported `Enabled: false`, provider `Toggle`, and no active limit. Its vendor charging HAL reported supported-mode bitmask `3`, meaning both TOGGLE and BYPASS in the published AIDL contract. It reported charging enabled. Android status, HAL enablement, and an actual battery current are different measurements.

## Source findings

- The [LineageOS AYN common device configuration](https://github.com/LineageOS/android_device_ayn_qcs8550-common/blob/lineage-24.0/common.mk) builds the Lineage health service and explicitly selects `/sys/class/qcom-battery/charging_enabled`. The [HAL contract](https://github.com/LineageOS/android_hardware_lineage_interfaces/blob/lineage-24.0/health/aidl/vendor/lineage/health/IChargingControl.aidl) exposes charging enablement and supported modes. The [mode definition](https://github.com/LineageOS/android_hardware_lineage_interfaces/blob/lineage-24.0/health/aidl/vendor/lineage/health/ChargingControlSupportedMode.aidl) describes BYPASS as allowing battery bypass when charging stops. This is official software support, not a direct measurement of current flow.
- [OdinTools](https://github.com/langerhans/OdinTools/blob/master/app/src/main/java/de/langerhans/odintools/tools/SettingsRepo.kt), an AYN Odin utility, implements separation by setting `is_charging_separation`, `restrict_cur=1000`, and `restrict_chg=1`. This is evidence of that utility's approach, not proof of the Thor stock vendor service's implementation. The Thor stock service and firmware were not available to inspect.
- The [AYN LineageOS kernel driver](https://github.com/LineageOS/android_kernel_ayn_qcs8550/blob/lineage-24.0/drivers/power/supply/qti_battery_charger.c) sends charge-current limit requests through Qualcomm PMIC GLINK. The active device tree identifies `kernel/ayn/qcs8550` as its kernel source. Actual firmware decisions and the applied FCC are not exposed by the inspected nodes.

## Significant possible driver ordering issue

In `charging_enabled_store`, writing `0` sends FCC 0 and sets the restriction flag and stored restriction to 0. On a subsequent write of `1`, the code calls `__battery_psy_set_charge_current(thermal_fcc_ua)` **before** clearing the restriction flag and restoring the stored restriction. That function clamps the requested current to the existing restricted current while the flag is set. Therefore, from source, a 0→1 transition can send FCC 0 again while the readback becomes `charging_enabled=1`. A later write or thermal event may alter the applied limit. This is a plausible explanation for an enabled readback with no charging, but the actual FCC could not be read from available interfaces, so it is not confirmed on this running build.

An earlier test in this task did perform 0→1 writes before this ordering was identified. Battery current was already near zero before the first test, so the test cannot establish when the behavior began. It may have left an applied restriction even though the visible settings were restored. Do not repeat writes solely to diagnose this without an explicitly approved controlled recovery and a verified rollback strategy.

## Hypotheses and remaining evidence

- **Power-path behavior:** USB supplies several watts while reported battery current is near zero. Supported by simultaneous measurements, but it does not identify which component controls battery charging.
- **A charging restriction:** The Lineage controller is disabled and the driver flags report unrestricted. The driver ordering issue above means those flags do not rule out an earlier FCC 0 request. Actual firmware FCC remains unknown.
- **Insufficient input power:** Current input draw was well below the advertised input limit during sampled moments. That argues against a continuously saturated USB input in those moments, but does not rule out short peaks, charger limits elsewhere, or a changing workload.
- **Telemetry:** Battery current frequently reads exactly 0 while Android says Charging. The charge counter moved slightly across the session. These signals do not resolve whether zero reflects actual current, firmware behavior, stale updates, or sensor granularity. `power_now` was not reconciled against voltage × current, so it should not be used as a battery wattage without further validation.
- **Stock implementation:** The OdinTools path is documented above, but the exact Thor stock service, thresholds, sleep behavior, and hardware power path need a stock firmware image or vendor documentation.

The official HAL advertises bypass support, and its control maps to the AYN kernel node. A safe always-on app toggle still needs verified enable and recovery behavior on this kernel, handling of low battery and disconnect/reboot, and coordination with the existing Lineage charging controller. No new toggle has been implemented.

## Authorized recovery test

On 2026-12-11, with the user's approval, one `setChargingEnabled(true)` request was sent through the official LineageOS HAL while the reported control was already enabled and `restrict_chg` was 0. Before the request, USB input current was about 0.88 A at 8.86 V, battery current read 0 µA, and the charge counter was 3,462,538 µAh. Within six seconds of the request, USB input rose to about 2.59 A and battery current to about 3.81 A. The charge counter rose to 3,495,921 µAh and capacity moved from 56% to 57% over the following 41 seconds. Battery temperature was 31°C and framework thermal severity 0 at the follow-up.

The change supports the suspected lingering zero-current limit. It does not prove which earlier event first caused it, since near-zero current was observed before the prior control experiments. Normal charging has been restored. Any future bypass implementation must address the kernel's 0→1 ordering issue and validate the actual recovered charging behavior, in addition to coordinating with LineageOS's charging controller.
