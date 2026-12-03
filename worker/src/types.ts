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
  carwale?: string;
  cardekho?: string;
}

/** Vehicle category. The catalog table is shared; `type` discriminates. */
export type VehicleType = 'bike' | 'car';

/** Catalog entry — one vehicle model (bike or car). */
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
  type: VehicleType;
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
  type?: VehicleType;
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

/** A selectable city with the state (for road tax) and coordinates (nearest match). */
export interface City {
  name: string;
  state: string;
  lat: number;
  lng: number;
}

/** On-road estimation config the app fetches once and caches. */
export interface GeoConfig {
  cities: City[];
  // Two-wheeler assumptions.
  tax: Record<string, number>;
  defaultTax: number;
  insurancePct: number;
  fixedCharges: number;
  // Car assumptions (higher road tax, lower insurance %, higher fixed charges).
  carTax: Record<string, number>;
  carDefaultTax: number;
  carInsurancePct: number;
  carFixedCharges: number;
}
