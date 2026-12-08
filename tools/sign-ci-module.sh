#!/bin/sh
# Re-sign the APKs in a CI-built Magisk zip with a persistent local PKCS#12 key.
set -eu

if [ "$#" -ne 4 ]; then
  echo "usage: $0 ci-module.zip keystore.p12 password-file output-magisk.zip" >&2
  exit 2
fi

ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
INPUT=$(realpath "$1")
KEYSTORE=$(realpath "$2")
PASSWORD_FILE=$(realpath "$3")
OUTPUT=$(realpath -m "$4")
mkdir -p "$(dirname "$OUTPUT")" "$ROOT/out/tools"

APKSIG_JAR=${APKSIG_JAR:-$ROOT/out/tools/apksig-9.5.1.jar}
if [ ! -f "$APKSIG_JAR" ]; then
  curl -fsSL 'https://dl.google.com/dl/android/maven2/com/android/tools/build/apksig/9.5.1/apksig-9.5.1.jar' \
    -o "$APKSIG_JAR"
fi
echo "7ae2e5980c77d853e3513074ee7c822bbdcdcde1668889d17faa7fe8bc8aa821  $APKSIG_JAR" | sha256sum -c - >/dev/null

JAVA=${JAVA:-${JAVA_HOME:+$JAVA_HOME/bin/java}}
JAVAC=${JAVAC:-${JAVA_HOME:+$JAVA_HOME/bin/javac}}
JAVA=${JAVA:-java}
JAVAC=${JAVAC:-javac}

WORK=$(mktemp -d)
trap 'rm -rf "$WORK"' EXIT HUP INT TERM
mkdir -p "$WORK/stage" "$WORK/classes"
unzip -q "$INPUT" -d "$WORK/stage"
"$JAVAC" -cp "$APKSIG_JAR" -d "$WORK/classes" "$ROOT/tools/LocalApkSigner.java"

sign_apk() {
  relative=$1
  "$JAVA" -cp "$APKSIG_JAR:$WORK/classes" LocalApkSigner \
    "$KEYSTORE" "$PASSWORD_FILE" thorctl-fork \
    "$WORK/stage/$relative" "$WORK/signed.apk"
  mv "$WORK/signed.apk" "$WORK/stage/$relative"
}

sign_apk system/app/ThorControl/ThorControl.apk
sign_apk system/product/overlay/ThorControlFrameworkOverlay.apk

(cd "$WORK/stage" && zip -qr9 "$WORK/module.zip" .)
unzip -t "$WORK/module.zip" >/dev/null
mv "$WORK/module.zip" "$OUTPUT"
sha256sum "$OUTPUT"
