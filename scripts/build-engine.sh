#!/usr/bin/env bash
# Builds tinyasr (https://github.com/dkaraush/tinyasr, GPL-3.0-or-later) for
# Android arm64 and stages the static library, header and model packs.
#
# Needs: git, gzip, rustup, and the Android NDK (only for the final .so, which
# Gradle builds through CMake).
set -euo pipefail

REV="39021c5372df3d311c9968583c60331e03ab097b"

root="$(cd "$(dirname "$0")/.." && pwd -P)"
src="$root/build/tinyasr"
target=aarch64-linux-android
abi=arm64-v8a
# CI emulator only; ordinary/small builds remain arm64.
if [ "${TINYASR_TEST_X86_64:-0}" = 1 ]; then target=x86_64-linux-android; abi=x86_64; fi
out="$root/app/src/main/cpp/prebuilt/$abi"

if [ -n "${RHETOR_MODEL_DIR:-}" ]; then
    models="$RHETOR_MODEL_DIR"
else
    if [ ! -d "$src/.git" ]; then
        mkdir -p "$src"
        git -C "$src" init -q
        git -C "$src" remote add origin https://github.com/dkaraush/tinyasr.git
    fi
    if [ "$(git -C "$src" rev-parse -q --verify HEAD 2>/dev/null || true)" != "$REV" ]; then
        git -C "$src" fetch -q --depth 1 origin "$REV"
        git -C "$src" checkout -q --detach FETCH_HEAD
    fi

    models="$src/models"
fi

# Compile the checked-in source, including local patches. Update vendors explicitly.
# The pinned checkout supplies only the model assets.

rustup target add "$target"
# Keep panic locations stable across checkouts, including roots with spaces.
# Cargo uses ASCII 31 to separate arguments in CARGO_ENCODED_RUSTFLAGS.
flags=${CARGO_ENCODED_RUSTFLAGS-}
if [[ ! -v CARGO_ENCODED_RUSTFLAGS && -n ${RUSTFLAGS:-} ]]; then
    read -r -a args <<< "${RUSTFLAGS//$'\n'/ }"
    flags=$(IFS=$'\x1f'; printf '%s' "${args[*]}")
fi
export CARGO_ENCODED_RUSTFLAGS="${flags:+$flags$'\x1f'}--remap-path-prefix=$root=."
CARGO_TARGET_DIR="$root/build/native" cargo build --manifest-path "$root/native/Cargo.toml" \
    --locked --release --target "$target"

mkdir -p "$out"
cp "$root/build/native/$target/release/libtinyasr_android.a" "$out/libtinyasr.a"

# Model packs (uncompressed .tzf + Silero VAD) for the "full" flavor.
assets="$root/app/src/full/assets/models"
mkdir -p "$assets"
# Keep stale generated Arabic assets out of the full APK on incremental builds.
if [ -f "$assets/ar.tzf" ]; then
    mkdir -p "$root/build/unused-models"
    mv "$assets/ar.tzf" "$root/build/unused-models/ar-$(date +%s).tzf"
fi
gzip -dc "$models/el.tzf.gz" > "$assets/el.tzf"
gzip -dc "$models/en-ru-uk.tzf.gz" > "$assets/en-ru-uk.tzf"
gzip -dc "$models/silero_vad.onnx.gz" > "$assets/silero_vad.onnx"

# The small flavor includes the detector; ASR language packs are still imported.
lid_assets="$root/app/src/main/assets/models"
mkdir -p "$lid_assets"
gzip -dc "$models/tinylid.bin.gz" > "$lid_assets/tinylid.bin"

echo "tinyasr $REV ready: $out/libtinyasr.a"
echo "models ready: $assets"
