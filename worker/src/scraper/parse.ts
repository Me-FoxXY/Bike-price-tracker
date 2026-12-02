// Shared parsing helpers — a TypeScript port of the original scraper/scrape.py.
// Kept source-agnostic so bikewale.ts / bikedekho.ts just supply patterns.

// Plausible price window (INR) for the WHOLE market: a cheap scooter (~₹40k) up
// to premium/superbikes (a few ₹10L). Anything outside is treated as a bad parse
// so a layout glitch or stray number never writes a nonsense record.
export const MIN_PRICE = 20_000;
export const MAX_PRICE = 20_000_000;

export interface ScrapeResult {
  onRoad: number | null;
  exShowroom: number | null;
}

/** '1,86,189' -> 186189, with a sanity-check against the price window. */
export function toInt(raw: string | undefined | null): number | null {
  if (raw == null) return null;
  const n = Number.parseInt(raw.replace(/,/g, '').trim(), 10);
  if (!Number.isFinite(n)) return null;
  return n >= MIN_PRICE && n <= MAX_PRICE ? n : null;
}

/** First pattern that yields a value inside the price window. */
export function first(patterns: RegExp[], html: string): number | null {
  for (const re of patterns) {
    const m = re.exec(html);
    if (m && m[1]) {
      const v = toInt(m[1]);
      if (v != null) return v;
    }
  }
  return null;
}

/**
 * Strip tags and collapse whitespace so we read what a human sees, not the
 * page's embedded JSON (which holds prices for every variant and nearby city).
 */
export function visibleText(html: string): string {
  return html.replace(/<[^>]+>/g, ' ').replace(/\s+/g, ' ');
}

const UA =
  'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 ' +
  '(KHTML, like Gecko) Chrome/124.0 Safari/537.36';

/** GET with realistic headers + a small retry/backoff. Throws on repeated failure. */
export async function fetchText(url: string, attempts = 3): Promise<string> {
  let lastErr: unknown;
  for (let i = 0; i < attempts; i++) {
    try {
      const res = await fetch(url, {
        headers: {
          'User-Agent': UA,
          'Accept-Language': 'en-IN,en;q=0.9',
          Accept: 'text/html,application/xhtml+xml',
        },
      });
      if (!res.ok) throw new Error(`HTTP ${res.status}`);
      return await res.text();
    } catch (e) {
      lastErr = e;
      if (i < attempts - 1) await sleep(500 * (i + 1));
    }
  }
  throw lastErr instanceof Error ? lastErr : new Error(String(lastErr));
}

export function sleep(ms: number): Promise<void> {
  return new Promise((r) => setTimeout(r, ms));
}
