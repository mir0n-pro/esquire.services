<table style="width: 100%; table-layout: fixed;">
  <tr>
    <td style="width: 12%"><img src="../favicon.ico" alt="Esquire logo" align="right" valign="middle" width="64"></td>
    <td style="width: 88%;">
       <h1>Esquire Application Frameworks(tm) 2.0</h1>
    </td>
  </tr>
</table>

# Esquire Services -- GitHub Actions (CI/CD)

The CI/CD pipeline: what runs, where, and why. Three phases are live -- **CI** (build + test on every
push), **local deploy** (an intermediate `pending-**` commit brings the full stack up on both local
targets), and **OKE deploy** (a sprint PR merged into `develop2` releases to the cloud). A stable-release
flow on `main` is the only piece still reserved.

This file describes the 2.0 line, which lives on `develop2`. The 1.2 line keeps its own copy of the
workflows on `develop`.

**The AWS (EKS) deployment runs the same CI/CD chain** -- build, publish, deploy, validate -- driven by
the scripts in `services/k8s-aws-compact/` instead of a workflow. What is manual there is the TRIGGER,
not the process: AWS is not a permanent deployment target, so a person starts the chain at sprint
finalization rather than a merge event. Section 4.3a.

All Esquire repositories are **public**, so GitHub-hosted runner minutes are free and unlimited.
The only target that needs special handling is the local cluster (see the core rule below).

---

## 1. The development loop this pipeline serves

The day-to-day loop (unchanged -- GitHub Actions only automates the deploy edges of it):

1. **Develop on Docker** (compose) -- fast inner loop.
2. **Reach a minor milestone** -> an **intermediate commit** on the sprint branch (`pending-vX.Y.Z`)
   with what was developed.
3. **Prepare a release** -> test everything in **local k8s**; collect the sprint's changes; improve
   documentation (README, version / release notes, landing page, etc.).
4. **PR + merge** the sprint branch into `develop2`.
5. **Deploy to OKE** and validate that everything is correct and in place.
6. **Fix the sprint release**, then plan the next sprint.

What we want GitHub Actions to do:

- **Every intermediate commit on the `pending-**` branch -> deploy to local k8s.**
- **PR merge into `develop2` -> deploy everything to OKE.**

---

## 2. Core rule: a job can only deploy to a cluster its runner can reach

This single constraint drives the whole design.

- **Local k8s runs on the dev machine**, behind a home network with no inbound access. GitHub's
  cloud-hosted runners cannot reach it. -> the local-deploy job **must run on a self-hosted runner
  installed on the dev box** (the same machine that has Docker + the local cluster and does the
  deploy by hand today). The push simply triggers it.
- **OKE is cloud-reachable** (public API endpoint). -> its deploy job can run on a **GitHub-hosted
  runner** (with OCI credentials) *or* on a **self-hosted runner inside OKE** (in-cluster
  `helm upgrade`, no credentials to export).

---

## 3. Branch model and trigger map

- `pending-vX.Y.Z` -- active sprint; intermediate commits land here.
- `develop2` -- integration for the 2.0 line; the sprint PR merges here. Stable enough for OKE.
- `develop` -- the 1.2 line. It carries its own copy of the workflows, and a 2.0 sprint never merges into it.
- `main` -- reserved for a stable release. **Nothing is wired to it yet.**

| Trigger | Runner | Job |
|---|---|---|
| PR opened / push (any branch) | GitHub-hosted | **CI** -- `mvn -B verify` (unit tests + Testcontainers IT) |
| push to `pending-**` (intermediate commit) | **self-hosted, on the dev box** | build the full stack -> bring it up on **docker-compose AND local k8s** |
| `pending-*` PR **merged** into `develop2` | GitHub-hosted (OCI creds) | build -> **GHCR push** -> `helm upgrade` (OKE) -> validate (e2e + load) |
| `main` | -- | reserved; no stable-release / tag flow yet |

Net effect: intermediate commit -> local k8s and docker-compose; sprint PR merge into `develop2` -> OKE;
`main` untouched.

---

## 4. The workflows

### 4.1 CI (GitHub-hosted) -- `ci.yml`
- **On:** `pull_request` + `push` (all branches). One in-flight run per ref; a newer push cancels the older.
- **Steps** (logic in `.github/scripts/ci.sh`): checkout `services2` and `pacman` as siblings -> `setup-java` (**24**, Temurin) with Maven
  cache -> a Maven settings file for Armoury and Herald (`GHCR_TOKEN`) -> build the `esquire-activemq:6.1.4` image first -> `mvn -B -ntp clean verify` over the reactor.
- **Why activemq first:** auKeep's `RodBusIntegrationTest` is `@Testcontainers(disabledWithoutDocker=true)`
  -- on CI (Docker present) it RUNS, starting an `esquire-activemq:6.1.4` container. That image is local
  (built from `activemq/`), so it must exist before the reactor reaches auKeep's test phase or the test
  FAILS on a missing image. (Postgres is pulled by Testcontainers.)
- **One secret, no runner, no deploy** -- `GHCR_TOKEN` only reads the Armoury and Herald jars, and a broken
  reactor never reaches a deploy.

### 4.1a Which deployment shape a deploy job brings up

Esquire ships two shapes, and the deploy scripts **do not choose one** -- they deploy the shape the machine
is already running, so a dev box left on compact keeps being proven on compact.

- `deploy-compose.cmd` reads the running containers: a compose project `esq-compact` present means compact,
  otherwise classic.
- `deploy-local.cmd` reads the installed helm releases: `esquire-mesnie` present means compact,
  `esquire-enyman` means classic.

Nothing running falls back to **classic**, the default shape -- and classic also wins if both are somehow
installed. Guessing between two half-installed shapes is how a cluster ends up in a mixed state; one
deterministic answer is worth more than a clever one.

The job then **removes the other shape** before bringing its own up. This is not tidiness: both shapes share
one bus and one database, so leaving Mesnie and enyMan/keySmith/kcMaster subscribed to the entity broadcast
at the same time gives two sets of consumers for one event, with nothing failing to announce it. On compose
the other stack must go for a simpler reason as well -- both bind the same host ports.

### 4.2 Local deploy (self-hosted, dev box) -- `deploy-local.yml`
- **On:** `push` to `pending-**` **only** (never `pull_request` -- see security note).
- **Runner:** `runs-on: [self-hosted, windows]` -- a runner registered on the Windows dev box (the
  `.bat` + Docker Desktop + local kube context force Windows; a cloud/Linux runner cannot reach Docker
  Desktop's image daemon). Matches the built-in `self-hosted` + `windows` labels -- with a single
  runner no custom label is needed (add one only when more than one self-hosted runner exists).
  Installed with its **own isolated work folder** -- never the dev tree or the git mirror (see 9a).
- **Scope:** **the full stack, brought up from scratch on BOTH local targets** -- docker-compose AND
  Docker Desktop k8s. A green run proves both environments come up on the pending code. Full stack =
  the 6 Java services + the explorer backend/BFF (plus the explorer frontend container on
  docker-compose).
- **Five checkouts, as siblings** in the runner workspace so the builds can reach each other
  (`<ws>\services2` + `<ws>\explorer2` + `<ws>\db.seed` + `<ws>\services` + `<ws>\pacman`). The 2.0 folder names are the
  ones the 2.0 scripts and compose files reach (`..\..\explorer2`):
  - **services2** -- this repository, at the triggering commit.
  - **explorer2** (backend/BFF image + the e2e suite) -- the **same-named sprint branch when it exists**,
    else **`develop2`**, the explorer's 2.0 line.
  - **db.seed** (postgres-image build input) -- the sprint branch when it carries schema work, else
    `develop`: the 2.0 line uses the 1.2 database.
  - **services** -- the 1.2 line, `postgres/` only (a sparse checkout). The postgres image `COPY`s
    `services/postgres/initdb/init.sh` and `db.seed/postgres/*` from the workspace root.
  - **pacman** (the demonstration domain's library) -- the sprint branch when it exists, else `develop`. The
    services' `pom.xml` builds it as a module, so no package of it is published.

  Each ref is resolved with `git ls-remote` BEFORE its checkout, so every repository is checked out once,
  at a ref known to exist.
- **Armoury and Herald jars:** a step writes a Maven settings file to the job's temp folder (server ids
  `armoury` and `herald`, the `GHCR_TOKEN` secret as the password) and hands it to every `mvn` call
  through `MAVEN_ARGS`. The runner account's own `~/.m2/settings.xml` is not touched.
- **Steps:** the checkouts -> `services2\.github\scripts\deploy-local.cmd` (k8s: reuses
  `k8s-rebuild.bat all` = mvn package + docker build + stamp every image, then `k8s-up.bat` =
  `helm upgrade --install` infra + services + gateway + backend, wait for readiness) ->
  `services2\.github\scripts\deploy-compose.cmd` (docker-compose: reuses `compose\compose-rebuild.bat`)
  -> the explorer e2e suite against BOTH targets (`e2e-k8s.bat`, then `e2e-test.bat`). Both bring-ups
  run first, so a failing test gates the commit but never leaves one stack undeployed.
  The `.bat` scripts stay the single source of deploy logic; both k8s `.bat` guard on
  `kubectl context == docker-desktop`.
- **Serialization:** `concurrency: deploy-local`, `cancel-in-progress: false` -- never interrupt a
  helm/k8s rollout already in flight; queue the next.
- **One-time prerequisites on the dev box** (see section 10): Docker Desktop k8s, kubectl, helm,
  JDK 24 + Maven, PowerShell; MetalLB + ingress-nginx installed once (`addMetalLB.bat`,
  `addIngressNginx.bat`); the runner registered on the box (built-in `self-hosted` + `windows` labels).

### 4.2a Verify on the local targets -- e2e yes, load no
- The local scope runs the **e2e suite** on both targets (4.2). The OKE release chain runs the same suite
  against the public domain (4.3), with no spec skipped.
- **Load stays manual** on the local stack: `hauberk.cmd run smoke --config hauberk-k8s.properties` from
  `hauberk\`, and the other Simulations by hand.
- Automated load belongs to the **OKE release chain** (see 4.3).

### 4.3 OKE deploy (`develop2`) -- `deploy-oke.yml`
- **On:** a `pending-*` PR **merged** into `develop2` -- `pull_request` (`types: [closed]`,
  `branches: [develop2]`) gated by an `if:` on `merged == true` **and** head branch `pending-*`; plus
  `workflow_dispatch` for a manual re-deploy. Chosen over `push: develop2` so that a direct push or a
  close-without-merge never deploys.
- **Which copy of the file runs:** on a merged PR, GitHub reads the workflow from the **merge commit**. So
  the merge that changes this file already runs the changed file, and it deploys at once.
- **Run workflow** needs the file on the repository's default branch (`develop`). It is there, so the button
  is available; choose `develop2` (or a `pending-*` branch) and that branch's file runs.
- **Runner:** **GitHub-hosted with OCI credentials** (mirrors today's manual flow:
  `k8s-oci-compact/oke-login.bat` fetches the kubeconfig via the OCI CLI, then `helm upgrade` per
  `k8s-oci-compact/oke-up.bat`).
- **Steps (3 jobs):** **build-push** -- checkout `services2` (the merge commit) + `explorer2` (the sprint
  branch, else `develop2`) + db.seed (the sprint branch, else `develop`) + the 1.2 `services` (`postgres/`
  only) + `pacman` (the sprint branch, else `develop`) as siblings -> `setup-java` **24** -> the Maven settings for Armoury and Herald (as in 4.2) ->
  compute the image tag (Micro read from `release_notes.txt` + a UTC datetime stamp) ->
  `mvn -B package -DskipTests` (CI already ran full verify on the PR) -> multi-arch `buildx` (`linux/amd64,linux/arm64` -- the OKE nodes are Ampere A1.Flex /
  arm64) -> **push the 8 app images to GHCR** with a `GHCR_TOKEN` PAT (`write:packages`, the same
  `mir0n-pro` identity that created the packages via the manual push). **deploy** (behind the Environment
  gate) -- configure the OCI CLI from the Environment secrets -> fetch the OKE kubeconfig
  (`oci ce cluster create-kubeconfig`) -> `deploy-oke.sh` = `helm upgrade --install` each chart with the
  GHCR tag + the `k8s-oci-compact/values` overlay (audit option **(a)** DB triggers -- no auKeep on OKE).
  **validate** -- e2e + load (below).
- **Validate = the e2e + load chain** (the part deliberately kept OUT of the local scope, see 4.2a):
  after the rollout, run the explorer **e2e** (Playwright, `BASE_URL=https://esquire.mir0n.pro`) and the
  **hauberk load** (`hauberk-oke.properties`) against OKE as the release gate. Both target the public OKE
  domain, so this runs on the **GitHub-hosted** runner (install Node + Playwright; no hosts-file needed --
  a real domain). The e2e suite comes from `explorer2`; hauberk is built from `services2/hauberk`, with the
  same Maven settings. Load is `continue-on-error`, and the `smoke` Simulation it runs is a single call, so
  it proves the load step works, not the load.
- **Environment gate:** the `deploy` job pins the **`oke-production`** Environment with a required
  reviewer -- a manual approval before the deploy step, where automation bites hardest. The Environment
  holds the OCI api-key secrets (`OCI_CLI_USER` / `OCI_CLI_TENANCY` / `OCI_CLI_FINGERPRINT` /
  `OCI_CLI_KEY_CONTENT`), `MIR0N_PWD` (postgres + Keycloak admin), the app secrets
  (`BFF_KC_SECRET` / `BFF_SESSION_SECRET` / `KCMASTER_ADMIN_SECRET`), and the `OKE_CLUSTER_OCID` /
  `OKE_REGION` (default `ca-toronto-1`) variables; nothing can use them until the deploy is approved. The
  GHCR push runs in the ungated `build-push` job and authenticates with the `GHCR_TOKEN` PAT.

### 4.3a AWS (EKS) -- the same chain, run by scripts

**The CI/CD process is in place for AWS. What it does not have is a workflow to start it.** Every stage
the OKE chain runs, the AWS chain runs too, with the same guards and the same release gate; a person
starts it instead of a merge event.

| stage | OKE | AWS (EKS) |
|---|---|---|
| build + test | `ci.yml` | `ci.yml` -- the same reactor, nothing AWS-specific |
| publish images | `deploy-oke.yml` build-push -> GHCR, multi-arch | the SAME GHCR tags; `aws-release.bat` refuses a tag it cannot find, and builds only the AWS driver carrier |
| deploy | `deploy-oke.yml` deploy, Environment-gated | `aws-release.bat <tag>` -- checks the kubectl context, the deploy inputs and the published images before it touches anything |
| validate | `deploy-oke.yml` validate -- e2e + load | `aws-e2e-public.bat` -- the Playwright suite over the public address |
| bring-up / teardown | the cluster is permanent | `aws-cluster-up.bat` / `aws-down.bat` |

**Why the trigger is a person.** `aws-esquire.mir0n.pro` is not a permanent deployment target: it stands
for a time, and after that it is brought up on request. A workflow drives what is permanently live, and
a job that fails because its cluster does not exist teaches everyone to ignore a red run. So the step
lives in sprint finalization (`Esquire.DevProcess.md` section 8) instead: `aws-release.bat <tag>`, then
`aws-e2e-public.bat`.

The one image no workflow builds is the AWS driver carrier -- the drivers are attached at deployment and
belong to no service image, which is the property the AWS design rests on. `Esquire.DevSetup.md`
section 7.2 carries the full flow.

### 4.4 `main` -- reserved
- No workflow yet. A tag / release flow on `main` that publishes the stable images and a GitHub Release
  (from `release_notes.txt`) is reserved.

---

## 5. Self-hosted runner security on PUBLIC repos (must-follow)

A self-hosted runner on a public repo is a security footgun: anyone can open a PR, and if a
`pull_request` event runs on the self-hosted runner, that PR's code executes on the dev machine.

Rules:
- The **local-deploy workflow triggers only on `push` to our own branches, never on
  `pull_request`.** Fork PRs cannot push to our branches, so they can never reach the runner.
- Prefer an **ephemeral** runner (fresh per job) and/or run the job in a container.
- Keep the runner **online only while developing** (it's the dev box; that is the normal state).

---

## 6. Loading images into local k8s -- Docker Desktop (RESOLVED)

The local cluster is **Docker Desktop Kubernetes** (context `docker-desktop`; every `k8s/*.bat`
enforces it). Docker Desktop's kubelet shares the local docker daemon, so a `docker build` image is
**immediately usable -- no load step** (`kind load` / `minikube image load` are not needed).

The one wrinkle, already handled by `k8s/k8s-rebuild.bat`: a chart pinned to `image.tag=latest` with
`imagePullPolicy: IfNotPresent` makes the kubelet keep the **old** digest cached under `:latest`. The
fix is to tag each build with a fresh per-build stamp and deploy that tag:

```
docker build -t esquire.<svc>:latest ...
docker tag  esquire.<svc>:latest esquire.<svc>:<YYMM.DDHHmm>
helm upgrade --install ... --set image.tag=<YYMM.DDHHmm>   # imagePullPolicy: IfNotPresent
```

The local-deploy job reproduces exactly this (build -> timestamp-tag -> `helm upgrade --set
image.tag`); no registry, no pull.

OKE pulls from **GHCR** (`ghcr.io/<owner>/esquire.<svc>:<tag>`), so its charts use the GHCR image
repo + `imagePullPolicy: IfNotPresent`/`Always`. The charts must allow image repo + tag + pull policy
to be overridden per environment (values file or `--set`) -- local uses local refs, OKE uses GHCR
refs.

---

## 7. Secrets

- **GHCR push:** a `GHCR_TOKEN` PAT (`write:packages`) as a repository Actions secret -- the `mir0n-pro`
  identity that owns the existing packages.
- **OKE deploy:** the OCI api-key set in the `oke-production` Environment (`OCI_CLI_USER` /
  `OCI_CLI_TENANCY` / `OCI_CLI_FINGERPRINT` / `OCI_CLI_KEY_CONTENT` + the `OKE_CLUSTER_OCID` / `OKE_REGION`
  vars); the kubeconfig is fetched at run time via `oci ce cluster create-kubeconfig`, not stored. Plus
  `MIR0N_PWD` and the app secrets (`BFF_KC_SECRET` / `BFF_SESSION_SECRET` / `KCMASTER_ADMIN_SECRET`).
- **Maven (every build job):** the same `GHCR_TOKEN` reads the Armoury and Herald jars from GitHub
  Packages.
- **Local deploy:** two repository secrets, passed explicitly. `KCMASTER_ADMIN_SECRET` -- the k8s
  `k8s-up.bat` scripts refuse to run without it, and the e2e steps get it as `KC_ADMIN_SECRET`.
  `GHCR_TOKEN` -- for Maven. The other app secrets come from the BOX (see the prerequisites below);
  without them a first install brings the BFF up with no client secret and the browser login answers
  `unauthorized_client`.

---

## 8. Adoption status

The pipeline was adopted in phases; three are live, one reserved, and one target runs the chain
without a workflow:

1. **CI** (`ci.yml`) -- LIVE. Hosted, no runner, one secret used only to read the jars; the build stays green per
   commit.
2. **Local deploy** (`deploy-local.yml`) -- LIVE. Self-hosted runner on the dev box; `push` to
   `pending-**` only; brings the stack up on docker-compose AND local k8s.
3. **OKE deploy** (`deploy-oke.yml`) -- LIVE. Behind the manual-approval `oke-production` Environment.
4. **`main` release flow** -- RESERVED (section 4.4).
5. **AWS (EKS) deploy** -- LIVE as a process, not as a workflow. Build, publish, deploy and validate
   all run; the `k8s-aws-compact` scripts carry the stages a workflow would, and a person starts them
   because AWS is not a permanent deployment target (section 4.3a).

---

## 8a. Repository layout for the workflows

The workflow `.yml` files **must** live in `.github/workflows/` -- that is the only place GitHub
discovers workflows; it is not configurable. The actual logic, however, lives in a dedicated scripts
folder, and the workflow files are thin wrappers that call it. Everything below is committed to the
repo (CI/CD config is part of the curated source of truth) and runs on the runner's fresh checkout.

```
.github/
  workflows/          <- REQUIRED location; thin YAML (triggers + calls scripts)
    ci.yml
    deploy-local.yml
    deploy-oke.yml
  scripts/            <- the real logic ("special folder")
    ci.sh               (build activemq image + mvn verify)
    deploy-local.cmd    (local k8s: k8s-rebuild + k8s-up)
    deploy-compose.cmd  (docker-compose: compose-rebuild)
    oke-build-push.sh   (mvn + multi-arch buildx -> GHCR)
    deploy-oke.sh       (helm upgrade --install per chart, OKE values)
```

A workflow stays tiny -- triggers + a call into the scripts folder:

```yaml
# .github/workflows/deploy-local.yml
on: { push: { branches: ['pending-**'] } }
jobs:
  deploy-local:
    runs-on: [self-hosted, windows]
    steps:
      - uses: actions/checkout@v5
        with: { path: services2 }
      # ... checkout explorer2 + db.seed + the 1.2 postgres folder (sprint branch or fallback) ...
      - shell: cmd
        run: services2\.github\scripts\deploy-local.cmd
      - shell: cmd
        run: services2\.github\scripts\deploy-compose.cmd
```

Notes:
- This mirrors the existing split: `k8s/*.bat` / `k8s-oci-compact/*.bat` / `compose/*.bat` are the **manual**
  scripts; the `.github/scripts/*` entries are the **automated** wrappers that reuse those same `.bat`
  scripts (the single source of deploy logic).
- Keeping the logic in scripts (not inline YAML) makes the steps runnable / debuggable outside GHA
  and keeps the workflow files readable.

---

## 9a. Repository / workspace separation (HARD principle -- never mix)

The local git repository is kept **separate from development and from deployment**. Three distinct
spaces, never sharing a directory:

1. **Development working tree** -- `C:\MyProjects\esquire\services2`. Where code is written and run on
   Docker (the inner loop). It is **not** a git repo.
2. **Local git repository** -- `C:\mir0n-git\esquire2\esquire.services`, on `develop2`. The clean source
   of truth; commits are made here and pushed to GitHub. Kept apart from the dev tree on purpose.
3. **GitHub Actions workspace** -- the runner's own checkout from GitHub (`_work`). For hosted
   runners this is an ephemeral cloud workspace; for the **self-hosted (local) runner it is an
   isolated runner work folder on the dev box** (e.g. `C:\actions-runner\_work`), **NOT** the
   development tree and **NOT** the local git mirror.

Why this matters for GHA: every runner -- hosted or self-hosted -- builds and deploys from a **fresh
checkout of the GitHub remote**, so CI/CD can never read or write the development working tree or the
local git repository. The pipeline reinforces the separation instead of eroding it. Concretely:

- The self-hosted runner is installed with its own work folder, isolated from both other spaces.
- Deploy artifacts (images, helm releases) are produced from the runner's checkout, never from
  `C:\MyProjects\...` or `C:\mir0n-git\...`.
- Local `k8s/*.bat` / `k8s-oci-compact/*.bat` remain the **manual** path from the dev tree; the GHA jobs are
  a **parallel, separated** path from the remote. They do not share state.

**Deploy-time debugging vs commit.** Deployment is also a correction phase: while deploying we may
modify / correct / debug settings (config, env, helm values, `application.yml`, chart values) in the
**dev / deploy space**. Only files that are **confirmed** (validated as correct in the target) are
then committed to the git repository -- the repo stays a curated source of truth, never a dump of
deploy-time experiments. Implications for GHA:

- The deploy jobs run what is **committed** (the confirmed state on the remote), not whatever is
  being debugged locally.
- Ad-hoc deploy fixes are made and tried in the working / deploy space first; once confirmed, they are
  promoted by hand into `C:\mir0n-git\...` and committed. The pipeline never auto-commits deploy
  tweaks back to git.
- This is the same discipline as the documentation rule: edits live in the working tree; git
  receives only the confirmed, commit-ready state, promoted by hand.

---

## 9. Decisions (RESOLVED from current usage)

1. **Local k8s flavor = Docker Desktop Kubernetes** (context `docker-desktop`). Image-load step =
   none; use the per-build timestamp tag from section 6.
2. **OKE deploy runner = GitHub-hosted with OCI credentials** -- mirrors the current
   `oke-login` + `helm upgrade` flow; images from GHCR. (A self-hosted runner on OKE stays a future
   option if we want to stop exporting OCI creds.)

Both were read off what the project does today (`k8s/*.bat` -> docker-desktop; `k8s-oci-compact/*.bat` ->
GHCR + OCI CLI + helm), so the workflows match the existing manual steps rather than introducing a
new toolchain.

---

## 10. Self-hosted runner setup (one-time, Windows dev box)

`deploy-local.yml` needs a self-hosted runner on the Windows dev box. One-time:

**Prerequisites on the box** (the runner shells out to these):
- Docker Desktop with **Kubernetes enabled**; `kubectl config current-context` == `docker-desktop`.
- `kubectl`, `helm`, **JDK 24**, **Maven**, PowerShell (built in).
- MetalLB + ingress-nginx installed once: `k8s\addMetalLB.bat`, `k8s\addIngressNginx.bat`
  (they survive `k8s-down`; `k8s-up.bat` only warns if missing).
- **Git for Windows**, with `C:\Program Files\Git\bin` on the PATH ahead of
  `C:\Windows\System32`. The `shell: bash` steps resolve `bash` from the PATH, and with WSL
  installed the `bash.exe` in System32 wins. WSL's bash cannot take the Windows path of the temp script the
  runner writes -- it eats the backslashes and the job dies on its first shell step.
- **The app secrets set on the box** (`setx`): `KCMASTER_ADMIN_SECRET`, `BFF_KC_SECRET`,
  `BFF_SESSION_SECRET`. `k8s-up.bat` passes each to helm only when it is set, so a deploy without one keeps
  the value the release already holds -- but a FIRST install then has none. The two client secrets live on
  their clients in the realm (`esq-kcMaster`, `esq-angular`); the session secret is any random string, it only
  signs the BFF's cookie.
- A runner started from a shell predating any of these carries the OLD environment: restart it after
  setting them.

**Register the runner** (GitHub -> the `esquire.services` repo -> Settings -> Actions -> Runners ->
New self-hosted runner -> Windows x64). Install it **outside** the dev tree and the git mirror, e.g.:

```
C:\actions-runner>  config.cmd --url https://github.com/mir0n-pro/esquire.services ^
                               --token <TOKEN-FROM-THE-PAGE>
```

`self-hosted` + `windows` (+ `X64`) labels are added automatically, and that is all the workflow
matches (`runs-on: [self-hosted, windows]`) -- with a single runner no custom label is needed. Its
`_work` folder is the isolated GHA workspace from 9a -- never the dev tree or the git mirror. (Add a
custom `--labels` only once there is more than one self-hosted runner to target between.)

**Run it** -- on demand while developing (`run.cmd`) or install as a service
(`svc.cmd install` + `svc.cmd start`) so a `pending-**` push always finds it online.

**Security (public repo):** the runner only ever runs `deploy-local.yml`, which triggers on
`push` to `pending-**` -- never `pull_request` -- so a fork PR can never execute on the box (see 5).

**Cross-repo branch note:** explorer and db.seed are fetched fresh into the runner workspace at the
**same branch name as the triggering services branch** (for example `pending-v2.0.0`; the spelling
without the `v` is tried too) WHEN such a branch exists there -- so a sprint touching more than one repo
deploys in lockstep. When it does not, the checkout **falls back** rather than hard-failing: to `develop2`
for the explorer, to `develop` for db.seed. So the deployed backend / schema is the committed
*pending-branch* state when the sprint has one, else the fallback -- never the dev box's local working copy.
