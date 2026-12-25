# Parde

Parde ("curtain" and "screen" in Persian) is a video app for Android TV: a clean, dark, remote-friendly
way to watch the videos you like. Free, open source, no ads of its own.

![Parde](images/banner.png)

## Install

Download `Parde.apk` from the [update channel](https://github.com/behradmoeini/parde/releases/tag/latest) and open it on the TV, or:

```
adb install -r Parde.apk
```

From then on the app looks for new versions by itself, shows what changed and offers to update.
Android 4.3 or newer; Android TV, Google TV and older Fire TV devices.

## What it can do

- 4K, HDR and 60 fps where the TV can, automatic frame rate
- Playlists, history and subscriptions, with or without an account
- Skipping of sponsored parts, playback speed, subtitles, live chat, comments
- Casting from the phone, background play and picture in picture
- Many languages, Persian included

## Releases

Every push to `main` that changes the app is built, tested, signed and published by
[the workflow](.github/workflows/build-apk.yml), and installed apps offer it as an update.

**The list of changes lives in [`smarttubetv/src/main/assets/whats-new.txt`](smarttubetv/src/main/assets/whats-new.txt).**
Rewrite it with every push that changes the app: one to five short, plain lines for the people who watch.
The app shows it before an update and once after it. The workflow publishes nothing without a new list.

## Build

JDK 17 and the Android SDK.

```
./gradlew :smarttubetv:assembleDebug -PonlyAbi=arm64-v8a
./gradlew :smarttubetv:testDebugUnitTest :common:testDebugUnitTest :sharedutils:testDebugUnitTest
```

Settings are saved by position: run `python3 tools/check_prefs.py` after adding one.
Release builds are signed with the key named in `keystore.properties` (not in the repository).

## Credits

Parde is built on [SmartTube](https://github.com/yuliskov/SmartTube) by yuliskov and its contributors (MIT license),
with many fixes that people proposed there and some of our own. It is a separate project: please don't report
Parde's problems to SmartTube. See [LICENSE](LICENSE) and the license files inside the modules.

Parde is not affiliated with YouTube or Google.
