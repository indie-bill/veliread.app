#!/usr/bin/env bash
set -euo pipefail

# VeliRead default pre-commit quality gate script.
# Runs in order:
#   1) Clean iCloud duplicates + Local JUnit regression tests + Signed AAB & split APKs
#   2) Android Lint static check (zero blocking errors)
#   3) 16KB page alignment (10/10), zero x86/x86_64, and CN=OmniShelf signature check

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJ="$(cd "$SCRIPT_DIR/.." && pwd)"
WS="$(cd "$PROJ/.." && pwd)"
READY="$WS/assess/v2.3/PLAY-UPLOAD-READY"
CRED="$WS/keys/credentials.txt"
STORE_FILE="$WS/keys/omnishelf-upload.jks"
APKSIGNER="${APKSIGNER:-$HOME/Library/Android/sdk/build-tools/36.0.0/apksigner}"
READELF="${READELF:-$HOME/Library/Android/sdk/ndk/28.2.13676358/toolchains/llvm/prebuilt/darwin-x86_64/bin/llvm-readelf}"

if [[ ! -f "$STORE_FILE" || ! -f "$CRED" ]]; then
  echo "FAIL: Missing keystore or credentials.txt under $WS/keys/" >&2
  exit 1
fi

STORE_PW="$(grep "密钥库口令" "$CRED" | head -n 1 | sed -E 's/^[^:：]*[:：][[:space:]]*//')"
KEY_PW="$(grep "密钥口令" "$CRED" | head -n 1 | sed -E 's/^[^:：]*[:：][[:space:]]*//')"
if [[ -z "$STORE_PW" || -z "$KEY_PW" ]]; then
  echo "FAIL: Could not read signing passwords from $CRED" >&2
  exit 1
fi

GRADLE_FLAGS=(
  --offline
  --no-daemon
  --no-configuration-cache
  --max-workers=1
  -Dorg.gradle.jvmargs="-Xmx2048M -Dfile.encoding=UTF-8"
  -PRELEASE_STORE_FILE="$STORE_FILE"
  -PRELEASE_STORE_PASSWORD="$STORE_PW"
  -PRELEASE_KEY_ALIAS="omnishelf"
  -PRELEASE_KEY_PASSWORD="$KEY_PW"
)

cd "$PROJ"
echo "=== [GATE 0] Cleanup stray duplicate build files ==="
find app/build libPro/build \( -name "* [0-9]" -o -name "* [0-9].*" \) -delete 2>/dev/null || true

echo "=== [GATE 1] Full local JUnit unit test suite ==="
./gradlew "${GRADLE_FLAGS[@]}" :app:testProDebugUnitTest

echo "=== [GATE 2] Android Lint static check (zero blocking errors) ==="
./gradlew "${GRADLE_FLAGS[@]}" :app:lintVitalProRelease

echo "=== [GATE 3] Build signed Release AAB + split APKs ==="
./gradlew "${GRADLE_FLAGS[@]}" -x lintVitalProRelease -x lintVitalAnalyzeProRelease -x lintVitalReportProRelease :app:bundleProRelease
mkdir -p "$READY"
rm -f "$READY/release.aab"
cp -f "$PROJ/app/build/outputs/bundle/proRelease/app-pro-release.aab" "$READY/VeliRead-Pro-2.3.1-release.aab"

./gradlew "${GRADLE_FLAGS[@]}" -x lintVitalProRelease -x lintVitalAnalyzeProRelease -x lintVitalReportProRelease :app:assembleProRelease
cp -f "$PROJ/app/build/outputs/apk/pro/release/VeliRead Pro-2.3.1-mupdf-arm64.apk" "$READY/VeliRead-Pro-2.3.1-arm64.apk"
cp -f "$PROJ/app/build/outputs/apk/pro/release/VeliRead Pro-2.3.1-mupdf-arm.apk" "$READY/VeliRead-Pro-2.3.1-armv7.apk"

echo "=== [GATE 4] Signature, ABI (zero x86/x86_64) & 16KB page alignment ==="
EXPECTED_CERT="d57129d7cdcb84e210504a0eb139d420210416909dfef52d4bf94b2c9282e3a3"
for f in "$READY/VeliRead-Pro-2.3.1-arm64.apk" "$READY/VeliRead-Pro-2.3.1-armv7.apk"; do
  cert_out="$("$APKSIGNER" verify --print-certs "$f")"
  echo "$cert_out" | grep -q "CN=OmniShelf" || { echo "FAIL: Wrong signer DN on $f"; exit 1; }
  echo "$cert_out" | grep -qi "$EXPECTED_CERT" || { echo "FAIL: Wrong cert SHA-256 on $f"; exit 1; }
  echo "OK  $(basename "$f") ($(stat -f '%z' "$f") bytes) SHA-256=$(shasum -a 256 "$f" | awk '{print $1}')"
done

aab_cert="$(keytool -printcert -jarfile "$READY/VeliRead-Pro-2.3.1-release.aab")"
echo "$aab_cert" | grep -q "CN=OmniShelf" || { echo "FAIL: Wrong signer DN on release.aab"; exit 1; }
echo "OK  VeliRead-Pro-2.3.1-release.aab ($(stat -f '%z' "$READY/VeliRead-Pro-2.3.1-release.aab") bytes) SHA-256=$(shasum -a 256 "$READY/VeliRead-Pro-2.3.1-release.aab" | awk '{print $1}')"

TMPD="$(mktemp -d)"
trap 'rm -rf "$TMPD"' EXIT
unzip -q "$READY/VeliRead-Pro-2.3.1-arm64.apk" "lib/*" -d "$TMPD"
x86_cnt="$(find "$TMPD/lib" -path "*/x86/*" 2>/dev/null | wc -l | tr -d ' ')"
x86_64_cnt="$(find "$TMPD/lib" -path "*/x86_64/*" 2>/dev/null | wc -l | tr -d ' ')"
if [[ "$x86_cnt" -ne 0 || "$x86_64_cnt" -ne 0 ]]; then
  echo "FAIL: Forbidden x86/x86_64 libs found (x86=$x86_cnt x86_64=$x86_64_cnt)"
  exit 1
fi

total=0; aligned=0
for so in "$TMPD"/lib/arm64-v8a/*.so; do
  total=$((total + 1))
  if "$READELF" -l "$so" | grep -A1 "LOAD" | grep -E "0x4000|0x10000" >/dev/null; then
    aligned=$((aligned + 1))
  else
    echo "FAIL: Not 16KB aligned: $(basename "$so")"
  fi
done
echo "16KB aligned: $aligned/$total | x86=$x86_cnt | x86_64=$x86_64_cnt"
if [[ "$total" -eq 0 || "$aligned" -ne "$total" ]]; then
  echo "FAIL: 16KB alignment check failed ($aligned/$total)"
  exit 1
fi

echo "=== ALL GATES GREEN ==="
