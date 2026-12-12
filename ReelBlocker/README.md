# Reel Blocker

A tiny private app that closes **Facebook Reels**, **YouTube Shorts** and **Instagram Reels** by pressing Back when they open. Everything else in those apps keeps working.

## Why you can trust it
- **No internet permission** (check `app/src/main/AndroidManifest.xml`). Android blocks it from using the network.
- **No libraries or dependencies**: just two Java files you can read yourself.
- **Watches only 3 apps**: `res/xml/blocker_config.xml` tells Android to send it events from Facebook, YouTube and Instagram only.

## Build and install (one time, about 20 minutes)
1. Install **Android Studio** from developer.android.com/studio (Google's official tool).
2. Unzip this folder, then in Android Studio choose **File → Open** and pick the `ReelBlocker` folder. Wait for "Gradle sync" to finish.
3. On the phone: turn on **Developer options** (Settings → About phone → Software information → tap Build number 7 times), then turn on **USB debugging**.
4. Plug in the phone, allow the USB debugging prompt, then press the green **▶ Run** button in Android Studio. The app installs and opens.
5. In the app, tap **Turn blocker on / off** → **Installed apps** → **Reel Blocker** → turn it on.
   - If Samsung says the setting is restricted: Settings → Apps → Reel Blocker → ⋮ (top right) → **Allow restricted settings**, then try again.

## If Facebook Reels are not blocked
Facebook hides its internal screen names, so the app looks for the word "Reels" at the top of the screen. If your Facebook is set to another language, open `BlockerService.java`, add that language's word to `FB_REELS_WORDS` (in lowercase), and press Run again. Facebook updates can also change its screens. YouTube and Instagram detection is more stable.

## Turning it off
In the app, tap **Turn blocker on / off**, or uninstall it like any other app.
