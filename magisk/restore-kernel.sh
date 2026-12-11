#!/system/bin/sh
# Hand the kernel back its defaults whenever thorctld is not running:
#  - fan trip points (saved by thorctld on first start each boot)
#  - CPU/GPU floors raised by game mode (saved before game mode writes them)
#  - optional per-game CPU/GPU clock ceilings
# Restore charging after the daemon exits. The AYN kernel needs two enable writes after a pause.
S=/dev/thorctl/charging-separation.active
if [ -f "$S" ]; then
  if echo 1 > /sys/class/qcom-battery/charging_enabled &&
     echo 1 > /sys/class/qcom-battery/charging_enabled &&
     [ "$(cat /sys/class/qcom-battery/charging_enabled)" = 1 ]; then
    rm -f "$S"
  fi
fi
F=/dev/thorctl/trips.orig
if [ -f "$F" ]; then
  while read -r path value; do
    [ -n "$path" ] && [ -n "$value" ] && echo "$value" > "$path"
  done < "$F"
fi

L=/dev/thorctl/cooling.orig
if [ -f "$L" ]; then
  restored=1
  while read -r path value; do
    case "$path" in
      /sys/devices/system/cpu/cpufreq/policy*/scaling_max_freq|/sys/class/kgsl/kgsl-3d0/devfreq/max_freq)
        case "$value" in
          ''|*[!0-9]*) restored=0 ;;
          *) echo "$value" > "$path" || restored=0 ;;
        esac
        ;;
    esac
  done < "$L"
  [ "$restored" = 1 ] && rm -f "$L"
fi

G=/dev/thorctl/game.orig
if [ -f "$G" ]; then
  while read -r path value; do
    [ -n "$path" ] && [ -n "$value" ] && echo "$value" > "$path"
  done < "$G"
  rm -f "$G"
fi

# Restore the user's LineageOS controller settings after a daemon crash or module removal.
C=/dev/thorctl/controller.orig
if [ -f "$C" ]; then
  while read -r path value; do
    case "$path" in
      /sys/class/moorechip-joystick/joystick/layout|/sys/class/moorechip-joystick/joystick/triggers)
        [ -n "$value" ] && echo "$value" > "$path"
        ;;
    esac
  done < "$C"
  rm -f "$C"
fi

# Restore the GPU minimum clock if adaptive scaling was active when the daemon stopped.
P=/dev/thorctl/gpu-floor.orig
if [ -f "$P" ]; then
  value=$(cat "$P")
  case "$value" in
    ''|*[!0-9]*) ;;
    *) echo "$value" > /sys/class/kgsl/kgsl-3d0/min_pwrlevel && rm -f "$P" ;;
  esac
fi
