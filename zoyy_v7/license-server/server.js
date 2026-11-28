'use strict';

const http = require('node:http');
const fs = require('node:fs');
const path = require('node:path');
const crypto = require('node:crypto');

const HOST = process.env.HOST || '127.0.0.1';
const PORT = Number(process.env.PORT || 8787);
const ADMIN_TOKEN = process.env.ADMIN_TOKEN || '';
const DATA_FILE = path.resolve(process.env.DATA_FILE || path.join(__dirname, 'data', 'licenses.json'));
const DAY = 24 * 60 * 60 * 1000;
const RATE = new Map();

if (ADMIN_TOKEN.length < 32) {
  console.error('ADMIN_TOKEN must be set to a random secret of at least 32 characters.');
  process.exit(1);
}

fs.mkdirSync(path.dirname(DATA_FILE), { recursive: true });
let db = { licenses: [] };
try { if (fs.existsSync(DATA_FILE)) db = JSON.parse(fs.readFileSync(DATA_FILE, 'utf8')); }
catch (e) { console.error('Database file is invalid; refusing to overwrite it:', e.message); process.exit(1); }
if (!Array.isArray(db.licenses)) db.licenses = [];

function save() {
  const tmp = DATA_FILE + '.tmp';
  fs.writeFileSync(tmp, JSON.stringify(db, null, 2), { mode: 0o600 });
  fs.renameSync(tmp, DATA_FILE);
}
function hash(s) { return crypto.createHash('sha256').update(String(s)).digest('hex'); }
function safeEqual(a, b) {
  const aa = Buffer.from(String(a)); const bb = Buffer.from(String(b));
  return aa.length === bb.length && crypto.timingSafeEqual(aa, bb);
}
function makeKey() {
  const alphabet = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';
  const bytes = crypto.randomBytes(16);
  let groups = [];
  for (let g = 0; g < 4; g++) {
    let part = '';
    for (let i = 0; i < 4; i++) part += alphabet[bytes[g * 4 + i] % alphabet.length];
    groups.push(part);
  }
  return 'ZN-' + groups.join('-');
}
function json(res, status, data) {
  const body = JSON.stringify(data);
  res.writeHead(status, {
    'Content-Type': 'application/json; charset=utf-8', 'Content-Length': Buffer.byteLength(body),
    'Cache-Control': 'no-store', 'Access-Control-Allow-Origin': '*',
    'Access-Control-Allow-Headers': 'Content-Type, Authorization',
    'Access-Control-Allow-Methods': 'GET, POST, OPTIONS'
  });
  res.end(body);
}
function readBody(req) {
  return new Promise((resolve, reject) => {
    let data = ''; req.on('data', c => { data += c; if (data.length > 16_384) reject(new Error('Request too large')); });
    req.on('end', () => { try { resolve(data ? JSON.parse(data) : {}); } catch { reject(new Error('Invalid JSON')); } });
    req.on('error', reject);
  });
}
function limited(req) {
  const ip = req.socket.remoteAddress || 'unknown'; const now = Date.now();
  const entry = RATE.get(ip) || { start: now, count: 0 };
  if (now - entry.start > 60_000) { entry.start = now; entry.count = 0; }
  entry.count++; RATE.set(ip, entry);
  return entry.count > 60;
}
function admin(req) {
  const header = req.headers.authorization || '';
  return header.startsWith('Bearer ') && safeEqual(header.slice(7), ADMIN_TOKEN);
}
function findById(id) { return db.licenses.find(x => x.id === id); }
function publicLicense(x) {
  return { id: x.id, durationDays: x.durationDays, createdAt: x.createdAt, activatedAt: x.activatedAt,
    expiresAt: x.expiresAt, status: x.status, deviceTag: x.deviceTag || null };
}

const server = http.createServer(async (req, res) => {
  if (req.method === 'OPTIONS') return json(res, 204, {});
  if (limited(req)) return json(res, 429, { ok: false, error: 'Terlalu banyak permintaan. Coba lagi sebentar.' });
  const url = new URL(req.url, `http://${req.headers.host || 'localhost'}`);
  try {
    if (req.method === 'GET' && url.pathname === '/health') return json(res, 200, { ok: true, service: 'zoyy-nebula-license', time: Date.now() });

    if (req.method === 'POST' && url.pathname === '/api/activate') {
      const b = await readBody(req);
      const key = String(b.key || '').trim().toUpperCase(); const deviceId = String(b.deviceId || '');
      if (!/^ZN-[A-Z2-9]{4}(?:-[A-Z2-9]{4}){3}$/.test(key) || deviceId.length < 16 || deviceId.length > 128)
        return json(res, 400, { ok: false, error: 'Format key atau identitas instalasi tidak valid.' });
      const record = db.licenses.find(x => x.keyHash === hash(key));
      if (!record) return json(res, 404, { ok: false, error: 'License key tidak ditemukan.' });
      if (record.status === 'REVOKED') return json(res, 403, { ok: false, error: 'License key sudah dicabut.' });
      const deviceHash = hash(deviceId);
      if (record.deviceHash && record.deviceHash !== deviceHash)
        return json(res, 409, { ok: false, error: 'License key sudah terikat ke perangkat lain.' });
      if (!record.activatedAt) {
        const now = Date.now();
        record.deviceHash = deviceHash;
        record.deviceTag = deviceHash.slice(0, 12).toUpperCase();
        record.activatedAt = now;
        record.expiresAt = now + record.durationDays * DAY;
        record.status = 'ACTIVE';
        record.licenseId = crypto.randomUUID();
        save();
      }
      if (Date.now() >= record.expiresAt) {
        record.status = 'EXPIRED'; save();
        return json(res, 403, { ok: false, status: 'EXPIRED', error: 'Masa berlaku lisensi sudah habis.' });
      }
      return json(res, 200, { ok: true, licenseId: record.licenseId, expiresAt: record.expiresAt, status: record.status });
    }

    if (req.method === 'POST' && url.pathname === '/api/validate') {
      const b = await readBody(req); const id = String(b.licenseId || ''); const deviceId = String(b.deviceId || '');
      const record = db.licenses.find(x => x.licenseId === id);
      if (!record || !record.deviceHash || record.deviceHash !== hash(deviceId))
        return json(res, 403, { ok: false, status: 'INVALID', error: 'Lisensi tidak cocok dengan instalasi ini.' });
      if (record.status === 'REVOKED') return json(res, 403, { ok: false, status: 'REVOKED', error: 'Lisensi telah dicabut oleh admin.' });
      if (Date.now() >= record.expiresAt) { record.status = 'EXPIRED'; save(); return json(res, 403, { ok: false, status: 'EXPIRED', error: 'Masa berlaku lisensi sudah habis.' }); }
      return json(res, 200, { ok: true, status: 'ACTIVE', expiresAt: record.expiresAt });
    }

    if (url.pathname.startsWith('/admin/api/')) {
      if (!admin(req)) return json(res, 401, { ok: false, error: 'Unauthorized' });
      if (req.method === 'POST' && url.pathname === '/admin/api/keys') {
        const b = await readBody(req); const days = Number(b.days); const count = Number(b.count || 1);
        if (![7, 30].includes(days) || !Number.isInteger(count) || count < 1 || count > 100)
          return json(res, 400, { ok: false, error: 'Durasi harus 7/30 hari dan jumlah 1-100.' });
        const created = [];
        for (let i = 0; i < count; i++) {
          let key; do { key = makeKey(); } while (db.licenses.some(x => x.keyHash === hash(key)));
          const record = { id: crypto.randomUUID(), keyHash: hash(key), durationDays: days, createdAt: Date.now(),
            activatedAt: null, expiresAt: null, status: 'UNUSED', deviceHash: null, deviceTag: null, licenseId: null };
          db.licenses.push(record); created.push({ key, ...publicLicense(record) });
        }
        save(); return json(res, 201, { ok: true, keys: created });
      }
      if (req.method === 'GET' && url.pathname === '/admin/api/keys') {
        return json(res, 200, { ok: true, keys: db.licenses.slice().sort((a,b) => b.createdAt-a.createdAt).map(publicLicense) });
      }
      if (req.method === 'POST' && url.pathname === '/admin/api/revoke') {
        const b = await readBody(req); const record = findById(String(b.id || ''));
        if (!record) return json(res, 404, { ok: false, error: 'Lisensi tidak ditemukan.' });
        record.status = 'REVOKED'; save(); return json(res, 200, { ok: true });
      }
      return json(res, 404, { ok: false, error: 'Admin endpoint tidak ditemukan.' });
    }

    if (req.method === 'GET' && (url.pathname === '/' || url.pathname === '/admin')) {
      const html = fs.readFileSync(path.join(__dirname, 'public', 'index.html'));
      res.writeHead(200, { 'Content-Type': 'text/html; charset=utf-8', 'Cache-Control': 'no-store' }); return res.end(html);
    }
    return json(res, 404, { ok: false, error: 'Not found' });
  } catch (e) {
    console.error(e);
    return json(res, 400, { ok: false, error: e.message || 'Bad request' });
  }
});

server.listen(PORT, HOST, () => console.log(`ZOYY NEBULA license server listening on http://${HOST}:${PORT}`));
