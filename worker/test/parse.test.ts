import { describe, expect, it } from 'vitest';
import { toInt, first, visibleText, MIN_PRICE, MAX_PRICE } from '../src/scraper/parse';

describe('toInt', () => {
  it('parses Indian-grouped digits', () => {
    expect(toInt('1,86,189')).toBe(186189);
    expect(toInt(' 149957 ')).toBe(149957);
  });
  it('rejects values outside the price window', () => {
    expect(toInt(String(MIN_PRICE - 1))).toBeNull();
    expect(toInt(String(MAX_PRICE + 1))).toBeNull();
    expect(toInt('12')).toBeNull(); // stray small number
  });
  it('returns null for junk', () => {
    expect(toInt('abc')).toBeNull();
    expect(toInt(null)).toBeNull();
  });
});

describe('first', () => {
  it('returns the first in-window match', () => {
    const text = 'On-Road Price ₹ 1,86,189';
    expect(first([/On-?Road\s*Price\s*(?:₹)?\s*([\d,]{6,9})/i], text)).toBe(186189);
  });
  it('skips a matching pattern whose value is out of window, trying the next', () => {
    const text = 'price 10 then real 1,50,000';
    expect(first([/price\s*([\d,]{1,9})/i, /real\s*([\d,]{6,9})/i], text)).toBe(150000);
  });
});

describe('visibleText', () => {
  it('strips tags and collapses whitespace', () => {
    expect(visibleText('<div>  On-Road\n<b>Price</b>  </div>')).toBe(' On-Road Price ');
  });
});
