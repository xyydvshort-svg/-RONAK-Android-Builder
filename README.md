# RONAK Android Builder

A mobile-first Android app-builder starter project built with Kotlin and Jetpack Compose.

## Working in the current app
- Native Android Builder app with Home, Designer, Code, Assets and Tools sections.
- Project name and package-name fields with package validation.
- Starter templates: Empty Activity, Basic Compose App, Login Screen, Profile Screen and WebView Starter code.
- Editable Kotlin starter-code area and copy-to-clipboard action.
- Visual layout preview with Text, Button, Image placeholder and Card components.
- Generate editable Jetpack Compose Kotlin source from the current Designer component list.
- Supabase email sign-up/sign-in, save current project to the cloud, list the signed-in user's cloud projects, and sign out (requires the Supabase SQL schema to be applied).
- Add/remove preview components, switch preview theme, and switch Home/Login/Profile preview tabs.
- GitHub Actions workflow builds a debug APK in the cloud and uploads it as an artifact.

## Build an APK
1. Open the repository Actions tab.
2. Select **Build Android APK**.
3. Run the workflow on the `main` branch, or wait for a push-triggered run.
4. Download the `RONAK-Android-Builder-debug-apk` artifact.
5. Download `RONAK-Android-Builder-source` for a ZIP of the repository source.

## Important limitations
The visual designer can generate editable Compose Kotlin source for the supported basic components; it is not yet a full drag-and-drop Android Studio replacement. The app does not yet compile arbitrary projects on-device. AI generation needs a separately configured server-side AI provider. Asset upload/storage, signing, AAB export, emulator, automated testing and Play publishing integrations are future work. Do not treat placeholder or roadmap entries as working features.

Compilation currently happens on GitHub Actions. Free GitHub usage limits may apply.
