#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
echo "=== Abyss Client setup ==="
java -version
gradle --version
if [ ! -f gradlew ]; then
  gradle wrapper --gradle-version 8.10.2
fi
chmod +x ./gradlew
echo "=== Building Abyss Client ==="
./gradlew --no-daemon clean build
echo
echo "Build complete. JAR files:"
find build/libs -maxdepth 1 -type f -name '*.jar' -printf '%f\n' || true
