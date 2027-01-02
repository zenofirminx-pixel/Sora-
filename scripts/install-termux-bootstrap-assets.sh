#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
DOWNLOADS="${1:-$HOME/storage/downloads}"
ASSETS="$ROOT/app/src/main/assets/termux"

for arch in aarch64 arm; do
  src="$DOWNLOADS/bootstrap-$arch.zip"
  if [[ ! -s "$src" ]]; then
    echo "ERROR: missing real bootstrap archive: $src" >&2
    echo "Run the 'Build Sora Termux bootstrap' GitHub Actions workflow," >&2
    echo "download its sora-termux-bootstrap artifact, and extract it into $DOWNLOADS." >&2
    exit 1
  fi
done

if [[ -f "$DOWNLOADS/SHA256SUMS" ]]; then
  (cd "$DOWNLOADS" && sha256sum -c SHA256SUMS)
else
  echo "ERROR: SHA256SUMS is missing; refusing unverified bootstrap archives." >&2
  exit 1
fi

mkdir -p "$ASSETS"
install -m 0644 "$DOWNLOADS/bootstrap-aarch64.zip" "$ASSETS/bootstrap-aarch64.zip"
install -m 0644 "$DOWNLOADS/bootstrap-arm.zip" "$ASSETS/bootstrap-arm.zip"

test -s "$ASSETS/bootstrap-aarch64.zip"
test -s "$ASSETS/bootstrap-arm.zip"

echo
echo "Verified Sora bootstrap assets:"
ls -lh "$ASSETS/bootstrap-aarch64.zip" "$ASSETS/bootstrap-arm.zip"
echo
echo "Both real ARM bootstrap archives are now inside the Android assets."
echo "Build Sora with: ./gradlew --no-daemon assembleDebug"
