# SIM Bridge — two-APK Android Studio project

This project defines two separately installable Android app variants from shared source:

- `gateway` → `com.simbridge.gateway` (install on Xiaomi Note 10 Lite)
- `client` → `com.simbridge.client` (install on Samsung Galaxy S24 Ultra)

## Build the two APKs

1. Open this folder in a current Android Studio installation.
2. Allow Gradle sync and install the Android SDK platform/build tools requested by the project.
3. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)** for each variant, or run:

```bash
./gradlew :app:assembleGatewayDebug
./gradlew :app:assembleClientDebug
```

Expected output paths:

```text
app/build/outputs/apk/gateway/debug/app-gateway-debug.apk
app/build/outputs/apk/client/debug/app-client-debug.apk
```

The build outputs above are expected paths, not existing APKs. This environment did not have an Android SDK or Gradle installed, so APK compilation has not been performed here.

## Current implementation status

The source is an early prototype, not a complete phone/SIM bridge:
- Nearby Connections advertising/discovery and a basic connection callback are present.
- Gateway SMS send method and SMS receiver skeleton are present.
- Gateway/client flavors start in their respective roles.

Still required before real-world use:
- Complete authenticated/encrypted pairing and message protocol.
- Forward incoming SMS over the live connection and implement the client inbox/composer.
- OTP display/autofill using supported Android APIs and user consent.
- Foreground service, robust background lifecycle and automatic reconnection.
- Incoming call state relay, remote dial/answer/decline/end controls and call-history sync.
- A validated two-way cellular audio route. Ordinary Android apps cannot freely capture/inject cellular call audio; this may require supported Bluetooth hands-free telephony/system integration and cannot be promised on these devices without testing.
- Runtime permission UX, privacy controls, error handling, and testing on both actual phones.

Do not treat this prototype as a production solution or rely on it for emergency calling. The Xiaomi remains the actual cellular endpoint; this does not register the Samsung IMEI with PTA.
