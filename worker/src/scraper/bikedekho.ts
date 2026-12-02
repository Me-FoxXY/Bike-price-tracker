import { fetchText, first, type ScrapeResult } from './parse';
import type { Bike } from '../types';

const HOST = 'https://www.bikedekho.com/';

function urlFor(bike: Bike, city: string): string | null {
  const path = bike.sources.bikedekho;
  if (path) return HOST + path.replace(/^\//, '');
  const brand = bike.brand.toLowerCase().replace(/\s+/g, '-');
  const model = bike.model.toLowerCase().replace(/\s+/g, '-');
  const c = city.toLowerCase().replace(/\s+/g, '-');
  return `${HOST}${brand}/${model}/price-in-${c}`;
}

/** Escape a variant string for safe inclusion in a RegExp. */
function esc(s: string): string {
  return s.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
}

/** Pure parse: reads the raw HTML of a BikeDekho price page for a given variant. */
export function parseBikedekho(html: string, variant: string): ScrapeResult | null {
  const v = esc(variant);
  const ex = first([/"Ex-?showroom"\s*,\s*"price"\s*:\s*"?([\d,]{6,9})/i], html);
  const on = first(
    [
      new RegExp(`On-?road\\s*price[^0-9]{0,90}?${v}"[^0-9]{0,40}"price"\\s*:\\s*"?([\\d,]{6,9})`, 'is'),
      new RegExp(`${v}","priceCurrency":"[A-Z]{3}","price":"?([\\d,]{6,9})`, 'is'),
    ],
    html,
  );
  if (ex == null && on == null) return null;
  return { onRoad: on, exShowroom: ex };
}

export async function scrapeBikedekho(bike: Bike, city: string, variant: string): Promise<ScrapeResult | null> {
  const url = urlFor(bike, city);
  if (!url) return null;
  let html: string;
  try {
    html = await fetchText(url);
  } catch (e) {
    console.warn(`[bikedekho] fetch failed for ${bike.id}: ${(e as Error).message}`);
    return null;
  }
  const r = parseBikedekho(html, variant);
  if (!r) console.warn(`[bikedekho] no prices parsed for ${bike.id}`);
  return r;
}
