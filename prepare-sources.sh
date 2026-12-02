#!/usr/bin/env bash
set -euo pipefail

# This script is stored at the repository root.
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BUILD_DIR="$ROOT/.build"
MGBA_DIR="$BUILD_DIR/mgba"
SDL_DIR="$BUILD_DIR/SDL"

mkdir -p "$BUILD_DIR"

if [ ! -d "$MGBA_DIR/.git" ]; then
  git clone --depth 1 --branch v0.11.0-android.1 \
    https://github.com/Gitsnup/mgba-android.git "$MGBA_DIR"
fi

if [ ! -d "$SDL_DIR/.git" ]; then
  git clone --depth 1 --branch release-2.30.9 \
    https://github.com/libsdl-org/SDL.git "$SDL_DIR"
fi

APP="$MGBA_DIR/src/platform/android/app"
MAIN="$APP/src/main"

mkdir -p \
  "$MAIN/java/com/gbapocketpro/engine" \
  "$MAIN/res/values"

# Copy the custom GBA Pocket Pro Android launcher.
cp "$ROOT/build.gradle" "$APP/build.gradle"
cp "$ROOT/AndroidManifest.xml" "$MAIN/AndroidManifest.xml"
cp "$ROOT/MainActivity.java" "$MAIN/java/com/gbapocketpro/MainActivity.java"
cp "$ROOT/EmulatorSDLActivity.java" \
  "$MAIN/java/com/gbapocketpro/engine/EmulatorSDLActivity.java"
cp "$ROOT/styles.xml" "$MAIN/res/values/styles.xml"

# Verify the required native project files.
test -f "$MAIN/java/org/libsdl/app/SDLActivity.java" || {
  echo "SDLActivity.java was not found in the pinned mGBA Android source." >&2
  exit 1
}

test -f "$APP/src/main/cpp/CMakeLists.txt" || {
  echo "mGBA Android CMakeLists.txt was not found." >&2
  exit 1
}

test -f "$SDL_DIR/CMakeLists.txt" || {
  echo "SDL2 source tree is incomplete." >&2
  exit 1
}

echo "Prepared GBA Pocket Pro overlay."
echo "mGBA source: $MGBA_DIR"
echo "SDL2 source: $SDL_DIR"
