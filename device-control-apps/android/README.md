# Android companion (experimental)

The companion starts an Android MediaProjection session only after the device user accepts the system capture prompt. While capture is running, the app uses a foreground service with a Stop action.

Remote input is separate from screen capture. The device user must enable the Accessibility service in Android settings and opt in within the app. Each connected controller must also request access; the phone presents a visible per-session approval prompt. A short-lived grant token and increasing input sequence are checked when actions execute. Turning off opt-in, reconnecting or losing Accessibility, stopping, disconnecting, signaling/WebRTC failure, or input-dispatch failure clears authorization and queued input. The foreground notification shows OFF, PENDING or ACTIVE; the implementation checks that notifications are enabled before granting and monitors visibility while control is active.

These are unbuilt source-level safeguards, not a security certification. Device behavior and lifecycle races have not been audited, and queued-input cancellation cannot establish that an already-running Android gesture was interrupted. Use only with explicit consent and a device you own or are authorized to support.

## Build environment

- Android Studio with JDK 17
- Compile/target SDK 35; minimum SDK 26
- Dependencies are configured through Google Maven and Maven Central; there is no machine-local Maven repository in this snapshot.

This source snapshot has not been rebuilt or installed on a device. The current workspace lacks Java, Gradle, Kotlin compiler and Android SDK tooling; no Android build was attempted. An earlier debug APK predates these source changes and is deliberately excluded from the source package.