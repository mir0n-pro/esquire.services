<table style="width: 100%; table-layout: fixed;">
  <tr>
    <td style="width: 12%"><img src="../favicon.ico" alt="Esquire logo" align="right" valign="middle" width="64"></td>
    <td style="width: 88%;">
       <h1>Esquire Application Frameworks(tm) 2.0</h1>
    </td>
  </tr>
</table>

# Esquire — Development Process

How Esquire is built: the integrated pipeline from **analysis & planning →
coding → testing → documenting → releasing**. This is also Esquire's decision-recording approach —
deliberately in place of formal ADRs. Decisions are not filed off to the side as after-the-fact
records; they are captured continuously as a change moves through the pipeline.

Companion to `Esquire.DevSetup.md` (how to stand up the environment). This doc is the *method*;
that one is the *machinery*.

---

## 1. Principles — how a change is approached

- **The framework design is stable and deliberate.** A reported symptom is a QUESTION to diagnose,
  not a work order. Reproduce it, explain what the current design does and why, and CONFIRM it is a
  real defect before touching code. Many "symptoms" are intended behavior.
- **No fast follow-ups, no quick-and-dirty fixes, no temporary half-states.** A change is
  design-affecting until proven otherwise — default to investigate, not patch.
- **Locked decisions.** Once a direction is chosen it is not re-litigated or quietly tweaked.
- **Complete what we start.** Code + config + docs land together; no half-finished extensions.
- **Explicit scope.** Only items named for a sprint belong to it; recent work is not auto-included.
- **Precise, plain wording** — in code, chat, and docs. Say what actually happens.

---

## 2. Analysis & planning — the front of the pipeline (and the ADR alternative)

Each sprint keeps a **sprint planning / triage document** — the `tasks**` file. Its convention:

- **Location & name**: `doc/plans/tasks<version>.md`, where `<version>` is the sprint's version
  digits — `doc/plans/tasks1210.md` for v1.2.**10**, `doc/plans/tasks129.md` for v1.2.**9**.
- **Role**: the living record of the sprint's thinking — the scope list, the per-item triage, and
  every disposition with its rationale and verification. It is created at sprint start and worked
  throughout; at sprint end its durable content settles into its proper home (design docs / Q&A) and
  the file is archived with the sprint.

It is the living record of the sprint's thinking:

- Backlog items, review findings, and design questions are triaged **one by one**, each with a
  **recorded disposition** — accept / reject / postpone — plus the **rationale** and, where acted on,
  the **verification**.
- **This disposition trail is the decision record.** Rationale that outlives the sprint migrates to
  `Esquire.Q&A.md` (the durable "why / why-not" log); the *mechanism* of a decision goes to the
  design docs (`doc/Esquire.*.md`). So a decision is captured across three tightly-linked surfaces —
  planning disposition → Q&A rationale → design-doc mechanism — as a continuous, integrated trail
  rather than an isolated ADR file written after the fact.
- **The design rationale is in the repo, not in someone's head.** The `tasks**.md` discipline
  deliberately moves the reasoning behind a change out of the ephemeral working session and into a
  durable, versioned artifact committed alongside the code. The "why" is reviewable and diff-able
  with the "what".
- **Scope is explicit.** The tasks doc names what is in; nothing is pulled in by proximity.

This is why Esquire does not keep formal ADRs: the decision, its reasoning, its verification, and
its realization are already recorded *along the path that produced them*, never separated from the
work.

---

## 3. The per-phase development cycle

Every intermediate phase runs the SAME full cycle — not only at sprint end:

1. **Develop** — write the code / config.
2. **Test** — unit + integration tests green (`mvn -q -pl <svc> -am test`; JaCoCo coverage at
   `target/site/jacoco`).
3. **Run on docker** — deploy to the local sandbox and VERIFY the change live.
4. **Document changes** — source history headers + per-module `changes.txt` + `release_notes.txt`.
   This is the commit-prep step; it happens HERE, right before the commit — never earlier during dev.
5. **Commit** — to the pending branch (`pending-v1.2.x`).
6. **GHA**: the push starts CI in the repository. A push of esquire.pacman to a `pending-**` branch also brings the
   system up on docker and on local Docker-Desktop k8s, through the self-hosted runner. A change of the services gets
   there after its images are published ([Esquire.GitHubActions.md](Esquire.GitHubActions.md)).
7. **Run e2e & smokes** — on docker AND local k8s; confirm the change is in place on both targets.
   The deploy jobs bring up whichever **deployment shape** the machine already runs (classic or compact) and
   remove the other; a change that touches the request path is worth proving on both shapes before release.

**Once per sprint, per target, per profile: build it from nothing.** A stack that is merely *up* hides a
whole class of defect -- a chart value that only a fresh install reads, an image the daemon still has under
an old tag, a seed that never replays. Five such defects survived days of work in v1.2.13 because every
check ran against a stack that had been up for a week. The routine is `k8s-down` (or `docker-compose-down`),
then the rebuild, then up, then the four running-stack suites -- and it belongs in the sprint, not in the
release, so what it finds can still be fixed calmly.

**Re-arm observability after a deploy, on the local targets.** A deploy installs the shipped defaults, where
observability is off, so the boards go red on docker and local k8s while the stacks are healthy and serving.
Nothing is wrong: run `o11y-on` (compose) or `o11y-full-on` (k8s) again if the boards are wanted, then drive
traffic before reading them.

The **git boundary is the maintainer's**: steps 1–4 (develop, test, verify, prepare docs) are the
working phase; steps 5–7 are maintainer-gated.

---

## 4. Testing tiers

- **Unit + integration** — `mvn test`. The integration tests (`*IntegrationTest`, Testcontainers +
  `@SpringBootTest`) run the app in-JVM against real Postgres / KeyCloak / broker containers.
  Coverage (unit + in-JVM ITs, combined) via JaCoCo.
- **End-to-end** — Playwright, run on BOTH targets (docker `:4200`, local k8s `esquire.localhost`).
  Mutating specs build and tear down their own working data under the seeded Test House.
- **Load / stress** — the hauberk Gatling harness.
- **Smokes** — targeted resilience checks (e.g. broker-down) on both targets.

---

## 5. Documentation discipline

- **Surfaces**: source `/* History */` headers, per-module `changes.txt`, `doc/release_notes.txt`,
  design docs (`doc/Esquire.*.md`), and `Esquire.Q&A.md` (the decision-rationale log).
- **Document only the FINAL committed state** — never the journey, abandoned approaches, or
  mid-sprint replacements.
- **Docs are prepared at commit-prep, not during dev.** History headers and `changes.txt` stay
  frozen until immediately before the commit.
- **New design-doc placement is DEFERRED to sprint end** (interim notes live in the tasks doc until
  the final structure is settled). New per-task doc files are not created mid-sprint.
- **README = front-door plain prose**; jargon and setup detail live in `doc/`.
- The routine is codified as the `/document-changes-esquire` step (diff each repo against its mirror,
  document every changed source file, skip unit/IT tests, record e2e coverage in release_notes).

---

## 6. Environments & workspace separation

- **Three separated spaces, never mixed**: the dev tree (working copy), the git mirror (the repo),
  and the CI-runner checkout. Promotion dev-tree → mirror is the maintainer's deliberate step,
  reviewed at commit — that review is the "forgot a file?" net.
- **Run targets**: the docker sandbox, local Kubernetes (Docker Desktop), and the cloud (OKE).
  Setup for each is in `Esquire.DevSetup.md`.

---

## 7. Versioning & release cadence

- Version format `vMajor.Minor.Micro-YYMM.DDHH` (DDHH = day + current hour).
- The **micro version bumps at SPRINT START**, not at finalization; within a sprint only the
  datetime advances per entry.
- **One commit = one dated entry** — all of a commit's changes go into one entry. The version lives
  in `release_notes.txt` only.

**Single line, then parallel.** Through v1.2.x, development ran as **one sequential line** — one
sprint, one Micro version, at a time (v1.2.2 → … → v1.2.11). With the active-development horizon
complete, the framework moves into **support / continuous-development mode**: sprints are still
defined against a target and still carry a version, but they no longer march in one strict sequence —
**several sprints can run in parallel**, each on its own pending line (§8), each finalized on its own
schedule. The pool of candidate targets is [Esquire.ContinuingDev.md](Esquire.ContinuingDev.md).

---

## 7a. Pinning the infrastructure images

Three images are Esquire's own, built on an upstream one: **postgres** (the database seed), **keycloak** (the
realm import and the login theme) and **activemq** (the broker configuration and the metrics exporter). Each
declares its **pin** at the top of its Dockerfile, and the build stamps both values onto the image as labels,
so what an image is travels with the artifact rather than being written down beside it:

```dockerfile
ARG BASE=quay.io/keycloak/keycloak:26.4.7   # the upstream image, never a literal in FROM
ARG PIN=v1.2.13-2608.2320                   # the release in which Esquire's content here last changed
FROM ${BASE}
```

**`BASE` is an input, not a constant.** A target that wants a different upstream passes `--build-arg` and says
so where the choice is made: docker runs KeyCloak 26.6.0 while k8s and the cloud stay on 26.4.7. Every
docker-side file that BUILDS the image carries that `args:` block -- the two stack compose files and
`services/keycloak/compose.yaml` -- so whichever one is used, the tag names what is inside it. Without this,
a base moves the moment somebody edits a `FROM`, and the next release build carries it everywhere with
nothing recorded.

**`PIN` is edited by hand, and only when that image's Esquire content changes.** It is the tag: the builders
read it back off the image and tag from it, so nothing is typed twice. An image that gained nothing this
release keeps the tag it had — a release cannot replace infrastructure it did not touch, and a rebuild that
changed nothing rolls nothing.

**The rule that keeps the pin honest:** if the pin already names a **different** image, the content changed and
nobody moved the pin, and the build refuses. A pin that can mean two images is worth less than no pin.

**At sprint finalization**, for each of the three: if its content changed during the sprint, move `ARG PIN` to
the release stamp, rebuild, and let the values be re-pinned. If it did not change, leave it — that is the point.
The postgres pin and the seed's `DB_VERSION` move together, since the seed is what that image carries.

A domain takes the published infrastructure images by the version of Esquire, for example `esquire-postgres:v2.0.6`, and
OKE runs them under that tag. The labels still say what is inside each of them. The pin of `postgres` stands in one more
place then: the values of `k8s-compact` in the repository of the domain, raised by hand.

---

## 7b. What each pipeline builds from

Esquire is five repositories: `esquire.services`, `esquire.explorer`, `esquire.db.seed`, `esquire.ui.lib`, and
`esquire.pacman`, plus the Armoury and Herald jars from GitHub Packages. The first four have the 2.0 line on `develop2`.
esquire.pacman has only a 2.0 line, on `develop`. The workflows are described in
[Esquire.GitHubActions.md](Esquire.GitHubActions.md).

| pipeline | runs when | builds from |
|---|---|---|
| **CI**, each repository | every push | that repository only |
| **Publish**, esquire.services | a pushed `v2.*` tag | esquire.services, and esquire.db.seed for the postgres image |
| **Deploy local**, esquire.pacman | a push to `pending-**` | esquire.pacman, esquire.explorer, and the published images and jars of esquire.services |
| **Deploy OKE**, esquire.pacman | a `pending-*` PR **merged** into `develop` | the same |

**Which branch of the other repository is read** follows one rule: the branch with the same name when there is one, else
its 2.0 line. So a sprint branch builds from the sprint branches of the others, and a release builds from the lines they
were merged into.

**The services are read as published, never as source.** A change of a service that is not published yet is not in a
deployment of the domain. During a sprint the images and the jars are published by hand, with `ghcr-publish.bat` and
`jar-publish.bat`; at a release the tag does it.

**So the repositories are released in an order:** `esquire.db.seed`, then `esquire.services` with its tag, then
`esquire.explorer`, and `esquire.pacman` last. The merge of esquire.pacman starts the cloud deployment.

## 8. Sprint finalization

At sprint end, beyond the per-commit code-change docs:

- Move the **infrastructure pins** that need moving (§7a) — one check per Esquire-built infra image.
- Settle the **deferred design-doc placement** — interim `doc/<sprint>.tasks` notes and any saga docs
  land in their proper, visible home now that the final structure is known.
- Refresh the **README(s)**, the landing page, and other release-facing material. The per-version README
  notes — "**do the versioning**", i.e. describing what the sprint delivered, NOT bumping build-file
  versions — follow a strict **roll-down**:
  - **Add** the finished sprint as the newest version in FULL detail (intro line naming the sprint theme +
    bullets / per-subproject table), heading dated the **finalization date** (not the change date), and
    **no** "More Details" link (its release branch is not archived yet).
  - **Collapse** the previously-newest version down to a **single sentence + its release-branch
    `[More Details: vX.Y.Z README](…/tree/release/vX.Y.Z?tab=readme-ov-file)` link** — it just lost "newest".
  - Per-repo shape: `db.seed` and `explorer` use `## vX — complete (date)` sections (collapse the prior one
    in place). `services` uses BOTH a top **blockquote callout** — current sprint only + a horizon line, with
    the prior sprint note **removed** — AND a `## Release History` section that rolls down like the others.
  - **Front-door prose only**: omit mechanical plumbing (e.g. the `DB_VERSION` / package-version bump); the
    horizon line names only the current release line's remaining sprints — no next-major / future-product promo.
  - **Milestone-report placeholder**: in the Release History table, reserve the new version as a real linked
    reference in the existing convention (`[vX.Y.Z Milestone Report](…/report_vX.Y.Z.md)`) — a deliberately
    dead link that resolves once the report lands after release — in every repo row that had work this sprint.
- The finalization refresh itself (the README version notes, the landing-page / component-model /
  diagram refresh, other release-facing copy) IS the sprint's release-facing documentation &mdash; it
  does NOT get its own dated `release_notes` change entry. Per-commit `release_notes` entries are for the
  sprint's CODE changes, recorded when each landed; the finalization refresh only re-states them for the
  front door.
- The **public demo** on OKE gets the release from the merge of esquire.pacman, after an approval. The demo on AWS is
  down; its scripts are to be renewed on the 2.0 line.
- Run the **release finalization** proper: version finalize, then the branch flow
  `pending -> PR -> develop2 -> tag -> archive release/ -> new pending` (the maintainer's git step; the 1.2
  line runs the same flow on `develop`). Each sprint runs this flow on **its own pending line** off its
  integration branch; in continuous-development mode more than one such line can be open at once, each
  finalizing independently.

---

## 8a. The release touch-list -- what gets edited every time

Every one of these has been missed at least once. They are listed together because nothing in the build
points at them: no test fails, no pipeline turns red, and a stale one is only found by reading it.

**At SPRINT START (not at release):**

**What is released is a REPOSITORY, and a repository with nothing in it is not released at all** -- so
nothing in it is bumped, it gets no release_notes entry, and it carries no README roll-down. `db.seed` is
skipped on a sprint with no schema work; `esquire.ui.lib` is skipped on a sprint that does not touch the
library. The question is asked per repository FIRST, and only a released repository is read further.

**Inside a released repository, every product versions by itself, to the release Micro.** That product's
own code or configuration touched this sprint -> it carries the sprint's Micro; untouched -> it keeps the
number it had. So the numbers are never all equal at once, and that is correct: a version says WHICH
RELEASE LAST CHANGED THIS PRODUCT, not which release is current -- the same principle as the
infrastructure `ARG PIN` in 7a. `hauberk` sat at 1.2.13 through v1.2.14 and v1.2.15, which did not touch
it, and moved to 1.2.16 when v1.2.16 did. A product that does bump takes the RELEASE number, never an
increment of its own: no product counts for itself.

| Place | Care |
|---|---|
| `services/pom.xml` | the Micro version, for every services module -- they inherit it. Bumped here so the build tag and the image tag do not lag. The root `<version>` is the reactor/parent version and is NOT this. |
| `explorer/frontend` AND `explorer/backend` package versions | **they move TOGETHER -- touch either one and bump both.** The backend image IS the frontend's delivery: stage 1 of `explorer/backend/Dockerfile` builds `frontend/` and stage 3 bakes the result into `/public`, so a frontend change forces a backend image rebuild and one artifact ships both. Two different numbers on one delivery is the confusion this row exists to prevent. |
| `explorer/e2e-test` package version | only when a spec or the harness was touched. It delivers nothing, so nothing couples it to the two above. |
| `esquire.pacman/pom.xml` | the Micro version of the domain, and `esquire.version`, the version of the framework it is built on. |
| `services/hauberk`, `pacman/hauberk` | nothing to bump: each is a module and inherits the version of its repository. The harness under it, `armoury-hauberk`, versions with Armoury. |
| `esquire.ui.lib` -- `package.json` AND `projects/esquire.ui/package.json` | only when the library itself changed. Explorer consumes it by tarball URL, not by this number. |
| `db.seed` `DB_VERSION` | BOTH vendors, and only when the sprint has schema work. |
| `armoury/pom.xml`, `herald/pom.xml` `<version>` | only when that product changed. A new version is a new tag and a new publish (8b). The consumers follow it: `armoury.version` in Herald's pom, `armoury.version` and `herald.version` in `services/pom.xml`. |

**At RELEASE (finalization):**

| Place | Care |
|---|---|
| `services/k8s/values/*.yaml` and `services/k8s-compact/values/*.yaml` | **REBUILD THE LOCAL K8S STACKS FIRST, BEFORE THE RELEASE COMMIT** -- `k8s/k8s-rebuild.bat` and `k8s-compact/k8s-rebuild.bat all`. Nothing but those scripts writes these tags, and they derive the Micro from the TOP LINE of `release_notes.txt`, so a rebuild run after the version bump stamps every overlay with the release by construction. Skip it and the release commit carries the PREVIOUS release's tags -- a v1.2.16 commit whose overlays all say v1.2.15, which reads as an error and is one. `docker compose` rebuilds do NOT touch these files; only the k8s scripts do. Same shape as the 7a infra pins above: an overlay the release did not rebuild keeps the tag it had, which is why `k8s-compact/values/activemq.yaml` can sit several releases back. |
| `<service>/Dockerfile` pins, and the postgres tag in `k8s-compact/values` of `services` and `esquire.pacman` | see 7a: only for an image whose content changed. |
| `services/README.md` | the top callout carries the CURRENT sprint only -- the previous sprint's note is REMOVED, not collapsed. It says what the sprint delivered, so re-read it: it was written when the sprint opened and usually describes only half of what shipped. |
| `services/Releases.md` | the new version added in FULL, with NO "More Details" link (its release branch is not archived yet); the previously-newest collapsed to one paragraph PLUS its `release/vX.Y.Z` link; a milestone-report placeholder row for every repo that had work -- a deliberately dead link that resolves when the report lands. |
| `explorer/README.md` | same roll-down in its own shape: `## vX -- complete (date)` in full, the prior one collapsed to a sentence plus its link. |
| `explorer/frontend/src/index.html` | the JSON-LD `softwareVersion`. It names the RELEASED version -- what a visitor can actually get -- so it is set to the version being tagged. Nothing points at it: it read four releases behind for months. |
| `doc/v2.0.x.Planning.md` | the roadmap row gets its DATE and what actually shipped. The forecast is usually wrong -- v1.2.13 was planned as "fresh-mind hardening" and shipped as compact topology and hardening. Delivered rows carry a date; do not leave a `*planned*` placeholder row in a table that records deliveries. |
| `doc/v2.0.x.Goals.md` | when the sprint moved a horizon, or changed what Esquire IS. A sprint that adds a deployment shape or a stack part changes statements written as absolutes elsewhere in the file; find them, do not only add. |
| `doc/Esquire.ContinuingDev.md` | CD items the sprint discharged move to `## Completed` as heading-only stubs. The numbering is a stable reference and a number is never reused, so an item is never deleted outright. Check the whole file: an item that shipped often still reads as a proposal. |
| `db.seed/README.md` | the same roll-down, in its own `## vX -- complete (date)` shape -- but ONLY when the sprint touched the seed. A sprint that left it alone adds no section: an entry saying "nothing" is noise in a file that records what changed. |
| `esquire.ui.lib/README.md` | the same, if the library moved. Easy to forget: it is the repo that changes least. |
| `db.seed` / `ui.lib` `doc/release_notes.txt` | each repo keeps its own; a commit spanning repos is documented in EVERY repo it touched, not only the one edited last. |
| `explorer/frontend/public/landing/*.html` | the six landing tabs -- what-is-it, who-needs-it, why-it-matters, vs-competition, architecture, vision. A sprint that changes what the framework IS makes a claim on these pages stale or overstated. |
| `explorer/frontend/public/img/ComponentModel*.png` | the component-model drawings, one per shape. A sprint that adds, removes or composes a service leaves them wrong, and nothing checks a picture. |
| `explorer/frontend/public/img/og-banner.png` | the social banner, plus its `?v=` cache-buster in `index.html` -- a changed banner served under an unchanged query string is not seen. |
| `<repo>/doc/reports/report_vX.Y.Z.md` | the milestone report -- GENERATED, not written: run `git_gen_rep [from [till]]` from the repo (`git-utilities/git-gen-rep`), which builds it from that repo's `release_notes.txt` and its `changes.txt` files over the given tag range. Run it AFTER the tag, in every repo that had work -- it is what the `Releases.md` placeholder links resolve to. What it produces is only as good as the entries made per commit, which is why those are written when each change lands. |
| `doc/Esquire.TestingStack.md` | recount every figure against reality. They live in TWO places -- the summary row and the per-module table -- and updating one leaves the file contradicting itself. Count with the tools, not with grep: `playwright test --list` and `hauberk.cmd list` are authoritative, because tests declared through an alias and abstract simulation bases are invisible to a pattern. |
| `doc/Esquire.WebSocket.md` | the socket's own reference: the address per target, the settings table (it mirrors `blinkyPostern`'s `application.yml`), the scripts, and the measured numbers. A release that touches the postern, blinky, an edge or a deployment shape leaves one of them stale, and the doc says which run each number came from. |

**None of this gets its own `release_notes` entry.** The finalization refresh IS the release-facing
documentation; per-commit entries record the sprint's CODE changes, made when each landed (see 8).

---

## 8b. Releasing Armoury and Herald -- the products under Esquire

On the 2.0 line Esquire is built on two products of its own, **Armoury** and **Herald**, each in its own
repository. The services read their jars from GitHub Packages, not from a sibling folder. So a sprint that
changed one of them releases it first, and the services build only once it is there.

- **The order is fixed: `armoury`, then `herald`, then `esquire.services` / `esquire.explorer`.** Each one
  reads the one before it from the registry. Released out of order, the next build cannot find its
  dependency.
- **A pushed version tag publishes.** Pushing `vX.Y.Z` in the product's repository runs its Publish
  workflow (`.github/workflows/publish.yml`): build, test, and deploy to
  `https://maven.pkg.github.com/mir0n-pro/<repo>`. The same workflow runs by hand from
  **Actions -> Publish -> Run workflow**. Changing a branch or merging does not start it.
- **A version publishes once.** The registry refuses the same version a second time, so a fix ships as a
  new version, never as a re-run of the old one.
- **`esquire.services` publishes for a domain, on the same tag.** A pushed `v2.*` tag publishes its images to GHCR and
  its jars (the parent pom and `esquire-common`) to GitHub Packages; the workflow deploys nothing. The tag, the
  `<revision>` of `pom.xml` and the top entry of `doc/release_notes.txt` must name the same version, or it stops. Here a
  version can be published again: the jars are removed first. During a sprint the same is done by hand, with
  `jar-publish.bat` and `ghcr-publish.bat`. The deployment of a domain comes after it, because it builds on these images.
- **The token.** GitHub's Maven registry wants a token even for a public package, and a workflow's own
  token reaches only its own repository's packages. Herald, which reads Armoury, and esquire.services,
  which reads both, use the repository secret `GHCR_TOKEN`: the classic personal access token the image
  pushes already use. Armoury reads nothing, so it needs no secret.
- **A manual run needs the workflow on the default branch.** GitHub shows "Run workflow" only for a
  workflow file on the repository's default branch. A Publish committed to any other branch is there, and
  cannot be started.
- **Nobody installs them first.** A build anywhere -- the CI or a developer's machine -- takes the jars
  from GitHub Packages like any other dependency. The machine needs the token in `~/.m2/settings.xml`,
  under the server ids `armoury` and `herald`. A jar already in `~/.m2` is used as it is.

---

## 9. Why this instead of ADRs

A formal ADR is an isolated, after-the-fact record of one decision. Esquire's pipeline records the
same information — *what* was decided, *why*, how it was *verified*, and *where* it was realized —
but does so **inline with the work**: the planning/triage disposition, the durable Q&A rationale, and
the design-doc mechanism together form a living decision trail that is never detached from the code,
tests, and docs that carried the decision out. The process *is* the record.

---

## 10. The same process in Scrum terms

Esquire is built by one maintainer across **four repositories** -- `services` (the backend services, the
hauberk load tests and the project documentation), `explorer` (the frontend, the BFF and the e2e specs),
`esquire.ui.lib` (the shared component library) and `db.seed` (the schema and its seed, in a Postgres and an
Oracle branch). The pipeline above is Scrum-shaped. This section says which part is which -- and which parts
of Scrum are deliberately not here.

The long version -- the same mapping with the four repositories' own numbers behind every claim, sprint
by sprint -- is [Esquire.Scrum.Process.md](Esquire.Scrum.Process.md).

### The mapping

| Scrum | Esquire | Where it lives |
|---|---|---|
| Product backlog | the continuing-development backlog -- numbered `CD-n` items grouped by area; a number is never reused and a finished item stays as a stub | `doc/Esquire.ContinuingDev.md` |
| Backlog refinement | triage: every item gets a recorded disposition -- accept / reject / postpone -- with its rationale | the sprint tasks doc, then `Esquire.Q&A.md` |
| Sprint | one **Micro** version, `v1.2.N` | the version scheme (7) |
| Sprint goal | the sprint headline -- one theme, named when the sprint opens | `doc/v2.0.x.Planning.md` |
| Sprint backlog | the tasks doc: `T1..Tn`, opened by a list of settled decisions | `doc/plans/tasks12NN.md` |
| Sprint planning | writing that tasks doc | the same file |
| Definition of Done | the seven-step per-phase cycle (3) | this doc |
| Increment | a tag in every repository that had work, and the cloud demo moved onto it | `v1.2.N`, then 8 |
| Sprint review | release finalization (8) -- the increment is deployed and can be shown running on a public address | 8, 8a |
| Retrospective | the review rounds and the fix-what-we-noted pass; what they turn up becomes new backlog items | tasks doc -> `Esquire.ContinuingDev.md` |
| Impediment log | the same backlog -- an obstacle is filed as a numbered item, not carried in the head | `doc/Esquire.ContinuingDev.md` |
| Daily scrum | none -- see the deviations below | -- |

### One person holding three roles

Product Owner, Scrum Master and Developer are the same person, so nothing is negotiated between them. What
replaces the negotiation is that **each role's decision is written down before it is acted on**:

- the **Product Owner** decision is the sprint headline and the scope list -- only what the tasks doc names is
  in the sprint, and nothing is pulled in because it happened to be nearby;
- the **Scrum Master** decision is this document -- the cycle, the gates, the touch-list -- changed
  deliberately, not per sprint;
- the **Developer** decision is the code, and it carries its rationale along the same trail (2).

A written decision can be re-read and contradicted later. That is the guard against one person quietly moving
the goal to meet the work.

### One sprint, four repositories

A sprint is defined against the **product**, not against a repository. A single item often touches three of the
four -- a new field is a `db.seed` change, a service change and an explorer change -- and what Scrum would solve
with a shared sprint goal across teams is solved here by one version number:

- all four repositories run the **same branch flow under the same sprint name**: work on `pending-vX.Y.Z`, PR
  to the line's integration branch (`develop2` for 2.0, `develop` for 1.2), tag `vX.Y.Z`, archive
  `release/vX.Y.Z`;
- an item is **not done until every repository it touched is documented and promoted** -- the commit-prep step
  diffs each repository against its own mirror, so "documented the one I edited last" does not pass;
- the repositories are **promoted together**, which is the condition the cloud pipeline rests on when it builds
  a deployment from the integration branches (7b);
- a repository the sprint did not touch releases nothing. `esquire.ui.lib` moves in perhaps one sprint in four,
  and that is a normal outcome, not a missing deliverable.

### Definition of Done, stated plainly

An item is done when, in **every** repository it touched: the code and its configuration are in; unit and
integration tests are green; the change has been verified live on the docker stack; e2e and the smokes are green
on docker **and** on local Kubernetes; the history header, `changes.txt` and `release_notes.txt` entries are
written; and it is committed on the sprint branch. The pipeline then deploys it, and it is verified again on the
deployed target.

"It compiles and the tests passed" is not done here. Most of that list is about seeing the change work somewhere
it was not written.

### Where this is deliberately not Scrum

- **No time-box.** A sprint ends when its scope is done, not on a date. Recent ones ran between five days and a
  little over two weeks. A fixed box would be paid for out of the verification, which is the part worth keeping.
- **No estimates, no velocity, no points.** With one developer the number would measure nothing the finished
  tasks doc does not already say.
- **No daily scrum.** Its job -- knowing what changed and what is blocked -- is done by the tasks doc, and by the
  rule that the state of the work is read from the diff against the mirror rather than from memory.
- **Sprints can run in parallel.** In continuous-development mode more than one pending line can be open at once,
  each against its own target and finalized on its own schedule (7). That is closer to Kanban than to Scrum, and
  it is the shape support work actually has.
- **The backlog is not ranked.** Items are grouped by area and picked when a sprint opens; there is no maintained
  priority order, because the person picking is the person who wrote them.
