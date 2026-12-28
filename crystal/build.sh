#!/usr/bin/env bash
set -euo pipefail
./gradlew --init-script "$CRYSTAL_GRADLE_INIT" :app:assembleRelease
cp app/build/outputs/apk/release/*.apk "$CRYSTAL_OUTPUT/"
