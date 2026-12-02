# Third-party source and licenses

Build-time dependencies are cloned at pinned tags by `scripts/prepare-sources.sh`:

- `Gitsnup/mgba-android`, tag `v0.11.0-android.1` — includes the mGBA core and Android frontend. Review the repository's `LICENSE` and source-file notices before redistribution.
- `libsdl-org/SDL`, tag `release-2.30.9` — SDL2. Review SDL's `LICENSE.txt` before redistribution.

The ZIP contains the GBA Pocket Pro Java overlay and build scripts, not copies of the upstream source trees or their compiled native libraries. The final APK links these components as part of the build. Preserve the applicable notices when redistributing source or binaries.
