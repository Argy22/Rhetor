#!/usr/bin/env bash
set -euo pipefail
umask 077
cd "$(dirname "$0")/.."
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"
if [[ -x "$HOME/.local/opt/jdk17/bin/java" ]]; then
    export JAVA_HOME="$HOME/.local/opt/jdk17"
    export PATH="$JAVA_HOME/bin:$PATH"
fi
bt="$ANDROID_HOME/build-tools/36.0.0"
for t in aapt zipalign apksigner; do test -x "$bt/$t" || { echo "Missing $bt/$t"; exit 1; }; done
dir="$HOME/.local/share/greek-vtt-signing"
key="$dir/greek-vtt.p12"
out="$PWD/build/rhetor"
name=Rhetor-1.0.0.apk
mkdir -p "$out"
bash scripts/build-engine.sh
log="$out/gradle.log"
if ! bash gradlew :app:assembleFullRelease --console=plain --stacktrace 2>&1 | tee "$log"; then
    echo "Gradle failed. First diagnostics from $log" >&2
    grep -iE -A 9 'what went wrong|error:|^e: |^> Task .* FAILED|^Lint found|^Execution failed for task|^Caused by:' "$log" | head -70 >&2 || true
    exit 1
fi
input=app/build/outputs/apk/full/release/app-full-release-unsigned.apk
test -s "$input" || { echo "Unsigned release missing"; exit 1; }
"$bt/zipalign" -P 16 -f 4 "$input" "$out/aligned.apk"
python3 scripts/rhetor-verify.py "$bt/aapt" "$out/aligned.apk"
install -d -m 700 "$dir"
if [[ ! -e "$key" ]]; then
    if [[ "${RHETOR_REQUIRE_KEY:-0}" == 1 ]]; then
        echo "Existing keystore missing. Restore your backup at $key" >&2
        exit 1
    fi
    echo "New signing key. Keep an offline backup of $key and its password."
    keytool -genkeypair -storetype PKCS12 -keystore "$key" -alias greek-vtt -keyalg RSA -keysize 4096 -validity 12000 -dname "CN=Rhetor"
fi
"$bt/apksigner" sign --ks "$key" --ks-key-alias greek-vtt --out "$out/$name" "$out/aligned.apk"
"$bt/apksigner" verify --verbose --print-certs "$out/$name" | tee "$out/certificate.txt"
"$bt/zipalign" -c -P 16 4 "$out/$name"
python3 scripts/rhetor-verify.py "$bt/aapt" "$out/$name"
git rev-parse HEAD > "$out/revision"
(cd "$out"; sha256sum "$name" > SHA256SUMS)
echo "Install and test: $out/$name"
