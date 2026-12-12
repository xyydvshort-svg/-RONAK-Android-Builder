# RONAK Android Builder

A free, open-source Android app-builder starter project.

## Included in this first version
- Native Android app using Kotlin and Jetpack Compose.
- Basic project setup screen with app name, package name and template selection.
- GitHub Actions workflow to compile a debug APK and publish it as a downloadable artifact.

## Build an APK
1. Open the **Actions** tab in this repository.
2. Select **Build Android APK** and run it on the `main` branch.
3. Wait for the workflow to finish.
4. Download **RONAK-Android-Builder-debug-apk** from the run's Artifacts section.

A push to `main` also starts the build workflow.

## Important
This is a starter version, not yet a full on-device IDE. Compilation happens on GitHub Actions. The free GitHub plan has usage limits.
