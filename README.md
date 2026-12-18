# True Shifts staff • Android

Kotlin and Jetpack Compose. Open the folder containing `settings.gradle` in Android Studio. Use JDK 17 or 21, Android SDK 36 and an API 26+ emulator. Let Gradle sync and run **app**. SDK discovery uses Android Studio's local.properties or ANDROID_HOME. The first build requires network access to resolve dependencies.

## Continuous integration

The pull request workflow compiles the debug app and instrumentation suite and runs JVM tests. Run the UI test separately on an isolated emulator with only the intended test emulator connected. Keep signing keys off the runner.

```sh
./gradlew assembleDebug testDebugUnitTest assembleDebugAndroidTest
./gradlew connectedDebugAndroidTest
```

## What to try

Use **Demo → Roster** to reset the fictional week. Tap **Site instructions** to expand an assignment. Saturday 19 December has two clients, Sunday 20 has an overnight job, Monday 21 is empty and Tuesday 22 has an offer. Accept or decline locally. The preview starts fresh after relaunch. **Demo** also lets you force Loading, Empty, Offline and Error. No private data, credentials or network access are needed.

## Boundaries

Version 0.1.0, build 1. The temporary identifier is `example.trueshifts.preview`. The fixture models a small subset of the browser worker workspace at platform commit `c029ea1`. It is intentionally fixed in Auckland time. This is a review build for Native 01. It simulates connection states and decisions. It does not activate accounts, deliver notifications, keep offline submissions or update the agency. Sign-in requires an agreed worker session contract first.

Keep this repository private under the company account. Confirm the final app ID, signing owner and CI permissions with Ashley before distribution. Never commit invitation links, worker snapshots, passwords, service credentials or signing assets. Use fictional Test Company accounts only. Reference [Native handover](https://github.com/ashleytrice2006/trueshifts/blob/c029ea1/NATIVE-HANDOVER.md), `public/worker.html`, `public/worker-app.js`, `public/worker-schedule.js` and `server.mjs`. Pair each change with its other-platform PR, build number and device evidence in the [True Shifts queue](https://dashboard.smartroads.co.nz/support/bug-tickets?tab=true-shifts).
