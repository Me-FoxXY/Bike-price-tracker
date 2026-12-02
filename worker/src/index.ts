import { Hono } from 'hono';
import { cors } from 'hono/cors';
import { Db } from './db';
import type { CatalogQuery, Env } from './types';
import { runScheduled, scrapeTrackedOne } from './scheduled';
import { geoConfig } from './geo';

const app = new Hono<{ Bindings: Env; Variables: { db: Db } }>();

app.use('*', cors());
app.use('*', async (c, next) => {
  c.set('db', new Db(c.env.DB));
  await next();
});

app.get('/health', (c) => c.json({ ok: true }));

// --- Catalog (whole-market, searchable) ------------------------------------
app.get('/api/catalog', async (c) => {
  const q = c.req.query();
  const num = (v: string | undefined): number | undefined => {
    if (v == null || v === '') return undefined;
    const n = Number(v);
    return Number.isFinite(n) ? n : undefined;
  };
  const query: CatalogQuery = {
    q: q.q || undefined,
    brand: q.brand || undefined,
    segment: q.segment || undefined,
    type: q.type === 'car' || q.type === 'bike' ? q.type : undefined,
    min: num(q.min),
    max: num(q.max),
    sort: (q.sort as CatalogQuery['sort']) || 'popularity',
    page: Math.max(1, num(q.page) ?? 1),
    pageSize: Math.min(100, Math.max(1, num(q.pageSize) ?? 20)),
  };
  return c.json(await c.get('db').catalog(query));
});

const vType = (v: string | undefined): 'bike' | 'car' | undefined =>
  v === 'car' || v === 'bike' ? v : undefined;
app.get('/api/brands', async (c) => c.json({ items: await c.get('db').brands(vType(c.req.query('type'))) }));
app.get('/api/segments', async (c) => c.json({ items: await c.get('db').segments(vType(c.req.query('type'))) }));

// Cities + per-state road-tax config, so the app can estimate on-road for any city.
app.get('/api/geo', (c) => c.json(geoConfig()));

app.get('/api/latest', async (c) => c.json({ items: await c.get('db').latest() }));

app.get('/api/bikes/:id', async (c) => {
  const bike = await c.get('db').bike(c.req.param('id'));
  return bike ? c.json(bike) : c.json({ error: 'not_found' }, 404);
});

app.get('/api/bikes/:id/history', async (c) => {
  const res = await c
    .get('db')
    .historyResponse(c.req.param('id'), c.req.query('city') || undefined, c.req.query('variant') || undefined);
  return res ? c.json(res) : c.json({ error: 'not_found' }, 404);
});

// --- Compare (overlaid charts) ---------------------------------------------
app.get('/api/compare', async (c) => {
  const ids = (c.req.query('ids') || '')
    .split(',')
    .map((s) => s.trim())
    .filter(Boolean)
    .slice(0, 4);
  if (!ids.length) return c.json({ error: 'ids required' }, 400);
  const city = c.req.query('city') || undefined;
  const variant = c.req.query('variant') || undefined;
  const db = c.get('db');
  const items = await Promise.all(
    ids.map(async (id) => {
      const bike = await db.bike(id);
      if (!bike) return null;
      return { bike, points: await db.history(id, city, variant) };
    }),
  );
  return c.json({ items: items.filter(Boolean) });
});

// --- On-demand tracking -----------------------------------------------------
app.post('/api/track', async (c) => {
  type TrackBody = { bikeId?: string; variant?: string; city?: string };
  const body = await c.req.json<TrackBody>().catch((): TrackBody => ({}));
  const bikeId = body.bikeId;
  if (!bikeId) return c.json({ error: 'bikeId required' }, 400);
  const db = c.get('db');
  const bike = await db.bike(bikeId);
  if (!bike) return c.json({ error: 'unknown bike' }, 404);
  const variant = body.variant || bike.variants[0] || 'STD';
  const city = body.city || 'Thiruvananthapuram';
  await db.track(bikeId, variant, city);
  // Kick off a first scrape in the background so the bike gets a price without
  // waiting for the next daily cron; the client can refetch /api/latest shortly.
  c.executionCtx.waitUntil(
    scrapeTrackedOne(db, bike, variant, city).catch((e) =>
      console.warn(`[track] first scrape failed for ${bikeId}: ${(e as Error).message}`),
    ),
  );
  return c.json({ tracked: true, bikeId, variant, city });
});

export default {
  fetch: app.fetch,
  async scheduled(event: ScheduledController, env: Env, ctx: ExecutionContext): Promise<void> {
    ctx.waitUntil(runScheduled(event, env));
  },
};
