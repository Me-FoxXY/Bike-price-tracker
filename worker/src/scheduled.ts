// Cron entry point + the scrape/catalog bodies.
//
//   "30 3 * * *"  -> daily price scrape (a rotating batch of the tracked set)
//   "0 2 * * 0"   -> weekly catalog crawl
//
// Reliability notes (see plan): source sites may rate-limit/ block Cloudflare
// egress IPs, and Workers cap subrequests/CPU per invocation. We therefore scrape
// a bounded BATCH per tick (least-recently-scraped first) with per-bike isolation
// and polite spacing. If CF IPs get blocked wholesale, the same `scrapeBike`
// module can be driven from an external runner (GitHub Actions) that POSTs rows in.
import { Db } from './db';
import type { Bike, Env } from './types';
import { scrapeBike, istDate, istTimestamp } from './scraper';
import { sleep } from './scraper/parse';
import { buildCatalog } from './catalog';

export async function runScheduled(event: ScheduledController, env: Env): Promise<void> {
  if (event.cron === '0 2 * * 0') {
    await buildCatalog(env);
    return;
  }
  await scrapeDailyBatch(env);
}

/** Scrape one tracked bike and persist the day's record. Returns the result. */
export async function scrapeTrackedOne(
  db: Db,
  bike: Bike,
  variant: string,
  city: string,
): Promise<{ onRoad: number | null; exShowroom: number | null } | null> {
  const rec = await scrapeBike(bike, variant, city);
  if (!rec) return null;
  await db.insertPrice({
    bikeId: bike.id,
    variant,
    city,
    date: istDate(),
    onRoad: rec.onRoad,
    exShowroom: rec.exShowroom,
    sources: rec.sources,
    checkedAt: istTimestamp(),
  });
  return { onRoad: rec.onRoad, exShowroom: rec.exShowroom };
}

async function scrapeDailyBatch(env: Env): Promise<void> {
  const db = new Db(env.DB);
  const batchSize = Number.parseInt(env.SCRAPE_BATCH_SIZE ?? '25', 10) || 25;
  const batch = await db.trackedBatch(batchSize);
  if (batch.length === 0) {
    console.log('[cron] nothing tracked yet');
    return;
  }

  let ok = 0;
  let failed = 0;
  for (const t of batch) {
    try {
      const bike = await db.bike(t.bikeId);
      if (!bike) {
        failed++;
        continue;
      }
      const res = await scrapeTrackedOne(db, bike, t.variant, t.city);
      if (res && (res.onRoad != null || res.exShowroom != null)) ok++;
      else failed++;
    } catch (e) {
      failed++;
      console.warn(`[cron] ${t.bikeId} failed: ${(e as Error).message}`);
    }
    await sleep(750); // be polite between requests
  }
  console.log(`[cron] daily scrape done: ${ok} ok, ${failed} failed of ${batch.length}`);
}
