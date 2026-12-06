# SmartScale Pro
Offline-first manual Camry scale weight and body-composition tracker.

## Features
- Manual weight, body fat, water, muscle, bone, visceral fat, BMR and metabolic age entry.
- BMI estimate from profile height, target weight and weight trend chart.
- History editing/deletion, CSV export, JSON backup and restore.
- Local device storage; no account or cloud upload.
- Android safe-area padding for display cutouts, status bar and gesture navigation.
- Capacitor Android wrapper and GitHub Actions APK workflow.

## Build
Node.js 20 and Java 17 required:
`npm install`
`npx cap add android`
`npx cap sync android`
`cd android && ./gradlew assembleDebug`

APK: `android/app/build/outputs/apk/debug/app-debug.apk`

Run **Actions → Build SmartScale Pro APK → Run workflow** in GitHub. Download the generated APK from the workflow Artifacts.

Note: scale readings are entered manually; Bluetooth scale connection is not implemented. This is not a medical device.