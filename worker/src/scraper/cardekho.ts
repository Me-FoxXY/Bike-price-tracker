import { fetchText, first, type ScrapeResult } from './parse';
import type { Bike } from '../types';

const HOST = 'https://www.cardekho.com/';

// CarDekho shortens a few brand paths (e.g. "Maruti Suzuki" -> "maruti").
const BRAND_SLUG: Record<string, string> = {
  'maruti suzuki': 'maruti',
};

function brandSlug(brand: string): string {
  return BRAND_SLUG[brand.toLowerCase()] ?? brand.toLowerCase().replace(/\s+/g, '-');
}

/** Build the price-page URL from a stored path, else a brand/model/city guess. */
function urlFor(bike: Bike, city: string): string | null {
  const path = bike.sources.cardekho;
  if (path) return HOST + path.replace(/^\//, '');
  // e.g. maruti/swift/price-in-mumbai
  const model = bike.model.toLowerCase().replace(/\s+/g, '-');
  const c = city.toLowerCase().replace(/\s+/g, '-');
  return `${HOST}${brandSlug(bike.brand)}/${model}/price-in-${c}`;
}

/**
 * Pure parse: CarDekho exposes a clean numeric `"onRoadPrice":705138` for the
 * base variant (the leading `"onRoadPrice":0` placeholders are skipped by the
 * 5-8 digit window). Its ex-showroom is lakh-formatted text, so we leave that to
 * CarWale and contribute only the on-road figure as a cross-check.
 */
export function parseCardekho(html: string): ScrapeResult | null {
  const on = first([/"onRoadPrice":\s*([0-9]{5,8})/i], html);
  if (on == null) return null;
  return { onRoad: on, exShowroom: null };
}

export async function scrapeCardekho(bike: Bike, city: string): Promise<ScrapeResult | null> {
  const url = urlFor(bike, city);
  if (!url) return null;
  let html: string;
  try {
    html = await fetchText(url);
  } catch (e) {
    console.warn(`[cardekho] fetch failed for ${bike.id}: ${(e as Error).message}`);
    return null;
  }
  const r = parseCardekho(html);
  if (!r) console.warn(`[cardekho] no prices parsed for ${bike.id}`);
  return r;
}
