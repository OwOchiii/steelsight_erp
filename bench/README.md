# Benchmarking the web ERP on Render

This folder tests the ERP against two SRS targets:

- **PE-06:** with 50 people online, 95% of page requests answer in under 2 seconds, and the monthly
  report of 200 accounts is built in under 30 seconds.
- **PE-07:** the ERP holds 200 accounts, 300 gate records a day and 200 violations a day.

The service tested is the Render Starter instance (0.5 CPU, 512 MB) with the production Supabase database.

| File | What it does |
|---|---|
| `seed-bench-data.sql` | Adds 200 `BENCH-…` accounts and about 3 months of shifts, visits, reviewed violations, tickets and notices |
| `remove-bench-data.sql` | Removes all of it. By default it only shows what it would delete; add `-v confirm=yes` to delete |
| `k6/erp-load.js` | The load test: `smoke`, `pe06`, `stress` and `report` |

## Before you start

1. **Install k6:** see https://grafana.com/docs/k6/latest/set-up/install-k6/. On Ubuntu or WSL, add
   Grafana's apt repository, or unpack the release `.tar.gz` into `~/.local/bin`.
2. **Get the database URL:** copy the session pooler URI from Supabase's **Connect** panel and keep it
   in your shell only:
   `export BENCH_DB='postgresql://postgres.<ref>:<password>@<pooler host>:5432/postgres?sslmode=require'`
3. **Pick a time when nobody uses the site.** The test adds load to the live service and its database.
4. **Choose a bench password** of at least 10 characters, only for these accounts:
   `export BENCH_PW='...'`

## What the seed data does to the live database

The seed data is tagged so it can be removed exactly. It also avoids touching real people:

- It inserts as the ERP's own database user, so no check-in notice is made. Notices are made only for
  `steelsight_detection`.
- Every violation is already reviewed, so no HSE alert fires and no review-deadline job picks it up.
- The bench HSE Officers have no shifts in the last 5 days or later. A real violation therefore still
  goes to the real officer on duty, including one the detection app queued while offline.
- No bench account has a Zalo chat ID or a face vector. No message leaves the ERP, and the detection
  app's face gallery doesn't change.
- It ends by checking that no real account received a notice. If one did, nothing is saved.

Real Admins and HSE Officers will see the bench violations and accounts in their lists until the data is
removed. The bench data adds one gate zone, one PPE zone, 4 work areas and 6 cameras, all named `BENCH`
or `BN-`. The detection app ignores cameras it has no settings for.

**Remove the data the same day.** Scheduled jobs still see the bench team leaders and next week's bench
shifts; their notices go only to bench accounts.

## Running it

```bash
# 1. Load the data (one transaction, a minute or two)
psql "$BENCH_DB" -v bench_password="$BENCH_PW" -f bench/seed-bench-data.sql

# 2. Check each role's pages answer (about 30 requests, no load)
k6 run -e BASE_URL=https://<service>.onrender.com -e PASSWORD="$BENCH_PW" -e TEST=smoke bench/k6/erp-load.js

# 3. PE-06: 1 minute warm-up, then 50 people for 10 minutes, with the monthly report built 3 times under load
k6 run -e BASE_URL=https://<service>.onrender.com -e PASSWORD="$BENCH_PW" \
       --summary-export bench/results/pe06-$(date +%F).json bench/k6/erp-load.js

# 4. Optional: the report on its own, and the breaking point
k6 run -e BASE_URL=... -e PASSWORD="$BENCH_PW" -e TEST=report bench/k6/erp-load.js
k6 run -e BASE_URL=... -e PASSWORD="$BENCH_PW" -e TEST=stress bench/k6/erp-load.js

# 5. Remove the data: look at the counts first, then confirm
psql "$BENCH_DB" -f bench/remove-bench-data.sql
psql "$BENCH_DB" -v confirm=yes -f bench/remove-bench-data.sql
```

In `pe06`, each simulated person opens one of their role's pages, then reads it for 5 to 15 seconds.
That is about 5 page requests a second from 50 people. Of every 25 people online, 1 is an Admin, 2 are
HSE Officers, 4 are team leaders and 18 are workers.

## Reading the result

- **PE-06 pages:** `http_req_duration{kind:page,phase:measured}` must have p(95) under 2000 ms. The
  warm-up minute isn't counted. k6 also gives each page its own line, which shows which page is slow.
- **PE-06 report:** `http_req_duration{kind:report}` must have its max under 30000 ms.
- **`session_lost` must be 0.** Anything else means the service restarted during the test, most likely
  from running out of memory (512 MB). Check Render's **Events** and **Metrics** tabs.
- **`page_refused` must be 0.** A 403 means the page list in `erp-load.js` gives a role a page it
  can't open. Fix the list rather than the ERP.

While the test runs, keep Render's **Metrics** tab open for CPU and memory. In Supabase, open
**Reports → Database** for connections and slow queries. The connection pool is 5 (`application-prod.yaml`).

The test measures time as seen from your machine, so it includes the trip to Render's region, as a user
on site would. Write down where you ran it from.

## If it is too slow

These are the settings to compare, one at a time, with the same test:

- `JAVA_TOOL_OPTIONS` in the `Dockerfile` was sized for the free plan: `-XX:TieredStopAtLevel=1` (no C2
  compiler) and `-XX:+UseSerialGC`. On the paid plan, removing `TieredStopAtLevel=1` may raise throughput
  once the JIT has warmed up, at the cost of some memory.
- `spring.datasource.hikari.maximum-pool-size: 5`. Raise it only if Supabase's pooler allows more and
  the detection app keeps enough connections.
- Slow pages: find the query in Supabase's slow query report before changing code.
