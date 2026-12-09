# Experimental status — device control

**Status:** source-only experimental snapshot, not a release or safety certification. Published only to `experimental/android-build-and-control`; `main` is intentionally untouched.

## Provenance
Source was curated from a local archive with SHA-256 `81399cc7b489481cccc58e265c0a2bc73bb8495304ab993575825d0babed49b3`. That tree had no Git metadata, so no verified local commit ancestry is claimed. The target branch was checked at pre-publication commit `01bbc046f09c63a16ac2c2b2922a102c27343d0e`. Local Kotlin session markers, nonessential raster icons, build outputs, APKs, caches and signing files are excluded; the controller uses the included SVG icon.

## Safety design present in source
- Screen capture is user-started through Android consent and has visible foreground-service status.
- Remote input is opt-in and requires fresh, explicit approval on the phone for the live controller session.
- Input is token/sequence checked and bounded; stop, disconnect, controller changes, opt-out, accessibility changes and relevant teardown revoke grants.
- Browser controls start disabled and clear on peer loss, page hide, disconnect and revocation.

These source observations do not prove resistance to races or abuse. In-flight Android gestures may not be cancellable; lifecycle/revocation races still need review. Android Accessibility is powerful; only enable it on a device you own or are authorized to control.

## Verification limits
- `node --check controller/app.js` and `node controller/tests/control-safety.test.js` passed in this publication run.
- Signaling-server tests were not rerun: `npm` is unavailable here, so `ws` could not be installed.
- Android was not built or run: Java, `javac`, Gradle and Android SDK tools are unavailable. No physical-device or end-to-end test, independent security audit, or production-readiness review has been completed.
