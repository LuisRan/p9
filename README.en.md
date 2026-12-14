# Campus Confirmation · Practice 9

Use the Wear OS app to confirm an activity on the watch. The Android companion shows the source, event date, status, and last successful sync. With the [Practice 7 project](https://github.com/LuisRan/p7) in self-hosted mode, send an account notice to the watch and record its acknowledgement in the inbox.

[Spanish setup](README.md) · [Architecture and protocol](<README for IAS/README.md>) · [Test matrix and evidence](evidence/README.md) · [Sprint board](https://github.com/users/LuisRan/projects/1)

## Setup

Install Java 21, Android SDK 36, ADB, and Node 22+. Build the projects with `./gradlew :shared:jvmTest :mobile:assembleDebug :wear:assembleDebug`. Install the debug APKs on an Android phone emulator and a Wear OS emulator. Start the relay with `P9_RELAY_KEY="$(openssl rand -hex 24)" node relay/server.mjs`, retaining the key for later restarts. Configure each app with that same key and `http://10.0.2.2:8790`.

In the watch app tap **Confirmar demo**. Verify the record in the phone app. Stop the relay, confirm again, reopen the watch app, and verify that the record remains pending. Restart the relay with the original key and database. Open both apps so they can sync again. The phone offers burgundy, blue, light, and dark modes. Turn the crown or use touch to scroll on the watch.

## Practice 7

Start the Practice 7 API in self-hosted mode and send a notice from an admin account to a test recipient. Sign in to that recipient account in the Android companion and choose a notice to send to the watch. Confirm it on the watch and check the status in the companion and the Practice 7 inbox notice detail. The Practice 7 server validates the session and notice delivery before recording the event. For the authorization and retry tests, run `node --test backend/test/hosted-wear.test.js` in the Practice 7 checkout.

## Pull requests

Branch from `main`, link the issue, and record the problem, change, test steps, and evidence in English. Request peer review and verify that CI passes before merging.
