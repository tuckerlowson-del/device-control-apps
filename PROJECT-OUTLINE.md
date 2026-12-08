# Device Control Apps

Status: planning only. No apps have been built yet.

## Goal
Build two apps: a controller and a companion installed on a device that the owner wants to access remotely.

## Proposed features
- Explicit pairing and an account-scoped device list.
- Live screen sharing and remote interaction where supported by the operating system.
- Optional access to location, contacts, camera and microphone, subject to explicit permission, visible use indicators and operating-system restrictions.
- Revocable access, authentication, encrypted communication and a way to end a session.

## Important limitations
Devices must be set up and paired, not automatically exposed to everyone with the controller app. Operating-system prompts and permissions cannot be bypassed. Android screen capture requires user consent for each media projection session. iOS has different remote-control limitations.

## Open decisions
- Platforms and models for controller and companion devices.
- Hosting and deployment approach.

No functional security, connectivity, or app features have been implemented yet.
