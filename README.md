# GBA Pocket Pro — Android ARM64

GBA Pocket Pro is a custom Android launcher/front-end around the mGBA 0.11 Android community port. It is designed for Android phones, including entry-level MediaTek Helio devices. This project targets **ARM64 only**.

## What is implemented in this source package

- Custom dark/cyan GBA Pocket Pro dashboard in Java (no AndroidX UI dependency).
- Android Storage Access Framework ROM import.
- ROM file validation for `.gba`, `.agb`, `.gb`, `.gbc`, `.sgb`, `.cgb`, and `.zip`.
- Imported ROMs are copied into app-private storage so the native emulator receives a normal filesystem path (not a `content://` URI).
- Persistent library list and search.
- Launches the SDL/mGBA activity with the selected ROM path as a native command-line argument.
- Long-press a game to remove the library entry and its private imported copy.
- Native mGBA core, SDL2, sound, save support, and touch controller are provided by the pinned upstream community source used during build.
- A GitHub Actions workflow builds and publishes a downloadable debug APK artifact.

## Important limitations of this first build

- This is an **ARM64 debug APK build project**, not a signed Play Store release.
- The native mGBA core is real, but high-level shader packs, configurable overlay layout/opacity, rewind UI, cheat manager, and 2K/4K-specific shader presets are not implemented in this first integration.
- GBA video is natively 240×160. Higher screen output sizes upscale the original pixels; they do not add detail absent from the source game. Pixel-perfect/integer scaling is recommended.
- Gameplay touch controls are those of the pinned mGBA Android port. The overlay's top-right toggle hides/shows the controls.
- This package contains the app overlay and build scripts; CI downloads the pinned mGBA and SDL2 source repositories when building. It does not redistribute those upstream source trees in this ZIP.

## Build on GitHub Actions (recommended for AndroidIDE users)

AndroidIDE can edit the Java files, but a native mGBA build requires Android NDK, CMake and SDL2. The workflow performs that native build on a GitHub-hosted Ubuntu runner, so the phone does not need to compile the NDK toolchain.

1. Create a new empty GitHub repository named `GBA-Pocket-Pro`.
2. Upload the contents of this ZIP to the repository root (including the hidden `.github` directory). Do not upload the enclosing parent folder.
3. Open the repository's **Actions** tab.
4. Allow workflows if GitHub asks, then select **Build GBA Pocket Pro (Android ARM64)**.
5. Press **Run workflow**.
6. When the workflow succeeds, open that run and download the `GBA-Pocket-Pro-ARM64-debug` artifact.
7. Extract the artifact ZIP and install `app-debug.apk` on an ARM64 Android device.

A push to `main` or `master` also triggers the workflow.

## Build locally (only where Android NDK is configured)

Prerequisites: JDK 17, Android SDK platform 34, build-tools 34.0.0, NDK 26.3.11579264, CMake 3.22.1, Gradle 8.7, Git, and network access.

```bash
./scripts/prepare-sources.sh
cd .build/mgba/src/platform/android
SDL2_SRC="$PWD/../../../../SDL" ./build-apk.sh
```

For a local build, use an explicit absolute path for `SDL2_SRC` if your shell's current directory differs.

## ROMs and legal use

Import ROM files that you own or are otherwise legally permitted to use. BIOS files, if you choose to enable them, must also be supplied by the user. No commercial ROMs or copyrighted game assets are bundled.

## Upstream components

- mGBA Android community port: https://github.com/Gitsnup/mgba-android (mGBA core, Android/SDL frontend; inspect its `LICENSE` and notices).
- SDL2: https://github.com/libsdl-org/SDL (SDL library; see its `LICENSE.txt`).
- mGBA upstream: https://github.com/mgba-emu/mgba.

This project is an independent Android front-end integration and is not an official mGBA product.
