# Device-control signaling server

Small, in-memory WebSocket signaling service for the opt-in device and controller apps. Serves the controller's static files from `../controller` and accepts WebSocket connections only at `/ws`.

## Run

Requires Node.js 18+ and npm. From this directory:

```sh
npm install
npm test
npm start
```

The development server binds to `127.0.0.1:3000` and serves `http://127.0.0.1:3000/`. It returns 404 for static requests until the sibling `controller/` directory contains files. Configuration:

- `HOST` (default `127.0.0.1`), `PORT` (default `3000`)
- `MAX_ROOMS` (default `1024`), `MAX_CONNECTIONS` (default `2048`)
- A non-loopback bind is refused unless `TRUST_PROXY_TLS=1` is set. For public use, place a TLS-terminating reverse proxy in front, bind this process only to a private/loopback interface, and configure the proxy for WebSocket upgrades and `wss://`. The flag is an operator acknowledgement, not TLS itself; never expose the plain-HTTP listener directly to the public Internet.

## Wire protocol

Connect to `ws://<host>:3000/ws` locally (or `wss://` through a TLS proxy). Send exactly:

```json
{"type":"join","room":"<64 lowercase hex characters>","role":"device"}
```

The controller uses `"role":"controller"`. A successful join receives a `peer` announcement for the other role with its current `online` status. When the other peer joins or leaves, the connected client receives `{"type":"peer","role":"device|controller","online":true|false}`. Relay an application-specific JSON object using `{"type":"signal","payload":{...}}`; only the other role in that exact room receives it. There is no message queue: signals sent before the peer is connected are dropped.

Only one live connection per role per room is allowed. A duplicate gets `duplicate_role` and is closed without displacing the existing connection. Malformed, out-of-order, or unsupported messages are rejected. Payloads are limited to 16 KiB; the server applies a per-connection token-bucket rate limit, a room cap, connection cap, and ping/pong heartbeat. Room state, including the 64-hex bearer pairing credential, exists only in process memory and is discarded when both peers leave or the process stops. It is not logged, written to disk, or stored persistently.

The room value is a bearer secret, not encryption or proof of identity. Generate it with a cryptographically secure random source, keep it private, and use TLS for remote operation. This server only forwards signaling messages; it does not encrypt or authenticate WebRTC media, guarantee end-to-end encryption, or change device permissions. Use WebRTC's own security model and application-level consent/safety controls.

## Static content and security

Static paths are resolved strictly within the sibling `controller/` directory (including symlink containment checks); directory listings and traversal are not served. Responses include restrictive CSP, frame denial, no-sniff, same-origin resource/opener policies, no-referrer, and no-store headers. Browser `Origin` is limited to the request host (or an explicit `allowedOrigins` option when embedding the server); native clients without an Origin header are allowed by default. No connection payloads or room credentials are logged.

Run `npm test` for the protocol/isolation, malformed input, duplicate role, peer-offline, relay, and HTTP security-header checks.
