#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
BUILD_DIR="$ROOT/.build"
MGBA_DIR="$BUILD_DIR/mgba"
SDL_DIR="$BUILD_DIR/SDL"
mkdir -p "$BUILD_DIR"

if [ ! -d "$MGBA_DIR/.git" ]; then
  git clone --depth 1 --branch v0.11.0-android.1 https://github.com/Gitsnup/mgba-android.git "$MGBA_DIR"
fi
if [ ! -d "$SDL_DIR/.git" ]; then
  git clone --depth 1 --branch release-2.30.9 https://github.com/libsdl-org/SDL.git "$SDL_DIR"
fi

APP="$MGBA_DIR/src/platform/android/app"
mkdir -p "$APP/src/main/java/com/gbapocketpro/engine" "$APP/src/main/res/values"
cp "$ROOT/overlay/app/build.gradle" "$APP/build.gradle"
cp "$ROOT/overlay/app/src/main/AndroidManifest.xml" "$APP/src/main/AndroidManifest.xml"
cp "$ROOT/overlay/app/src/main/java/com/gbapocketpro/MainActivity.java" "$APP/src/main/java/com/gbapocketpro/MainActivity.java"
cp "$ROOT/overlay/app/src/main/java/com/gbapocketpro/engine/EmulatorSDLActivity.java" "$APP/src/main/java/com/gbapocketpro/engine/EmulatorSDLActivity.java"
cp "$ROOT/overlay/app/src/main/res/values/styles.xml" "$APP/src/main/res/values/styles.xml"

if [ ! -f "$APP/src/main/java/org/libsdl/app/SDLActivity.java" ]; then
  echo "SDLActivity.java missing from the pinned mGBA Android source." >&2
  exit 1
fi
if [ ! -f "$MGBA_DIR/src/platform/android/app/src/main/cpp/CMakeLists.txt" ]; then
  echo "mGBA Android CMake project was not found." >&2
  exit 1
fi

echo "Prepared GBA Pocket Pro overlay in $MGBA_DIR"
echo "SDL2 source: $SDL_DIR"
