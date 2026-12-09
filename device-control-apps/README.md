# Device Control Apps — experimental source

This project contains an Android companion for consent-based screen sharing and optional remote input, a browser controller, and a WebSocket signaling server. It is an experimental prototype, not a production-ready remote-support product.

## Consent and safety

- Screen capture requires the person holding the Android device to start sharing and approve Android's system capture prompt. A visible foreground-service notification remains while sharing.
- Remote input is a separate opt-in: Android Accessibility must be enabled by the device user, and each controller session must receive visible approval on the phone.
- The controller also has its own enable/disable control. Pair only devices you own or have clear permission to access.
- The 64-character pairing secret is a bearer credential, not a user identity. Anyone who obtains it may attempt to join the room. Keep it private; do not paste it into issue reports or commit it.
- Use HTTPS/WSS for any non-local deployment. WebRTC can expose peer network details. Signaling is in-memory; this does not make deployment or the overall system secure.

The current source contains authorization and queue limits, but the latest Android changes have not been rebuilt or tested on a physical device in this handoff. There has been no independent security review. Do not use it for unattended access, sensitive accounts, or production workloads.

## Source layout

- `android/` — Android companion, local approval UI, MediaProjection and Accessibility services.
- `controller/` — browser-based screen viewer and optional controls.
- `server/` — static controller hosting and in-memory WebSocket signaling.
- `EXPERIMENTAL-STATUS.md` and `HANDOFF.txt` — snapshot provenance and verification limits.
- `SHA256SUMS.txt` — checksums for the packaged source files (does not checksum itself).

## Build and checks

Android: open `android/` in Android Studio with JDK 17 and Android SDK 35. Minimum Android API is 26. Dependencies resolve from Google Maven and Maven Central. The latest source snapshot was not rebuilt as part of this handoff.

Server: Node.js 18 or newer. From `server/`, run `node --test` for the server tests. To run the controller's safety test, use `node controller/tests/control-safety.test.js` from the repository root. `node --check controller/app.js` checks controller syntax.

See `EXPERIMENTAL-STATUS.md` before building or deploying.
