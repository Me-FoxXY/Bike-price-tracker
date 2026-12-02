// ---------------------------------------------------------------------------
// The API / data contract. The Android app and the scraper both build on this.
// ---------------------------------------------------------------------------

export interface Env {
  DB: D1Database;
  SCRAPE_BATCH_SIZE?: string;
}

/** Which source pages a bike can be scraped from (url path after the host). */
export interface BikeSources {
  bikewale?: string;
  bikedekho?: string;
}

/** Catalog entry — one bike model. */
export interface Bike {
  id: string;
  brand: string;
  model: string;
  segment: string | null;
  image: string | null;
  variants: string[];
  popularity: number;
  indicativeExShowroom: number | null;
  sources: BikeSources;
  updatedAt: string | null;
}

/** One day's tracked price for a bike/variant/city. */
export interface PricePoint {
  date: string;
  onRoad: number | null;
  exShowroom: number | null;
  city: string;
  variant: string;
}

/** Compact current snapshot used by list & compare screens. */
export interface LatestPrice {
  bikeId: string;
  brand: string;
  model: string;
  variant: string;
  city: string;
  onRoad: number | null;
  exShowroom: number | null;
  prevOnRoad: number | null;
  date: string;
}

export interface HistoryResponse {
  bike: Bike;
  city: string;
  variant: string;
  points: PricePoint[];
}

export interface CatalogQuery {
  q?: string;
  brand?: string;
  segment?: string;
  min?: number;
  max?: number;
  sort?: 'popularity' | 'priceAsc' | 'priceDesc' | 'brand';
  page: number;
  pageSize: number;
}

export interface Paginated<T> {
  items: T[];
  page: number;
  pageSize: number;
  total: number;
}
