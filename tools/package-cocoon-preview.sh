#!/bin/sh
set -eu
[ "$#" -eq 3 ] || { echo "Usage: $0 release.zip local-patched-helper.dex output.zip" >&2; exit 2; }
input=$(realpath "$1")
helper=$(realpath "$2")
output=$(realpath -m "$3")
[ ! -e "$output" ] || { echo "Output already exists" >&2; exit 2; }
tools_dir=$(CDPATH= cd -- "$(dirname "$0")" && pwd)
expected=3440f437f9ad377e82373f5f11c7a7d7b3e07700ec48072384472a2fe78a651d
[ "$(sha256sum "$helper" | cut -d ' ' -f 1)" = "$expected" ] || { echo "Expected the tested Cocoon 3.12 patched helper" >&2; exit 2; }
stage=$(mktemp -d)
trap 'rm -rf "$stage"' EXIT
unzip -q "$input" -d "$stage"
grep -qx 'id=thorctl' "$stage/module.prop"
grep -qx 'version=2.3.0-fork.6' "$stage/module.prop"
destination="$stage/system/product/etc/thorctl-cocoon"
mkdir -p "$destination"
cp "$helper" "$destination/helper-patched.dex"
cp "$tools_dir/cocoon-preview/route-preview.sh" "$destination/"
cp "$tools_dir/cocoon-preview/xsu" "$stage/system/product/bin/xsu"
chmod 755 "$stage/system/product/bin/xsu"
chmod 444 "$destination/helper-patched.dex"
sed -i '/set_perm_recursive/a set_perm "$MODPATH/system/product/etc/thorctl-cocoon/helper-patched.dex" 0 0 0444' "$stage/customize.sh"
sed -i 's/^version=.*/version=2.3.0-fork.6-cocoon-local/' "$stage/module.prop"
(cd "$stage" && zip -qr9 "$output" .)
unzip -tq "$output"
