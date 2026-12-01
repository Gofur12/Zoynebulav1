-- Tambahkan lisensi Lifetime (duration_days=0), pertahankan semua lisensi yang sudah ada.
-- Jalankan satu kali setelah migrasi 365 hari berhasil.
ALTER TABLE licenses RENAME TO licenses_old;

CREATE TABLE licenses (
  id TEXT PRIMARY KEY,
  key_hash TEXT NOT NULL UNIQUE,
  duration_days INTEGER NOT NULL CHECK(duration_days IN (0,1,2,7,30,365)),
  created_at INTEGER NOT NULL,
  activated_at INTEGER,
  expires_at INTEGER,
  status TEXT NOT NULL DEFAULT 'UNUSED'
    CHECK(status IN ('UNUSED','ACTIVE','EXPIRED','REVOKED')),
  device_hash TEXT,
  device_tag TEXT,
  license_id TEXT UNIQUE
);

INSERT INTO licenses (
  id, key_hash, duration_days, created_at,
  activated_at, expires_at, status,
  device_hash, device_tag, license_id
)
SELECT
  id, key_hash, duration_days, created_at,
  activated_at, expires_at, status,
  device_hash, device_tag, license_id
FROM licenses_old;

DROP TABLE licenses_old;

CREATE INDEX IF NOT EXISTS idx_licenses_license_id
ON licenses(license_id);

CREATE INDEX IF NOT EXISTS idx_licenses_created_at
ON licenses(created_at);
