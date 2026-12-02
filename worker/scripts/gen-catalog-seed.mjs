// Generates migrations/0003_catalog.sql — a curated catalog of popular Indian-market
// two-wheelers so the Browse screen shows a full market immediately. Prices are
// indicative 2026 ex-showroom figures in rupees; the weekly crawl refreshes live
// on-road prices on top. Edit this generator, not the generated SQL.
//
//   node scripts/gen-catalog-seed.mjs
//
// Rows use INSERT ... ON CONFLICT(id) DO NOTHING so re-runs and the existing
// hero-xpulse-200-4v row are never clobbered.

import { writeFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';
import path from 'node:path';

const UPDATED_AT = '2026-12-02T09:00:00+05:30';

// [brand, model, segment, variants[], popularity(0-100), indicativeExShowroom]
const BIKES = [
  // ---- Hero ----
  ['Hero', 'Splendor Plus', 'Commuter', ['Kick', 'Self', 'i3s'], 98, 75000],
  ['Hero', 'HF Deluxe', 'Commuter', ['Kick', 'Self'], 95, 65000],
  ['Hero', 'Passion Plus', 'Commuter', ['Drum', 'Disc'], 80, 82000],
  ['Hero', 'Glamour 125', 'Commuter', ['Drum', 'Disc'], 78, 90000],
  ['Hero', 'Super Splendor', 'Commuter', ['Drum', 'Disc'], 75, 85000],
  ['Hero', 'Xtreme 160R 4V', 'Sport', ['Single Disc', 'Double Disc'], 82, 136000],
  ['Hero', 'Xtreme 125R', 'Sport', ['Drum', 'Disc'], 76, 100000],
  ['Hero', 'Xpulse 210', 'Adventure', ['Base', 'Pro'], 80, 150000],
  ['Hero', 'Karizma XMR', 'Sport', ['Standard'], 70, 186000],
  ['Hero', 'Mavrick 440', 'Modern Classic', ['Base', 'Mid', 'Top'], 68, 199000],
  ['Hero', 'Destini 125', 'Scooter', ['LX', 'VX'], 65, 80000],
  ['Hero', 'Xoom 110', 'Scooter', ['LX', 'VX', 'ZX'], 66, 78000],

  // ---- Honda ----
  ['Honda', 'Activa 6G', 'Scooter', ['STD', 'DLX'], 99, 80000],
  ['Honda', 'Activa 125', 'Scooter', ['Drum', 'Disc', 'Smart'], 88, 95000],
  ['Honda', 'Dio 125', 'Scooter', ['Drum', 'Disc'], 80, 90000],
  ['Honda', 'Shine 100', 'Commuter', ['STD'], 85, 69000],
  ['Honda', 'Shine 125', 'Commuter', ['Drum', 'Disc'], 90, 82000],
  ['Honda', 'SP 125', 'Commuter', ['Drum', 'Disc'], 82, 92000],
  ['Honda', 'Unicorn', 'Commuter', ['STD'], 78, 110000],
  ['Honda', 'SP 160', 'Sport', ['Drum', 'Disc'], 74, 122000],
  ['Honda', 'Hornet 2.0', 'Sport', ['STD'], 76, 142000],
  ['Honda', 'CB200X', 'Adventure', ['STD'], 68, 150000],
  ['Honda', 'NX200', 'Adventure', ['STD'], 62, 140000],
  ['Honda', 'CB300F', 'Naked', ['STD'], 60, 175000],
  ['Honda', 'CB300R', 'Modern Classic', ['STD'], 64, 242000],
  ['Honda', 'CB350', 'Modern Classic', ['DLX', 'DLX Pro'], 78, 215000],
  ['Honda', 'CB350RS', 'Modern Classic', ['STD'], 70, 220000],
  ['Honda', 'NX500', 'Adventure', ['STD'], 50, 560000],
  ['Honda', 'CB650R', 'Naked', ['STD'], 45, 930000],
  ['Honda', 'CBR650R', 'Sport', ['STD'], 45, 960000],

  // ---- TVS ----
  ['TVS', 'Apache RTR 160 4V', 'Sport', ['Carb', 'FI'], 86, 128000],
  ['TVS', 'Apache RTR 160 2V', 'Sport', ['Drum', 'Disc'], 82, 118000],
  ['TVS', 'Apache RTR 200 4V', 'Sport', ['STD'], 80, 150000],
  ['TVS', 'Apache RR 310', 'Sport', ['STD', 'BTO'], 72, 272000],
  ['TVS', 'Raider 125', 'Commuter', ['Drum', 'Disc', 'SmartXonnect'], 84, 95000],
  ['TVS', 'Radeon', 'Commuter', ['Drum', 'Disc'], 72, 75000],
  ['TVS', 'Sport 110', 'Commuter', ['Drum'], 68, 62000],
  ['TVS', 'Star City Plus', 'Commuter', ['Drum'], 66, 75000],
  ['TVS', 'Jupiter 110', 'Scooter', ['STD', 'ZX', 'Classic'], 90, 80000],
  ['TVS', 'Jupiter 125', 'Scooter', ['Drum', 'Disc', 'SmartXonnect'], 82, 88000],
  ['TVS', 'Ntorq 125', 'Scooter', ['Race XP', 'Super Squad'], 85, 95000],
  ['TVS', 'Ronin', 'Modern Classic', ['Single Tone', 'Dual Tone', 'Triple Tone'], 70, 150000],
  ['TVS', 'iQube', 'Electric', ['S', 'ST'], 66, 125000],
  ['TVS', 'Zest 110', 'Scooter', ['STD'], 60, 75000],
  ['TVS', 'X', 'Electric', ['STD'], 40, 250000],

  // ---- Bajaj ----
  ['Bajaj', 'Pulsar 150', 'Sport', ['Single Disc', 'Twin Disc'], 90, 110000],
  ['Bajaj', 'Pulsar 125', 'Sport', ['Drum', 'Disc'], 85, 95000],
  ['Bajaj', 'Pulsar N160', 'Sport', ['Single ABS', 'Dual ABS'], 84, 128000],
  ['Bajaj', 'Pulsar N150', 'Sport', ['STD'], 80, 118000],
  ['Bajaj', 'Pulsar NS200', 'Naked', ['STD'], 82, 148000],
  ['Bajaj', 'Pulsar RS200', 'Sport', ['STD'], 74, 175000],
  ['Bajaj', 'Pulsar NS160', 'Naked', ['STD'], 78, 135000],
  ['Bajaj', 'Pulsar 220F', 'Sport', ['STD'], 70, 140000],
  ['Bajaj', 'Pulsar N250', 'Sport', ['STD'], 76, 150000],
  ['Bajaj', 'Pulsar NS400Z', 'Naked', ['STD'], 72, 185000],
  ['Bajaj', 'Platina 100', 'Commuter', ['Drum', 'ES'], 80, 60000],
  ['Bajaj', 'Platina 110', 'Commuter', ['ABS'], 72, 72000],
  ['Bajaj', 'CT 110X', 'Commuter', ['STD'], 66, 68000],
  ['Bajaj', 'Avenger Cruise 220', 'Cruiser', ['STD'], 70, 150000],
  ['Bajaj', 'Avenger Street 160', 'Cruiser', ['STD'], 66, 120000],
  ['Bajaj', 'Dominar 400', 'Touring', ['STD'], 72, 233000],
  ['Bajaj', 'Dominar 250', 'Touring', ['STD'], 66, 190000],
  ['Bajaj', 'Chetak', 'Electric', ['Urbane', 'Premium', '3201'], 70, 127000],
  ['Bajaj', 'Freedom 125 CNG', 'Commuter', ['Drum', 'Disc', 'Disc LED'], 64, 95000],

  // ---- Royal Enfield ----
  ['Royal Enfield', 'Classic 350', 'Modern Classic', ['Redditch', 'Halcyon', 'Signals', 'Chrome'], 94, 193000],
  ['Royal Enfield', 'Bullet 350', 'Modern Classic', ['Standard', 'Black', 'Military'], 88, 174000],
  ['Royal Enfield', 'Hunter 350', 'Modern Classic', ['Retro', 'Metro', 'Rebel'], 86, 150000],
  ['Royal Enfield', 'Meteor 350', 'Cruiser', ['Fireball', 'Stellar', 'Supernova'], 82, 205000],
  ['Royal Enfield', 'Himalayan 450', 'Adventure', ['Base', 'Pass', 'Summit'], 80, 285000],
  ['Royal Enfield', 'Scram 440', 'Adventure', ['STD'], 62, 210000],
  ['Royal Enfield', 'Super Meteor 650', 'Cruiser', ['Astral', 'Interstellar', 'Celestial'], 74, 365000],
  ['Royal Enfield', 'Interceptor 650', 'Modern Classic', ['Standard', 'Custom', 'Chrome'], 78, 303000],
  ['Royal Enfield', 'Continental GT 650', 'Cafe Racer', ['Standard', 'Custom', 'Chrome'], 72, 319000],
  ['Royal Enfield', 'Shotgun 650', 'Cruiser', ['STD'], 64, 359000],
  ['Royal Enfield', 'Bear 650', 'Adventure', ['STD'], 60, 340000],
  ['Royal Enfield', 'Guerrilla 450', 'Naked', ['Analogue', 'Dash', 'Flash'], 68, 240000],
  ['Royal Enfield', 'Goan Classic 350', 'Cruiser', ['STD'], 62, 235000],

  // ---- Yamaha ----
  ['Yamaha', 'FZ-S FI V4', 'Sport', ['STD', 'Deluxe'], 84, 134000],
  ['Yamaha', 'FZ FI V4', 'Sport', ['STD'], 80, 125000],
  ['Yamaha', 'FZ-X', 'Modern Classic', ['STD'], 72, 150000],
  ['Yamaha', 'MT-15 V2', 'Naked', ['STD'], 80, 170000],
  ['Yamaha', 'R15 V4', 'Sport', ['STD', 'M', 'Metallic'], 85, 185000],
  ['Yamaha', 'R15M', 'Sport', ['STD'], 74, 200000],
  ['Yamaha', 'MT-03', 'Naked', ['STD'], 50, 460000],
  ['Yamaha', 'R3', 'Sport', ['STD'], 50, 465000],
  ['Yamaha', 'FZ25', 'Sport', ['STD'], 66, 148000],
  ['Yamaha', 'FZS 25', 'Sport', ['STD'], 62, 152000],
  ['Yamaha', 'Fascino 125', 'Scooter', ['Drum', 'Disc', 'Hybrid'], 80, 88000],
  ['Yamaha', 'RayZR 125', 'Scooter', ['Drum', 'Disc', 'Street Rally'], 74, 90000],
  ['Yamaha', 'Aerox 155', 'Scooter', ['STD', 'S'], 70, 148000],

  // ---- Suzuki ----
  ['Suzuki', 'Gixxer 155', 'Sport', ['STD'], 80, 140000],
  ['Suzuki', 'Gixxer SF 155', 'Sport', ['STD'], 76, 155000],
  ['Suzuki', 'Gixxer 250', 'Sport', ['STD'], 64, 175000],
  ['Suzuki', 'Gixxer SF 250', 'Sport', ['STD'], 62, 193000],
  ['Suzuki', 'Access 125', 'Scooter', ['Drum', 'Disc', 'Ride Connect'], 88, 85000],
  ['Suzuki', 'Burgman Street 125', 'Scooter', ['STD', 'EX'], 74, 100000],
  ['Suzuki', 'Avenis 125', 'Scooter', ['STD'], 66, 90000],
  ['Suzuki', 'V-Strom SX 250', 'Adventure', ['STD'], 64, 212000],
  ['Suzuki', 'Intruder 150', 'Cruiser', ['STD'], 58, 125000],
  ['Suzuki', 'Hayabusa', 'Sport', ['STD'], 40, 1700000],
  ['Suzuki', 'V-Strom 800DE', 'Adventure', ['STD'], 38, 1050000],

  // ---- KTM ----
  ['KTM', 'Duke 125', 'Naked', ['STD'], 74, 190000],
  ['KTM', 'Duke 200', 'Naked', ['STD'], 80, 200000],
  ['KTM', 'Duke 250', 'Naked', ['STD'], 72, 250000],
  ['KTM', 'Duke 390', 'Naked', ['STD'], 78, 311000],
  ['KTM', 'RC 200', 'Sport', ['STD'], 70, 220000],
  ['KTM', 'RC 390', 'Sport', ['STD'], 68, 320000],
  ['KTM', 'Adventure 250', 'Adventure', ['STD'], 64, 265000],
  ['KTM', 'Adventure 390', 'Adventure', ['STD'], 62, 375000],
  ['KTM', 'Adventure 390 X', 'Adventure', ['STD'], 55, 330000],

  // ---- Jawa / Yezdi ----
  ['Jawa', '42', 'Modern Classic', ['Standard', 'Bobber'], 68, 200000],
  ['Jawa', '350', 'Modern Classic', ['STD'], 64, 215000],
  ['Jawa', '42 Bobber', 'Cruiser', ['STD'], 62, 225000],
  ['Jawa', 'Perak', 'Cruiser', ['STD'], 58, 215000],
  ['Yezdi', 'Roadster', 'Modern Classic', ['STD'], 62, 210000],
  ['Yezdi', 'Scrambler', 'Adventure', ['STD'], 60, 215000],
  ['Yezdi', 'Adventure', 'Adventure', ['STD'], 58, 215000],

  // ---- Triumph ----
  ['Triumph', 'Speed 400', 'Modern Classic', ['STD'], 78, 234000],
  ['Triumph', 'Scrambler 400 X', 'Adventure', ['STD'], 72, 264000],
  ['Triumph', 'Speed T4', 'Modern Classic', ['STD'], 64, 199000],
  ['Triumph', 'Trident 660', 'Naked', ['STD'], 44, 880000],
  ['Triumph', 'Speed Twin 900', 'Modern Classic', ['STD'], 40, 850000],

  // ---- Harley-Davidson ----
  ['Harley-Davidson', 'X440', 'Modern Classic', ['Denim', 'Vivid', 'S'], 72, 240000],
  ['Harley-Davidson', 'Nightster', 'Cruiser', ['STD'], 36, 1500000],
  ['Harley-Davidson', 'Fat Bob 114', 'Cruiser', ['STD'], 30, 2200000],

  // ---- Kawasaki ----
  ['Kawasaki', 'Ninja 300', 'Sport', ['STD'], 54, 343000],
  ['Kawasaki', 'Ninja 500', 'Sport', ['STD'], 48, 530000],
  ['Kawasaki', 'Z650', 'Naked', ['STD'], 42, 750000],
  ['Kawasaki', 'Ninja 650', 'Sport', ['STD'], 42, 760000],
  ['Kawasaki', 'W175', 'Modern Classic', ['STD'], 58, 135000],
  ['Kawasaki', 'Eliminator', 'Cruiser', ['STD'], 46, 580000],

  // ---- BMW ----
  ['BMW', 'G 310 R', 'Naked', ['STD'], 56, 290000],
  ['BMW', 'G 310 RR', 'Sport', ['STD'], 52, 302000],
  ['BMW', 'G 310 GS', 'Adventure', ['STD'], 50, 320000],

  // ---- Ola Electric ----
  ['Ola', 'S1 Pro', 'Electric', ['STD'], 70, 130000],
  ['Ola', 'S1 Air', 'Electric', ['STD'], 66, 110000],
  ['Ola', 'S1 X', 'Electric', ['2kWh', '3kWh', '4kWh'], 60, 100000],

  // ---- Ather ----
  ['Ather', '450X', 'Electric', ['STD', 'Pro'], 70, 145000],
  ['Ather', '450S', 'Electric', ['STD'], 64, 130000],
  ['Ather', 'Rizta', 'Electric', ['S', 'Z'], 60, 110000],
];

const slug = (brand, model) =>
  `${brand}-${model}`
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-+|-+$/g, '');

const sqlStr = (s) => `'${String(s).replace(/'/g, "''")}'`;

const seen = new Set(['hero-xpulse-200-4v']); // never re-insert the real tracked bike
const lines = [
  '-- Auto-generated by scripts/gen-catalog-seed.mjs. Edit the generator, not this file.',
  '-- Curated market catalog so Browse shows a full market immediately.',
  '',
];

let count = 0;
for (const [brand, model, segment, variants, popularity, ex] of BIKES) {
  const id = slug(brand, model);
  if (seen.has(id)) {
    console.warn(`skip duplicate id: ${id}`);
    continue;
  }
  seen.add(id);
  const variantsJson = JSON.stringify(variants);
  lines.push(
    `INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at) VALUES ` +
      `(${sqlStr(id)}, ${sqlStr(brand)}, ${sqlStr(model)}, ${sqlStr(segment)}, NULL, ${sqlStr(variantsJson)}, ${popularity}, ${ex}, '{}', ${sqlStr(UPDATED_AT)}) ` +
      `ON CONFLICT(id) DO NOTHING;`,
  );
  count++;
}
lines.push('');

const outPath = path.join(path.dirname(fileURLToPath(import.meta.url)), '..', 'migrations', '0003_catalog.sql');
writeFileSync(outPath, lines.join('\n'));
console.log(`Wrote ${count} bikes to ${outPath}`);
