# Julianzaref-Mobile (Android)

Android companion app for Julianzaref-tools. The phone connects over the same Wi-Fi/LAN to a small Node.js bridge running on the Windows PC. The bridge can list files in the PC's `games` folder, save a graphics profile through `ps-tools.exe`, and launch a selected path through RPCS3.

**This is a remote-control companion, not an Android PlayStation emulator.** RPCS3 runs on the Windows PC. The PS1–PS5 names are quality-profile labels; they do not convert console shader formats or change RPCS3's internal renderer.

## Requirements
- Android 6.0+ (API 23+)
- Windows PC with Julianzaref-tools built (`bin\ps-tools.exe`)
- Node.js 18+ on the PC (no npm packages required)
- RPCS3 installed on the PC for PS3 game launching
- Phone and PC on the same trusted Wi-Fi/LAN

## Start the PC bridge
1. Extract `Julianzaref-Mobile-Android` beside the `Julianzaref-tools` folder.
2. Open `pc-bridge\bridge-config.json` and change `token` to a private value.
3. Run `pc-bridge\Start-Bridge.bat`.
4. Find the PC's local IPv4 address with `ipconfig`.
5. Keep the bridge window open. Windows Firewall may ask permission; allow access only on your private network.

## Build/install the Android app
Open this folder in Android Studio and build the `app` configuration, or use a local Gradle installation:
`gradle assembleDebug`
The APK is generated at `app\build\outputs\apk\debug\app-debug.apk`.
This project does not bundle the Android SDK or Gradle binary.

## Connect
In the app, enter the PC IPv4 address (for example `192.168.1.20`), port `8765`, and the same token configured in `bridge-config.json`. Tap **Connect**.

## Security
The bridge uses a shared token but HTTP traffic is not encrypted. Use it only on a trusted private LAN; do not port-forward the bridge to the internet. Change the default token before use. The bridge binds to all network interfaces so the phone can reach it.

## Supported actions
- Test connection
- List files in the PC `games` directory
- Save one of five app-level quality profile selections
- Launch an existing game path using RPCS3 on the PC
- Refresh the game list

The bridge validates requested game paths to keep launches inside the configured `games` folder. Put game folders/files inside the PC's `Julianzaref-tools\games` directory.


## Build a real APK using GitHub Actions
This ZIP includes `.github/workflows/build-apk.yml`. To run it:
1. Create a GitHub repository and upload the extracted project files.
2. Open the repository's **Actions** tab.
3. Select **Build Android APK** and choose **Run workflow** (or push to `main`).
4. Open the completed workflow run and download the `Julianzaref-Mobile-debug-apk` artifact.
5. Extract the artifact to get `app-debug.apk`, then install it on Android.

The APK is unsigned for Play Store release (Android can install a debug APK after allowing the install source). For Play Store distribution, create a signed release build with your own signing key.
