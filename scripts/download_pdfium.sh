#!/usr/bin/env bash
set -euo pipefail

# Download PDFium chromium/8230 from bblanchon/pdfium-binaries for Android ABIs.
# Commit this script, not the binaries.

RELEASE="chromium/8230"
BASE_URL="https://github.com/bblanchon/pdfium-binaries/releases/download/chromium%2F8230"

declare -A URLS=(
  ["armeabi-v7a"]="pdfium-android-arm.tgz"
  ["arm64-v8a"]="pdfium-android-arm64.tgz"
  ["x86_64"]="pdfium-android-x64.tgz"
)

declare -A SHA256=(
  ["armeabi-v7a"]="f570c5c92f8e199fac362122dab1743e7178c1a4670d763ea22b2d504cd31363"
  ["arm64-v8a"]="ed3c3ea004f2ebba30b1f9f3866a6fdf16895cf2be135a7d276441e10d07cae8"
  ["x86_64"]="922abf8b534ad141235f4b8ae42281782b48d7d9d17fc6f91bd290949bc4f1a1"
)

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
JNILIBS="$PROJECT_DIR/app/src/main/jniLibs"

mkdir -p "$JNILIBS"

for abi in "${!URLS[@]}"; do
  filename="${URLS[$abi]}"
  expected="${SHA256[$abi]}"
  url="$BASE_URL/$filename"
  tmpdir=$(mktemp -d)
  tarball="$tmpdir/$filename"

  echo "Downloading $filename for $abi..."
  curl -L -o "$tarball" "$url"

  actual=$(sha256sum "$tarball" | awk '{print $1}')
  if [ "$actual" != "$expected" ]; then
    echo "SHA256 mismatch for $filename: expected $expected, got $actual" >&2
    rm -rf "$tmpdir"
    exit 1
  fi
  echo "SHA256 verified for $filename"

  mkdir -p "$JNILIBS/$abi"
  tar -xzf "$tarball" -C "$tmpdir"
  so=$(find "$tmpdir" -name "libpdfium.so" | head -1)
  if [ -z "$so" ]; then
    echo "libpdfium.so not found in $filename" >&2
    rm -rf "$tmpdir"
    exit 1
  fi
  cp "$so" "$JNILIBS/$abi/libpdfium.so"
  echo "Placed libpdfium.so in $JNILIBS/$abi/"
  rm -rf "$tmpdir"
done

echo "Done. PDFium libraries placed in jniLibs."
