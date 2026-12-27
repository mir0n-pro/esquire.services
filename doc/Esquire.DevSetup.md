<table style="width: 100%; table-layout: fixed;">
  <tr>
    <td style="width: 12%"><img src="../favicon.ico" alt="Esquire logo" align="right" valign="middle" width="64"></td>
    <td style="width: 88%;">
       <h1>Esquire Application Frameworks(tm) 2.0</h1>
    </td>
  </tr>
</table>

# Esquire — Developer Setup (from zero)

How to go from a clean machine to a running Esquire stack you can build, run,
and test — on the two local targets the project uses: the **docker sandbox** and **local
Kubernetes** (Docker Desktop). This is the developer-facing companion to the front-door
`README.md` (which stays plain prose); setup detail and jargon live here.

---

## 1. What you are setting up

Esquire is a set of cooperating pieces, not a single app. It has five layers: the **application
services**, the **browser tier** in front of them, the **messaging bus** that joins them, the
**backing infrastructure** they run on, and — on demand — the **observability stack** that watches
them. This section is a map; the architecture docs carry the depth.

<img src="media/ComponentModel.svg" alt="Esquire component model — the seven services, the browser tier, the messaging bus, and the backing infrastructure" width="820">

*The Esquire component model: the application services and the browser tier over the messaging bus,
with the backing infrastructure they depend on. (Larger, in the front-door `README.md`.)*

### 1.1 Application tier — the seven Spring services

| service | what it does |
|---|---|
| `gateway`   | the API front door — one entry URL, routes to the services, validates the JWT |
| `bizTree`   | the business-tree cache (the recoverable Taijitu cache) that answers tree reads |
| `enyMan`    | the entity manager — organizations and users; owns the tree MOVE |
| `pacMan`    | the account manager — accounts under a user |
| `keySmith`  | credentials — publishes credential changes toward KeyCloak over the bus |
| `kcMaster`  | owns KeyCloak synchronization (the SERVER on the KeyCloak request/response bus) |
| `auKeep`    | the audit keeper — consumes the audit bus and writes the `*_log` tables |

**Seven services, not always seven programs.** The table lists the *services*; how many *programs* carry
them is a deployment choice. In the **compact** shape `enyMan`, `keySmith` and `kcMaster` run inside one
program named **mesnie**, and `gateway` with `bizTree` inside **gateWard** — same code, same configuration,
same routes and the same bus legs. The compact component model is drawn at the end of the front-door
`README.md`; why the framework can do this, and where the boundary sits, is in
[`Esquire.Vision.md`](Esquire.Vision.md) section 8.

Behind the services are the **shared libraries**. Most of them are products of their own, taken from
GitHub Packages (section 4):

- [Armoury](https://github.com/mir0n-pro/armoury) -- the utilities (`armoury-utils`), the recoverable
  cache (`armoury-taijitu`) and the load-test harness (`armoury-hauberk`).
- [Herald](https://github.com/mir0n-pro/herald) -- the messaging bus (`herald-messaging`), the generic keep
  engine (`herald-datakeep`) and one transport driver per bus provider (`herald-tp-*`).

Two library modules stay in this repository: `common`, built on both, and `audit`, the audit wiring.
Details: [Herald.MessagingBus.md](https://github.com/mir0n-pro/herald/blob/main/doc/Herald.MessagingBus.md),
[Esquire.BizTree.md](Esquire.BizTree.md).

### 1.2 Browser tier — BFF + SPA (the `explorer` repo)

- **SPA** — the Angular **Explorer** in the browser.
- **BFF** — a Node back-end-for-frontend: the `/api/*` proxy that holds the session and injects the
  bearer token on every call to the services (so the browser never handles the token directly).
- **`esquire.ui.lib`** — the reusable Angular UI library the Explorer consumes (its own repo).

The `explorer` repo also holds the **e2e** (Playwright) suite and the **hauberk** load harness.

### 1.3 Messaging bus — the topology

The services talk over the **Esquire Messaging Bus**. The whole layout is one external **catalog**
(`compose/topology/esquire-topology.yml`, bind-mounted at `/etc/esquire/topology.yml` and loaded by
every service via `spring.config.import`). Five logical buses ship:

| bus | kind | who / where |
|---|---|---|
| `esquire.entity` | broadcast (topic) | publishers post entity updates on `esquire.entity.broadcast`; `bizTree` consumes and applies, and `enyMan` hears its other copies |
| `esquire.claims` | broadcast (topic) | `keySmith` and `enyMan` publish on `esquire.claims.broadcast`; every copy of the gateway and of `blinkyPostern` drops the user from its claims cache |
| `esquire.kc`     | request / response | two nodes `esquire.kc.request` + `esquire.kc.response`; `keySmith` is the CLIENT, `kcMaster` the SERVER |
| `esquire.rr`     | request / response | two nodes `esquire.rr.request` + `esquire.rr.response`, with two slots: `biz`, the commands to the domain's service (`paacMan`), and `claims`, the claims lookup to `keySmith` |
| `audit-*`        | sink | the audit feed — `auKeep` consumes and writes the log. One `audit` slot, several transports: `audit-c` (ActiveMQ, the default), `audit-ck` (Kafka), `audit-k` (Amazon Kinesis), `audit-d` (Redis stream), `audit-dk` (Kafka topic), and `audit-off` (an explicit no-op when DB triggers carry the audit instead) |

The default transport is an **ActiveMQ** broker; **Kafka**, **Redis**, **Amazon SQS**, **Amazon SNS** and
**Amazon Kinesis** providers also exist and are selected per slot in the catalog. The AWS three run in their
own sandbox, `compose-aws`, against a local AWS stack (it is in the tag `v2.0.5` of esquire.services). Full model (bus / slot / node / role / rod-class / transport):
`Herald.MessagingBus.md`.

### 1.4 Backing infrastructure

- **Data** — PostgreSQL, database `esq2025`. Both docker and k8s run the SAME baked-seed Postgres
  container image (built from `db.seed`); each service's `DB_*_HOST/PORT/VENDOR` can be overridden to
  point at a host database instead — including a host **Oracle** instance for the Oracle branch (see
  sections 5 and 6). OKE uses OCI-managed Postgres.
- **Identity** — a KeyCloak realm (`esquire`) the services trust.
- **Broker** — ActiveMQ by default (the bus transport above).

### 1.5 Observability (on demand)

Opt-in, off in the everyday stack (section 8). When enabled it stands up a **Grafana** single pane
over: **Prometheus** (metrics), **Loki** + **Alloy** (logs — Alloy ships them to Loki), **Tempo** +
**OTel Collector** (traces), a **postgres-exporter** (DB metrics), and the per-target exporters on
the broker (JMX on `:9404`) and KeyCloak. Details: `Esquire.ObservabilityStack.md`,
`Esquire.GrafanaGuide.md`.

<img src="media/o11yStack.png" alt="Esquire observability stack — Grafana over Prometheus (metrics), Loki/Alloy (logs), and Tempo/OTel (traces), fed by the services and infrastructure exporters" width="720">

*The observability stack: Grafana as the single pane over the three pillars — Prometheus (metrics),
Loki + Alloy (logs), Tempo + OTel Collector (traces) — fed by the services and the exporters.*

### 1.6 High availability & resilience

On Kubernetes each service is a **StatefulSet** that can run **redundant instances** (local k8s and
OKE deploy x2; the design supports up to ten). Instances spread across nodes (`topologySpread`).
Redundancy is made safe by the **resilience budget** (R1&ndash;R5), a set of knobs the HA charts
turn ON that are OFF in the plain single-instance config:

- **Web** (R2) — bounded Tomcat: `maxThreads` 25, `acceptCount` 50.
- **DB pool** (R3) — `dbPoolMax` 10 / `minIdle` 2, `connectTimeout` 5000&nbsp;ms; pools sized so the
  whole fleet fits Postgres `max_connections`.
- **DB socket** (R5) — pgjdbc `socketTimeout` 35&nbsp;s + `tcpKeepAlive`, so a silently-dropped DB
  connection is detected (HikariCP `isValid()` alone cannot see it).
- **Bus** — the producer **send-retry** sublayer (block mode) on the entity + KeyCloak legs (opt-in;
  ON in docker + k8s), so a brief broker hiccup back-pressures instead of dropping.
- **Move** — `in-move-grace-ms` 200 (the elastic end-of-move that keeps the tree consistent while a
  MOVE drains). Details: `Esquire.BizTree.md`.

Full budget and the cloud (OKE) HA deploy: `Esquire.HighAvailability.md`.

### 1.7 Run targets

Four run targets run the **same images and the same charts** — they differ only in redundancy and
in what each trims for its purpose:

- **docker sandbox** — the fast local stack under `services/compose/` (section 5).
- **local k8s** — Docker Desktop Kubernetes + ingress-nginx + MetalLB (section 6).
- **cloud — OCI (OKE)** — Oracle Kubernetes Engine, the live public deployment (section 7.1).
- **cloud — AWS (EKS)** — Amazon Elastic Kubernetes Service, down until its scripts are renewed (section 7.2).

| | docker sandbox | local k8s | cloud OCI (OKE) | cloud AWS (EKS) |
|---|---|---|---|---|
| **Instances / service** | 1 | x2 (StatefulSet) | x2, spread across 3 app nodes | x1 -- one node |
| **Redundancy** | none | rehearsed — x2 on ONE node | real — x2 across nodes / ADs | none — x1 on one node |
| **PostgreSQL** | baked-seed container (same image as k8s; host DB / host Oracle optional) | baked-seed container | baked-seed container on an `oci-bv` volume | baked-seed container on a gp3 volume |
| **Messaging** | ActiveMQ (Kafka / Redis / LocalStack AWS available) | ActiveMQ | ActiveMQ | **Amazon SNS** — no broker of our own |
| **Audit** | bus `audit-c` (ActiveMQ) &rarr; `auKeep` | bus `audit-c` &rarr; `auKeep` | DB triggers — `audit-off`, **no `auKeep` pod** | DB triggers — `audit-off`, **no `auKeep` pod** |
| **BFF** | 1 | x2 -- Redis present | x2 -- Redis present, single instance | 1 -- no Redis |
| **Observability** | on demand (section 8) | on demand (section 8) | on demand, **transient** (section 7/8) | none in this tree; both arms live in `k8s-aws` |
| **Purpose** | fast dev / test | correctness rehearsal of the deploy shape | live public demo | proof Esquire runs on AWS |

**Reading the differences — why each target looks the way it does:**

- **docker is deliberately minimal** — single instances, host DB. It is the fast inner loop for
  writing and testing a change, not a deployment rehearsal, so it carries no redundancy.
- **local k8s is the "full" model — the complete component set, rehearsed.** It runs EVERY piece
  (all services INCLUDING `auKeep`, the audit bus, and the containerized infra — baked-seed Postgres,
  KeyCloak, broker, Redis) as StatefulSets at **x2**. That x2 exercises the real deployment shape —
  shared session, rolling update, peer reconcile between instances — but it sits on ONE Docker
  Desktop node, so it is **redundant only "twice" and only in shape**: it proves correctness, it is
  not a real failure domain. It is the correctness rehearsal for OKE, not a stand-in for HA.
- **OKE has no audit bus** because it is the Always-Free public DEMO, not a load-test sandbox. To
  spare the small node and broker budget it takes audit option (a): **DB triggers** write the log
  directly, so no `auKeep` pod and no extra broker audit traffic are needed. Its audit ref points at
  the explicit `audit-off` no-op bus (section 1.3).
- **AWS answers one question: does Esquire run on that cloud's own services.** The entity broadcast
  rides Amazon SNS, the audit is DB triggers, and the database is the same baked-seed Postgres image
  every other target uses. It carries no observability node group and no broker of its own, because
  nothing it is asked to answer needs them.
- **The BFF runs two replicas wherever the shared session store is on**, because it holds the login
  session in **Redis**: with `REDIS_URL` set, either replica authenticates any cookie. Both local k8s
  and OKE run a Redis and both run the BFF at x2. That Redis is a single instance in both, so HA of the
  browser tier is still HA of Redis -- the store is the remaining point of failure, and losing it logs
  everyone out however many replicas are running.

Full HA reasoning and the OKE-vs-local comparison: `Esquire.HighAvailability.md`.

---

## 2. Prerequisites

Install and put on `PATH`:

- **JDK 25** — the runtime. (Source/bytecode target is Java 24; the build runs on JDK 25.)
- **Maven 3.9+**.
- **Docker Desktop** — with the built-in **Kubernetes** enabled (for the k8s target) and enough
  memory (the full stack plus a redundant k8s deploy is heavy).
- **Node.js LTS** + npm — for the Angular SPA and the Playwright e2e suite.
- **`psql`** client — handy for poking the DB (the sandbox ships its own Postgres container, reachable
  on `localhost:5433`; a host Postgres is NOT required). A host **Oracle** instance is optional — only
  if you want to exercise the Oracle `db.seed` branch (section 5).
- **git**.

Optional / target-specific:
- `kubectl` + `helm` — for the local k8s target (bundled scripts wrap them).
- OCI CLI — only for the cloud (OKE) target, not needed for local work.

---

## 3. Repositories and workspace layout

The working copy ("dev tree") is a set of SIBLING repos under one folder:

```
C:\MyProjects\esquire\
  services2\       (this repo, esquire.services on develop2 -- the seven services, common, audit and the
                   hauberk load tests; compose\ and k8s\ run the classic shape, compose-compact\ and
                   k8s-compact\ the compact one)
  explorer2\       (esquire.explorer on develop2 -- the Angular SPA "Explorer", the Node BFF, the e2e suite)
  db.seed2\        (esquire.db.seed on develop2: the database schema + seed data, Postgres and Oracle branches)
  pacman\          (esquire.pacman on develop: the demonstration domain, with a build and deployments of its own)
  esquire.ui.lib\  (the reusable Angular UI library the Explorer consumes)
```

Two rules that matter:
- **The dev tree is a working copy, NOT a git tree.** Git lives in a separate mirror
  (`C:\mir0n-git\esquire.*`) and the CI runner has its own checkout again. Never mix the three.
- Changes are promoted dev-tree → git mirror by hand as a deliberate step (reviewed at commit).

---

## 4. Build

From `services/`:

```
mvn -q -DskipTests clean package        # all services + libs, skip tests
mvn -q -pl enyMan -am package           # one service and everything it needs
mvn -q -pl bizTree -am test             # run one module's tests (see section 9)
```

The compose rebuild script (section 5) runs the Maven build for you.

**The services build without a domain.** The folder `pacman` is not needed for it. The domain has a repository and a
build of its own, and its library is added to the finished images: see
[step 14 of the domain guide](Esquire.DomainCustomization.md#step-14-build-and-deploy).

**Armoury and Herald come from GitHub Packages.** Maven downloads them like any other dependency, so
nothing has to be built or installed first. GitHub asks for a token even for a public package: put a
personal access token (classic) with the `read:packages` scope into `~/.m2/settings.xml`, under the
server ids `armoury` and `herald`:

```xml
<settings>
  <servers>
    <server>
      <id>armoury</id>
      <username>your-github-user</username>
      <password>your-token</password>
    </server>
    <server>
      <id>herald</id>
      <username>your-github-user</username>
      <password>your-token</password>
    </server>
  </servers>
</settings>
```

---

## 5. Run — the docker sandbox

**Database (read this first):** the docker sandbox runs Postgres AS A CONTAINER — `esq-postgres`,
image `esquire-postgres:17`, built from the sibling `db.seed2` tree via `services/postgres/Dockerfile`
(the SAME image k8s uses). The Dockerfile copies the seed from the folder with this name, so a clone of
`esquire.db.seed` has to be named `db.seed2`. The services reach it at `postgres:5432` (the `DB_*_HOST` defaults =
`postgres`), database `esq2025`. It **seeds itself on first init** (an empty data volume) — no manual
`psql` step. Host tools reach the same DB on **`localhost:5433`** (the container maps `5433:5432`, so
a host Postgres on `:5432` does not clash). To reseed: bring the stack down, remove the
`postgres-data` volume, bring it up again (the seed re-runs only on an empty volume).

**Using a host database instead (optional).** Every DB-backed service takes `DB_<svc>_HOST` /
`DB_<svc>_PORT` / `DB_<svc>_VENDOR` overrides, so you can point a service at a database on the host
rather than the container. In particular a host **Oracle** instance is supported —
`DB_<svc>_VENDOR=dev-oracle`, `DB_<svc>_PORT=1521`, `DB_<svc>_HOST=host.docker.internal` (the
commented lines in `compose.yaml` show the switch). No Oracle container ships in the stack; pointing
at a host Oracle is how the Oracle `db.seed` branch is kept exercised and in shape.

**KeyCloak** is also a container here (`esq-keycloak`), started with `start-dev --import-realm`, its
data bind-mounted at `compose/data/keycloak`.

Bring the stack up (from `services/compose/`):

```
compose-rebuild.bat                 # build ALL service images from each service's own dir, recreate
compose-rebuild.bat enyman          # rebuild + recreate ONE service (gateway|biztree|enyman|keysmith|
                                    #   kcmaster|aukeep|backend|frontend)
docker compose up -d                # (re)create containers from already-built images
docker-compose-down.bat             # stop + remove
```

Handy endpoints once up:
- Explorer SPA + BFF — `http://localhost:4200` (the ng-serve container; the BFF `/api/*` proxy is
  behind it).
- KeyCloak — `http://localhost:8081/kc-auth` (relative path `/kc-auth`).
- ActiveMQ console — `http://localhost:8161` (admin/admin).

**Reseed gotchas (they bite):**
- Postgres seeds only on an EMPTY volume. To re-seed, wipe the `postgres-data` volume (down, remove
  the volume, up); a running-but-stale DB will not re-apply the seed on its own.
- KeyCloak's `--import-realm` is SKIPPED if the realm already exists. To re-import an edited realm
  (`keycloak/import/esquire.json`): stop, wipe `compose/data/keycloak`, recreate.
- If the stack is in a bad state, **rebuild from scratch** rather than firefighting partial
  restarts: down, wipe the `postgres-data` volume and the relevant `compose/data/*` dirs, up.

---

## 6. Run — local Kubernetes (Docker Desktop)

This target mirrors the cloud shape: the SPA + BFF answer on `http://esquire.localhost/` (port 80
via ingress-nginx + MetalLB).

**Safety first:** always confirm the kube context before any up/down/helm — a wrong context has
destroyed the real cloud cluster once.

```
kubectl config current-context      # must be: docker-desktop
```

**Database:** unlike docker, k8s DOES run a Postgres container — a **baked-seed image**
(`esquire-infra-postgres` StatefulSet) that seeds only on an empty volume. Reseed locally by
wiping the PVC and redeploying. (Never reseed the cloud DB — that wipes production.)

One-time cluster add-ons, then bring up (from `services/k8s/`):

```
addIngressNginx.bat                 # one-time: ingress-nginx
addMetalLB.bat                      # one-time: MetalLB (serves esquire.localhost on :80)
k8s-up.bat                          # helm install/upgrade the whole stack
k8s-rebuild.bat                     # rebuild images + roll the deploys
k8s-down.bat                        # tear down
show.them.all.bat                   # status of everything
```

Host file prerequisite: map `esquire.localhost` (and `api.esquire.localhost`) to `127.0.0.1`.

---

## 7. Run — the clouds

There are **two kinds of cloud target here**, and the distinction is the point.

**One cloud is permanent.** `OCI (OKE)` is THE public demo and has stood since May. It is where the HA
shape runs, where the release pipeline deploys, and what `esquire.mir0n.pro` answers.

**Every other cloud is temporary.** A second cloud is brought up to answer one question — does Esquire
run on that vendor's own services — verified, measured, and taken down; afterwards it comes back on
request. `AWS (EKS)` is the first of those and the one written up below. The method is the same
whichever vendor is next: the same images and the same charts, with only the deployment folder and the
vendor's managed services changing underneath.

**The cloud scripts are in [esquire.pacman](https://github.com/mir0n-pro/esquire.pacman).** The framework itself runs only on
a local machine, with a mock domain. What goes to a cloud is a system, Esquire with a domain on it. The folder `pacman`
below is that repository, as in section 3.

That shape is deliberate. A permanent second demo would cost a second bill forever to prove something a
temporary one proves once.

### 7.1 OCI (OKE)

The live public deployment runs on **Oracle Kubernetes Engine (OKE)** at
`https://esquire.mir0n.pro`, in the **super-compact** shape: five application programs: Mesnie
(enyMan + keySmith + the identity work), gateWard (the gate + the bizTree cache), paacMan, blinkyPostern, and the BFF.
It uses the SAME charts and images as local compact (`pacman/k8s-compact/charts/`), with a per-chart
values overlay under `pacman/k8s-oci-compact/values/`. The one-time cluster and OCI account work
lives in `pacman/k8s-oci/`, whose `README.md` is that runbook; the classic values overlay beside it
is the classic shape's record.

**Shape.** The Oracle Always-Free envelope: four A1.Flex ARM nodes (one `tier=infra` + three
`tier=app`, 1 OCPU / 6 GB each). The deploy is HA — each of the five programs runs x2, spread across
the three app nodes — 10 application pods, beside postgres, ActiveMQ, Keycloak and Redis. Redis is the
BFF's shared session store, so a login on one replica is visible to the other. `auKeep` is NOT deployed
here: OKE takes audit option (a), DB triggers, so its audit ref points at `audit-off` (section 1.3).

**Prerequisites** (beyond section 2): an OCI account with an OKE cluster; the **OCI CLI** configured
(`oci setup config`); a GHCR token with `write:packages`; Docker `buildx` (for multi-arch images);
and the `esquire.mir0n.pro` DNS A record pointed at the OCI load-balancer IP.

**Deploy flow** — the one-time cluster steps from `pacman/k8s-oci/` (full detail in that README),
the deploy itself from `pacman/k8s-oci-compact/`. A release does the last part through GitHub
([Esquire.GitHubActions.md](Esquire.GitHubActions.md)); by hand it is:

```
k8s-oci\create-basic-cluster.bat        # ONE-TIME: the OKE cluster
k8s-oci\create-nodepool.bat             # ONE-TIME: the A1.Flex node pool
k8s-oci\add-oke-security-rules.bat      # ONE-TIME: the security rules
k8s-oci\oke-bootstrap.bat               # ONE-TIME: ingress-nginx (creates the public LB) + cert-manager
                                        #   + Let's Encrypt issuer; prints the LB IP for the DNS A record
k8s-oci\cluster\node-labels.bat         # ONE-TIME: label nodes tier=infra / tier=app
k8s-oci-compact\ghcr-push.bat           # build + push the images multi-arch (amd64 + arm64) to GHCR
k8s-oci-compact\oke-login.bat           # fetch kubeconfig, switch kubectl context to OKE
k8s-oci-compact\oke-up.bat              # deploy with prod values (password from %mir0n_pwd%, never baked)
k8s-oci-compact\show.them.all.bat       # verify: pods Ready, TLS cert bound, replicas on different nodes
k8s-oci-compact\oke-down.bat            # uninstall (cluster + LB + PVCs stay; re-install is fast)
```

Ingress is a single A record + path routing: `/` -> frontend, `/api/` -> gateway,
`/auth/` -> KeyCloak.

**Safety — the same kube-context rule as local k8s, but stricter.** OKE is the real cloud. NEVER
run a local `k8s-*.bat` while the context is OKE, and NEVER reseed the OKE database — it holds real
state (migrate with `ALTER`, never reseed). Confirm the context (`oke-login.bat` sets it) before any
command; a wrong context has destroyed the cluster once.

**Observability on OKE is transient — do not leave it on.** Enable it on demand with
`oke-o11y-on.bat` / `oke-o11y-off.bat` (reach Grafana via `oke-grafana-forward.bat`), verify, then
take it back down — the Always-Free tier has no room to host it always-on (section 8;
`Esquire.ObservabilityStack.md`). `oke-config-parity.bat` diffs the local-k8s and OKE ConfigMaps to
catch a setting applied locally but missed on OKE.

Full HA rationale and the OKE-vs-local comparison: `Esquire.HighAvailability.md`.

### 7.2 AWS (EKS)

**This deployment is down, and its scripts are to be renewed on the 2.0 line.** The text below describes them as they are in
the tag `v2.0.5` of esquire.services; `services/` in a path means that tag.

A second deployment at `https://aws-esquire.mir0n.pro`, also in the **super-compact** shape. It exists
to show Esquire runs on AWS; `esquire.mir0n.pro` on OKE remains the demo, and this one is brought up
on request rather than left running.

**Two trees, and the split matters.** `services/k8s-aws/` runs the CLASSIC seven-program shape;
`services/k8s-aws-compact/` runs the four-program shape and is the one normally brought up. They use
**different clusters** (`esquire-aws` and `esquire-aws-compact`), so neither folder's scripts can
reach the other's, and the two are never up together.

**Shape.** `t4g.large` Graviton nodes carrying Mesnie, gateWard, pacMan, the BFF, Postgres and
KeyCloak. No `auKeep` — audit is option (a), DB triggers, so the audit ref points at `audit-off`. No
observability node group; both AWS observability arms live in `services/k8s-aws/`.

**The messaging bus is Amazon SNS**, and only SNS. The identity request/response bus does not exist
(Mesnie serves identity in process) and the audit bus does not exist (triggers). So of the two AWS
modules only **`tp-sqns`** is on `loader.path`, and of the two providers it carries only `sns` is named
by the topology; `tp-kinesis` is in the carrier image and deliberately left off the path. Note that SQS
still carries every message even so, because SNS has no receive API and a queue is the endpoint it
delivers into — what this shape drops is the `sqs` PROVIDER and the request/response bus it carried,
not SQS itself. **No Kinesis stream is created**, which is the
part that shows on the bill: a stream is charged per hour whether or not a record is written.

**The drivers are ATTACHED at deployment, never built in.** No service image carries an AWS byte. An
initContainer copies them from a carrier image into an emptyDir the service reads through
`-Dloader.path`. The images that run here are the images every other target runs.

**Prerequisites** (beyond section 2): an AWS account; the **AWS CLI** configured (`aws configure`);
`eksctl`; Docker `buildx`; and a CNAME from `aws-esquire.mir0n.pro` to the load balancer the ingress
controller creates — which does not exist until the cluster is up, so the bring-up stops and prints it.

**Deploy flow**, from `services/k8s-aws-compact/`:

```
aws-cluster-up.bat            ONE-TIME per cluster: eksctl + gp3 StorageClass + the bus IAM policy
                              + ingress-nginx + cert-manager; prints the load balancer, then STOPS
                              <-- point aws-esquire.mir0n.pro at it, and wait for it to resolve
aws-release.bat <tag>         put the deployment on a RELEASED tag — the normal update
aws-public-origin.ps1         register the public origin on the esq-angular KeyCloak client
aws-e2e-public.bat            the Playwright suite over the public address, no port-forwarding
aws-down.bat                  tear it ALL down — see the warning below
1st.bat                       switch kubectl to this cluster and prove it (local, not committed)
```

`aws-release.bat` is one command with one argument. It checks the kubectl context and the four deploy
inputs, verifies that CI published `esquire.mesnie`, `esquire.gateward`, `esquire.pacman` and
`esquire.backend` at that tag **with an arm64 image** (the node group is Graviton), builds and pushes
the driver carrier, and runs `aws-up.bat` for the whole stack. Nothing is pushed or deployed if a
check fails.

**Two arms, and confusing them is expensive.** The carrier is the only image built here at a release,
because no pipeline builds it — the drivers belong to no service image, which is the property the
AWS design rests on. Everything else comes from CI.

| | builds | for |
|---|---|---|
| `aws-release.bat <tag>` | the driver carrier only | a released tag |
| `aws-images-push.bat <tag>` | the three services + the carrier, arm64, from the working tree | a lab tag, for work on the services before there is a release to deploy |

`aws-images-push.bat` **refuses a release tag**: pushing local arm64-only images over CI's multi-arch
manifests would replace the released artifact on every target, not only this one. It reads
`esquire.backend` to tell the two apart, which is exact — that image is built from the `explorer`
repo and nothing here can produce it.

**Four inputs, and each fails rather than defaulting**: `mir0n_pwd` (the Postgres and KeyCloak admin
password), `kcmaster_admin_secret`, `bff_kc_secret`, `bff_session_secret`. `aws-up.bat` names where
each is read from. It also takes two tags — `image_tag` for the three service images built from
this repo, and `backend_tag` for the BFF + SPA image built from the `explorer` repo. On a release they
are the same value and `aws-release.bat` passes both; on a lab tag they differ, because a lab tag has
no BFF image behind it. Neither is pinned in a values file: a pin is a value that goes stale silently,
and one did — the AWS demo served the previous sprint's landing pages for a day, on a release where
every other target had the new ones.

**Why the bring-up stops for DNS.** cert-manager solves the HTTP-01 challenge by answering a real
request to the public name, so nothing can be issued until the record resolves. Deploying before then
produces a stack that is up and unreachable, which reads as broken.

**Safety.** `aws-down.bat` takes the cluster down and, with it, the load balancer — so the DNS record
points at nothing until the next bring-up prints a new one and it is re-pointed. That is the cost of
the cycle, and it is why the deployment is left up while there is something to show rather than being
raised and dropped per session. It releases the load balancer BEFORE deleting the cluster (the LB belongs to the ingress-nginx controller
service, not to the Ingress objects, and left up it stalls the VPC delete), and it deletes the SNS topic
and SQS queues, which the drivers created on first use and which live OUTSIDE the cluster.

**Observability is OFF here and there is nothing to turn it on.** This folder deploys no Prometheus,
Grafana, Loki, Tempo, collector or exporter. Observability on AWS is `services/k8s-aws/`, which owns
both arms — the shipped stack (`aws-o11y-on.bat`) and the AWS-native one (`aws-o11y-cw-on.bat`,
CloudWatch + X-Ray). See `Esquire.ObservabilityStack.md`.

---

## 8. Observability (opt-in, on demand)

Logs, traces, and metrics are OFF in the everyday stack. A pair of scripts per target turns the
whole single pane on and off — logs (Loki + Alloy), traces (Tempo + OTel Collector), metrics
(Prometheus), all viewed in Grafana. Turning it on both deploys the viewing stack AND recreates the
app services with observability enabled; turning it off tears the viewing stack down again.

- **docker** (from `services/compose/`): `o11y-on.bat` / `o11y-off.bat`; `o11y-log-on.bat` /
  `o11y-log-off.bat` for logs only; `o11y-verify.bat`, `o11y-test.bat`. Grafana at
  `http://localhost:3009` (admin/admin) — note `:3000` is the BFF, not Grafana.
- **local k8s** (from `services/k8s/`, run AFTER `k8s-up.bat`): `o11y-on.bat` / `o11y-full-on.bat`
  / `o11y-off.bat` (and `o11y-log-on.bat` / `o11y-log-off.bat`); `o11y-forward.bat` /
  `o11y-forward-stop.bat` to reach the pane; `o11y-verify.bat`, `o11y-test.bat`. Grafana at
  `http://grafana.localhost` (admin/admin).
- **cloud (OKE)** (from `pacman/k8s-oci-compact/`, kube-context on OKE): `oke-o11y-on.bat` /
  `oke-o11y-off.bat`; reach Grafana via `oke-grafana-forward.bat`; `oke-o11y-verify.bat`,
  `oke-o11y-test.bat`. Here it is **strictly transient** — the Always-Free tier has no room to host
  it always-on, so the pattern is enable &rarr; verify &rarr; take it back down (section 7).
  `oke-config-parity.bat` diffs the local-k8s and OKE ConfigMaps to catch a setting missed on OKE.

**On demand by design.** The viewing stack is not left running: the everyday stack — and the
resource-limited dev / demo environments — is not burdened when nobody is looking. Enable it at any
point on any target, verify, then turn it back off. On OKE this is not just polite but required —
the free tier cannot carry the observability stack and the app fleet at the same time.

In Grafana: Explore → Loki → `{job="esq-docker"}` (or `esq-k8s`) `| json | correlationId = "<traceId>"`,
and Tempo → search that same `correlationId` as the trace id — logs and traces meet on one id.

---

## 9. Tests

- **Unit + integration** — `mvn test` (module-scoped: `mvn -q -pl <svc> -am test`). The
  integration tests (`*IntegrationTest`, Testcontainers + `@SpringBootTest`) need **Docker running**
  (they start real Postgres/KeyCloak/broker containers) but run the app code in-JVM.
  Coverage report (JaCoCo, unit + in-JVM ITs combined): `target/site/jacoco/index.html` per module.
- **End-to-end** (Playwright) — in `explorer/e2e-test/`:
  - `e2e-test.bat` — against the docker sandbox (`http://localhost:4200`).
  - `e2e-k8s.bat` — against local k8s (`http://esquire.localhost`).
  - Credentials in `e2e-test/.env` (default `mainadmin` / `q`). The mutating specs build and tear
    down their own working data under the seeded Test House (they do not touch the shared seed tree).
- **Load / stress** (Gatling) -- the `hauberk` module and its `hauberk.cmd` launcher; see
  [Esquire.Haubergeon.md](Esquire.Haubergeon.md).

---

## 10. Generated API docs

From `services/`:

```
make-javadoc.bat                    # API reference for the reusable library modules
```

Output is published OUTSIDE `target`, under `doc/java-doc/<module>/` — a browsable reference for
extenders (common, audit). Armoury and Herald publish their own.

---

## 11. Gotchas worth memorizing

- **Rebuild from scratch** beats firefighting a half-broken local stack (down + wipe data + up).
- **Seed/realm changes apply only on a fresh init** — the DB seed runs on an empty data dir; KC
  `--import-realm` is skipped if the realm exists. Wipe the data dir to re-apply.
- **kubectl context** — check it before every k8s command.
- **`:latest` digest trap** — Docker Desktop can hold a stale `:latest`; rebuild pulls the new
  digest. The same applies to infra images.
