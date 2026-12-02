import { fetchText, first, visibleText, type ScrapeResult } from './parse';
import type { Bike } from '../types';

const HOST = 'https://www.bikewale.com/';

/** Build the price page URL from the stored source path, else a city-based guess. */
function urlFor(bike: Bike, city: string): string | null {
  const path = bike.sources.bikewale;
  if (path) return HOST + path.replace(/^\//, '');
  // Fallback guess: hero-bikes/xpulse-200-4v/price-in-<city>/
  const brand = bike.brand.toLowerCase().replace(/\s+/g, '-');
  const model = bike.model.toLowerCase().replace(/\s+/g, '-');
  const c = city.toLowerCase().replace(/\s+/g, '-');
  return `${HOST}${brand}-bikes/${model}/price-in-${c}/`;
}

/** Pure parse: reads the visible-text form of a BikeWale price page. */
export function parseBikewale(visible: string): ScrapeResult | null {
  const ex = first([/Ex-?showroom\s*(?:₹|Rs\.?|&#8377;)?\s*([\d,]{6,9})/i], visible);
  const on = first([/On-?Road\s*Price\s*(?:₹|Rs\.?|&#8377;)?\s*([\d,]{6,9})/i], visible);
  if (ex == null && on == null) return null;
  return { onRoad: on, exShowroom: ex };
}

export async function scrapeBikewale(bike: Bike, city: string): Promise<ScrapeResult | null> {
  const url = urlFor(bike, city);
  if (!url) return null;
  let text: string;
  try {
    text = visibleText(await fetchText(url));
  } catch (e) {
    console.warn(`[bikewale] fetch failed for ${bike.id}: ${(e as Error).message}`);
    return null;
  }
  const r = parseBikewale(text);
  if (!r) console.warn(`[bikewale] no prices parsed for ${bike.id}`);
  return r;
}
