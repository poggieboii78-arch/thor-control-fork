# Thor fan and heat findings

## Measured on this LineageOS Thor

With the Thor awake, unplugged, and set to Quiet, the USB supply reported `online=0` and the battery reported `Discharging`. The fan PWM was 51/255 while `usb-therm` read 43.049°C. The fan-bound CPU/GPU sensors were 44.9–49.1°C, below Quiet's first 50°C point, and the GPU clock was 220 MHz with adaptive GPU scaling enabled. The installed Quiet logic applies a 20% minimum as soon as the USB sensor reaches 43°C, including when no cable is attached. Twenty percent rounds to PWM 51, exactly matching the observed value.

The [LineageOS Thor fan issue](https://github.com/LineageOS/issues/issues/816) separately reports the early 43/45°C USB thermal trips and louder fan response under light load. The Thor's `pwmfan` hwmon device has `pwm1` but no tachometer reading, so PWM is not a measured RPM or sound level.

## Pending source change

When USB power is present, keep the 43/45°C USB override. While unplugged, begin its mild override at 48°C and stronger override at 52°C. The connector always requests full fan at 60°C, and the existing 90°C CPU/GPU safety response remains. This change is reversible with a module update or by selecting Auto, which leaves fan control to the kernel.

This change has **not** been built or tested on-device. The checked idle CPU frequency floors were 672 MHz on policy0 and 864 MHz on policy7, not maximum-locked. No CPU frequency change is proposed from the idle reading alone.

## DMC3 running in ARMSX2 Nightly

On 2026-12-08, DMC3 was active on the top screen with the Thor unplugged, battery discharging, and Quiet selected. Six samples over roughly 50 seconds showed CPU fan-bound sensors at 49.9–53.1°C, GPU sensors at 47.3–49.3°C, and USB sensor at 44.1–44.6°C. The fan stayed at PWM 51/255. A follow-up reading about two minutes after the first sample showed CPU 55.1°C, GPU 50.5°C, USB 44.9°C, and the same PWM 51. The battery temperature was 28.0°C. Battery current varied from about 0.9 to 1.4 A discharge, so those spot readings do not establish average drain.

Game mode's CPU and GPU boosts were disabled. The GPU clock was 220 MHz with a 124.8–680 MHz allowed range; CPU policy0 had a 672 MHz floor, policy3 a 1.536 GHz floor, and policy7 an 864 MHz floor. The higher policy3 floor may come from the vendor performance service; this sample does not establish that it is a bug or that lowering it would help without affecting gameplay. No CPU clock change is planned from these readings.

At 55°C, Quiet's CPU/GPU curve may still request the fan's minimum spinning PWM of 40 even after the unplugged USB override is raised. The pending change is expected to remove the forced PWM 51 at these USB temperatures, but the sound reduction must be checked on the actual device after a later build. It is not a promise of a silent fan during DMC3.

## Kirby Triple Deluxe running in AzaharPlus

On 2026-12-08, AzaharPlus's `EmulationActivity` was active with Kirby's `.3ds` file URI in its Android task. The Thor was unplugged, Quiet was selected, and Game mode was off. The first reading shortly after changing games showed CPU 58.2°C, GPU 51.7°C, USB 45.8°C, battery 29°C, and fan PWM 207/255. The fan then fell to PWM 102 and later 51; roughly two minutes after the first reading, CPU was 51.1°C, GPU 46.9°C, USB 44.0°C, GPU clock 220 MHz, GPU load 13%, and battery discharge about 0.7 A at that instant.

The brief PWM 207 spike is real but its cause is not established by these snapshots. It may have preceded the first temperature reading or come from a fan-control transition. The pending USB threshold change alone should **not** be assumed to fix that startup spike. A later build should log requested PWM and actual PWM during game launches before adjusting the ramp-down or kernel handoff logic.

## Super Mario 3D World + Bowser's Fury running in Eden Nightly

On 2026-12-08, Eden Nightly's `EmulationActivity` held a `.nsp` URI for Mario in its Android task. The Thor was unplugged, Quiet was selected, Game mode was off, and adaptive GPU scaling was enabled. Over roughly a minute of gameplay, CPU sensors reached 79.2°C, GPU sensors reached 75.7°C, and USB temperature rose from 50.5°C to 55.3°C. The fan read PWM 102–112/255. The GPU clock was 680 MHz with 96–97% reported load during the five follow-up samples. Battery temperature was 30°C and instantaneous discharge was around 2.2–2.4 A.

At this load the pending unplugged USB threshold change still requests at least 40% fan because USB is above its proposed 52°C strong-override threshold. It should not be expected to quiet this game. The temperatures stayed below the 90°C CPU/GPU full-fan safety point during these snapshots, but the sample does not establish a sustained thermal ceiling or frame-rate effect.

## Breath of the Wild running in Eden Duo

On 2026-12-08, Eden Duo's `EmulationActivity` held BOTW's `.nsp` URI in its Android task. The Thor was unplugged, Quiet was selected, Game mode was off, and adaptive GPU scaling was enabled. The first active-game reading showed CPU 94.7°C, GPU 73.0°C, USB 55.6°C, battery 30°C, GPU 680 MHz at 70% reported load, discharge about 2.9 A, and fan PWM 255/255. Roughly 45 seconds later, CPU still read 94.3°C and fan PWM remained 255. This confirms the existing 90°C full-speed fan response was active. It does not by itself establish the cause of the heat or whether Eden Duo was throttling.

The game was moved to Home over ADB after the second high reading. The next reading, with CocoonFE foreground, showed CPU 63.0°C, GPU 56.4°C, USB 55.0°C, and PWM 123. No clock or fan setting was changed.

## Pending per-game underclock source change

The Thor reports CPU hardware maxima of 2.016 GHz (policy0), 2.803 GHz (policy3), and 3.187 GHz (policy7). Its GPU advertises 680, 615, 550, 475, 401, 348, 295, 220, and 124.8 MHz steps. The new, off-by-default choices let each game cap CPU only, GPU only, or both, using the highest advertised step at or below 91% of each maximum for Mild and 82% for Strong. On this Thor, a GPU cap would be 615 or 550 MHz. CPU step choices vary by policy. The module saves the previous ceilings before writing any cap and restores them on game exit, daemon restart, or module shutdown. If another component has already set a stricter ceiling, the limiter does not raise it.

These are performance tradeoffs, not a proven BOTW fix. Mario used nearly all of the GPU at 680 MHz, so a GPU cap could lower its frame rate. BOTW reached 94.7°C with CPU/GPU boosts already off; CPU Mild is the first preset to compare, but it may also slow emulation. The next build needs on-device temperature and frame-rate comparisons before recommending a preset.

## Fork.12 Quiet test: BOTW and CPU floor readings

On 2026-12-12, the user reported that the brief-spike change did not address the loud fan. During Eden Duo BOTW gameplay, unplugged, four snapshots showed fan-bound CPU sensors around 90–95 °C and fan PWM 255. GPU sensors were about 67–70 °C and the USB sensor rose from about 50.6 to 51.9 °C. These snapshots are consistent with the existing high-temperature full-fan response, not evidence that the short-spike filter should reduce it.

Four additional read-only samples over approximately 13 seconds showed the `policy0` minimum held at 2.016 GHz, `policy3` minimum at 2.7072 GHz, and `policy7` minimum at 1.1328 GHz; `/sys/kernel/msm_performance/parameters/cpu_min_freq` reported matching per-core floors. The configured Thor-Control Game mode CPU boost was off, and no Game mode marker was present. A vendor Qualcomm performance service was running, but these observations do not identify which client requested the floors or prove that lowering them would preserve performance or reduce temperatures. No frequency values, governors, or services were changed. A controlled comparison with the game in the background is the next useful check.

A later read during the same game showed `cpuss-0` at 85.2 °C and the fan-bound `cpu-1-9` at 94.7 °C; these are separate thermal zones and their exact physical meanings and sampling are not fully established. This illustrates why a CPU subsystem display can read lower than the hottest control input. It does not show which sensor stock AYN firmware uses for fan decisions. The [LineageOS fan issue](https://github.com/LineageOS/issues/issues/816) contains a contributor's comparison with stock OdinSettings fan behavior, but the stock sensor aggregation is not established by that report. A third-party dashboard using `cpuss-0-usr` for its display is not proof of stock fan-control behavior.

After the user returned to Cocoon Home with BOTW in the background, three samples showed policy0 minimum at 556.8 MHz, policy3 minimum at 614.4 MHz, and policy7 minimum at 864 MHz. `msm_performance` reported zero requested floors. The earlier in-game floors were 2,016 / 2,707.2 / 1,132.8 MHz respectively. In the Home samples, fan-bound CPU sensors were approximately 51–53 °C and PWM 51, though the game/Home comparison also changes workload, so it cannot isolate the effect of those floors. The evidence supports a foreground-linked performance request, not the identity of the requester or a proven thermal benefit from overriding it. No clock changes were made.

In an explicitly approved short BOTW comparison, the Qualcomm `msm_performance` minimum requests were temporarily cleared while CPU maximums, governors, fan thresholds and thermal controls were left alone. Five samples over roughly 18 seconds showed policy0's effective minimum falling from 2.016 GHz to 0.557–1.229 GHz, policy3 from 2.707 to 0.614 GHz, and policy7 to 0.864 GHz. The requests remained zero during the samples, but actual clocks still frequently reached their maximum under load. Fan-bound CPU readings stayed about 94–96 °C and PWM remained 255. This short window is inconclusive about a longer-term temperature or gameplay effect; it did not visibly reduce fan speed during the sample.

The automatic rollback initially failed because the saved sysfs string contained trailing whitespace, which the kernel rejected. An immediate corrected write restored the original per-core requests; a follow-up read confirmed the original values and effective policy minima. The temporary device script was removed. Any later test must normalize saved requests and verify restoration; do not assume the failed rollback succeeded.
