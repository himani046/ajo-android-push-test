# AJO Android Push Test

A small Android starter app for validating Adobe Journey Optimizer (AJO) push delivery on a physical Android device. The project is designed to build in GitHub Actions; Android Studio is not required.

## Current implementation

- Android package: `com.demo.ajopushdrj`
- Firebase Cloud Messaging dependency and token refresh service
- Adobe Experience Platform Mobile SDK 3.x dependencies: Core, Identity, Lifecycle, Edge, Edge Identity and Messaging
- Adobe SDK initialization through a Data Collection mobile environment file ID
- FCM token handoff to Adobe using `MobileCore.setPushIdentifier(token)`
- Android 13+ notification permission prompt
- GitHub Actions debug APK build

## Security: this repository is public

Do **not** commit `google-services.json`, Firebase service-account JSON, private keys, passwords, or production credentials.

The workflow accepts Firebase configuration as a GitHub Actions secret. The Firebase service-account JSON used by AJO is a separate credential: configure it in the AJO push channel setup in Adobe, and never put it in this Android app or repository.

## Configure GitHub Actions

1. In Firebase Console, open your Android app registered with package name `com.demo.ajopushdrj` and download its `google-services.json`.
2. On your computer, base64-encode the complete file without modifying it.
   - macOS/Linux: `base64 -i google-services.json | tr -d '\\n'`
   - PowerShell: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("google-services.json"))`
3. In GitHub, open **Settings → Secrets and variables → Actions → New repository secret**.
4. Create a secret named `GOOGLE_SERVICES_JSON_BASE64` and paste the encoded value.
5. When the Adobe Data Collection Android mobile property is ready, add its **Development Environment File ID** under **Settings → Secrets and variables → Actions → Variables** as `AEP_ENVIRONMENT_FILE_ID`.
6. Open the **Actions** tab. The workflow runs on pushes to `main`; you can also select **Build Android APK → Run workflow**.
7. Open the successful run and download the `ajo-android-push-test-debug` artifact.

The APK can be installed on your Android phone. For Firebase-backed token registration, the build must include the Firebase secret. For Adobe token sync, the Adobe environment variable must also be configured.

## Firebase app registration

Register the Android app in Firebase with this exact package name:

```
com.demo.ajopushdrj
```

The Firebase Android app package name must match the Gradle `applicationId`. If you registered a different package name, add a new Android app in the same Firebase project using `com.demo.ajopushdrj`, then download its config file.

## Adobe setup still required

The Adobe mobile property has not been created yet. Create an **Android Mobile property** in Adobe Experience Platform Data Collection, add the required Mobile SDK extensions, create/publish a Development environment, and use that environment's file ID as `AEP_ENVIRONMENT_FILE_ID`.

Then configure the Android app in the AJO push channel configuration using the matching Android package name and Firebase service-account credentials. The service-account JSON is uploaded to Adobe's configuration—not to GitHub.

## Important test limitations

This is the starter integration scaffold. A successful APK build proves the Android project and SDK dependencies compile; it does not by itself prove AJO delivery. End-to-end validation still requires:
- a Firebase project and correct `google-services.json`
- a published Adobe Data Collection mobile environment
- AJO push channel configuration with the Firebase service-account credentials
- the app installed and launched on a real Android device, with notification permission granted
- a test profile/device identity that is addressable by the AJO test campaign

The initial screen deliberately avoids displaying the full FCM registration token. Token values should be treated as device registration identifiers and should not be posted publicly.

## Build locally (optional)

Requires JDK 17, Android SDK 35 and Gradle 8.9. Android Studio is not required if the Android SDK and Gradle are installed separately.

```bash
gradle assembleDebug
```
