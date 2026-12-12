#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if [ ! -f gradlew ]; then
  gradle wrapper --gradle-version 8.10.2
fi
chmod +x ./gradlew
./gradlew --no-daemon clean build
echo "Output: build/libs/"
