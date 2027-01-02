#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
DOWNLOADS="${1:-$HOME/storage/downloads}"
ASSETS="$ROOT/app/src/main/assets/termux"
mkdir -p "$ASSETS"

for arch in aarch64 arm; do
  src="$DOWNLOADS/bootstrap-$arch.zip"
  if [[ ! -s "$src" ]]; then
    echo "Missing $src" >&2
    echo "Download the sora-termux-bootstrap artifact from the GitHub Actions run first." >&2
    exit 1
  fi
  cp "$src" "$ASSETS/bootstrap-$arch.zip"
done

if [[ -f "$DOWNLOADS/SHA256SUMS" ]]; then
  (cd "$DOWNLOADS" && sha256sum -c SHA256SUMS)
fi

echo "Sora Termux bootstrap assets installed in: $ASSETS"
echo "Now build Sora with: ./gradlew --no-daemon assembleDebug"
