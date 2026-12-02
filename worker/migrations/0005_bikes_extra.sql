-- Pending two-wheelers: brands the mainstream seed never covered (Ducati,
-- Aprilia, Benelli, Husqvarna, Vespa and the newer EV makers) plus big-bore
-- gaps in Triumph/Kawasaki/Harley. type defaults to 'bike' (added in 0004).
-- indicative_ex_showroom is a base-variant, pan-India indicative figure (INR).

-- Ducati
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('ducati-panigale-v2', 'Ducati', 'Panigale V2', 'Sport', NULL, '["STD"]', 22, 2099000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('ducati-monster', 'Ducati', 'Monster', 'Naked', NULL, '["STD","Plus"]', 28, 1399000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('ducati-scrambler-icon', 'Ducati', 'Scrambler Icon', 'Modern Classic', NULL, '["STD"]', 24, 1049000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('ducati-multistrada-v2', 'Ducati', 'Multistrada V2', 'Adventure', NULL, '["STD","S"]', 20, 1549000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('ducati-diavel-v4', 'Ducati', 'Diavel V4', 'Cruiser', NULL, '["STD"]', 16, 2899000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('ducati-desertx', 'Ducati', 'DesertX', 'Adventure', NULL, '["STD"]', 18, 2099000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;

-- Aprilia
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('aprilia-rs-457', 'Aprilia', 'RS 457', 'Sport', NULL, '["STD"]', 48, 420000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('aprilia-tuono-457', 'Aprilia', 'Tuono 457', 'Naked', NULL, '["STD"]', 42, 395000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('aprilia-rs-660', 'Aprilia', 'RS 660', 'Sport', NULL, '["STD"]', 22, 1410000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('aprilia-tuareg-660', 'Aprilia', 'Tuareg 660', 'Adventure', NULL, '["STD"]', 16, 1699000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('aprilia-sr-160', 'Aprilia', 'SR 160', 'Scooter', NULL, '["STD","Race"]', 46, 115000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;

-- Benelli
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('benelli-trk-502', 'Benelli', 'TRK 502', 'Adventure', NULL, '["STD"]', 34, 579000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('benelli-trk-502x', 'Benelli', 'TRK 502X', 'Adventure', NULL, '["STD"]', 30, 639000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('benelli-leoncino-500', 'Benelli', 'Leoncino 500', 'Modern Classic', NULL, '["STD"]', 26, 559000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('benelli-imperiale-400', 'Benelli', 'Imperiale 400', 'Cruiser', NULL, '["STD"]', 28, 319000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('benelli-502c', 'Benelli', '502C', 'Cruiser', NULL, '["STD"]', 22, 549000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;

-- Triumph (big-bore)
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('triumph-speed-twin-1200', 'Triumph', 'Speed Twin 1200', 'Modern Classic', NULL, '["STD","RS"]', 30, 1199000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('triumph-street-triple-765', 'Triumph', 'Street Triple 765', 'Naked', NULL, '["R","RS"]', 28, 1049000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('triumph-tiger-900', 'Triumph', 'Tiger 900', 'Adventure', NULL, '["GT","Rally Pro"]', 26, 1395000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('triumph-bonneville-t100', 'Triumph', 'Bonneville T100', 'Modern Classic', NULL, '["STD"]', 25, 999000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('triumph-scrambler-900', 'Triumph', 'Scrambler 900', 'Modern Classic', NULL, '["STD"]', 23, 999000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('triumph-rocket-3', 'Triumph', 'Rocket 3', 'Cruiser', NULL, '["R","GT"]', 15, 2299000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;

-- Kawasaki (big-bore)
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('kawasaki-z900', 'Kawasaki', 'Z900', 'Naked', NULL, '["STD"]', 34, 952000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('kawasaki-versys-650', 'Kawasaki', 'Versys 650', 'Adventure', NULL, '["STD"]', 28, 791000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('kawasaki-vulcan-s', 'Kawasaki', 'Vulcan S', 'Cruiser', NULL, '["STD"]', 24, 745000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('kawasaki-ninja-zx-6r', 'Kawasaki', 'Ninja ZX-6R', 'Sport', NULL, '["STD"]', 26, 1198000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('kawasaki-ninja-zx-10r', 'Kawasaki', 'Ninja ZX-10R', 'Sport', NULL, '["STD"]', 20, 1599000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;

-- Harley-Davidson (big twins)
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('harley-davidson-street-bob-114', 'Harley-Davidson', 'Street Bob 114', 'Cruiser', NULL, '["STD"]', 24, 1529000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('harley-davidson-fat-boy-117', 'Harley-Davidson', 'Fat Boy 117', 'Cruiser', NULL, '["STD"]', 20, 2199000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('harley-davidson-sportster-s', 'Harley-Davidson', 'Sportster S', 'Cruiser', NULL, '["STD"]', 26, 1649000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;

-- Husqvarna
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('husqvarna-svartpilen-250', 'Husqvarna', 'Svartpilen 250', 'Modern Classic', NULL, '["STD"]', 38, 229000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('husqvarna-svartpilen-401', 'Husqvarna', 'Svartpilen 401', 'Modern Classic', NULL, '["STD"]', 32, 310000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('husqvarna-vitpilen-250', 'Husqvarna', 'Vitpilen 250', 'Cafe Racer', NULL, '["STD"]', 28, 225000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;

-- Vespa
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('vespa-sxl-150', 'Vespa', 'SXL 150', 'Scooter', NULL, '["STD"]', 40, 149000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('vespa-vxl-150', 'Vespa', 'VXL 150', 'Scooter', NULL, '["STD"]', 38, 142000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;

-- Electric newcomers
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('vida-v2-plus', 'Vida', 'V2 Plus', 'Electric', NULL, '["Plus","Pro"]', 55, 125000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('ultraviolette-f77-mach-2', 'Ultraviolette', 'F77 Mach 2', 'Electric', NULL, '["Recon","Supernova"]', 44, 299000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('river-indie', 'River', 'Indie', 'Electric', NULL, '["STD"]', 42, 143000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('revolt-rv400', 'Revolt', 'RV400', 'Electric', NULL, '["BRZ","STD"]', 46, 155000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('ampere-nexus', 'Ampere', 'Nexus', 'Electric', NULL, '["STD","Pro"]', 40, 115000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('simple-one', 'Simple Energy', 'One', 'Electric', NULL, '["STD"]', 38, 146000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ('ather-450-apex', 'Ather', '450 Apex', 'Electric', NULL, '["STD"]', 50, 189000, '{}', '2026-12-02T09:00:00+05:30') ON CONFLICT(id) DO NOTHING;
