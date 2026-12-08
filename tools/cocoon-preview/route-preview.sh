#!/system/bin/sh
set -eu

original=$1
replacement=$2
dispatcher=$3
trace_fail() { /system/bin/log -t CocoonXsuTrace "preview_stage=$1"; exit 2; }
expected=e7a433adc75f649d63d6e5c8b11971e34567625fa93396b952cb6d54c92b2d98

case "$dispatcher" in
  /data/user/0/rip.moth.cocoonshell/no_backup/enhanced-access/request-*/dispatch-*.sh) ;;
  *) trace_fail dispatcher_pattern ;;
esac
request_dir=${dispatcher%/*}
base=${request_dir%/*}
canonical_base=$(realpath "$base") || trace_fail base_realpath
canonical_dir=$canonical_base/${request_dir##*/}
[ "$(realpath "$request_dir")" = "$canonical_dir" ] || trace_fail request_dir_realpath
[ "$(realpath "$dispatcher")" = "$canonical_dir/${dispatcher##*/}" ] || trace_fail dispatcher_realpath
[ "$(realpath "$request_dir/request.json")" = "$canonical_dir/request.json" ] || trace_fail request_realpath
grep -qE '"op"[[:space:]]*:[[:space:]]*"frame"' "$request_dir/request.json" || exec /system/bin/sh "$dispatcher"

case "$original" in
  /data/user/0/rip.moth.cocoonshell/code_cache/ayn-helper-*.dex) ;;
  *) trace_fail helper_pattern ;;
esac
fallback() {
  /system/bin/log -t CocoonXsuTrace "preview_fallback=$1"
  exec /system/bin/sh "$dispatcher"
}
cache=$(realpath "${original%/*}") || fallback cache_path
resolved=$(realpath "$original") || fallback helper_missing
[ "$resolved" = "$cache/${original##*/}" ] || fallback helper_path
[ "$(sha256sum "$resolved" | cut -d ' ' -f 1)" = "$expected" ] || fallback helper_version

/system/bin/log -t CocoonXsuTrace "preview_stage=mount"
code=0
/data/adb/magisk/busybox unshare -m /system/bin/sh -c '
  /data/adb/magisk/busybox mount --make-rprivate / || exit 3
  /data/adb/magisk/busybox mount --bind "$2" "$1" || exit 3
  /system/bin/log -t CocoonXsuTrace "preview_stage=dispatch"
  exec /system/bin/sh "$3"
' route-preview "$resolved" "$replacement" "$dispatcher" || code=$?
[ "$code" -eq 0 ] || exit "$code"
result=$(grep -oE '"frame"[[:space:]]*:[[:space:]]*(true|false)' "$request_dir/result.json" 2>/dev/null || :)
/system/bin/log -t CocoonXsuTrace "preview_result=${result:-missing}"
