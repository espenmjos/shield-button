# Install with ADB

ADB lets a computer install the APK over your local network. You only need it for installation; the app works without a computer afterwards.

1. Download the APK from the [latest release](https://github.com/espenmjos/shield-button/releases/latest) and install Google's [SDK Platform-Tools](https://developer.android.com/tools/releases/platform-tools) on your computer.
2. On the Shield, enable Developer options by opening **Settings → Device Preferences → About** and repeatedly selecting **Build** until developer mode is enabled. Menu names may vary by Shield software version.
3. In **Developer options**, enable **Network debugging**. Find the Shield's local IP address in its network settings. Your computer and Shield need to be on the same network.
4. From your computer, replace the example address and APK path:

   ```sh
   adb connect 192.168.1.100:5555
   adb devices
   adb install ShieldButton-1.0.0.apk
   ```

   Approve the debugging authorization prompt on the Shield if it appears. `adb devices` should show it as `device`, not `unauthorized` or `offline`.
5. Open **Shield Button** on the TV, choose an app, and enable the **Shield Button** accessibility service using the button in its settings. Press the physical Netflix button to test it.
6. If you don't need ADB afterwards, disconnect with `adb disconnect` and turn off network debugging on the Shield.

If you have multiple Android devices connected, specify the Shield with `adb -s 192.168.1.100:5555 install ShieldButton-1.0.0.apk`. Never expose ADB to the public internet; approve only computers you trust.

## Ask an AI agent for help

If you use a coding agent that can run commands on your computer, you can give it this prompt and follow its questions:

> Help me install Shield Button from https://github.com/espenmjos/shield-button/releases/latest on my NVIDIA Shield using ADB. Check whether ADB is installed, help me connect to my Shield on my local network and approve the device prompt, then download and install the release APK. Help me enable its accessibility service and choose my preferred app on the TV. Preserve any existing accessibility services and ask before changing unrelated settings. Finally, have me test the physical Netflix button.

The agent needs access to your computer and local network. Review its actions and only authorize an ADB connection from a computer you trust. The agent can't press your physical remote for the final test.
