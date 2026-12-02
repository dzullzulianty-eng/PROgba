GBA POCKET PRO - BUILD FIX

This patch fixes the failure seen in GitHub Actions and the next build-path issue.

Files in this ZIP:
1. .github/workflows/main.yml
   Replace the file at the exact same path in your PROgba repository.
2. prepare-sources.sh
   Replace the file at the repository root.

Important:
- Keep AndroidManifest.xml, MainActivity.java, EmulatorSDLActivity.java,
  build.gradle and styles.xml already present in the repository root.
- Do NOT put these files inside an extra parent folder when uploading.
- Commit both replacements to branch main.
- Then open Actions and run Build GBA Pocket Pro.

Why the old workflow failed:
android-actions/setup-android@v3 attempted to install the removed SDK package
named "tools". The replacement uses setup-android@v4 with packages: '' and
installs only the required SDK packages explicitly.

This patch has not been run on a GitHub-hosted runner in this session. A later
CMake or Gradle error may still need separate diagnosis.
