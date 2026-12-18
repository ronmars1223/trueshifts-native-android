# True Shifts staff • Android

Kotlin and Jetpack Compose. Open the folder containing `settings.gradle` in Android Studio. Use JDK 17 or 21, Android SDK 36 and an API 26+ emulator. Let Gradle sync and run **app**. SDK discovery uses Android Studio's local.properties or ANDROID_HOME. The first build requires network access to resolve dependencies.

## Run from Terminal on macOS

With Node.js 18+ and npm installed, run `npm run android -- --list-devices` in this folder. Enter the number beside the emulator or authorized device. The launcher starts a stopped emulator if needed, builds with Gradle and installs the debug app only on the selected target. It has no npm dependencies.

For a shortcut use `npm run android -- --device Pixel_7_Pro` or pass a connected device serial. With a single running emulator, `npm run android` reuses it. Android Studio and Gradle work independently of this optional launcher.

## Continuous integration

The pull request workflow compiles the debug app and instrumentation suite and runs JVM tests. Run the UI test separately on an isolated emulator with only the intended test emulator connected. Keep signing keys off the runner.

```sh
./gradlew assembleDebug testDebugUnitTest assembleDebugAndroidTest
./gradlew connectedDebugAndroidTest
```

## What to try

Use **Demo → Roster** to reset the fictional week. Tap **Site instructions** to expand an assignment. Saturday 19 December has two clients, Sunday 20 has an overnight job, Monday 21 is empty and Tuesday 22 has an offer. Accept or decline locally. The preview starts fresh after relaunch. **Demo** also lets you force Loading, Empty, Offline and Error. No private data, credentials or network access are needed.

## Native 10 · TS-F0A23FC1287B

Tap the person icon on Today to open **My profile → Shift performance**. Jamie has five history entries. Four count overall (3.5 / 5) and three fall in the latest 30 days (4.0 / 5). The shift on 20 November is day 30, and the one on 19 November falls outside. The excluded entry stays visible. Select **Raise a concern**, enter up to 600 UTF-16 units and submit. Open the demo worker menu to compare Sam on the same assignment, Alex without ratings, or sign out. Restart to reset demo submissions.

The [browser reference](https://github.com/ashleytrice2006/trueshifts/blob/622a66f/public/performance.js) and [worker projection](https://github.com/ashleytrice2006/trueshifts/blob/622a66f/shift-ratings.mjs) define the contract. The preview routes requests through a fictional in-memory service. There is no hosted sign-in in this build.

### When Native 02 is approved

- Replace the demo selector and service with the authenticated worker session. Bind `PerformanceStore` to its verified worker ID and supply a session-scoped `WorkerRequest` that returns the HTTP status and worker JSON. Change the preview wording when live delivery is enabled.
- Fetch `GET /api/workspace` and use its server date, worker and performance array. Post only `id` and `concern` to `/api/ratings/concern`. On a conflict or uncertain delivery, refresh once without automatically repeating the POST.
- On logout, loss of access, workspace change or account change, call `clear()` and discard the old session. Revalidate on resume. Keep private data out of logs, saved navigation state, disk caches and notification previews.
- Confirm on two Test Company accounts with the same assignment. Verify the worker sees an agency decision after a refresh, a repeat concern fails, and a different worker cannot see the rating. Check TalkBack on a physical device before closing the ticket.

## Boundaries

Version 0.1.0, build 2. The temporary identifier is `example.trueshifts.preview`. The fixture models a small subset of the browser worker workspace at platform commit `c029ea1`. It is intentionally fixed in Auckland time. This is a review build for Native 01 and Native 10. It simulates connection states and decisions. It does not activate accounts, deliver notifications, keep offline submissions or update the agency. Sign-in requires an agreed worker session contract first.

Keep this repository private under the company account. Confirm the final app ID, signing owner and CI permissions with Ashley before distribution. Never commit invitation links, worker snapshots, passwords, service credentials or signing assets. Use fictional Test Company accounts only. Reference [Native handover](https://github.com/ashleytrice2006/trueshifts/blob/c029ea1/NATIVE-HANDOVER.md), `public/worker.html`, `public/worker-app.js`, `public/worker-schedule.js` and `server.mjs`. Pair each change with its other-platform PR, build number and device evidence in the [True Shifts queue](https://dashboard.smartroads.co.nz/support/bug-tickets?tab=true-shifts).
