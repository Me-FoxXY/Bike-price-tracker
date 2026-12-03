import type { Bike } from '../types';
import type { ScrapeResult } from './parse';
import { scrapeBikewale } from './bikewale';
import { scrapeBikedekho } from './bikedekho';
import { scrapeCarwale } from './carwale';
import { scrapeCardekho } from './cardekho';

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

type NamedSource = [name: string, run: () => Promise<ScrapeResult | null>];

/**
 * Run each source with per-source isolation, then cross-check: the headline
 * on-road/ex-showroom is the LOWEST across sources (best deal we can see),
 * mirroring the original Python behaviour. Returns null if every source fails.
 */
async function combine(srcs: NamedSource[]): Promise<ScrapedRecord | null> {
  const settled = await Promise.allSettled(srcs.map(([, run]) => run()));

  const sources: ScrapedRecord['sources'] = {};
  settled.forEach((r, i) => {
    const name = srcs[i]?.[0];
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

/**
 * Scrape all sources for one vehicle. Cars use CarWale/CarDekho, two-wheelers use
 * BikeWale/BikeDekho — the catalog `type` discriminates. Returns null only if
 * every source is unusable.
 */
export async function scrapeBike(bike: Bike, variant: string, city: string): Promise<ScrapedRecord | null> {
  if (bike.type === 'car') {
    return combine([
      ['carwale', () => scrapeCarwale(bike, city)],
      ['cardekho', () => scrapeCardekho(bike, city)],
    ]);
  }
  return combine([
    ['bikewale', () => scrapeBikewale(bike, city)],
    ['bikedekho', () => scrapeBikedekho(bike, city, variant)],
  ]);
}
