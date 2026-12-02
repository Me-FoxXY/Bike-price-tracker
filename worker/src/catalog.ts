// Weekly catalog crawl: discover bike models per brand from BikeWale listing
// pages and upsert them into `bikes`. This gives the app a whole-market,
// searchable catalog; deep daily price history is still only for the tracked set.
//
// NOTE: the anchor pattern below is a best-effort read of BikeWale's listing
// markup and should be validated against a saved fixture in M3 — if the site
// markup differs, only the catalog is affected, never the (regex-proven) daily
// price scraper.
import { Db } from './db';
import type { Bike, Env } from './types';
import { fetchText, sleep } from './scraper/parse';

const HOST = 'https://www.bikewale.com/';
const DEFAULT_CITY = 'Thiruvananthapuram';

// Seed brands to crawl. Extend freely — each is isolated, so one 404 is harmless.
export const BRANDS = [
  'hero',
  'honda',
  'bajaj',
  'tvs',
  'royal-enfield',
  'yamaha',
  'suzuki',
  'ktm',
  'kawasaki',
  'ducati',
  'harley-davidson',
  'triumph',
  'jawa',
  'ola-electric',
  'ather',
];

const SEGMENT_HINTS: [RegExp, string][] = [
  [/adventure|xpulse|himalayan|adv/i, 'Adventure'],
  [/cruiser|meteor|classic|bullet|hunter|vulcan|rebel/i, 'Cruiser'],
  [/sport|rr|ninja|r15|rc|panigale|supersport|gixxer\s*sf/i, 'Sports'],
  [/scooter|activa|jupiter|ntorq|access|dio|fascino|burgman/i, 'Scooter'],
  [/electric|\bev\b|450x|s1|iqube|chetak/i, 'Electric'],
];

function prettify(slug: string): string {
  return slug
    .split('-')
    .map((w) => {
      if (/^\d/.test(w) || w.length <= 2) return w.toUpperCase(); // "4v" -> "4V", "rr" -> "RR"
      return w.charAt(0).toUpperCase() + w.slice(1);
    })
    .join(' ');
}

function segmentOf(brand: string, model: string): string | null {
  const hay = `${brand} ${model}`;
  for (const [re, seg] of SEGMENT_HINTS) if (re.test(hay)) return seg;
  return null;
}

interface Discovered {
  slug: string;
  brand: string;
}

// Path segments under /<brand>-bikes/ that are site sections, not bike models.
const NON_MODEL = new Set([
  'price',
  'news',
  'reviews',
  'review',
  'images',
  'image',
  'videos',
  'video',
  'used',
  'compare',
  'comparison',
  'dealer',
  'dealers',
  'specs',
  'specifications',
  'mileage',
  'colours',
  'colors',
  'variants',
  'emi',
  'offers',
  'upcoming',
  'new',
  'electric',
  'scooters',
  'bikes',
  'faqs',
]);

/** Pull "<brand>-bikes/<model-slug>/" model links out of a brand listing page. */
export function discover(html: string, brand: string): Discovered[] {
  const re = new RegExp(`href=["']/${brand}-bikes/([a-z0-9-]+)/["']`, 'gi');
  const seen = new Set<string>();
  const out: Discovered[] = [];
  let m: RegExpExecArray | null;
  while ((m = re.exec(html)) !== null) {
    const slug = m[1];
    if (!slug || seen.has(slug)) continue;
    if (NON_MODEL.has(slug)) continue; // site sections
    if (slug === brand) continue; // brand landing page
    if (!/[a-z]/.test(slug)) continue; // must contain a letter (a real model name)
    seen.add(slug);
    out.push({ slug, brand });
  }
  return out;
}

export async function buildCatalog(env: Env): Promise<{ upserted: number; brands: number }> {
  const db = new Db(env.DB);
  let upserted = 0;
  let brandsOk = 0;

  for (const brand of BRANDS) {
    let html: string;
    try {
      html = await fetchText(`${HOST}${brand}-bikes/`);
    } catch (e) {
      console.warn(`[catalog] ${brand} listing failed: ${(e as Error).message}`);
      continue;
    }
    const models = discover(html, brand);
    if (models.length === 0) {
      console.warn(`[catalog] ${brand}: no models discovered (markup may have changed)`);
      continue;
    }
    brandsOk++;

    const brandName = prettify(brand);
    for (let i = 0; i < models.length; i++) {
      const d = models[i]!;
      const model = prettify(d.slug);
      const bike: Bike = {
        id: `${brand}-${d.slug}`,
        brand: brandName,
        model,
        segment: segmentOf(brandName, model),
        image: null,
        variants: ['STD'],
        popularity: Math.max(1, models.length - i), // listing order ≈ popularity
        indicativeExShowroom: null, // filled once the bike is tracked & scraped
        sources: { bikewale: `${brand}-bikes/${d.slug}/price-in-${DEFAULT_CITY.toLowerCase()}/` },
        updatedAt: new Date().toISOString(),
        type: 'bike', // the BikeWale crawl only discovers two-wheelers
      };
      try {
        await db.upsertBike(bike);
        upserted++;
      } catch (e) {
        console.warn(`[catalog] upsert ${bike.id} failed: ${(e as Error).message}`);
      }
    }
    await sleep(1000);
  }

  console.log(`[catalog] done: ${upserted} bikes across ${brandsOk}/${BRANDS.length} brands`);
  return { upserted, brands: brandsOk };
}
