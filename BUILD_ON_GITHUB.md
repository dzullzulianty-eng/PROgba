# Build the installable APK from a phone

The app contains a real C/C++ mGBA core. AndroidIDE is useful for inspecting/editing the Java overlay, but a native build still needs NDK + CMake + SDL2. This project therefore uses GitHub Actions as the remote build machine.

## Upload the ZIP contents

1. Create a new empty repository on GitHub.
2. Extract this ZIP on your phone.
3. In the repository, choose **Add file → Upload files**.
4. Upload every file and folder from the extracted `GBA-Pocket-Pro` directory. Make sure `.github/workflows/build-android.yml` is included. If the mobile page hides dot-folders, enable “show hidden files” in a file manager or upload through a Git client.
5. Commit to `main`.

## Run the build

1. Open the repository's **Actions** tab.
2. Select **Build GBA Pocket Pro (Android ARM64)**.
3. Choose **Run workflow**.
4. Wait for the job to finish. Green check means Gradle and native CMake compilation completed.
5. Open that workflow run, find **Artifacts**, and download `GBA-Pocket-Pro-ARM64-debug`.
6. Extract the downloaded artifact ZIP, then install `app-debug.apk`.

If the workflow fails, open the failed job and copy the first red error section. Do not send only the final “Process completed with exit code 1” line.
