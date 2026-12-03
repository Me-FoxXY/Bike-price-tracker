// ---------------------------------------------------------------------------
// Indian cities + per-state two-wheeler/car road-tax rates.
//
// Used to ESTIMATE the on-road price for any city from a vehicle's ex-showroom:
//   on-road ≈ ex-showroom + road tax (state %) + insurance + fixed charges.
//
// Rates are indicative — real road tax varies by price slab, engine cc, vehicle
// age and sometimes municipality, and insurance depends on IDV/add-ons. The app
// always labels these numbers "estimated". Real scraped prices, where we have
// them, take precedence over this estimate.
//
// The on-road number depends only on the STATE, so every town in a state yields
// the same estimate. The city list (CITIES, in ./cities) is just for finding your
// place + GPS matching; the app also offers a per-state fallback for any town not
// listed. Tax keys below must match the `state` strings used in ./cities exactly.
// ---------------------------------------------------------------------------

import type { GeoConfig } from './types';
import { CITIES } from './cities';

/** Two-wheeler road/registration tax as a % of ex-showroom, by state. Indicative. */
export const STATE_ROAD_TAX: Record<string, number> = {
  'Andhra Pradesh': 12,
  'Arunachal Pradesh': 8,
  Assam: 8,
  Bihar: 12,
  Chhattisgarh: 8,
  Delhi: 8,
  Goa: 10,
  Gujarat: 6,
  Haryana: 8,
  'Himachal Pradesh': 7,
  Jharkhand: 8,
  Karnataka: 14,
  Kerala: 10,
  'Madhya Pradesh': 8,
  Maharashtra: 11,
  Manipur: 7,
  Meghalaya: 7,
  Mizoram: 7,
  Nagaland: 7,
  Odisha: 8,
  Punjab: 9,
  Rajasthan: 8,
  Sikkim: 7,
  'Tamil Nadu': 12,
  Telangana: 12,
  Tripura: 7,
  'Uttar Pradesh': 8,
  Uttarakhand: 8,
  'West Bengal': 10,
  Chandigarh: 6,
  'Jammu and Kashmir': 8,
  Puducherry: 6,
  Ladakh: 8,
  'Andaman and Nicobar Islands': 6,
  Lakshadweep: 6,
  'Dadra and Nagar Haveli and Daman and Diu': 6,
};

/** Fallback road tax for a state we don't have a rate for. */
export const DEFAULT_ROAD_TAX = 9;
/** First-year comprehensive insurance, approx % of ex-showroom. */
export const INSURANCE_PCT = 6;
/** Registration + handling + FASTag + misc, approx flat rupees. */
export const FIXED_CHARGES = 7000;

// --- Cars -------------------------------------------------------------------
// Car road tax is a different (and much higher) regime than two-wheelers: it is
// levied in price slabs and runs roughly 1.2–1.5× the two-wheeler rate in most
// states. These are indicative mid-slab figures for a typical mass-market car.

/** Car road/registration tax as a % of ex-showroom, by state. Indicative, mid-slab. */
export const STATE_CAR_TAX: Record<string, number> = {
  'Andhra Pradesh': 14,
  'Arunachal Pradesh': 8,
  Assam: 10,
  Bihar: 12,
  Chhattisgarh: 9,
  Delhi: 9,
  Goa: 11,
  Gujarat: 6,
  Haryana: 9,
  'Himachal Pradesh': 8,
  Jharkhand: 9,
  Karnataka: 16,
  Kerala: 13,
  'Madhya Pradesh': 11,
  Maharashtra: 12,
  Manipur: 8,
  Meghalaya: 8,
  Mizoram: 8,
  Nagaland: 8,
  Odisha: 10,
  Punjab: 10,
  Rajasthan: 10,
  Sikkim: 8,
  'Tamil Nadu': 13,
  Telangana: 14,
  Tripura: 8,
  'Uttar Pradesh': 9,
  Uttarakhand: 9,
  'West Bengal': 10,
  Chandigarh: 8,
  'Jammu and Kashmir': 9,
  Puducherry: 7,
  Ladakh: 9,
  'Andaman and Nicobar Islands': 8,
  Lakshadweep: 8,
  'Dadra and Nagar Haveli and Daman and Diu': 8,
};

/** Fallback car road tax for a state we don't have a rate for. */
export const DEFAULT_CAR_TAX = 11;
/** First-year comprehensive car insurance, approx % of ex-showroom. */
export const CAR_INSURANCE_PCT = 3.5;
/** Registration + handling + FASTag + TCS/misc for a car, approx flat rupees. */
export const CAR_FIXED_CHARGES = 18000;

/** Estimated on-road price for a given ex-showroom and state. Indicative. */
export function estimateOnRoad(exShowroom: number, state: string, type: 'bike' | 'car' = 'bike'): number {
  const isCar = type === 'car';
  const pct = (isCar ? STATE_CAR_TAX[state] : STATE_ROAD_TAX[state]) ?? (isCar ? DEFAULT_CAR_TAX : DEFAULT_ROAD_TAX);
  const insPct = isCar ? CAR_INSURANCE_PCT : INSURANCE_PCT;
  const fixed = isCar ? CAR_FIXED_CHARGES : FIXED_CHARGES;
  const roadTax = Math.round((exShowroom * pct) / 100);
  const insurance = Math.round((exShowroom * insPct) / 100);
  return exShowroom + roadTax + insurance + fixed;
}

/** Everything the app needs to estimate on-road for any city, in one payload. */
export function geoConfig(): GeoConfig {
  return {
    cities: CITIES,
    tax: STATE_ROAD_TAX,
    defaultTax: DEFAULT_ROAD_TAX,
    insurancePct: INSURANCE_PCT,
    fixedCharges: FIXED_CHARGES,
    carTax: STATE_CAR_TAX,
    carDefaultTax: DEFAULT_CAR_TAX,
    carInsurancePct: CAR_INSURANCE_PCT,
    carFixedCharges: CAR_FIXED_CHARGES,
  };
}
