// Load test of the web ERP (SRS PE-06): 50 people signed in and clicking through their pages, 95% of
// page requests under 2 seconds, and the monthly report of the whole site built in under 30 seconds.
// Needs the accounts of bench/seed-bench-data.sql.
//
//   k6 run -e BASE_URL=https://<service>.onrender.com -e PASSWORD='<bench password>' bench/k6/erp-load.js
//   -e TEST=smoke    1 person of each role, once through their pages: checks the page lists, no load
//   -e TEST=pe06     (default) 1 minute warm-up, then 50 people for 10 minutes, report built under load
//   -e TEST=stress   10 to 150 people over 12 minutes, little pause: where does it break?
//   -e TEST=report   the monthly report alone, 5 times in a row
//   -e USERS=50 -e MINUTES=10   change the size and length of pe06
//
// Sessions are kept in memory on the ERP, so every virtual user signs in once and keeps its cookie.

import http from 'k6/http';
import exec from 'k6/execution';
import { check, fail, sleep } from 'k6';
import { Counter } from 'k6/metrics';

const BASE = (__ENV.BASE_URL || '').replace(/\/$/, '');
const PASSWORD = __ENV.PASSWORD || '';
const TEST = __ENV.TEST || 'pe06';
const USERS = parseInt(__ENV.USERS || '50', 10);
const MINUTES = parseInt(__ENV.MINUTES || '10', 10);

if (!BASE || !PASSWORD) {
    throw new Error('Set BASE_URL and PASSWORD, for example -e BASE_URL=https://x.onrender.com -e PASSWORD=...');
}

// What each role opens, from the navigation in templates/fragments/layout.html
const PAGES = {
    WORKER: ['/', '/timetable', '/attendance/mine', '/violations', '/tickets', '/notifications'],
    MANAGER: ['/', '/timetable', '/attendance/mine', '/violations', '/shifts', '/attendance/team', '/team',
              '/tickets', '/notifications'],
    HSE_OFFICER: ['/', '/violations/review', '/violations/all', '/safety/shifts', '/notifications'],
    ADMIN: ['/', '/attendance', '/shifts', '/team', '/workers', '/tickets/queue', '/violations/all',
            '/overtime', '/reports', '/zones', '/settings', '/notifications'],
};

const sessionLost = new Counter('session_lost');
const wrongPage = new Counter('page_refused');

// Of every 25 people online: 1 Admin, 2 HSE Officers, 4 team leaders, 18 workers
function accountFor(vu) {
    const k = vu % 25;
    const round = Math.floor(vu / 25);
    if (k === 0) return { code: 'BENCH-ADM', role: 'ADMIN' };
    if (k <= 2) return { code: `BENCH-HSE${k}`, role: 'HSE_OFFICER' };
    if (k <= 6) return { code: `BENCH-MGR${((round * 4 + k - 3) % 8) + 1}`, role: 'MANAGER' };
    return { code: `BENCH-W${String((vu % 180) + 1).padStart(3, '0')}`, role: 'WORKER' };
}

function pageThresholds() {
    const t = {};
    const all = new Set(Object.values(PAGES).flat());
    for (const p of all) t[`http_req_duration{page:${p}}`] = ['p(95)<2000'];
    return t;
}

const SCENARIOS = {
    smoke: {
        smoke: { executor: 'per-vu-iterations', vus: 4, iterations: 1, exec: 'smoke', maxDuration: '3m' },
    },
    pe06: {
        warmup: { executor: 'constant-vus', vus: 5, duration: '1m', exec: 'browse', tags: { phase: 'warmup' } },
        pe06: {
            executor: 'ramping-vus', startTime: '1m', exec: 'browse', tags: { phase: 'measured' },
            stages: [
                { duration: '1m', target: USERS },
                { duration: `${MINUTES}m`, target: USERS },
                { duration: '30s', target: 0 },
            ],
        },
        report: {
            executor: 'per-vu-iterations', startTime: `${2 + Math.floor(MINUTES / 2)}m`, vus: 1, iterations: 3,
            exec: 'report', tags: { phase: 'measured' }, maxDuration: '10m',
        },
    },
    stress: {
        stress: {
            executor: 'ramping-vus', exec: 'browseFast', tags: { phase: 'measured' },
            stages: [
                { duration: '2m', target: 10 }, { duration: '2m', target: 50 }, { duration: '2m', target: 80 },
                { duration: '2m', target: 110 }, { duration: '2m', target: 150 }, { duration: '2m', target: 150 },
            ],
        },
    },
    report: {
        report: { executor: 'per-vu-iterations', vus: 1, iterations: 5, exec: 'report', tags: { phase: 'measured' },
                  maxDuration: '15m' },
    },
};

if (!SCENARIOS[TEST]) throw new Error(`Unknown TEST=${TEST}; use smoke, pe06, stress or report`);

export const options = {
    scenarios: SCENARIOS[TEST],
    thresholds: TEST === 'smoke' ? { checks: ['rate==1'] } : Object.assign({
        // The SRS target, over every page request in the measured part
        'http_req_duration{kind:page,phase:measured}': ['p(95)<2000'],
        'http_req_duration{kind:report}': ['max<30000'],
        'http_req_failed{phase:measured}': ['rate<0.01'],
        session_lost: ['count==0'],
    }, pageThresholds()),
    // k6 empties each virtual user's cookies before every iteration unless told not to. One iteration is
    // one click here, so without this every second click arrives signed out (the first pe06 run, 29/11).
    noCookiesReset: true,
    summaryTrendStats: ['avg', 'med', 'p(90)', 'p(95)', 'p(99)', 'max'],
    discardResponseBodies: false,
};

// k6 reuses idle VUs from a finished scenario, so remember who this VU is signed in as, not just whether
// (the report run of 29/11 got a warm-up VU still signed in as an HSE Officer: 403).
let signedInAs = null;
let me = null;

function signIn(account) {
    const page = http.get(`${BASE}/login`, { tags: { kind: 'login', page: 'login' } });
    const token = page.html().find('input[name="_csrf"]').first().attr('value');
    if (!token) fail(`No CSRF token on /login (status ${page.status})`);
    const res = http.post(`${BASE}/login`, { employeeCode: account.code, password: PASSWORD, _csrf: token },
        { tags: { kind: 'login', page: 'login' } });
    const ok = check(res, {
        'signed in': (r) => r.status === 200 && !r.url.includes('/login'),
    });
    if (!ok) fail(`Sign-in failed for ${account.code}: ${res.status} ${res.url}. Is the bench data loaded and the password right?`);
    signedInAs = account.code;
}

function open(path) {
    const res = http.get(`${BASE}${path}`, { tags: { kind: 'page', page: path }, redirects: 0 });
    if (res.status === 302 && String(res.headers.Location || '').includes('/login')) {
        sessionLost.add(1);
        signedInAs = null;   // the ERP restarted or the session ended: sign in again next time
    } else if (res.status === 403) {
        wrongPage.add(1, { page: path, role: me.role });
    }
    check(res, { [`${me.role} ${path} is 200`]: (r) => r.status === 200 });
    return res;
}

function ensureSignedIn() {
    if (!me) me = accountFor(exec.vu.idInTest);
    if (signedInAs !== me.code) signIn(me);
}

// One person browsing: a page, then reading it for 5 to 15 seconds
export function browse() {
    ensureSignedIn();
    const pages = PAGES[me.role];
    open(pages[Math.floor(Math.random() * pages.length)]);
    sleep(5 + Math.random() * 10);
}

export function browseFast() {
    ensureSignedIn();
    const pages = PAGES[me.role];
    open(pages[Math.floor(Math.random() * pages.length)]);
    sleep(1 + Math.random() * 2);
}

// Every page of each role once, to check the lists before a real run
export function smoke() {
    const roles = ['ADMIN', 'HSE_OFFICER', 'MANAGER', 'WORKER'];
    const codes = { ADMIN: 'BENCH-ADM', HSE_OFFICER: 'BENCH-HSE1', MANAGER: 'BENCH-MGR1', WORKER: 'BENCH-W001' };
    const role = roles[exec.vu.idInTest - 1];
    me = { code: codes[role], role };
    signIn(me);
    for (const p of PAGES[role]) {
        const res = open(p);
        console.log(`${role.padEnd(12)} ${String(res.status).padEnd(4)} ${String(res.timings.duration.toFixed(0)).padStart(6)} ms  ${p}`);
    }
}

// The Admin's monthly report of the whole site, last month (SRS PE-06: under 30 seconds for 200 accounts)
export function report() {
    me = { code: 'BENCH-ADM', role: 'ADMIN' };
    if (signedInAs !== me.code) signIn(me);
    const res = http.get(`${BASE}/team/report`, { tags: { kind: 'report', page: 'report' }, timeout: '120s', redirects: 0 });
    check(res, {
        'report is an .xlsx': (r) => r.status === 200 && String(r.headers['Content-Type'] || '').includes('spreadsheetml'),
    });
    console.log(`monthly report: ${res.status}, ${(res.timings.duration / 1000).toFixed(1)} s, ${res.body ? res.body.length : 0} bytes`);
    sleep(5);
}
