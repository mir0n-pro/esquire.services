<table style="width: 100%; table-layout: fixed;">
  <tr>
    <td width="10%"><img src="../favicon.ico" alt="Esquire logo" align="right" valign="middle" width="64"></td>
    <td>
       <h1>Esquire Application Frameworks(tm) 2.0</h1>
    </td>
  </tr>
</table>

# Esquire Testing Stack

The Esquire framework spans Java microservices, a Node.js BFF, an Angular SPA + library, and a Java load harness. Each tier picks the test framework that fits its language and what's being verified. This document lists every framework currently in use, what it covers, and the approximate test count.

## At a glance

<table style="width: 100%; table-layout: fixed;">
  <tr><th></th><th>Tier</th><th>Framework(s)</th><th>Project(s)</th><th>Tests</th></tr>
  <tr>
      <td width="8%"><img src="logo/junit.svg" alt="Alt text" height="24"></td>
      <td>Java unit + service</td><td><b>JUnit 5</b> + <b>Mockito</b> + <b>AssertJ</b></td>
      <td><code>services/*</code>, <code>esquire.pacman/*</code></td>
      <td><b>714</b> <code>@Test</code> methods across <b>109</b> classes</td>
  </tr>
  <tr><td><img src="logo/jacoco.svg" alt="Alt text" height="24"></td><td>Java code coverage (a test of the tests)</td><td><b>JaCoCo</b></td><td><code>services/*</code> &rarr; <code>test/JaCoCo</code></td><td><b>15</b> per-module line / branch reports, 5 of them in <code>esquire.pacman</code> (unit + in-JVM ITs)</td></tr>
  <tr><td><img src="logo/hauberk.svg" alt="Alt text" height="24"> <img src="logo/gatling.svg" alt="Alt text" height="24"></td><td>Running-stack load / stress / race-repro</td><td><b>Haubergeon</b> (on <b>Gatling 3.13</b> Java DSL)</td><td><code>services/hauberk</code>, <code>esquire.pacman/hauberk</code></td><td><b>19</b> self-validating Simulations (smoke / load / super / race-repro / message-loss / HA), <b>21</b> in pacMan's hauberk (the accounts, also over the socket) + 3 JUnit catalog tests</td></tr>
  <tr><td><img src="logo/hauberk.svg" alt="Alt text" height="24"> <img src="logo/gatling.svg" alt="Alt text" height="24"></td><td>Running-stack integration matrices</td><td><b>Bash</b> driver + <code>psql</code> / <code>sqlplus</code> / <code>kubectl</code> (drives the <b>hauberk</b> <code>EntitySmoke</code> workload)</td><td><code>services/test</code></td><td><b>~27-cell</b> audit matrix (audit sink x primary DB x environment) + a <b>bus health</b> readiness/liveness chaos smoke</td></tr>
  <tr><td><img src="logo/vitest.svg" alt="Alt text" height="24"></td><td>Node.js (BFF)</td><td><b>Vitest</b> + <b>Supertest</b></td><td><code>explorer/backend</code></td><td><b>47</b> specs across <b>5</b> files (config / cache / trace / tokens / W3C trace-id conformance)</td></tr>
  <tr><td><img src="logo/karma.svg" alt="Alt text" height="24"> <img src="logo/jasmine.svg" alt="Alt text" height="24"></td><td>Angular SPA</td><td><b>Karma</b> + <b>Jasmine</b> (<code>ng test</code>)</td><td><code>explorer/frontend</code></td><td><b>25</b> <code>it()</code> specs in <b>4</b> files</td></tr>
  <tr><td><img src="logo/karma.svg" alt="Alt text" height="24"> <img src="logo/jasmine.svg" alt="Alt text" height="24"></td><td>Angular UI library</td><td><b>Karma</b> + <b>Jasmine</b> (<code>ng test</code>)</td><td><code>esquire.ui.lib</code></td><td><b>152</b> <code>it()</code> specs in <b>23</b> files</td></tr>
  <tr><td><img src="logo/playwrite.svg" alt="Alt text" height="24"></td><td>Browser end-to-end</td><td><b>Playwright</b></td><td><code>explorer/e2e-test</code></td><td><b>61</b> <code>test()</code> cases in <b>23</b> <code>.spec.ts</code> files</td></tr>
</table>

---

## Java unit + service tests — JUnit 5 / Mockito / AssertJ

**Used in:** every `services/*` module (common, audit, bizTree, enyMan, keySmith, kcMaster, gateway, mesnie, gateWard, auKeep), every module of [esquire.pacman](https://github.com/mir0n-pro/esquire.pacman) (pacMan.lib, pacMan, paacMan, blinkyPostern, blinky), and in the catalog contract test of both hauberks. The utilities, the recoverable cache, the messaging bus, its transports and the keep engine took their tests with them to [Armoury](https://github.com/mir0n-pro/armoury) and [Herald](https://github.com/mir0n-pro/herald).

**What for:** classic unit + service-layer tests. Mock repositories, transaction templates, JMS publishers, KC clients; assert behavior against the mocked collaborators. Test files end in `Test.java` and live next to the production code under `src/test/java/`.

**How wired:** picked up via `spring-boot-starter-test` (transitive dep through the parent `pom.xml`), which bundles JUnit 5 + Mockito + AssertJ. The hauberk module pulls JUnit 5 + AssertJ directly (no Spring there).

**Pattern:** `@ExtendWith(MockitoExtension.class)` on the class, `@Mock` fields for collaborators, `assertThat(...)` / `assertThatThrownBy(...)` for assertions.

**Coverage:**

| Module | `@Test` methods | Notes |
|---|---|---|
| common | 278 | core framework: entity / field utils, roles storage, access profile, validators, request-context guard, the metrics and trace-context checks, and the code the gates share: the claims cache, the claims lookup's bus client and server, and the request-response bus client |
| pacMan.lib | 7 | the account domain: its module (`PacBiz`), the account row (`EsqAcctJpa`) and its audit (`PacKeepDirector`); the library lives in `esquire.pacman` and builds there |
| audit | 7 | the audit rules on the generic keep engine: `AuditSqlTest`, `AuditKeepDirectorTest`, `AuditKindsTest`; the bridge is tested in Herald (`CommitBridgeTest`) |
| bizTree | 84 | includes the receiver-side freshness guard (`MessageHandlerHubGuardTest`) and the cache-statement arity check (`InsertNodeArityTest`) |
| enyMan | 81 | -- |
| pacMan | 54 | includes the ledger-statement dialect guard (`AcctTransactionSqlTest`) |
| paacMan | 4 | the bus face: a command in, the claims checked, the answer and its status out (`BizRequestHandlerTest`); the account code is pacMan's and is tested there |
| keySmith | 28 | -- |
| kcMaster | 21 | the request handler and the KeyCloak calls: create, update, delete |
| gateway | 50 | gateway typically light on JUnit; reactive WebFlux code is harder to mock-test cleanly |
| auKeep | 1 | the audit-bus consumer integration test (real Postgres + ActiveMQ via Testcontainers) |
| mesnie | 5 | the composed write program: the list of its services, and which service each meter belongs to |
| gateWard | 8 | the gateway with the tree cache added to it: the tree routes answered locally, and the gateway wiring around them |
| blinkyPostern | 55 | the socket: sign-in and refusal, the frames, the commands in flight, the meters and the span per command; the claims cache and the bus client are tested in common |
| blinky | 31 | the socket client and its command line: the sign-in, the frames, the answers matched back, the input lines |
| **total** | **714** | across **109** classes |

**Coverage tooling — JaCoCo.** Line / branch coverage of this Java tier is measured with **JaCoCo** (0.8.13, wired in the parent `pom.xml`: `prepare-agent` + `report`). It counts whatever runs in the forked test JVM — the unit tests **and** the in-JVM Testcontainers / `@SpringBootTest` integration tests; e2e and hauberk drive a separately deployed stack, so they fall outside its reach. Reports are written to `services/test/JaCoCo/<artifactId>` (deliberately outside module `target/`, so `mvn clean` keeps them). Run via `build-with-JaCoCo.bat` (`mvn clean test`) and browse `test/JaCoCo/framed.html`. Coverage is a signal, not a build gate; mutation testing (PIT) is not used.

---

## Running-stack load / stress / race-repro — Haubergeon (Gatling 3.13 harness)

**Used in:** `services/hauberk/`, and `hauberk/` in [esquire.pacman](https://github.com/mir0n-pro/esquire.pacman), a copy with the accounts added. The harness itself, Haubergeon, is [Armoury](https://github.com/mir0n-pro/armoury)'s `armoury-hauberk`; these modules hold the Simulations and Chains written on it.

**Harness for Gatling Engine.** **Haubergeon** is the Esquire-grown harness that wraps Gatling: picocli CLI (`hauberk.cmd`), fat-jar (`hauberk.jar`), per-run output layout, `PerformanceMatrix` capture, `@SimulationInfo` catalog contract, and a base `HauberkSimulation` class. Gatling does the load engine; Haubergeon makes it driveable and observable in this project. Full reference: [Esquire.Haubergeon.md](Esquire.Haubergeon.md).

**What for:** anything that exercises the running stack end-to-end with non-trivial concurrency: smoke (does the wire light up?), load (sustained throughput), stress (saturate a single hot operation), race-condition reproduction (deliberately concurrent shapes that surface known bugs).

**How wired:** Gatling Java DSL + picocli CLI launcher. One fat-jar (`hauberk.jar`) carries Gatling + every Simulation. The CLI provides `run`, `list`, `summary`, `diff` subcommands; `PerformanceMatrix` captures per-request CSVs via the gateway's `X-Capture-Metrics` header. Runs ship into a single per-run folder under `--output` (default `./output`) alongside Gatling's own report.

**Pattern:** Each Simulation extends `HauberkSimulation` (abstract base — pulls up lazy KC token, instrumented `httpProtocol`, perf-matrix flush). Reusable `ChainBuilder` atoms compose into `ScenarioBuilder` flows. `@SimulationInfo("...")` annotation supplies the catalog description; presence enforced by `SimulationCatalogContractTest` (JUnit 5).

**Coverage:** 19 Simulations + 28 reusable Chains in Esquire, 21 + 42 in pacMan's hauberk, and 3 JUnit catalog-contract tests in each. `@SimulationInfo` descriptions are held under a 90-char `hauberk list` cap enforced by `SimulationCatalogContractTest`.

**Esquire-org standard:** Gatling is the chosen framework for all integration / stress / load / race-repro testing across the project (see *Why this many frameworks* below for the rationale). See [Esquire.Haubergeon.md](Esquire.Haubergeon.md) for the harness reference — build / run / catalog / vocabulary.

---

## Running-stack integration matrices — Bash-driven over the running stack

Sits right beside the Haubergeon harness above — **same running stack, different question.** Haubergeon asks *how fast / does it survive concurrency*; these matrices ask *did the data land where the configuration says it should*. They reuse ONE hauberk workload (`EntitySmoke`) as the probe and assert the result in the database across a grid of configurations. (This is the tier that can look like a hauberk duplicate but is not: Haubergeon = 19 Gatling Simulations under `services/hauberk`; this = ~27 Bash-orchestrated **config cells** under `services/test`.)

**Used in:** `services/test/` — three scenario sets: `audit-smoke/`, `health-smoke/` and `freshness-guard/`.

**What for:** reproducible correctness scenarios over the *running* stack across a grid of configurations. Where unit tests mock collaborators, Haubergeon drives throughput, and Playwright drives the browser, these push a small real workload through the gateway and check the data landed where the configuration says — the correctness counterpart to Haubergeon's performance matrices.

**How wired:** a Bash driver (`run.sh`) per scenario set. For each cell it sets the configuration via environment, recreates the affected stack pieces (`docker compose up --force-recreate` on docker, `helm upgrade` + rollout restart on local k8s), drives the workload (the hauberk `EntitySmoke`: create office -> update a parameter -> move -> delete, plus an account deposit), then validates row-count deltas in the target database via `psql` (docker uses the host Postgres pg18; local k8s the in-cluster Postgres), `sqlplus` (Oracle), or `kubectl exec`. Each run writes a PASS/FAIL table into `results-<stamp>.md`.

**Coverage:**

- the **audit-smoke matrix** — ~27 cells = audit sink (`a` DB triggers / `b` in-process shared+dedicated / `c` ActiveMQ / `ck` Kafka / `d` Redis stream / `dk` Kafka stream) x primary DB (Postgres / Oracle) x environment (docker / local k8s). Proves the audit log lands in the right place for every combination: the relational `*_log` tables for the consumed sinks (a / b / c / ck), the stream itself for the producer-only sinks (d / dk).
- the **health-smoke** chaos smoke — drives the broker up / down / back and asserts every service forwards its bus connection health to `/actuator/health`, that the indicator sits in the **readiness** group only (a broker outage depools the pod but never restarts it), and that an ActiveMQ leg recovers on its own through the `failover:` transport. The readiness-DOWN edge is asserted on docker (a clean `docker stop`) and observed on local k8s (a graceful `scale --replicas=0`); a separate capture kills the keep database to check the `keepDatasource` health dimension. blinkyPostern is in the sweep too, and is asserted the other way round: it keeps its bus health out of readiness, so with the broker down it stays ready and its commands answer 503.
- the **freshness-guard** smoke — republishes an entity event the tree cache has already applied, and an event carrying an older change number, then reads the cache back to prove both were skipped and the counter moved; a move follows, to prove path events are guarded on their own counter rather than the entity's. This is the tier that catches the failure the unit tests cannot see: a guard that silently drops a legitimate update leaves a stale cache, not a red test.

---

## The shapes a running-stack suite runs on

Everything that drives a *running* stack -- the integration matrices above, the Playwright end-to-end suite,
and the Haubergeon harness -- is written against the framework's contracts, not against a process layout. So
the same suite runs unchanged on every deployment shape, and that is exactly what makes it the proof that a
shape is sound:

| shape | where | what it proves |
|---|---|---|
| classic | `compose\`, `k8s\` | the default: a program per service |
| compact | `compose-compact\`, `k8s-compact\` | grouping services changes nothing a caller can observe |
| OCI (OKE) compact | `k8s-oci-compact\` in `esquire.pacman` | the same, with the audit trail written by database triggers |
| AWS (EKS) classic, up to v2.0.5 | `compose-aws\`, `k8s-aws\` | the same, with the three buses carried by Amazon SNS, SQS and Kinesis instead of a broker |
| AWS (EKS) compact, up to v2.0.5 | `k8s-aws-compact\` | the same again, with the entity bus on Amazon SNS |

A suite that needed editing to pass on a second shape would be reporting a difference the framework promises
is not there. The scripts take the target as configuration -- the stack folder and the entry URL -- and
nothing in the assertions moves.

The AWS rows are the strongest form of that claim, because the transport underneath changed completely: the
Playwright suite passed **44 of 44** against `https://aws-esquire.mir0n.pro` with the entity broadcast on
Amazon SNS, using the same specs that run against ActiveMQ on docker. `aws-e2e-public.bat` points them at the
public address and forwards nothing.

**One harness IS AWS-specific, deliberately.** `test/aws/aws-spec.py`, in the tag `v2.0.5`, checks the things only an AWS deployment
can get wrong -- that the drivers are attached rather than built in, that no service image carries an AWS byte,
the three wirings that fail silently, and a depool group that stops AWS and asserts recovery. The generic
checks are shared with every other shape, so rather than bend them, the AWS-only questions got a harness of
their own.

## Node.js (BFF) — Vitest + Supertest

**Used in:** `explorer/backend/` (the BFF tier).

**What for:** unit and integration tests for the BFF — OIDC flow, session store, proxy + cache layers, log + trace utilities. Supertest provides HTTP-level assertions against the Express app without binding a real port.

**How wired:** dev deps in `explorer/backend/package.json`; `npm test` runs `vitest run`, `npm run test:watch` runs `vitest` in watch mode. Test files live under `explorer/backend/test/` mirroring `src/` layout; `tsconfig.json` excludes the `test/` tree so test code does not ship in the production image.

**Pattern:** `describe(...) / it(...) / expect(...)` Vitest syntax. `vi.mock('../../src/auth/openidClient.js')` stubs the OIDC seam without bringing in the real KC handshake. ASCII-only, no emojis, `.js` import suffix on relative paths.

**Coverage:**

| File | Specs | What it covers |
|---|---|---|
| `test/config.test.ts` | 8 | default fallback values; `ALLOWED_ORIGINS` parse + dedupe with `publicBaseUrl` first; blank entries skipped; numeric env parsing; `NODE_ENV=production` |
| `test/util/trace.test.ts` | 14 | UUID generation when `X-Request-ID` absent; preserves client-supplied id; `X-Correlation-ID` propagated only when client sets it; first-of-array headers; empty string treated as absent |
| `test/proxy/cache.test.ts` | 10 | `keyForRequest` shape for `/esq-kinds` + `/esq-dict` (incl. array-shaped kind); null for missing kind / non-dictionary paths; HIT/MISS round-trip; distinct keys per kind (no cross-pollination); size accounting; LRU eviction past `maxEntries`; TTL eviction past `ttlMs` |
| `test/auth/tokens.test.ts` | 12 | `NoSessionError` on missing tokens; returns current `access_token` when fresh; refresh within the 30s leeway window; refresh after expiry; `NoSessionError` when expiring without a `refresh_token`; `RefreshFailedError` wraps upstream KC failures; `RefreshFailedError` when the refresh response omits `access_token`; old `refresh_token` preserved when the response omits a new one; the session-expiry additions (`refreshExpiresAt` derived from `refresh_expires_in`) |
| `test/util/w3c-id.conformance.test.ts` | 3 | the W3C trace-id shape matches the Java side (`EsqUtils`): `toW3cTraceId`, `isW3cTraceId`, and `settleCorrelationId` keeping, converting, or generating an id |
| **total** | **47** | across 5 files |

---

## Angular SPA — Karma + Jasmine

**Used in:** `explorer/frontend/`.

**What for:** Angular component + service unit tests, run inside a real Chrome browser instance via Karma. `ng test` is the standard Angular CLI command.

**How wired:** Karma + jasmine-core + karma-chrome-launcher + karma-jasmine + karma-coverage. The Angular CLI generates the `karma.conf.js` and `tsconfig.spec.*.json` shapes.

**Pattern:** `describe(...) / it(...) / expect(...)` Jasmine syntax; `TestBed.configureTestingModule({...})` for Angular dependency wiring.

**Coverage:** **25** `it()` specs across **4** `.spec.ts` files. The SPA is intentionally lean on unit tests — most behaviour is covered by the Playwright e2e suite (below) which exercises the real app against a live backend.

---

## Angular UI library — Karma + Jasmine

**Used in:** `esquire.ui.lib/` (the `@mir0n-pro/esquire.ui` package consumed by the frontend).

**What for:** the library carries the reusable Esquire UI primitives (tree explorer, entity dialogs, command-handler registry, field renderers, etc.). Karma + Jasmine specs validate this shared surface — same stack as the consuming SPA.

**How wired:** Same as the SPA — `ng test` via Karma + Jasmine; coverage reporter wired through `karma-coverage`.

**Coverage:** **152** `it()` specs across **23** `.spec.ts` files. The library is the testing-heaviest tier in the Esquire stack — shared code earns its own coverage.

---

## Browser end-to-end — Playwright

**Used in:** `explorer/e2e-test/` (separate Node project alongside the SPA).

**What for:** end-to-end browser tests driving the live BFF + SPA + KC + gateway + microservices + DB stack from a real browser. Validates the full user journey: login (OIDC code+PKCE through KC), tree navigation, context-menu actions, entity CRUD, accounting transactions (deposit / withdrawal / transfer), error handling.

**How wired:** `@playwright/test` v1.49+. `npm test` runs the suite headless; `npm run test:ui` opens the Playwright UI runner. Tests target `localhost`, `localhost:4200` (live SPA), and OKE prod URLs as needed.

**Coverage:** **61** `test()` cases across **23** `.spec.ts` files -- what `npx playwright test --list` reports, and what a run executes. There are 27 files under `tests/` (01-prelogin through 26-user-kinds, and 99-debug-login): the move / delete / withdrawal / transfer specs (09, 10, 12, 13) are placeholders that point at the specs which cover those flows and declare no `test()` of their own. The `_disc` / `cycle` helpers live outside `testDir` and are driven by the cycle launchers, not by `npm test`. Specs 16-session-expiry (expiry notice + pre-empt), 17-login-cancel (the KeyCloak Cancel link), 18-details-esc-focus, 19-access-profile-sync, 20-direct-client (a client with its own token, straight to the gateway), 21-credential-state-sync, 22-role-state-login (what a user is told when the roles are wrong), 23-logout-switch-user (signing out ends the KeyCloak session too), 24-oauth-token (what the token carries), 25-oauth-eviction (a role change and a move reach a signed-in user at once) and 26-user-kinds (every kind of user signs in through the browser) cover the newer flows. The mutating specs (08 entity lifecycle, 11 accounting) build and tear down their OWN working data under the seeded Test House via the `/api` proxy instead of mutating the shared seed tree. The suite runs green on Docker, local k8s and OKE (`https://esquire.mir0n.pro`), with no spec skipped; it also ran green on EKS (`https://aws-esquire.mir0n.pro`) when that demo was last up. `timeout: 60s` + `retries: 2` and 30s login-path waits absorb cold-start latency after a (re)deploy.

---

## Why this many frameworks

Each tier sits in a different runtime, so it gets the test framework its ecosystem natively supports:

- **Java + Spring** → JUnit 5 / Mockito / AssertJ (de-facto Spring Boot standard)
- **Java load / concurrency** → Gatling (the standard answer for high-throughput HTTP load with deterministic injection profiles; adopted as the framework-wide standard for everything beyond pure unit scope)
- **Node.js / TypeScript** → Vitest (fast, ESM-native, drop-in replacement for Jest)
- **Angular** → Karma + Jasmine (the framework's default; switching would mean fighting the toolchain)
- **Browser flow** → Playwright (modern Selenium alternative; supports auto-wait, parallel workers, trace viewer)

The split is by *runtime + concern*, not by team — and that's the right axis: forcing one framework across runtimes always loses more than it saves.

## Cross-references

- [Esquire.Haubergeon.md](Esquire.Haubergeon.md) — full reference for the Gatling harness (build / run / catalog / vocabulary).
