# ZOYY NEBULA License Server

Lightweight Node.js license API + admin panel. Uses only Node built-ins and a JSON database, suitable for a small initial deployment. **Do not expose the raw HTTP listener directly to the public internet.** Put it behind an HTTPS reverse proxy (Caddy/Nginx/Cloudflare Tunnel) and set `HOST=127.0.0.1`.

## Requirements
- Node.js 20+
- A public HTTPS hostname for real customers (the mod client rejects plain HTTP)
- Persistent writable storage for `data/licenses.json`

## Run locally

```bash
export ADMIN_TOKEN="$(openssl rand -hex 32)"
export HOST=127.0.0.1
export PORT=8787
node server.js
```

Windows PowerShell:

```powershell
$token = [guid]::NewGuid().ToString("N") + [guid]::NewGuid().ToString("N")
$env:ADMIN_TOKEN = $token
$token
$env:HOST = "127.0.0.1"
$env:PORT = "8787"
node server.js
```

Open `http://127.0.0.1:8787/admin` for local admin testing. Local HTTP is for testing only; for mod activation, publish through HTTPS. The admin panel uses the same HTTPS origin.

## API
- `POST /api/activate` { `"key"`: `"ZN-...."`, `"deviceId"`: `"installation-uuid"` }
- `POST /api/validate` { `"licenseId"`: `"..."`, `"deviceId"`: `"installation-uuid"` }
- `POST /admin/api/keys` (Bearer admin token) { `"days"`: 7|30, `"count"`: 1..100 }
- `GET /admin/api/keys` (Bearer admin token)
- `POST /admin/api/revoke` (Bearer admin token) { `"id"`: `"license-id"` }
- `GET /health`

Keys are stored as SHA-256 hashes; the plaintext is shown only once when generated. Activation binds the key to the installation UUID on first use and starts the 7/30-day clock then. A copied `config/zoyynebula-license.json` can clone that installation ID, so this is an installation binding, not unforgeable hardware attestation. A determined user can also patch a client-side mod; server validation discourages casual sharing but is not DRM-proof.

## Production checklist
1. Use HTTPS only; keep the Node listener bound to localhost.
2. Set a unique `ADMIN_TOKEN` with at least 32 random characters; never commit it.
3. Back up `data/licenses.json`; it contains hashes and license metadata.
4. Restrict access to `/admin` at the reverse proxy (VPN/IP allow-list recommended).
5. Keep the host online. If it is down, the client cannot activate or refresh a license.
6. Do not host this on a laptop for a paid public service unless it is continuously powered, connected, secured, and reachable. Dynamic IP/CGNAT may prevent inbound access.
