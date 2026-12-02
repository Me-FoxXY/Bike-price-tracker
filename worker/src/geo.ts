// ---------------------------------------------------------------------------
// Indian cities + per-state two-wheeler road-tax rates.
//
// Used to ESTIMATE the on-road price for any city from a bike's ex-showroom:
//   on-road ≈ ex-showroom + road tax (state %) + insurance + fixed charges.
//
// Rates are indicative — real road tax varies by price slab, engine cc, vehicle
// age and sometimes municipality, and insurance depends on IDV/add-ons. The app
// always labels these numbers "estimated". Real scraped prices, where we have
// them, take precedence over this estimate.
// ---------------------------------------------------------------------------

import type { City, GeoConfig } from './types';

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
};

/** Fallback car road tax for a state we don't have a rate for. */
export const DEFAULT_CAR_TAX = 11;
/** First-year comprehensive car insurance, approx % of ex-showroom. */
export const CAR_INSURANCE_PCT = 3.5;
/** Registration + handling + FASTag + TCS/misc for a car, approx flat rupees. */
export const CAR_FIXED_CHARGES = 18000;

/** Major Indian cities with their state and coordinates (for nearest-city match). */
export const CITIES: City[] = [
  // Maharashtra
  { name: 'Mumbai', state: 'Maharashtra', lat: 19.076, lng: 72.8777 },
  { name: 'Pune', state: 'Maharashtra', lat: 18.5204, lng: 73.8567 },
  { name: 'Nagpur', state: 'Maharashtra', lat: 21.1458, lng: 79.0882 },
  { name: 'Nashik', state: 'Maharashtra', lat: 19.9975, lng: 73.7898 },
  { name: 'Aurangabad', state: 'Maharashtra', lat: 19.8762, lng: 75.3433 },
  // Delhi
  { name: 'New Delhi', state: 'Delhi', lat: 28.6139, lng: 77.209 },
  // Karnataka
  { name: 'Bengaluru', state: 'Karnataka', lat: 12.9716, lng: 77.5946 },
  { name: 'Mysuru', state: 'Karnataka', lat: 12.2958, lng: 76.6394 },
  { name: 'Mangaluru', state: 'Karnataka', lat: 12.9141, lng: 74.856 },
  { name: 'Hubballi', state: 'Karnataka', lat: 15.3647, lng: 75.124 },
  // Tamil Nadu
  { name: 'Chennai', state: 'Tamil Nadu', lat: 13.0827, lng: 80.2707 },
  { name: 'Coimbatore', state: 'Tamil Nadu', lat: 11.0168, lng: 76.9558 },
  { name: 'Madurai', state: 'Tamil Nadu', lat: 9.9252, lng: 78.1198 },
  { name: 'Tiruchirappalli', state: 'Tamil Nadu', lat: 10.7905, lng: 78.7047 },
  { name: 'Salem', state: 'Tamil Nadu', lat: 11.6643, lng: 78.146 },
  // Telangana
  { name: 'Hyderabad', state: 'Telangana', lat: 17.385, lng: 78.4867 },
  { name: 'Warangal', state: 'Telangana', lat: 17.9689, lng: 79.5941 },
  // Kerala
  { name: 'Thiruvananthapuram', state: 'Kerala', lat: 8.5241, lng: 76.9366 },
  { name: 'Kochi', state: 'Kerala', lat: 9.9312, lng: 76.2673 },
  { name: 'Kozhikode', state: 'Kerala', lat: 11.2588, lng: 75.7804 },
  { name: 'Thrissur', state: 'Kerala', lat: 10.5276, lng: 76.2144 },
  // West Bengal
  { name: 'Kolkata', state: 'West Bengal', lat: 22.5726, lng: 88.3639 },
  { name: 'Siliguri', state: 'West Bengal', lat: 26.7271, lng: 88.3953 },
  { name: 'Asansol', state: 'West Bengal', lat: 23.6739, lng: 86.9524 },
  // Gujarat
  { name: 'Ahmedabad', state: 'Gujarat', lat: 23.0225, lng: 72.5714 },
  { name: 'Surat', state: 'Gujarat', lat: 21.1702, lng: 72.8311 },
  { name: 'Vadodara', state: 'Gujarat', lat: 22.3072, lng: 73.1812 },
  { name: 'Rajkot', state: 'Gujarat', lat: 22.3039, lng: 70.8022 },
  // Rajasthan
  { name: 'Jaipur', state: 'Rajasthan', lat: 26.9124, lng: 75.7873 },
  { name: 'Jodhpur', state: 'Rajasthan', lat: 26.2389, lng: 73.0243 },
  { name: 'Udaipur', state: 'Rajasthan', lat: 24.5854, lng: 73.7125 },
  { name: 'Kota', state: 'Rajasthan', lat: 25.2138, lng: 75.8648 },
  // Uttar Pradesh
  { name: 'Lucknow', state: 'Uttar Pradesh', lat: 26.8467, lng: 80.9462 },
  { name: 'Kanpur', state: 'Uttar Pradesh', lat: 26.4499, lng: 80.3319 },
  { name: 'Noida', state: 'Uttar Pradesh', lat: 28.5355, lng: 77.391 },
  { name: 'Ghaziabad', state: 'Uttar Pradesh', lat: 28.6692, lng: 77.4538 },
  { name: 'Agra', state: 'Uttar Pradesh', lat: 27.1767, lng: 78.0081 },
  { name: 'Varanasi', state: 'Uttar Pradesh', lat: 25.3176, lng: 82.9739 },
  { name: 'Prayagraj', state: 'Uttar Pradesh', lat: 25.4358, lng: 81.8463 },
  { name: 'Meerut', state: 'Uttar Pradesh', lat: 28.9845, lng: 77.7064 },
  // Madhya Pradesh
  { name: 'Bhopal', state: 'Madhya Pradesh', lat: 23.2599, lng: 77.4126 },
  { name: 'Indore', state: 'Madhya Pradesh', lat: 22.7196, lng: 75.8577 },
  { name: 'Jabalpur', state: 'Madhya Pradesh', lat: 23.1815, lng: 79.9864 },
  { name: 'Gwalior', state: 'Madhya Pradesh', lat: 26.2183, lng: 78.1828 },
  // Bihar
  { name: 'Patna', state: 'Bihar', lat: 25.5941, lng: 85.1376 },
  { name: 'Gaya', state: 'Bihar', lat: 24.7914, lng: 85.0002 },
  // Punjab
  { name: 'Ludhiana', state: 'Punjab', lat: 30.901, lng: 75.8573 },
  { name: 'Amritsar', state: 'Punjab', lat: 31.634, lng: 74.8723 },
  { name: 'Jalandhar', state: 'Punjab', lat: 31.326, lng: 75.5762 },
  // Haryana
  { name: 'Gurugram', state: 'Haryana', lat: 28.4595, lng: 77.0266 },
  { name: 'Faridabad', state: 'Haryana', lat: 28.4089, lng: 77.3178 },
  // Chandigarh
  { name: 'Chandigarh', state: 'Chandigarh', lat: 30.7333, lng: 76.7794 },
  // Andhra Pradesh
  { name: 'Visakhapatnam', state: 'Andhra Pradesh', lat: 17.6868, lng: 83.2185 },
  { name: 'Vijayawada', state: 'Andhra Pradesh', lat: 16.5062, lng: 80.648 },
  { name: 'Guntur', state: 'Andhra Pradesh', lat: 16.3067, lng: 80.4365 },
  { name: 'Tirupati', state: 'Andhra Pradesh', lat: 13.6288, lng: 79.4192 },
  // Odisha
  { name: 'Bhubaneswar', state: 'Odisha', lat: 20.2961, lng: 85.8245 },
  { name: 'Cuttack', state: 'Odisha', lat: 20.4625, lng: 85.883 },
  // Assam
  { name: 'Guwahati', state: 'Assam', lat: 26.1445, lng: 91.7362 },
  // Jharkhand
  { name: 'Ranchi', state: 'Jharkhand', lat: 23.3441, lng: 85.3096 },
  { name: 'Jamshedpur', state: 'Jharkhand', lat: 22.8046, lng: 86.2029 },
  { name: 'Dhanbad', state: 'Jharkhand', lat: 23.7957, lng: 86.4304 },
  // Chhattisgarh
  { name: 'Raipur', state: 'Chhattisgarh', lat: 21.2514, lng: 81.6296 },
  { name: 'Bhilai', state: 'Chhattisgarh', lat: 21.1938, lng: 81.3509 },
  // Uttarakhand
  { name: 'Dehradun', state: 'Uttarakhand', lat: 30.3165, lng: 78.0322 },
  // Himachal Pradesh
  { name: 'Shimla', state: 'Himachal Pradesh', lat: 31.1048, lng: 77.1734 },
  // Goa
  { name: 'Panaji', state: 'Goa', lat: 15.4909, lng: 73.8278 },
  // Jammu and Kashmir
  { name: 'Srinagar', state: 'Jammu and Kashmir', lat: 34.0837, lng: 74.7973 },
  { name: 'Jammu', state: 'Jammu and Kashmir', lat: 32.7266, lng: 74.857 },
  // Puducherry
  { name: 'Puducherry', state: 'Puducherry', lat: 11.9416, lng: 79.8083 },
  // North-east
  { name: 'Agartala', state: 'Tripura', lat: 23.8315, lng: 91.2868 },
  { name: 'Shillong', state: 'Meghalaya', lat: 25.5788, lng: 91.8933 },
  { name: 'Imphal', state: 'Manipur', lat: 24.817, lng: 93.9368 },
  { name: 'Aizawl', state: 'Mizoram', lat: 23.7271, lng: 92.7176 },
  { name: 'Kohima', state: 'Nagaland', lat: 25.6751, lng: 94.1086 },
  { name: 'Itanagar', state: 'Arunachal Pradesh', lat: 27.0844, lng: 93.6053 },
  { name: 'Gangtok', state: 'Sikkim', lat: 27.3314, lng: 88.6138 },
];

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
