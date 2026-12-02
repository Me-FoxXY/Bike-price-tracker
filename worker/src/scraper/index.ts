import type { Bike } from '../types';
import { scrapeBikewale } from './bikewale';
import { scrapeBikedekho } from './bikedekho';

export interface ScrapedRecord {
  onRoad: number | null;
  exShowroom: number | null;
  sources: Record<string, { onRoad: number | null; exShowroom: number | null }>;
}

/** IST (UTC+5:30) calendar date, YYYY-MM-DD — the price is an Indian figure. */
export function istDate(d = new Date()): string {
  const ist = new Date(d.getTime() + 5.5 * 60 * 60 * 1000);
  return ist.toISOString().slice(0, 10);
}

export function istTimestamp(d = new Date()): string {
  const ist = new Date(d.getTime() + 5.5 * 60 * 60 * 1000);
  return ist.toISOString().replace('Z', '+05:30');
}

/**
 * Scrape all sources for one bike with per-source isolation, then cross-check:
 * the headline on-road/ex-showroom is the LOWEST across sources (best deal we can
 * see), mirroring the original Python behaviour. Returns null only if every
 * source is unusable.
 */
export async function scrapeBike(bike: Bike, variant: string, city: string): Promise<ScrapedRecord | null> {
  const results = await Promise.allSettled([
    scrapeBikewale(bike, city),
    scrapeBikedekho(bike, city, variant),
  ]);

  const sources: ScrapedRecord['sources'] = {};
  const names = ['bikewale', 'bikedekho'] as const;
  results.forEach((r, i) => {
    const name = names[i];
    if (name && r.status === 'fulfilled' && r.value) {
      sources[name] = { onRoad: r.value.onRoad, exShowroom: r.value.exShowroom };
    }
  });

  const onRoads = Object.values(sources)
    .map((s) => s.onRoad)
    .filter((v): v is number => v != null);
  const exShows = Object.values(sources)
    .map((s) => s.exShowroom)
    .filter((v): v is number => v != null);

  if (onRoads.length === 0 && exShows.length === 0) return null;

  return {
    onRoad: onRoads.length ? Math.min(...onRoads) : null,
    exShowroom: exShows.length ? Math.min(...exShows) : null,
    sources,
  };
}
