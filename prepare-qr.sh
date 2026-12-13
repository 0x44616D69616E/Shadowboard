#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
CACHE="${SHADOWBOARD_CACHE:-$HOME/.cache/shadowboard-build}"
mkdir -p "$CACHE" app/libs app/src/main/assets
J="$CACHE/zxing-core-3.5.3.jar"
SHA=8d8064c1636fdaef7189dd9055c7d59950a8940a12f2293956446ec3c109fd82
verify(){ printf '%s  %s\n' "$SHA" "$1" | sha256sum -c --status; }
if ! verify "$J" 2>/dev/null; then
  curl -fL --retry 3 --connect-timeout 30 https://repo.maven.apache.org/maven2/com/google/zxing/core/3.5.3/core-3.5.3.jar -o "$J.tmp"
  verify "$J.tmp" || { echo 'QR dependency SHA-256 mismatch' >&2; exit 1; }
  mv "$J.tmp" "$J"
fi
cp "$J" app/libs/zxing-core-3.5.3.jar
cp licenses/Apache-2.0.txt app/src/main/assets/LICENSE-zxing.txt
while IFS= read -r entry; do
  case "$entry" in META-INF/LICENSE*|META-INF/NOTICE*) unzip -p "$J" "$entry" > "app/src/main/assets/zxing-$(basename "$entry")";; esac
done < <(unzip -Z1 "$J")
