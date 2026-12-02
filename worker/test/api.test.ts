import { describe, expect, it } from 'vitest';
import { SELF } from 'cloudflare:test';

const BASE = 'https://test.local';
const get = (p: string) => SELF.fetch(BASE + p);

describe('API (against seeded D1)', () => {
  it('GET /health', async () => {
    const r = await get('/health');
    expect(r.status).toBe(200);
    expect(await r.json()).toEqual({ ok: true });
  });

  it('GET /api/catalog searches by name', async () => {
    const r = await get('/api/catalog?q=xpulse');
    const body = (await r.json()) as { items: { id: string }[]; total: number };
    expect(body.total).toBeGreaterThanOrEqual(1);
    expect(body.items.some((b) => b.id === 'hero-xpulse-200-4v')).toBe(true);
  });

  it('GET /api/catalog paginates', async () => {
    const r = await get('/api/catalog?pageSize=1&page=1');
    const body = (await r.json()) as { items: unknown[]; pageSize: number };
    expect(body.pageSize).toBe(1);
    expect(body.items.length).toBeLessThanOrEqual(1);
  });

  it('GET /api/latest returns a change indicator', async () => {
    const r = await get('/api/latest');
    const body = (await r.json()) as { items: { bikeId: string; onRoad: number; prevOnRoad: number | null }[] };
    const x = body.items.find((i) => i.bikeId === 'hero-xpulse-200-4v');
    expect(x).toBeDefined();
    expect(x!.onRoad).toBe(186189);
    expect(x).toHaveProperty('prevOnRoad');
  });

  it('GET /api/bikes/:id/history returns the migrated series', async () => {
    const r = await get('/api/bikes/hero-xpulse-200-4v/history');
    const body = (await r.json()) as { bike: { model: string }; points: unknown[] };
    expect(body.bike.model).toBe('Xpulse 200 4V');
    expect(body.points.length).toBeGreaterThanOrEqual(15);
  });

  it('GET /api/compare returns per-bike point series', async () => {
    const r = await get('/api/compare?ids=hero-xpulse-200-4v');
    const body = (await r.json()) as { items: { points: unknown[] }[] };
    expect(body.items).toHaveLength(1);
    expect(body.items[0]!.points.length).toBeGreaterThanOrEqual(15);
  });

  it('GET unknown bike -> 404', async () => {
    const r = await get('/api/bikes/does-not-exist');
    expect(r.status).toBe(404);
  });

  it('POST /api/track rejects unknown bike', async () => {
    const r = await SELF.fetch(BASE + '/api/track', {
      method: 'POST',
      headers: { 'content-type': 'application/json' },
      body: JSON.stringify({ bikeId: 'nope' }),
    });
    expect(r.status).toBe(404);
  });

  it('POST /api/track requires bikeId', async () => {
    const r = await SELF.fetch(BASE + '/api/track', {
      method: 'POST',
      headers: { 'content-type': 'application/json' },
      body: JSON.stringify({}),
    });
    expect(r.status).toBe(400);
  });
});
