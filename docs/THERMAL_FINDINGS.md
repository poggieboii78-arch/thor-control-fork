# Thor fan and heat findings

## Measured on this LineageOS Thor

With the Thor awake, unplugged, and set to Quiet, the USB supply reported `online=0` and the battery reported `Discharging`. The fan PWM was 51/255 while `usb-therm` read 43.049°C. The fan-bound CPU/GPU sensors were 44.9–49.1°C, below Quiet's first 50°C point, and the GPU clock was 220 MHz with adaptive GPU scaling enabled. The installed Quiet logic applies a 20% minimum as soon as the USB sensor reaches 43°C, including when no cable is attached. Twenty percent rounds to PWM 51, exactly matching the observed value.

The [LineageOS Thor fan issue](https://github.com/LineageOS/issues/issues/816) separately reports the early 43/45°C USB thermal trips and louder fan response under light load. The Thor's `pwmfan` hwmon device has `pwm1` but no tachometer reading, so PWM is not a measured RPM or sound level.

## Pending source change

When USB power is present, keep the 43/45°C USB override. While unplugged, begin its mild override at 48°C and stronger override at 52°C. The connector always requests full fan at 60°C, and the existing 90°C CPU/GPU safety response remains. This change is reversible with a module update or by selecting Auto, which leaves fan control to the kernel.

This change has **not** been built or tested on-device. A demanding game run is still needed before changing CPU clock behavior: the checked idle CPU frequency floors were 672 MHz on policy0 and 864 MHz on policy7, not maximum-locked. No CPU frequency change is proposed from the idle reading alone.
