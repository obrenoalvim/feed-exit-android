<div align="center">

<img src=".github/logo.svg" alt="Feed Exit for Android logo" width="120" height="120">

# Feed Exit for Android

**Leaves Reels and Shorts the moment they open. Chats, stories and regular videos keep working.**<br>
An Android app for Instagram, YouTube, Brave and Chrome, with no internet permission.

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![GitHub stars](https://img.shields.io/github/stars/obrenoalvim/feed-exit-android?style=flat&logo=github&color=3b82f6)](https://github.com/obrenoalvim/feed-exit-android/stargazers)
[![Android 12+](https://img.shields.io/badge/Android-12%2B-3DDC84?logo=android&logoColor=white)](#install)
[![Kotlin](https://img.shields.io/badge/Kotlin-Compose-7F52FF?logo=kotlin&logoColor=white)](app/src/main/java/com/feedexit)

**English** · [Português](README.pt-BR.md)

[What it does](#what-it-does) · [Install](#install) · [Keep it running](#keep-it-running) · [If it stops](#if-it-stops-working) · [How it works](#how-it-works) · [Limits](#limits) · [FAQ](#faq)

</div>

---

The app does not change Instagram or YouTube. It notices that a short-video screen opened and leaves it for you.

## What it does

| You open | The app |
|---|---|
| The Reels tab on Instagram | Goes to the Instagram home tab |
| A Reel from Explore or a link | Goes back |
| A video someone sent you in an Instagram chat | Lets you watch it, unless you turn that off in the app |
| The preview of a video you press and hold in Explore | Closes the preview |
| Home, Explore or a profile on Instagram, with **Só conversas no Instagram** (chats only) turned on | Goes to your chats |
| Shorts on YouTube | Goes back |
| A short video with **Limite por dia** (daily limit) turned on | Lets you watch until the time runs out, then closes it |
| A bank app you chose | Turns itself off so the bank can open |
| A Shorts, Reels, TikTok or Kwai address in Brave or Chrome | Goes back |
| The TikTok or Kwai app | Goes to the home screen |

## Install

### 1. Install the APK

1. On the phone, download the `.apk` file from the [latest release](https://github.com/obrenoalvim/feed-exit-android/releases/latest).
2. Open the file. Android asks you to allow installs from your browser the first time.
3. Accept the warning about an app from outside the store and tap **Install**.

**Already have a version you built yourself?** Uninstall it first, because Android only updates an app signed with the same key. You will need to set your options again.

### 2. Turn on accessibility

The app does nothing until you do this. Android only lets you grant this permission by hand.

1. Open **Feed Exit** on the phone. It shows **Bloqueio desligado** (blocking is off).
2. Tap **Abrir acessibilidade**.
3. Open **Downloaded apps** and choose **Feed Exit**.
4. Turn the switch on and accept the warning.
5. Go back to the app. It now shows **Bloqueio ligado** (blocking is on).

Android shows a broad warning about full control of the device, the same one for each accessibility service. This app uses the permission to find the short-video screen, read the browser address bar and go back.

**The switch is greyed out, or Android says "Restricted setting"?** Recent versions block this permission for apps installed outside the store. Open **Settings > Apps > Feed Exit**, tap the three-dot menu, choose **Allow restricted settings** and repeat the steps above.

### 3. Check that it works

Open the Reels tab on Instagram. You should land on the home tab. Then open Shorts on YouTube, which should close.

## Keep it running

Some phones kill the service to save battery or when you clear recent apps. On Xiaomi, Redmi and POCO phones with HyperOS, do these three things:

1. **Autostart:** open **Settings > Apps > Feed Exit** and turn on **Autostart**.
2. **Battery:** on the same screen, open the battery saver and choose **No restrictions**.
3. **Lock:** open the app, go to recent apps, hold the Feed Exit card and tap the padlock.

On other brands, look for the battery settings of the app and remove the restrictions.

## If it stops working

The accessibility switch can stay on while the service is dead. That happened on my phone after I cleared recent apps.

1. Open **Settings > Accessibility > Downloaded apps > Feed Exit**.
2. Turn the switch **off**, wait 2 seconds and turn it **on** again.
3. Go through [Keep it running](#keep-it-running) again, since one of those settings may be off.

With a computer at hand, this command shows the real state:

```bash
adb shell dumpsys accessibility | grep -E "Bound services|Crashed services"
```

Feed Exit should be listed in `Bound services`. If it is in `Crashed services`, turn the switch off and on.

If the service is bound and Reels or Shorts still open, Instagram or YouTube changed its screens. Open an issue with the version of the app.

**A bank app complains about accessibility?** Under **Apps de banco** (bank apps), choose the app. Feed Exit turns itself off when it opens and leaves a notification so you can turn it back on. If the bank still complains, open it with the **Pausar e abrir** (pause and open) button, which turns the service off first.

To have it come back by itself after about 5 minutes, grant this permission once from a computer. It also allows changing other system settings; the app only uses it to turn itself back on.

```bash
adb shell pm grant com.feedexit android.permission.WRITE_SECURE_SETTINGS
```

On HyperOS the command only works with **USB debugging (Security settings)** turned on.

## How it works

An accessibility service receives screen changes from Instagram, YouTube, TikTok, Kwai, Brave and Chrome. If you choose bank apps, it is also told when they open, and turns itself off without reading the screen.

- **Instagram:** it looks for the view `clips_viewer_view_pager`. On the Reels tab it taps the home tab, elsewhere it goes back. If the video shows who sent it (`sender_username_or_fullname`), it came from a chat and stays open while the switch in the app is on. For the Explore preview it looks for `peek_container`. With **Só conversas no Instagram** turned on, it taps `direct_tab` when another tab is open.
- **YouTube:** it looks for the view `reel_recycler`.
- **Brave and Chrome:** it reads the address bar and compares it with the patterns in `Enderecos.kt`.

## Limits

- I tested it over USB on one phone, a POCO X7 Pro with Android 15: Shorts on YouTube and Brave, and a Reel opened by link on Instagram. Chrome, TikTok and Kwai are not tested.
- Reels in the middle of the Instagram feed still show up.
- You may see the short video for a moment before the app leaves it.
- Instagram and YouTube can rename those views in an update. `adb shell dumpsys activity com.instagram.android` prints the current names.

## Build it yourself

You need JDK 17, the Android SDK (platform 37) and a USB cable.

### Prepare the phone

1. Open **Settings > About phone** and tap the build number 7 times. On Xiaomi, Redmi and POCO, tap **OS version**.
2. Open **Developer options** and turn on **USB debugging**.
3. On Xiaomi, Redmi and POCO, also turn on **Install via USB** in the same screen.
4. Connect the cable and accept the "Allow USB debugging?" prompt on the phone.

### Build and install

```bash
git clone https://github.com/obrenoalvim/feed-exit-android
cd feed-exit-android
./gradlew :app:installDebug
```

Gradle finds the SDK through the `ANDROID_HOME` variable or a `local.properties` file with `sdk.dir=/path/to/sdk`.

Keep the phone unlocked. Xiaomi phones ask you to confirm the install and cancel it after a few seconds. If you see `INSTALL_FAILED_USER_RESTRICTED`, run the command again and accept the prompt.

You can turn USB debugging and **Install via USB** off now. The app does not need them to run.

## Tests

```bash
./gradlew :app:testDebugUnitTest
```

The test checks which addresses count as short videos. To see each time the app acts, run `adb logcat -s FeedExit`.

---

## FAQ

**Can it send what is on my screen to someone?**
The app has no internet permission. On the phone it keeps only your options, the bank apps you chose and the short-video time of the day. The system log gets the name of the app it left.

**Does it change the Instagram app or touch my account?**
No. It uses the same back action you would.

**Does it need root?**
No.

## More tools by the same author

- [**feed-exit**](https://github.com/obrenoalvim/feed-exit): the Chrome and Brave extension, which also hides short videos from the feed.
- [**smartPomodoro**](https://github.com/obrenoalvim/smartPomodoro): a Pomodoro timer that notices when you are working.

## Contributing

Bug or idea? Open an issue or a PR. See [CONTRIBUTING.md](CONTRIBUTING.md) and the [changelog](CHANGELOG.md).

## License

[MIT](LICENSE)

---

<div align="center">

If it gave you an evening back, a ⭐ helps other people find it.

<sub>**Topics:** android · kotlin · jetpack-compose · accessibility-service · youtube-shorts · instagram-reels · block-shorts · block-reels · digital-wellbeing · focus · productivity</sub>

</div>
