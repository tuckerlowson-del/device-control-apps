# Device Control Apps

Early prototype for a personal, consent-based remote-device app. This is source code, not a finished product or ready-to-install release.

## What's here

- `android/`: Android companion prototype, intended to share its screen only after local Android screen-capture consent, with an ongoing notification and stop controls.
- `controller/`: browser-based screen-viewing controller for computer or Android, with optional local storage of paired device credentials and an installable web-app shell where supported.
- `server/`: Node.js signaling server that serves the controller and relays WebRTC setup messages.

## Important status

This is **not a working remote-control solution yet**. The Android app has not been compiled or tested on a phone and the complete streaming flow has not been tested. No APK is included. The implementation is view-only: remote taps/control, contacts, location, photos, microphone and audio are **not implemented**. Devices must be paired with a secret and the companion currently connects only when the user locally starts screen sharing. It does not discover devices automatically.

The signaling server's automated tests pass, but the security of the complete system has not been independently reviewed. Do not rely on it for sensitive data or expose it publicly until it is tested, secured, and deployed behind TLS. The pairing code acts like a password; share it privately, not in the public repository. Screen video uses WebRTC; restrictive networks may need a TURN relay, which is not configured.

## Development

See `server/README.md` to run and test the server and `android/README.md` for Android build prerequisites. The Android app requires Android Studio, Android SDK and JDK 17. For remote use you would also need a reachable HTTPS/WSS deployment and to configure that server in both apps. Someone at the Android device must install the companion and accept the system screen-capture prompt for each session.

## Privacy design

Features should be explicit, permission-based and visible on the device. No hidden capture, bypassing system permissions, or unapproved remote access.

## Restore source files

Some larger files are stored in `source-parts/` due to a publishing limitation. After cloning, run `python3 restore_sources.py` to reconstruct them before building or running the apps.
