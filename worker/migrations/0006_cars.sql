-- Cars. Shares the catalog table via type='car' (column added in 0004). The app
-- shows these under a Bikes/Cars toggle and estimates on-road with the CAR tax
-- model (geo.ts): higher road tax, ~3.5% insurance, ~18k fixed. No daily scrape
-- runs for cars yet, so these are estimate-only — hence a base-variant,
-- pan-India indicative ex-showroom (INR). Car segments: Hatchback/Sedan/SUV/MPV/EV/Luxury.

-- Maruti Suzuki
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('maruti-suzuki-swift', 'Maruti Suzuki', 'Swift', 'Hatchback', NULL, '["Base"]', 92, 649000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('maruti-suzuki-baleno', 'Maruti Suzuki', 'Baleno', 'Hatchback', NULL, '["Base"]', 86, 665000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('maruti-suzuki-wagon-r', 'Maruti Suzuki', 'Wagon R', 'Hatchback', NULL, '["Base"]', 88, 560000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('maruti-suzuki-alto-k10', 'Maruti Suzuki', 'Alto K10', 'Hatchback', NULL, '["Base"]', 80, 420000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('maruti-suzuki-dzire', 'Maruti Suzuki', 'Dzire', 'Sedan', NULL, '["Base"]', 84, 665000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('maruti-suzuki-brezza', 'Maruti Suzuki', 'Brezza', 'SUV', NULL, '["Base"]', 86, 849000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('maruti-suzuki-grand-vitara', 'Maruti Suzuki', 'Grand Vitara', 'SUV', NULL, '["Base"]', 78, 1099000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('maruti-suzuki-fronx', 'Maruti Suzuki', 'Fronx', 'SUV', NULL, '["Base"]', 80, 749000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('maruti-suzuki-ertiga', 'Maruti Suzuki', 'Ertiga', 'MPV', NULL, '["Base"]', 82, 899000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;

-- Hyundai
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('hyundai-creta', 'Hyundai', 'Creta', 'SUV', NULL, '["Base"]', 94, 1100000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('hyundai-venue', 'Hyundai', 'Venue', 'SUV', NULL, '["Base"]', 82, 799000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('hyundai-i20', 'Hyundai', 'i20', 'Hatchback', NULL, '["Base"]', 74, 720000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('hyundai-exter', 'Hyundai', 'Exter', 'SUV', NULL, '["Base"]', 76, 650000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('hyundai-verna', 'Hyundai', 'Verna', 'Sedan', NULL, '["Base"]', 68, 1120000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('hyundai-grand-i10-nios', 'Hyundai', 'Grand i10 Nios', 'Hatchback', NULL, '["Base"]', 66, 580000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;

-- Tata
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('tata-nexon', 'Tata', 'Nexon', 'SUV', NULL, '["Base"]', 88, 800000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('tata-punch', 'Tata', 'Punch', 'SUV', NULL, '["Base"]', 84, 620000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('tata-harrier', 'Tata', 'Harrier', 'SUV', NULL, '["Base"]', 64, 1550000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('tata-safari', 'Tata', 'Safari', 'SUV', NULL, '["Base"]', 60, 1620000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('tata-tiago', 'Tata', 'Tiago', 'Hatchback', NULL, '["Base"]', 72, 565000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('tata-altroz', 'Tata', 'Altroz', 'Hatchback', NULL, '["Base"]', 62, 665000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('tata-curvv', 'Tata', 'Curvv', 'SUV', NULL, '["Base"]', 58, 1000000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('tata-tigor', 'Tata', 'Tigor', 'Sedan', NULL, '["Base"]', 50, 620000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;

-- Mahindra
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('mahindra-scorpio-n', 'Mahindra', 'Scorpio N', 'SUV', NULL, '["Base"]', 82, 1399000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('mahindra-xuv700', 'Mahindra', 'XUV700', 'SUV', NULL, '["Base"]', 80, 1499000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('mahindra-thar', 'Mahindra', 'Thar', 'SUV', NULL, '["Base"]', 78, 1150000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('mahindra-thar-roxx', 'Mahindra', 'Thar Roxx', 'SUV', NULL, '["Base"]', 74, 1299000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('mahindra-bolero', 'Mahindra', 'Bolero', 'SUV', NULL, '["Base"]', 68, 999000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('mahindra-xuv-3xo', 'Mahindra', 'XUV 3XO', 'SUV', NULL, '["Base"]', 70, 799000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;

-- Toyota
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('toyota-innova-crysta', 'Toyota', 'Innova Crysta', 'MPV', NULL, '["Base"]', 74, 1950000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('toyota-innova-hycross', 'Toyota', 'Innova Hycross', 'MPV', NULL, '["Base"]', 72, 1950000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('toyota-fortuner', 'Toyota', 'Fortuner', 'SUV', NULL, '["Base"]', 66, 3350000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('toyota-hyryder', 'Toyota', 'Urban Cruiser Hyryder', 'SUV', NULL, '["Base"]', 60, 1140000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('toyota-glanza', 'Toyota', 'Glanza', 'Hatchback', NULL, '["Base"]', 54, 700000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;

-- Kia
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('kia-seltos', 'Kia', 'Seltos', 'SUV', NULL, '["Base"]', 80, 1090000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('kia-sonet', 'Kia', 'Sonet', 'SUV', NULL, '["Base"]', 74, 800000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('kia-carens', 'Kia', 'Carens', 'MPV', NULL, '["Base"]', 62, 1050000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('kia-syros', 'Kia', 'Syros', 'SUV', NULL, '["Base"]', 58, 900000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;

-- Honda
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('honda-city', 'Honda', 'City', 'Sedan', NULL, '["Base"]', 70, 1200000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('honda-amaze', 'Honda', 'Amaze', 'Sedan', NULL, '["Base"]', 60, 800000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('honda-elevate', 'Honda', 'Elevate', 'SUV', NULL, '["Base"]', 58, 1150000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;

-- Volkswagen / Skoda
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('volkswagen-virtus', 'Volkswagen', 'Virtus', 'Sedan', NULL, '["Base"]', 50, 1156000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('volkswagen-taigun', 'Volkswagen', 'Taigun', 'SUV', NULL, '["Base"]', 48, 1180000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('skoda-kushaq', 'Skoda', 'Kushaq', 'SUV', NULL, '["Base"]', 46, 1189000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('skoda-slavia', 'Skoda', 'Slavia', 'Sedan', NULL, '["Base"]', 44, 1139000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;

-- MG / Renault / Nissan
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('mg-hector', 'MG', 'Hector', 'SUV', NULL, '["Base"]', 52, 1500000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('mg-astor', 'MG', 'Astor', 'SUV', NULL, '["Base"]', 44, 1150000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('renault-kiger', 'Renault', 'Kiger', 'SUV', NULL, '["Base"]', 48, 600000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('nissan-magnite', 'Nissan', 'Magnite', 'SUV', NULL, '["Base"]', 46, 600000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;

-- Electric
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('tata-nexon-ev', 'Tata', 'Nexon EV', 'EV', NULL, '["Base"]', 64, 1449000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('tata-punch-ev', 'Tata', 'Punch EV', 'EV', NULL, '["Base"]', 56, 1000000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('mahindra-be-6', 'Mahindra', 'BE 6', 'EV', NULL, '["Base"]', 54, 1890000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('hyundai-creta-electric', 'Hyundai', 'Creta Electric', 'EV', NULL, '["Base"]', 50, 1799000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('mg-comet-ev', 'MG', 'Comet EV', 'EV', NULL, '["Base"]', 42, 700000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;

-- Premium / Luxury (for price range)
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('toyota-camry', 'Toyota', 'Camry', 'Sedan', NULL, '["Base"]', 40, 4800000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('bmw-3-series', 'BMW', '3 Series', 'Luxury', NULL, '["Base"]', 32, 4700000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('mercedes-benz-c-class', 'Mercedes-Benz', 'C-Class', 'Luxury', NULL, '["Base"]', 32, 5900000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type) VALUES ('audi-a4', 'Audi', 'A4', 'Luxury', NULL, '["Base"]', 28, 4800000, '{}', '2026-12-02T09:00:00+05:30', 'car') ON CONFLICT(id) DO NOTHING;
