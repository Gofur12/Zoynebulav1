# ZOYY NEBULA License Server — Cloudflare Workers

Cloudflare deployment version of the license API. It uses Workers + D1 (persistent database) and a static admin dashboard. The API paths and JSON fields remain compatible with the Node license server.

## Deploy from Cloudflare Dashboard (no local Node.js required)

1. Push this repository to GitHub (these files are in `license-server/cloudflare`).
2. In Cloudflare Dashboard, open **Workers & Pages → Create → Workers** and connect this GitHub repository.
3. Set the Worker root/build configuration so the entry point is `license-server/cloudflare/worker.js` and static assets directory is `license-server/cloudflare/public`. If the dashboard asks for a Wrangler config, use `license-server/cloudflare/wrangler.toml`.
4. Create a D1 database named `zoyy-nebula-licenses`.
5. Run `schema.sql` in the D1 Console to create the licenses table.
6. Add a D1 binding named `DB` pointing to that database.
7. Add an Assets binding named `ASSETS` for the `public` directory.
8. Add Worker secret `ADMIN_TOKEN` (generate a long random value; do not put it in GitHub).
9. Deploy. Test `https://YOUR-WORKER.workers.dev/health`.
10. Open `https://YOUR-WORKER.workers.dev/admin`.

## API
- `POST /api/activate`: { "key": "ZN-....", "deviceId": "installation-uuid" }
- `POST /api/validate`: { "licenseId": "...", "deviceId": "installation-uuid" }
- `POST /admin/api/keys` (Bearer ADMIN_TOKEN): { "days": 7|30, "count": 1..100 }
- `GET /admin/api/keys` (Bearer ADMIN_TOKEN)
- `POST /admin/api/revoke` (Bearer ADMIN_TOKEN): { "id": "license-id" }

Keys are stored as SHA-256 hashes; the plaintext is displayed once at generation. First activation binds the key to the installation UUID and starts the validity period.

## Security
- Keep `ADMIN_TOKEN` private. Only trusted admins should receive it.
- Restrict the /admin dashboard URL using Cloudflare Access (email allow-list) if multiple named admins need access. The API admin token remains required as well.
- Do not commit secrets or production license data to GitHub.
- Cloudflare free quotas and product limits can change; check the dashboard before relying on it for a paid public service.
