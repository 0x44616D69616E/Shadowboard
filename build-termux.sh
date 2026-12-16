#!/usr/bin/env bash
set -Eeuo pipefail
exec </dev/null
cd "$(dirname "$0")"
LOG="$HOME/shadowboard-v0316-build.log"
exec > >(tee "$LOG") 2>&1
stage=toolchain
trap 'rc=$?; echo "[!] Failed during $stage at line $LINENO (exit $rc). Log: $LOG" >&2; exit "$rc"' ERR
D=/sdcard/Download
[[ -d "$D" && -w "$D" ]]
for x in aapt2 javac java jar keytool d8 zipalign apksigner curl unzip zip sha256sum od; do
  command -v "$x" >/dev/null || { echo "Missing $x. Install Termux aapt (aapt2+zipalign), openjdk-21, d8, apksigner, curl, unzip, zip, coreutils."; exit 1; }
done
C="${SHADOWBOARD_CACHE:-$HOME/.cache/shadowboard-build}"; J="$HOME/android-sdk/platforms/android-35/android.jar"
mkdir -p "$C" "$(dirname "$J")"
export SHADOWBOARD_CACHE="$C"
stage=android-sdk
if ! unzip -tq "$J" >/dev/null 2>&1; then
  curl -fL --retry 3 https://dl.google.com/android/repository/platform-35_r02.zip -o "$C/platform.zip"
  ENTRY=$(unzip -Z1 "$C/platform.zip" | awk '/(^|\/)android\.jar$/ && !found {print;found=1}')
  test -n "$ENTRY"
  unzip -p "$C/platform.zip" "$ENTRY" > "$J.tmp"; unzip -tq "$J.tmp"; mv "$J.tmp" "$J"
fi
stage=router-download
bash prepare-router.sh
stage=qr-dependency
bash prepare-qr.sh
stage=unit-tests
bash tests/run.sh
stage=resources
mkdir -p build/{generated,classes,dex}
sed 's/<manifest xmlns:/<manifest package="org.shadowboard.app" xmlns:/' app/src/main/AndroidManifest.xml > build/AndroidManifest.xml
aapt2 compile --dir app/src/main/res -o build/resources.zip
aapt2 link -I "$J" --manifest build/AndroidManifest.xml --java build/generated --min-sdk-version 26 --target-sdk-version 35 --version-code 24 --version-name 0.3.16 -A app/src/main/assets -o build/unsigned.apk build/resources.zip
stage=javac
find app/src/main/java build/generated -name '*.java' > build/sources.txt
javac --release 17 -encoding UTF-8 -classpath "$J:app/libs/zxing-core-3.5.3.jar" -d build/classes @build/sources.txt
jar cf build/classes.jar -C build/classes .
stage=dex
d8 --min-api 26 --lib "$J" --output build/dex build/classes.jar app/libs/zxing-core-3.5.3.jar
(cd build/dex && zip -q -0 ../unsigned.apk classes*.dex)
stage=packaging-native-router
mkdir -p build/native/lib
cp -a app/src/main/jniLibs/. build/native/lib/
(cd build/native && zip -qr ../unsigned.apk lib)
unzip -tq build/unsigned.apk
for abi in arm64-v8a armeabi-v7a x86 x86_64; do unzip -Z1 build/unsigned.apk | grep -Fx "lib/$abi/librouter_i2pd.so"; done
stage=zipalign
zipalign -f 4 build/unsigned.apk build/aligned.apk
stage=signing
bash scripts/sign-suite.sh build/aligned.apk build/Shadowboard-v0.3.16.apk
stage=verification
apksigner verify --verbose --print-certs build/Shadowboard-v0.3.16.apk
zipalign -c 4 build/Shadowboard-v0.3.16.apk
unzip -tq build/Shadowboard-v0.3.16.apk
cp build/Shadowboard-v0.3.16.apk "$D/Shadowboard-v0.3.16.apk"
printf '\n[+] BUILD COMPLETE: %s\n' "$D/Shadowboard-v0.3.16.apk"
ls -lh "$D/Shadowboard-v0.3.16.apk"
