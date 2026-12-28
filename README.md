# Shield Button — remap the Netflix button on NVIDIA Shield TV

That big Netflix button on the NVIDIA Shield remote? Make it open something you actually use.

Shield Button is a small, open-source Android TV remote button mapper for the NVIDIA Shield. Reprogram the Netflix button to launch an installed app such as TiviMate, YouTube or Plex, or switch back to its original behavior whenever you want.

Was this AI-assisted UI designed to win beauty contests? No. Does it do exactly what you need and nothing else? Yes.

**Tested:** NVIDIA Shield TV Pro (2019), Shield remote with a Netflix button, Android 11. Other Shield models, remotes, and Android versions may work, but haven't been tested. No root is required.

![Shield Button settings showing TiviMate selected](docs/screenshots/settings.png)
![App picker](docs/screenshots/choose-app.png)

## Install and set up

1. Download **ShieldButton-1.1.0.apk** from [Releases](https://github.com/espenmjos/shield-button/releases/latest).
2. Install it on the Shield. You can transfer it to the Shield and open it with a file manager, or install it from a computer with [ADB](docs/adb.md). Android may ask you to allow installation from your chosen source.
3. Open **Shield Button** from your Shield's apps screen.
4. Choose **Choose an app** and select the app you want.
5. Choose **Open accessibility settings**, then enable **Shield Button** and accept the system prompt.
6. Press the Netflix button on your remote. That's it.

Want the original button back? Choose **Use original Netflix button** in the app picker, or disable the service in Android accessibility settings. If your selected app is removed, the button falls through to its original behavior.

## Keep the soundbar on the Shield

With the Shield connected through a soundbar, some TVs take the soundbar over to their own sound (D.IN or ARC) while they start, about ten seconds after the Shield has woken everything up. **Keep the soundbar on the Shield** watches the first minute after waking. If the Shield has lost its place for a few seconds, the app turns HDMI-CEC off and on once, which makes the Shield announce itself again. It does this twice at most, and nothing at all when everything is fine. Tested with a Samsung TV and a Samsung soundbar.

It is off by default and needs two permissions that Android only gives with ADB: one to change the CEC setting, and one to read the system log, where the Shield says whether it is the chosen source. Install the app again afterwards, because the second one only applies after a restart of the app:

```
adb shell pm grant no.mjos.shieldbutton android.permission.WRITE_SECURE_SETTINGS
adb shell pm grant no.mjos.shieldbutton android.permission.READ_LOGS
adb install -r ShieldButton-1.1.0.apk
```

## Why accessibility?

Android needs to hand the remote button press to the app before it can open your chosen app. Shield Button uses an accessibility service to receive key events. It acts on `BUTTON_12`, the Netflix button on the tested remote, and passes other keys through. Android shows a broad accessibility permission warning; check the [source](app/src/main/java/no/mjos/shieldbutton/ButtonService.java) if you'd like to see exactly what it does. The app requests no internet permission and doesn't collect or send data.

## ADB and AI agents

If you prefer a computer to navigating APK files on a TV, see the [ADB installation guide](docs/adb.md). It includes a copy-paste prompt you can give a coding agent to help connect and install the app. You still choose which computer to trust and enable accessibility yourself.

## Troubleshooting

- **Nothing happens:** check that Shield Button's accessibility service is enabled and an app is selected. Some system updates may require you to re-enable the service.
- **Netflix still opens:** check that you have a compatible Shield remote and no other button mapper is competing for the same key. The physical button is essential for testing; injected ADB key events may behave differently.
- **App missing from the picker:** the picker lists installed apps that advertise a launchable activity. Some apps may not appear.
- **App won't install over an existing build:** Android requires both APKs to have the same signing certificate. A locally built debug version must be uninstalled before installing the official release; this clears its app settings.

## Build from source

Install JDK 17, Android SDK platform 34 and build tools. Set `ANDROID_HOME` or `sdk.dir` in `local.properties`:

```sh
./gradlew assembleDebug
```

The debug APK is at `app/build/outputs/apk/debug/app-debug.apk`. The Gradle wrapper downloads Gradle on first use. Debug builds are signed with your own debug key and are not update-compatible with official releases. Release builds can be signed using a private properties file supplied through `SHIELD_BUTTON_SIGNING_PROPERTIES`; never commit signing credentials.

## License

[MIT](LICENSE). An independent project, not affiliated with NVIDIA or Netflix.
