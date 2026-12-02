# Bike Price Tracker

Track **on-road prices for motorcycles & scooters across India**, browse and search the whole
market, **compare** bikes, favourite the ones you care about, and get a **phone notification when a
favourite's price drops**.

```
┌──────────────────────────────────────┐        ┌───────────────────────────────┐
│  CLOUDFLARE                          │        │  ANDROID APP (Kotlin/Compose) │
│  • Worker (Hono) REST API            │  HTTPS │  • Browse / search catalog    │
│  • D1 (SQLite): catalog + history    │◀──────▶│  • Favourites (on-device)     │
│  • Cron: daily scrape + weekly crawl │  JSON  │  • Compare up to 4 bikes 📊    │
│  • Pages: privacy policy             │        │  • Drop alerts 🔔             │
└──────────────────────────────────────┘        └───────────────────────────────┘
```

The cloud does the watching (phones can't reliably scrape in the background); the app reads the API
and alerts you. Everything runs on Cloudflare's free tier — no server to manage, no accounts.

---

## Repository layout

```
worker/     Cloudflare Worker — Hono API over D1, TS scraper + cron, vitest tests
pages/      Cloudflare Pages — privacy policy + landing (Play Store needs the URL)
android/    Kotlin / Jetpack Compose app (Navigation, ViewModels, OkHttp, DataStore)
scraper/    the ORIGINAL Python scraper — kept only as reference for the TS port
data/       the legacy single-bike history (seeded into D1, then retired)
```

Full backend docs: [`worker/README.md`](worker/README.md).

---

## How the data is structured

Two tiers make "whole market" work on a free, serverless budget:

1. **Catalog tier** — a `bikes` table (whole market, searchable) refreshed by a **weekly** crawl.
   The app searches it server-side, so you can find any bike.
2. **Tracked tier** — a `tracked` subset is scraped **daily** into `price_history` for charts and
   drop alerts. It grows over time: favouriting an untracked bike can request tracking
   (`POST /api/track`), which adds it to the daily job.

Favourites and theme live **on the device** (DataStore) — no backend accounts needed.

---

## Part A — Deploy the backend (Cloudflare)

Prerequisites: a (free) Cloudflare account and Node 20+.

```bash
cd worker
npm install
npx wrangler login
npx wrangler d1 create bike_price      # paste the database_id into worker/wrangler.toml
npm run db:migrate                     # apply schema + seed to the remote D1
npm run deploy                         # deploy the Worker (note its .workers.dev URL)
```

The Worker then scrapes on its cron schedule (daily prices + weekly catalog). To seed more bikes
immediately, add rows to `tracked` or call `POST /api/track`.

Deploy the privacy page to **Cloudflare Pages** (`pages/` directory) from the dashboard or
`npx wrangler pages deploy pages`.

> CI/CD: `.github/workflows/ci.yml` runs the worker tests on every push; `deploy.yml` deploys on
> `main` once you add the `CLOUDFLARE_API_TOKEN` / `CLOUDFLARE_ACCOUNT_ID` repo secrets.

## Part B — Build the app

1. Set the API URL: in `android/app/build.gradle.kts`, change `API_BASE` to your deployed Worker
   URL (e.g. `https://bike-price-worker.<you>.workers.dev`).
2. Open the **`android`** folder in Android Studio and let Gradle sync.
3. Run ▶ on a device/emulator. Allow notifications when asked (Android 13+).

Release build (minified with R8, optionally signed):

```bash
cd android
./gradlew assembleRelease     # add android/keystore.properties to sign — see app/build.gradle.kts
```

---

## Features

- **Browse / search** the whole catalog with brand/segment filters and sorting.
- **Favourites** stored on-device; quick-scan list with live change chips.
- **Compare** up to 4 bikes on one date-aligned chart plus a table.
- **Detail** page with price history, lowest/highest stats, and one-tap tracking.
- **Theming**: Light / Dark / System, **true-black AMOLED**, **Material You** (Android 12+), and a
  **custom accent-colour** picker — all persisted.
- **Drop alerts** for every favourited bike.

---

## ⚠️ Reality check before you rely on this

- **Bike prices move slowly** — a few times a year (festive offers, year-end clearance), not daily.
  This is for catching those windows, not a live ticker.
- Aggregator prices are **indicative**. Always confirm the final on-road quote with a dealer.
- **"Book now, pay later at the low price" usually doesn't hold** — most dealers invoice at the
  delivery-date price. Get any price-protection promise in writing before booking.
- Scrapers depend on third-party page structure and can break; the daily job isolates failures per
  bike and the weekly catalog crawl degrades gracefully.
