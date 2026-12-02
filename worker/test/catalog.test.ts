import { describe, expect, it } from 'vitest';
import { discover } from '../src/catalog';

const FIXTURE = `
<ul class="models">
  <li><a href="/hero-bikes/xpulse-200-4v/">Xpulse 200 4V</a></li>
  <li><a href="/hero-bikes/splendor-plus/">Splendor Plus</a></li>
  <li><a href="/hero-bikes/karizma-xmr/">Karizma XMR</a></li>
  <li><a href="/hero-bikes/xpulse-200-4v/">Xpulse (dup)</a></li>
  <li><a href="/hero-bikes/price/">Price</a></li>
  <li><a href="/hero-bikes/news/">News</a></li>
  <li><a href="/hero-bikes/hero/">Brand landing</a></li>
  <li><a href="/honda-bikes/activa/">Other brand</a></li>
</ul>`;

describe('discover', () => {
  const slugs = discover(FIXTURE, 'hero').map((d) => d.slug);

  it('finds real model slugs', () => {
    expect(slugs).toEqual(['xpulse-200-4v', 'splendor-plus', 'karizma-xmr']);
  });
  it('dedupes repeats', () => {
    expect(slugs.filter((s) => s === 'xpulse-200-4v')).toHaveLength(1);
  });
  it('drops site sections and the brand landing', () => {
    expect(slugs).not.toContain('price');
    expect(slugs).not.toContain('news');
    expect(slugs).not.toContain('hero');
  });
  it('ignores links for other brands', () => {
    expect(slugs).not.toContain('activa');
  });
});
