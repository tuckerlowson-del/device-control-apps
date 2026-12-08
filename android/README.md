# Opt-in Android Screen Companion

A minimal native Kotlin companion for the `/ws` room-signaling protocol. The phone is the WebRTC offerer and shares **screen video only**. No camera, microphone, contacts, location, arbitrary shell, or background capture features are implemented.

## Consent and controls

1. Enter the signaling server URL. `wss://` is required; cleartext `ws://` is accepted only for `localhost`, `127.0.0.1`, `::1`, or Android emulator host `10.0.2.2` during development.
2. Pair the controller using the displayed 64-character lowercase hex room code. It is generated with `SecureRandom` from 32 bytes and kept in private app preferences. Treat it like a password.
3. Tap **Start screen sharing**, then accept Android's MediaProjection system dialog. The app starts a foreground service with an ongoing notification and Stop action. Capture ends on the app's Stop button, notification Stop, Android projection revocation, or service stop.
4. **Reset / revoke pairing code** stops the service and generates a new secret, preventing future joins to the old room.

Android may show a notification-permission prompt (Android 13+). The app still keeps the foreground-service notification behavior required by Android; the prompt controls ordinary notification visibility.

## Signaling contract

Connect to the configured base URL plus `/ws` (or use a URL already ending in `/ws`). After WebSocket open the app sends:

```json
{"type":"join","room":"<64 lowercase hex chars>","role":"device"}
```

When `{ "type":"peer", "role":"controller", "online":true }` arrives, the device creates a WebRTC offer and sends `{ "type":"signal", "payload":{"kind":"offer","sdp":"..."} }`. Trickle ICE messages use `kind:"ice"`, `candidate`, `sdpMid`, and `sdpMLineIndex`. The device accepts a controller `answer` and controller ICE in the same signal envelope. Remote ICE received before the answer is queued.

## Build

Open this directory as a project in Android Studio with Android SDK Platform 35 installed, or use a local Gradle 8.9+ installation with JDK 17 and run `gradle :app:assembleDebug`. There is no Gradle wrapper checked in. Dependency versions are Android Gradle Plugin **8.7.3**, Kotlin Android plugin **2.0.21**, AndroidX Core **1.15.0**, Activity **1.10.0**, OkHttp **4.12.0**, and WebRTC **io.getstream:stream-webrtc-android:1.3.10**.

## Known limitations

- Build and device/runtime behavior were not verified in the authoring environment: Java/Gradle/Android SDK and an Android device were unavailable.
- WebRTC is configured with Google's public STUN server only. Networks behind restrictive NAT/firewalls may require a trusted TURN relay; no TURN credentials are bundled.
- The server forwards signaling for clients presenting the same bearer room secret. Pairing and access have not been independently security-reviewed; there is no account-based authorization or persistent device discovery.
- Pairing code is stored in Android's app-private preferences (not exported/shared automatically). Reset it if exposed. Existing app data removal also removes the stored code.
- Video is configured at 1280x720, 15 fps; Android/system capture restrictions and device performance can reduce quality.
