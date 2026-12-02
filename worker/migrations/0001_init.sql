-- Core schema for the bike price tracker.
-- D1 is SQLite. JSON-shaped columns (variants, sources) are stored as TEXT.

CREATE TABLE IF NOT EXISTS bikes (
  id                     TEXT PRIMARY KEY,          -- slug, e.g. "hero-xpulse-200-4v"
  brand                  TEXT NOT NULL,
  model                  TEXT NOT NULL,
  segment                TEXT,
  image                  TEXT,
  variants               TEXT NOT NULL DEFAULT '[]',-- json array of variant names
  popularity             INTEGER NOT NULL DEFAULT 0,
  indicative_ex_showroom INTEGER,                   -- from weekly catalog crawl
  sources                TEXT NOT NULL DEFAULT '{}',-- json: {bikewale, bikedekho} url paths
  updated_at             TEXT
);
CREATE INDEX IF NOT EXISTS idx_bikes_brand      ON bikes(brand);
CREATE INDEX IF NOT EXISTS idx_bikes_segment    ON bikes(segment);
CREATE INDEX IF NOT EXISTS idx_bikes_popularity ON bikes(popularity DESC);

-- The subset we deep-track daily for on-road price history + alerts.
CREATE TABLE IF NOT EXISTS tracked (
  bike_id  TEXT NOT NULL,
  variant  TEXT NOT NULL DEFAULT 'STD',
  city     TEXT NOT NULL,
  added_at TEXT,
  PRIMARY KEY (bike_id, variant, city)
);

-- One row per bike/variant/city/day. Re-running a day overwrites it.
CREATE TABLE IF NOT EXISTS price_history (
  bike_id     TEXT NOT NULL,
  variant     TEXT NOT NULL DEFAULT 'STD',
  city        TEXT NOT NULL,
  date        TEXT NOT NULL,            -- YYYY-MM-DD (IST)
  on_road     INTEGER,
  ex_showroom INTEGER,
  sources     TEXT NOT NULL DEFAULT '{}',
  checked_at  TEXT,
  PRIMARY KEY (bike_id, variant, city, date)
);
CREATE INDEX IF NOT EXISTS idx_hist_lookup ON price_history(bike_id, city, variant, date);

-- Newest record per bike/variant/city, for fast list & compare screens.
CREATE VIEW IF NOT EXISTS latest AS
SELECT ph.*
FROM price_history ph
JOIN (
  SELECT bike_id, variant, city, MAX(date) AS max_date
  FROM price_history
  GROUP BY bike_id, variant, city
) m
  ON ph.bike_id = m.bike_id
 AND ph.variant = m.variant
 AND ph.city    = m.city
 AND ph.date    = m.max_date;
