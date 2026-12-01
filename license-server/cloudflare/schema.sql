CREATE TABLE IF NOT EXISTS licenses (
  id TEXT PRIMARY KEY,
  key_hash TEXT NOT NULL UNIQUE,
  duration_days INTEGER NOT NULL CHECK(duration_days IN (0,1,2,7,30,365)),
  created_at INTEGER NOT NULL,
  activated_at INTEGER,
  expires_at INTEGER,
  status TEXT NOT NULL DEFAULT 'UNUSED' CHECK(status IN ('UNUSED','ACTIVE','EXPIRED','REVOKED')),
  device_hash TEXT,
  device_tag TEXT,
  license_id TEXT UNIQUE
);
CREATE INDEX IF NOT EXISTS idx_licenses_license_id ON licenses(license_id);
CREATE INDEX IF NOT EXISTS idx_licenses_created_at ON licenses(created_at);
