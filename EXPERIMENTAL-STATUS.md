# Experimental build and control branch

This branch contains newer work-in-progress source. It is not a release and must not be treated as secure or ready for real-world remote access.

The complete matching source is in `device-control-experimental-source.zip`. The individual files in the branch are a mixture of older files and some updated build files, so do not build those files directly. Extract the archive into a clean directory and build that complete snapshot instead. The older `restore_sources.py` reconstructs the earlier prototype and does not reconstruct this experimental snapshot.

## Checks performed
- On 2026-12-08 the Android debug APK assembled successfully using Gradle 8.9 / JDK 17 / Android SDK 35. The sandbox required a temporary local Maven mirror for `androidx.concurrent:concurrent-futures:1.1.0` because of a Google Maven TLS error; this machine-specific mirror is not included in the project. Google Maven access is normally required.
- The debug APK signature was verified, and APK metadata showed package `com.novanav.companion`, minSdk 26, targetSdk 35. The debug key is for development only. No APK is committed here.
- `node --check controller/app.js` passed; `node --test server/test/server.test.js` passed all 6 relay tests.
- No device installation, real WebRTC session, remote gesture test, or end-to-end security audit has been performed.

## Security and known issues
- Android screen capture requires local system consent and a visible foreground-service indicator. Remote input also needs explicit local opt-in and an Android accessibility service enabled by the phone user. Do not conceal sharing or bypass permission prompts.
- IMPORTANT: the browser's Enable/Disable control toggle is enforced in the browser, not independently by the Android device. A paired client that knows the room secret could potentially send input without using that toggle while local opt-in and sharing remain active. Do not rely on the toggle as a security boundary. Implement and audit device-enforced per-session enablement before real use.
- Stop currently closes the input gate during service destruction rather than synchronously at the first stop request; review and harden all stop, revocation, disconnection and pending-gesture paths.
- Remote ICE candidate buffering on Android is unbounded before a remote description is set; cap and validate it.
- Pairing is a bearer secret, not an identity system. The design has not been independently security-reviewed. Never expose it publicly or use it with sensitive data until audited; use TLS and consider TURN for restrictive networks.
- Contacts, location, remote camera, microphone/audio and a black local phone screen are not implemented. Do not claim otherwise.
- Existing README files may describe the older view-only prototype and may not reflect these newer experimental source changes. This status file takes precedence for this branch.
