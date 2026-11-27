# CodeArena – Online Coding & Assessment Platform

React 18 (Vite) · Spring Boot 3.3 (Java 17) · MySQL 8 · Flyway · JWT · Judge0 (sandboxed execution)

## Features
- Problem library with difficulty filter, solved markers, sample tests, 6 languages (Python, C++, Java, C, JavaScript, Go)
- In-browser editor (CodeMirror), per-language drafts saved locally, live judging with per-test result lanes
- Judging: async worker pool, early stop on first failure, hidden-test data never leaked, retries if the sandbox is down,
  recovery sweep for orphaned submissions, duplicate-safe claiming (multi-instance safe)
- Contests (shared clock) and assessments (personal timer per candidate), problems hidden until start,
  server-clock countdown, ICPC-style leaderboard (points, then penalty)
- Admin: create problems with test cases, publish/hide, create contests/assessments; first admin from env vars
- Abuse controls: submission throttle (3 per 10s per user), 64 KB source cap, auth rate limit, sandbox with no network

## Run (Docker)
```bash
cp .env.example .env      # set every secret
docker compose up --build # app at http://localhost:8082, sign in with ADMIN_EMAIL / ADMIN_PASSWORD
```
**Judge0 1.13.1 needs cgroup v1.** On hosts using cgroup v2 (most current distros) add the kernel flag
`systemd.unified_cgroup_hierarchy=0` and reboot, or use a host/VM where Judge0 is known to work.
Judge0 needs `privileged: true`; run it on a dedicated host/VM in production and never expose port 2358 publicly.

## Development
```bash
cd backend && JWT_SECRET=$(openssl rand -base64 48) JUDGE0_URL=http://localhost:2358 mvn spring-boot:run
cd frontend && npm install && npm run dev       # http://localhost:5173
```
Tests: `cd backend && mvn verify`

## Walkthrough
1. Sign in as admin → Admin → *New problem* (e.g. "Sum of two numbers", sample + hidden tests) → Publish.
2. Open the problem as a normal user, pick a language, Submit.
3. Admin → *New contest* with that problem; join as a user and watch the leaderboard.

## Known gaps before launch
1. **Never compiled/tested end-to-end in the authoring environment**: run `mvn verify` and a real submission against Judge0 first.
2. Statements render as plain text (deliberately: no HTML/Markdown injection). Add a sanitized Markdown renderer if you want rich text.
3. Problem list isn't paginated; no search, tags, or editorial pages.
4. Assessments have no proctoring (tab-switch detection, webcam, plagiarism checks) and no per-candidate reports/export.
5. No custom checkers (special judge) or multi-file/interactive problems; output comparison is Judge0's whitespace-trimmed match.
6. No email, password reset, or admin UI for editing existing problems/contests/users.
7. Ops: TLS, backups, centralized logs/metrics, Redis-backed rate limiting for multiple API instances.
