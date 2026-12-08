# Device View Controller

Static, dependency-free PWA controller for the companion screen-streaming protocol. Serve this directory as the web root or under a subpath; the service worker is scoped to the app directory. The server must host the controller files and implement the shared `/ws` protocol.

## Pairing protocol

- Controller opens `wss://<server>/ws` (`ws://` is accepted only for localhost development).
- On open it sends `{ "type":"join", "room":"<64 lowercase hex>", "role":"controller" }`.
- It handles `peer` messages for the `device` role and relays WebRTC `offer` / `ice` messages; it answers the offer and sends its own ICE messages.
- Incoming ICE candidates are bounded and queued until an offer is applied. Up to 8 remembered pairings are kept only when the user opts in; secrets are stored in that browser's localStorage and can be removed in the UI.

## Run locally

Serve this directory over HTTPS for installation and normal use. For local development only, an HTTP server on `localhost` / `127.0.0.1` is accepted; the configured signaling server may also use `ws://localhost`. No credentials or pairing secret are put in URLs or written to logs by the client.

## Security and limits

- The pairing secret is a bearer credential. Keep it private; anyone who obtains it may attempt to join that room. WSS is enforced outside localhost.
- Screen capture remains an explicit action on the companion. This page only receives video; it sends no remote-control commands and stores no video.
- WebRTC uses a public STUN server for connectivity checks. There is no TURN relay configured, so networks that block direct WebRTC may not connect. ICE can disclose network metadata to the paired peer.
- The PWA caches only its static shell; signaling and video are not cached. It is not usable offline for viewing.

## Validation

Run `node --check app.js` for JavaScript syntax validation. A real end-to-end stream requires a compatible signaling server and companion device; the static controller cannot verify those independently.
