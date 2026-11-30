#!/usr/bin/env bash
# ТЕНЬ (X 0.17), D13: the splash font Unbounded (SIL Open Font License 1.1) from the Google Fonts repository.
# It is downloaded at build time, because the cloud session that writes the code cannot reach the font hosts.
set -euo pipefail
dir="apps/multiplatform/common/src/commonMain/moko-resources/fonts"
base="https://raw.githubusercontent.com/google/fonts/main/ofl/unbounded"
curl -fsSL --retry 3 -o "$dir/Unbounded-Medium.ttf" "$base/Unbounded%5Bwght%5D.ttf"
mkdir -p apps/multiplatform/android/src/main/assets/licenses
curl -fsSL --retry 3 -o apps/multiplatform/android/src/main/assets/licenses/Unbounded-OFL.txt "$base/OFL.txt"
sha256sum "$dir/Unbounded-Medium.ttf"
