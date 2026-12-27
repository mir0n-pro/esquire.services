<table style="width: 100%; table-layout: fixed;">
  <tr>
    <td style="width: 12%"><img src="../favicon.ico" alt="Esquire logo" align="right" valign="middle" width="64"></td>
    <td style="width: 88%;">
       <h1>Esquire Application Frameworks(tm) 2.0</h1>
    </td>
  </tr>
</table>

# Esquire Services: GitHub Actions (CI/CD)

What runs on GitHub, in which repository, and why. This file describes the 2.0 line. The 1.2 line keeps its own copy of
the workflows on the branch `develop` of esquire.services.

---

## 1. The whole chain

Esquire is a framework, and a system is the framework with a domain on it. The pipeline follows the same line. The
framework is built, tested, and published. The domain takes what is published, and deploys the whole system.

```
esquire.db.seed --+
                  v
esquire.services ----> CI ----> tag v2.* ----> Publish ----> images on GHCR, jars on GitHub Packages
                                                                          |
                                                                          v
esquire.explorer ----> CI ------------------------------------> esquire.pacman
                                                                  |-- CI
                                                                  |-- Deploy local  (push to pending-**)
                                                                  |-- Deploy OKE    (pending-* merged into develop)
```

| Repository | Workflow | Starts on | Runs on | Does |
|---|---|---|---|---|
| esquire.services | CI | every push and pull request | GitHub-hosted | builds and tests all modules |
| esquire.services | Publish | a pushed `v2.*` tag, or by hand | GitHub-hosted | puts the images on GHCR and the jars on GitHub Packages |
| esquire.explorer | CI | every push and pull request | GitHub-hosted | builds and tests the frontend and the backend |
| esquire.pacman | CI | every push and pull request | GitHub-hosted | builds and tests the domain |
| esquire.pacman | Deploy local | a push to `pending-**` | self-hosted, the developer's machine | brings the system up on local Kubernetes and on docker, runs e2e on both |
| esquire.pacman | Deploy OKE | a `pending-*` pull request merged into `develop`, or by hand | GitHub-hosted | builds and pushes the images, deploys to OKE after an approval, runs e2e on the public site |

esquire.services deploys nothing. It runs with a mock domain, and a person starts it on a local machine with the scripts
of the repository. esquire.pacman is the demonstration domain, and the example for the pipeline of another domain.

The cost of the split is an order. A change in the framework reaches a deployment only after it is published.

All repositories are public, so the minutes of the GitHub-hosted runners are free.

---

## 2. The rule behind the design

**A job can deploy only to a cluster that its runner can reach.**

- **Local Kubernetes** runs on the developer's machine, behind a home network. The runners of GitHub cannot reach it.
  So Deploy local runs on a self-hosted runner on that machine.
- **OKE** has a public API address. So Deploy OKE runs on a GitHub-hosted runner, with the credentials of Oracle Cloud.

---

## 3. Branches and tags

| Repository | 2.0 line | A sprint |
|---|---|---|
| esquire.services, esquire.explorer | `develop2` | `pending-vX.Y.Z`, merged into `develop2` |
| esquire.db.seed | `develop2` | directly on `develop2` |
| esquire.pacman | `develop`; it has the 2.0 line only | `pending-vX.Y.Z`, merged into `develop` |

A workflow that needs another repository looks for the branch with the same name as its own. If there is none, it takes
the 2.0 line of that repository. So a sprint that touches several repositories is built from the sprint branch of each.

GitHub shows the button "Run workflow" only for a workflow file on the default branch of the repository. The default
branch of esquire.services is `develop`, the 1.2 line, and that of esquire.pacman is `develop` too, its 2.0 line. So the
button is there for Deploy OKE. For Publish the tag is the way, or the scripts of section 4.2.

---

## 4. esquire.services

### 4.1 CI: `ci.yml`

- **Steps** (`.github/scripts/ci.sh`): Java 24 (Corretto), the Maven settings for Armoury and Herald, the image
  `esquire-activemq:6.1.4`, then `mvn clean verify` over all modules.
- **Why the broker image comes first:** the integration test of auKeep starts a container from it. The image is built
  from the folder `activemq`, so it must be there before the test.
- A newer push stops the older run of the same branch.

### 4.2 Publish: `publish.yml`

A pushed tag `v2.*` starts it. It has three jobs:

1. **version**: the tag, `<revision>` in `pom.xml`, and the top entry of `doc/release_notes.txt` must name one version.
   If they do not, nothing is published.
2. **jars**: the parent pom and `esquire-common` go to GitHub Packages. GitHub refuses a version that is there already, so
   `jar-remove.ps1` removes it first. The tests run before the removal.
3. **images**: the eight `esquire.<service>-mock` images, `esquire-postgres`, `esquire-activemq`, and `esquire-keycloak`
   go to GHCR, for amd64 and arm64. Each gets two tags: the version (`v2.0.6`), and the stamp of the top entry of the
   release notes. The postgres image carries the database seed, so this job checks out esquire.db.seed too.

During a sprint a person does the same from a developer's machine: `jar-publish.bat` and `ghcr-publish.bat <image>`.

A version tag on an image can be replaced. The stamp tells which publish it was.

---

## 5. esquire.explorer

**CI** (`ci.yml`) has two jobs: the Angular frontend is built and tested, and the backend is checked, built, and tested.
Nothing is published. The backend image, which carries the frontend, is built by the deployment of the domain.

---

## 6. esquire.pacman

pacman's `pom.xml` names the version of Esquire it is built on, `esquire.version`. All three workflows take the framework
at that version. None of them reads the source of esquire.services.

### 6.1 CI: `ci.yml`

`mvn clean verify` over pacman's modules. `esquire-common`, Armoury, and Herald come from GitHub Packages.

The workflow keeps the Maven files in a cache of GitHub. A version of `esquire-common` that is published again during a
sprint is not taken from GitHub Packages while the older one is in the cache. The cache has to be deleted then.

### 6.2 Deploy local: `deploy-local.yml`

- **Checkouts:** pacman and explorer, as sibling folders (`pacman`, `explorer2`).
- **Images from GHCR** (`pull-base-images.cmd`): the `-mock` images, postgres, activemq, and keycloak at
  `esquire.version`. Each gets the local name that the scripts look for.
- **Kubernetes** (`deploy-local.cmd`): builds pacman's images, stamps them, and runs the scripts of the Kubernetes folder.
  It stops when the kubectl context is not `docker-desktop`.
- **Docker** (`deploy-compose.cmd`): the same with the compose folder.
- **e2e** on both. The two deployments come first, so a failed test never leaves one of them undone.
- A second push waits for the first. A deployment is never stopped halfway.

**Which shape it brings up.** Esquire runs in a classic and in a compact shape. The scripts take the shape that the machine
runs now: `deploy-local.cmd` reads the Helm releases, and `deploy-compose.cmd` reads the running containers. If there is
nothing, or both, they take classic. Then they remove the other shape. Both shapes use one bus and one database, so two at
a time would answer the same event twice, and no error would show it.

Load tests are not part of this workflow. They are run by hand from the folder `hauberk`.

### 6.3 Deploy OKE: `deploy-oke.yml`

It starts when a `pending-*` pull request is **merged** into `develop`. A direct push, or a pull request closed without a
merge, starts nothing. On a merge GitHub reads the workflow from the merge commit, so a merge that changes this file runs
the changed file at once.

1. **build-push** (`oke-build-push.sh`): first it checks that the images of `esquire.version` are on GHCR. Then it builds
   six images for amd64 and arm64, and pushes them with the stamp of the run:
   - mesnie and gateward: the published `-mock` image with the library of the domain on top (`pacMan.lib/Dockerfile.domain`);
   - pacman, paacman, and blinky-postern: the services of the domain;
   - backend: the browser's backend with the frontend, from explorer.
2. **deploy** (`deploy-oke.sh`): waits for the approval of a reviewer. Then one `helm upgrade --install` for each chart, with
   the values of `k8s-oci-compact/values`. OKE runs the compact shape without auKeep: triggers in the database write the
   audit, when they are installed.
3. **validate**: the e2e suite of explorer against `https://esquire.mir0n.pro`, then the `smoke` simulation of the hauberk.
   The hauberk step does not fail the run, and it is a single call. It proves that the load step works, not the load.

**The infrastructure stays as it is.** postgres, activemq, keycloak, and redis are installed when they are missing, and not
touched otherwise. A restart of the broker takes the bus away from every service, and the deployment would wait for services
that are not ready. The input `deploy_infra` of a run by hand rolls them, at the images of `esquire.version`. A database that
is in use is not seeded again by a new postgres image. It is moved forward by the patches of esquire.db.seed.

### 6.4 The order of a release

1. esquire.db.seed: push to `develop2`. The postgres image is built from it.
2. esquire.services: merge into `develop2`, then push the tag. Publish puts the images and the jars on GitHub.
3. esquire.explorer: merge into `develop2`.
4. esquire.pacman: merge the pull request into `develop`, or start Deploy OKE by hand after a direct push. It builds on what the steps before it left, and waits for the approval.

A repository with no change in the sprint is left out.

---

## 7. AWS (EKS)

No workflow deploys to AWS. The scripts that did it, for v1.2, are in the folders of the tag `v2.0.5` of esquire.services.
The deployment on AWS is to be renewed on the 2.0 line, for the domain in esquire.pacman.

---

## 8. Secrets

| Where | Name | What for |
|---|---|---|
| esquire.services, esquire.pacman | `GHCR_TOKEN` | a classic token of the owner of the packages: `write:packages` and `delete:packages`. Maven reads the jars with it, the images are pushed with it |
| esquire.pacman | `KCMASTER_ADMIN_SECRET` | the secret of the Keycloak client `esq-kcMaster`; the deployments and the e2e tests need it. There is no default on purpose |
| esquire.pacman, Environment `oke-production` | `OCI_CLI_USER`, `OCI_CLI_TENANCY`, `OCI_CLI_FINGERPRINT`, `OCI_CLI_KEY_CONTENT` | the API key of Oracle Cloud |
| esquire.pacman, Environment `oke-production` | `MIR0N_PWD` | the password of postgres and of the Keycloak administrator |
| esquire.pacman, Environment `oke-production` | `BFF_KC_SECRET`, `BFF_SESSION_SECRET` | optional; without them the published values of the demonstration are used |

The Environment has two variables too: `OKE_CLUSTER_OCID`, and `OKE_REGION`, which is `ca-toronto-1` when it is not set.

`KCMASTER_ADMIN_SECRET` is a secret of the repository, not of the Environment. The job validate runs outside the Environment
and would get an empty value.

An Environment secret can be read only by a job that a reviewer has approved. The kubeconfig is not stored: the job asks
Oracle Cloud for it each time.

---

## 9. A self-hosted runner and a public repository

Anyone can open a pull request in a public repository. If a workflow ran pull requests on the self-hosted runner, that code
would run on the developer's machine. So:

- Deploy local starts only on a push to the branches of the repository, never on a pull request. A fork cannot push there.
- The runner is online only while it is needed.

---

## 10. Images and tags

**Local Kubernetes** is the one of Docker Desktop. It uses the images of the local docker, so nothing has to be loaded or
pulled. Each build gets a new stamp as its tag. With the same tag Kubernetes would keep the older image.

**OKE** takes the images from GHCR. The values of `k8s-oci-compact` name the registry, and the deployment passes the tag.

The stamp has the form `vMajor.Minor.Micro-YYMM.DDHH`. The version comes from the top entry of the release notes.

---

## 11. Where the files are

GitHub reads workflows only from `.github/workflows`. They are short: the triggers, the checkouts, and a call of a script.
The work is in `.github/scripts`, and those scripts call the same `.bat` files that a person uses. So there is one copy of
the deployment logic, and each step can be run without GitHub.

```
esquire.services/.github/
  workflows/  ci.yml, publish.yml
  scripts/    ci.sh, publish-images.sh

esquire.explorer/.github/
  workflows/  ci.yml
  scripts/    ci-frontend.sh, ci-backend.sh

esquire.pacman/.github/
  workflows/  ci.yml, deploy-local.yml, deploy-oke.yml
  scripts/    ci.sh, pull-base-images.cmd, deploy-local.cmd, deploy-compose.cmd, oke-build-push.sh, deploy-oke.sh
```

**Three places that are never mixed:**

1. **The development folder**, where code is written and run. It is not a git repository.
2. **The local git repository.** Only confirmed changes are copied there, by hand, and committed.
3. **The folder of the runner**, a fresh checkout from GitHub.

A workflow builds what is committed, never the state of the development folder. No workflow writes to git.

---

## 12. The self-hosted runner: setup

One time, on the Windows machine of the developer.

**What the machine needs:**

- Docker Desktop with Kubernetes on, and the kubectl context `docker-desktop`;
- `kubectl`, `helm`, Java 24, Maven, and Node.js 22;
- MetalLB and ingress-nginx in the cluster: `k8s\addMetalLB.bat` and `k8s\addIngressNginx.bat`;
- Git for Windows, with `C:\Program Files\Git\bin` on the PATH before `C:\Windows\System32`. With WSL installed there is a
  second `bash.exe` in System32, and it cannot read the Windows paths that the runner gives it;
- the secrets of the application in the environment of the machine: `KCMASTER_ADMIN_SECRET`, `BFF_KC_SECRET`, and
  `BFF_SESSION_SECRET`. Without the second one a first installation has no login in the browser.

**Register it** in esquire.pacman: Settings, Actions, Runners, New self-hosted runner, Windows x64. A runner of a personal
account serves one repository. Install it outside the development folder and the git repositories, for example:

```
C:\actions-runner>  config.cmd --url https://github.com/mir0n-pro/esquire.pacman --token <the token from the page>
```

The labels `self-hosted` and `windows` are given automatically, and the workflow asks for these two.

**Run it** with `run.cmd`, or install it as a service. A runner keeps the environment it was started with, so start it again
after a change of a variable.

**When random e2e tests fail because pages do not load:** `localhost` goes through a relay of WSL, and it can stop answering
after a long time. `127.0.0.1` still works then. Quit Docker Desktop, run `wsl --shutdown`, and start Docker Desktop again.
