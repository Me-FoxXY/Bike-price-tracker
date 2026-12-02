# Bike Price Worker (Cloudflare)

The backend for the bike price tracker: a Cloudflare **Worker** (Hono API) over a **D1** SQLite
database, with **Cron Triggers** for daily scraping and a weekly catalog crawl.

## Layout

```
src/index.ts       REST API (Hono)
src/db.ts          typed D1 queries (all SQL lives here)
src/types.ts       the API / data contract (shared shape with the Android app)
src/scheduled.ts   cron entry point (scrape bodies land in M2)
migrations/        D1 schema (0001) + seeded Xpulse history (0002, generated)
scripts/gen-seed.mjs   regenerates 0002_seed.sql from ../data/price_history.json
```

## Local development

```bash
npm install
npm run seed:gen                 # regenerate 0002_seed.sql from legacy JSON (optional)
npm run db:migrate:local         # apply migrations to a LOCAL D1
npm run dev                      # wrangler dev on http://127.0.0.1:8787
npm run typecheck
npm test                         # vitest + Miniflare (parse, scraper, catalog, API)
```

## First-time cloud setup

```bash
npx wrangler d1 create bike_price           # paste database_id into wrangler.toml
npm run db:migrate                          # apply migrations to the REMOTE D1
npm run deploy
```

## API

| Method | Path | Notes |
| --- | --- | --- |
| GET | `/health` | liveness |
| GET | `/api/catalog?q=&brand=&segment=&min=&max=&sort=&page=&pageSize=` | paginated search; `sort` = popularity\|priceAsc\|priceDesc\|brand |
| GET | `/api/brands` / `/api/segments` | filter options |
| GET | `/api/latest` | newest price per tracked bike (+ `prevOnRoad` for the change chip) |
| GET | `/api/bikes/:id` | one catalog entry |
| GET | `/api/bikes/:id/history?city=&variant=` | full price history |
| GET | `/api/compare?ids=a,b,c&city=&variant=` | up to 4 bikes' histories for overlay |
| POST | `/api/track` `{bikeId,variant?,city?}` | add a bike to the daily-tracked set |
