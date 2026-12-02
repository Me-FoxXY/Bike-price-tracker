// Typed D1 queries. Keeps all SQL in one place so routes and the scraper share it.
import type {
  Bike,
  BikeSources,
  CatalogQuery,
  HistoryResponse,
  LatestPrice,
  Paginated,
  PricePoint,
} from './types';

// Raw row shapes as stored in D1 (snake_case, JSON-as-text).
interface BikeRow {
  id: string;
  brand: string;
  model: string;
  segment: string | null;
  image: string | null;
  variants: string;
  popularity: number;
  indicative_ex_showroom: number | null;
  sources: string;
  updated_at: string | null;
  type: string | null;
}

interface HistoryRow {
  bike_id: string;
  variant: string;
  city: string;
  date: string;
  on_road: number | null;
  ex_showroom: number | null;
  sources: string;
  checked_at: string | null;
}

function parseJson<T>(raw: string | null | undefined, fallback: T): T {
  if (!raw) return fallback;
  try {
    return JSON.parse(raw) as T;
  } catch {
    return fallback;
  }
}

function toBike(r: BikeRow): Bike {
  return {
    id: r.id,
    brand: r.brand,
    model: r.model,
    segment: r.segment,
    image: r.image,
    variants: parseJson<string[]>(r.variants, []),
    popularity: r.popularity,
    indicativeExShowroom: r.indicative_ex_showroom,
    sources: parseJson<BikeSources>(r.sources, {}),
    updatedAt: r.updated_at,
    type: r.type === 'car' ? 'car' : 'bike',
  };
}

function toPoint(r: HistoryRow): PricePoint {
  return {
    date: r.date,
    onRoad: r.on_road,
    exShowroom: r.ex_showroom,
    city: r.city,
    variant: r.variant,
  };
}

export class Db {
  constructor(private readonly d1: D1Database) {}

  // --- Catalog ------------------------------------------------------------

  async catalog(q: CatalogQuery): Promise<Paginated<Bike>> {
    const where: string[] = [];
    const binds: unknown[] = [];

    if (q.q) {
      where.push('(LOWER(brand) LIKE ?1 OR LOWER(model) LIKE ?1)');
      binds.push(`%${q.q.toLowerCase()}%`);
    }
    if (q.brand) {
      binds.push(q.brand);
      where.push(`brand = ?${binds.length}`);
    }
    if (q.segment) {
      binds.push(q.segment);
      where.push(`segment = ?${binds.length}`);
    }
    if (q.type) {
      binds.push(q.type);
      where.push(`type = ?${binds.length}`);
    }
    if (q.min != null) {
      binds.push(q.min);
      where.push(`indicative_ex_showroom >= ?${binds.length}`);
    }
    if (q.max != null) {
      binds.push(q.max);
      where.push(`indicative_ex_showroom <= ?${binds.length}`);
    }
    const whereSql = where.length ? `WHERE ${where.join(' AND ')}` : '';

    const order =
      q.sort === 'priceAsc'
        ? 'indicative_ex_showroom ASC'
        : q.sort === 'priceDesc'
          ? 'indicative_ex_showroom DESC'
          : q.sort === 'brand'
            ? 'brand ASC, model ASC'
            : 'popularity DESC, model ASC';

    const countRow = await this.d1
      .prepare(`SELECT COUNT(*) AS n FROM bikes ${whereSql}`)
      .bind(...binds)
      .first<{ n: number }>();
    const total = countRow?.n ?? 0;

    const offset = (q.page - 1) * q.pageSize;
    const rows = await this.d1
      .prepare(`SELECT * FROM bikes ${whereSql} ORDER BY ${order} LIMIT ? OFFSET ?`)
      .bind(...binds, q.pageSize, offset)
      .all<BikeRow>();

    return {
      items: (rows.results ?? []).map(toBike),
      page: q.page,
      pageSize: q.pageSize,
      total,
    };
  }

  async bike(id: string): Promise<Bike | null> {
    const r = await this.d1.prepare('SELECT * FROM bikes WHERE id = ?').bind(id).first<BikeRow>();
    return r ? toBike(r) : null;
  }

  async brands(type?: string): Promise<string[]> {
    const sql = type
      ? 'SELECT DISTINCT brand FROM bikes WHERE type = ? ORDER BY brand'
      : 'SELECT DISTINCT brand FROM bikes ORDER BY brand';
    const stmt = this.d1.prepare(sql);
    const rows = await (type ? stmt.bind(type) : stmt).all<{ brand: string }>();
    return (rows.results ?? []).map((r) => r.brand);
  }

  async segments(type?: string): Promise<string[]> {
    const sql = type
      ? "SELECT DISTINCT segment FROM bikes WHERE type = ? AND segment IS NOT NULL AND segment <> '' ORDER BY segment"
      : "SELECT DISTINCT segment FROM bikes WHERE segment IS NOT NULL AND segment <> '' ORDER BY segment";
    const stmt = this.d1.prepare(sql);
    const rows = await (type ? stmt.bind(type) : stmt).all<{ segment: string }>();
    return (rows.results ?? []).map((r) => r.segment);
  }

  async upsertBike(b: Bike): Promise<void> {
    await this.d1
      .prepare(
        `INSERT INTO bikes (id, brand, model, segment, image, variants, popularity, indicative_ex_showroom, sources, updated_at, type)
         VALUES (?,?,?,?,?,?,?,?,?,?,?)
         ON CONFLICT(id) DO UPDATE SET
           brand=excluded.brand, model=excluded.model, segment=excluded.segment,
           image=excluded.image, variants=excluded.variants, popularity=excluded.popularity,
           indicative_ex_showroom=excluded.indicative_ex_showroom, sources=excluded.sources,
           updated_at=excluded.updated_at, type=excluded.type`,
      )
      .bind(
        b.id,
        b.brand,
        b.model,
        b.segment,
        b.image,
        JSON.stringify(b.variants ?? []),
        b.popularity ?? 0,
        b.indicativeExShowroom,
        JSON.stringify(b.sources ?? {}),
        b.updatedAt ?? new Date().toISOString(),
        b.type === 'car' ? 'car' : 'bike',
      )
      .run();
  }

  // --- History & latest ---------------------------------------------------

  async history(id: string, city?: string, variant?: string): Promise<PricePoint[]> {
    const binds: unknown[] = [id];
    let sql = 'SELECT * FROM price_history WHERE bike_id = ?';
    if (city) {
      binds.push(city);
      sql += ` AND city = ?${binds.length}`;
    }
    if (variant) {
      binds.push(variant);
      sql += ` AND variant = ?${binds.length}`;
    }
    sql += ' ORDER BY date ASC';
    const rows = await this.d1.prepare(sql).bind(...binds).all<HistoryRow>();
    return (rows.results ?? []).map(toPoint);
  }

  async historyResponse(id: string, city?: string, variant?: string): Promise<HistoryResponse | null> {
    const bike = await this.bike(id);
    if (!bike) return null;
    const points = await this.history(id, city, variant);
    return {
      bike,
      city: city ?? points[0]?.city ?? '',
      variant: variant ?? points[0]?.variant ?? '',
      points,
    };
  }

  async latest(bikeIds?: string[]): Promise<LatestPrice[]> {
    // latest view = newest row per bike/variant/city; join bikes for display names;
    // correlated subquery gets the previous day's on_road for the change indicator.
    let sql = `
      SELECT l.bike_id, b.brand, b.model, l.variant, l.city, l.on_road, l.ex_showroom, l.date,
        (SELECT p.on_road FROM price_history p
          WHERE p.bike_id = l.bike_id AND p.variant = l.variant AND p.city = l.city
            AND p.date < l.date
          ORDER BY p.date DESC LIMIT 1) AS prev_on_road
      FROM latest l
      JOIN bikes b ON b.id = l.bike_id`;
    const binds: unknown[] = [];
    if (bikeIds && bikeIds.length) {
      const placeholders = bikeIds.map(() => '?').join(',');
      sql += ` WHERE l.bike_id IN (${placeholders})`;
      binds.push(...bikeIds);
    }
    sql += ' ORDER BY b.brand, b.model';
    const rows = await this.d1
      .prepare(sql)
      .bind(...binds)
      .all<{
        bike_id: string;
        brand: string;
        model: string;
        variant: string;
        city: string;
        on_road: number | null;
        ex_showroom: number | null;
        date: string;
        prev_on_road: number | null;
      }>();
    return (rows.results ?? []).map((r) => ({
      bikeId: r.bike_id,
      brand: r.brand,
      model: r.model,
      variant: r.variant,
      city: r.city,
      onRoad: r.on_road,
      exShowroom: r.ex_showroom,
      prevOnRoad: r.prev_on_road,
      date: r.date,
    }));
  }

  // --- Tracking -----------------------------------------------------------

  async track(bikeId: string, variant: string, city: string): Promise<void> {
    await this.d1
      .prepare(
        `INSERT INTO tracked (bike_id, variant, city, added_at) VALUES (?,?,?,?)
         ON CONFLICT(bike_id, variant, city) DO NOTHING`,
      )
      .bind(bikeId, variant, city, new Date().toISOString())
      .run();
  }

  async trackedList(): Promise<{ bikeId: string; variant: string; city: string }[]> {
    const rows = await this.d1
      .prepare('SELECT bike_id, variant, city FROM tracked ORDER BY added_at')
      .all<{ bike_id: string; variant: string; city: string }>();
    return (rows.results ?? []).map((r) => ({ bikeId: r.bike_id, variant: r.variant, city: r.city }));
  }

  /**
   * A batch of tracked rows, least-recently-scraped first, so repeated daily
   * ticks rotate through the whole set and stay within Worker subrequest limits.
   */
  async trackedBatch(limit: number): Promise<{ bikeId: string; variant: string; city: string }[]> {
    const rows = await this.d1
      .prepare(
        `SELECT t.bike_id, t.variant, t.city,
                (SELECT MAX(p.checked_at) FROM price_history p
                   WHERE p.bike_id=t.bike_id AND p.variant=t.variant AND p.city=t.city) AS last_checked
         FROM tracked t
         ORDER BY last_checked ASC NULLS FIRST
         LIMIT ?`,
      )
      .bind(limit)
      .all<{ bike_id: string; variant: string; city: string }>();
    return (rows.results ?? []).map((r) => ({ bikeId: r.bike_id, variant: r.variant, city: r.city }));
  }

  async isTracked(bikeId: string): Promise<boolean> {
    const r = await this.d1
      .prepare('SELECT 1 AS x FROM tracked WHERE bike_id = ? LIMIT 1')
      .bind(bikeId)
      .first<{ x: number }>();
    return !!r;
  }

  async insertPrice(p: {
    bikeId: string;
    variant: string;
    city: string;
    date: string;
    onRoad: number | null;
    exShowroom: number | null;
    sources: Record<string, unknown>;
    checkedAt: string;
  }): Promise<void> {
    await this.d1
      .prepare(
        `INSERT INTO price_history (bike_id, variant, city, date, on_road, ex_showroom, sources, checked_at)
         VALUES (?,?,?,?,?,?,?,?)
         ON CONFLICT(bike_id, variant, city, date) DO UPDATE SET
           on_road=excluded.on_road, ex_showroom=excluded.ex_showroom,
           sources=excluded.sources, checked_at=excluded.checked_at`,
      )
      .bind(
        p.bikeId,
        p.variant,
        p.city,
        p.date,
        p.onRoad,
        p.exShowroom,
        JSON.stringify(p.sources ?? {}),
        p.checkedAt,
      )
      .run();
  }
}
