-- Add a vehicle-type discriminator so the shared `bikes` table can also hold
-- cars. Everything seeded so far is a two-wheeler, hence DEFAULT 'bike' — the
-- 141 existing rows become type='bike' automatically.
ALTER TABLE bikes ADD COLUMN type TEXT NOT NULL DEFAULT 'bike';
CREATE INDEX IF NOT EXISTS idx_bikes_type ON bikes(type);
