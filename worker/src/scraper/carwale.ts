import { fetchText, first, type ScrapeResult } from './parse';
import type { Bike } from '../types';

const HOST = 'https://www.carwale.com/';

/** Build the price-page URL from a stored path, else a brand/model/city guess. */
function urlFor(bike: Bike, city: string): string | null {
  const path = bike.sources.carwale;
  if (path) return HOST + path.replace(/^\//, '');
  // e.g. maruti-suzuki-cars/swift/price-in-mumbai/
  const brand = bike.brand.toLowerCase().replace(/\s+/g, '-');
  const model = bike.model.toLowerCase().replace(/\s+/g, '-');
  const c = city.toLowerCase().replace(/\s+/g, '-');
  return `${HOST}${brand}-cars/${model}/price-in-${c}/`;
}

/**
 * Pure parse: CarWale ships the selected (base) variant's price as an embedded
 * JSON object — `"price":690525,"exShowRoomPrice":583900` plus a priceBreakup
 * `"onRoad":690525,"exShowRoom":583900`. The first match is the base variant,
 * which is the "onwards" headline we track. Read raw HTML, not visible text.
 */
export function parseCarwale(html: string): ScrapeResult | null {
  const on = first(
    [
      /"price":\s*([0-9]{5,8})\s*,\s*"exShowRoomPrice"/i,
      /"onRoad":\s*([0-9]{5,8})\s*,\s*"exShowRoom"/i,
    ],
    html,
  );
  const ex = first([/"exShowRoomPrice":\s*([0-9]{5,8})/i, /"exShowRoom":\s*([0-9]{5,8})/i], html);
  if (ex == null && on == null) return null;
  return { onRoad: on, exShowroom: ex };
}

export async function scrapeCarwale(bike: Bike, city: string): Promise<ScrapeResult | null> {
  const url = urlFor(bike, city);
  if (!url) return null;
  let html: string;
  try {
    html = await fetchText(url);
  } catch (e) {
    console.warn(`[carwale] fetch failed for ${bike.id}: ${(e as Error).message}`);
    return null;
  }
  const r = parseCarwale(html);
  if (!r) console.warn(`[carwale] no prices parsed for ${bike.id}`);
  return r;
}
