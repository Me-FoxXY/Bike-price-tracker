import { describe, expect, it } from 'vitest';
import { parseBikewale } from '../src/scraper/bikewale';
import { parseBikedekho } from '../src/scraper/bikedekho';
import { istDate } from '../src/scraper';

describe('parseBikewale', () => {
  it('reads ex-showroom and on-road from visible text', () => {
    const visible = 'Hero Xpulse 200 4V STD Ex-showroom ₹ 1,49,957 On-Road Price ₹ 1,86,189 EMI';
    expect(parseBikewale(visible)).toEqual({ onRoad: 186189, exShowroom: 149957 });
  });
  it('returns null when nothing parses', () => {
    expect(parseBikewale('no prices here')).toBeNull();
  });
  it('tolerates a missing on-road figure', () => {
    expect(parseBikewale('Ex-showroom Rs 1,49,957')).toEqual({ onRoad: null, exShowroom: 149957 });
  });
});

describe('parseBikedekho', () => {
  const html =
    '{"name":"Ex-showroom","price":"149957"} ... On-road price for STD' +
    '"STD","priceCurrency":"INR","price":"187562"';
  it('reads ex-showroom and the variant-specific on-road from raw html', () => {
    expect(parseBikedekho(html, 'STD')).toEqual({ onRoad: 187562, exShowroom: 149957 });
  });
  it('escapes regex-special variant names safely', () => {
    const h = '"Ex-showroom","price":"149957" "Pro+","priceCurrency":"INR","price":"199999"';
    expect(parseBikedekho(h, 'Pro+')).toEqual({ onRoad: 199999, exShowroom: 149957 });
  });
});

describe('istDate', () => {
  it('rolls into the next day for a late-UTC instant', () => {
    // 2026-12-02 19:00 UTC is 2026-12-03 00:30 IST
    expect(istDate(new Date('2026-12-02T19:00:00Z'))).toBe('2026-12-03');
  });
});
