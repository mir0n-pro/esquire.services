<table style="width: 100%; table-layout: fixed;">
  <tr>
    <td style="width: 12%"><img src="../favicon.ico" alt="Esquire logo" align="right" valign="middle" width="64"></td>
    <td style="width: 88%;">
       <h1>Esquire Application Frameworks(tm) 2.0</h1>
    </td>
  </tr>
</table>

# Esquire -- Continuing Development backlog

> The **active-development horizon is complete.** The framework built out the full stack and now moves into
> **support / continuous-development mode**: it runs, it is maintained, and it grows by sprints defined against a
> target -- but no longer as a **single sequential line**. Where the build-out advanced one sprint at a time,
> continuous development can run **several sprints in parallel**, each against its own target. This file is where the
> candidate targets are tracked.
>
> Framework-wide future-work items -- things that are ACCEPTABLE as-is today and are tracked here to be improved in a
> later cycle.

**Related backlogs (kept separate, on purpose):**
- **The Messaging Bus keeps its own continuing-dev list** -- [Herald.MessagingBus.ContinuingDev.md](https://github.com/mir0n-pro/herald/blob/main/doc/Herald.MessagingBus.ContinuingDev.md)
  (the alive protocol, the full resilience-pattern set, the FIX-like async protocol, replay/seek, and more). The bus
  is a product of its own, **Herald**, and its backlog lives in Herald's repository, next to the code it is about.

This file collects the **framework-wide** forward work: the "improve what already works" items and the
**new-feature directions**. It is a running collection.

---

## Identity / onboarding

### CD-1 -- Harden Keycloak user onboarding (replace the shared `"changeit"` temporary password)

**Today:** `kcMaster` creates every interactive Keycloak user with the same literal temporary password
(`"changeit"`), `enabled=true`, and `UPDATE_PASSWORD` forced on first login
(`KcRequestHandler.handleCreate` -> `KcIdentityService.createUser`). It works -- the owner is forced to change the
password on first login -- and it is acceptable for now, not a big issue.

**Why improve it later:** the shared, well-known constant leaves a pre-first-login takeover window if an adopter
ships it as-is on a public deployment with guessable `loginId`s (someone who logs in with `"changeit"` before the
owner gets the change-password prompt and can set their own).

**Improvement:** create the user with a **per-user random** password that is never transmitted, and drive the first
credential via Keycloak's `executeActionsEmail(UPDATE_PASSWORD)` -- the owner sets the password from an emailed link
and the account is unusable until then -- or create `enabled=false` until the first credential is set. One-call
change at the create seam; deferred because it adds an email/SMTP dependency and is onboarding UX an adopter may
prefer to own.

---

### CD-26 -- IAM portability: more than one identity system behind the seams

**Today:** `IIdentityGateway` is the seam a caller holds instead of the identity provider, and the single
implementation behind it drives KeyCloak. The seam itself shipped; what has not been built is a second
implementation behind it.

**The design, named 2026-08-31: IAM PORTABILITY, and it is TWO seams**, because an identity provider is two
different things to Esquire and they fail independently:

| seam | side | what it carries |
|---|---|---|
| **JWT at the gateway** | the READ side, every request | whatever the provider issues, validated at the gate. The contract is the login id; the gateway takes the uid, the root path and the roles from keySmith |
| **`IIdentityGateway` / `<iam>Master` SPI** | the WRITE side, sign-in changes | create, update, delete -- the login id, the email, and the required actions -- posted provider-blind, served by whichever master is deployed |

Support a provider on both and Esquire runs on it. That is narrower and more honest than "we support OIDC":
OIDC signs a user in; it does not let a system manage the directory it signs in against.

**The shape is TWO SERVICES, not one with plugins.** kcMaster is KeyCloak's and only KeyCloak's; cgMaster is
Cognito's. Nothing intercepts and no process holds both -- the way enyMan and keySmith are two services. Each
provider drags its own client library (the KeyCloak admin client, the AWS SDK), and Esquire's rule is that a
deployment carries nothing it does not run. The dependency travels with the implementation, which is the same
property `tp-sqns` gives the bus, at the level of a service. What generalises is the messaging contract a
master speaks -- already provider-neutral in `AuthSyncRequest` and in the RESPONSE / REJECT answer.

**A capability a provider lacks is DECLARED, not special-cased.** A master that cannot do something answers
REJECT with a reason, using a contract that already exists. That is what keeps provider differences out of
`JwtClaimsExtractionFilter`.

**Cognito is studied in full, with evidence:**
[doc/research/Cognito.for.Esquire.md](research/Cognito.for.Esquire.md) -- every claim in it tested against a
running user pool, not read from documentation. The short of it:

- **it works, and the token needs nothing extra.** The gateway needs only the login id from a token, and
  Cognito's access token carries it as `username` (a tested token in the study). The gateway reads
  `preferred_username` today, so the claim name it reads becomes provider configuration. **No Lambda**, no
  custom attributes, and no user-pool tier above **Lite, $0.0055 per monthly active user**.
- **what it cannot do:** find a user by a custom attribute, force TOTP enrolment per user, or host a themed
  handshake form -- `set-ui-customization` is CSS against fixed class names, not a template.
- **the biggest single item is the GUI.** With KeyCloak the work is ONE html theme. Parity on Cognito means
  owning the challenge state machine -- `NEW_PASSWORD_REQUIRED`, `MFA_SETUP`, `SOFTWARE_TOKEN_MFA`, reset --
  in the BFF, and one Explorer form per challenge.
- **estimate: 17-26 days to develop AND deliver**, by Esquire's own cycle.

**JWE is out of the claim.** KeyCloak 26 will not emit a JWE on `/token`, and Cognito cannot issue one at all.
With the Esquire claims left out of the token there is nothing to encrypt, so the claim is a signed **JWT**
naming the user. The lab's JWE decoder was removed in v2.0.3; it is in git at the `v2.0.2` tag.

**SEQUENCING, 2026-08-31: review Okta BEFORE building any of it.** With KeyCloak and Cognito alone, a
"generic" SPI is really KeyCloak plus one -- the second provider tends to be fitted to the first rather than
to test the abstraction. A third, read before the code is written, is what shows which parts of the contract
are genuinely general and which are two vendors agreeing by accident. Okta is the one to read, and the same
questions apply: what its token carries, what its admin API allows, whether a login can be renamed, and what
it takes to own the handshake forms.

**Why it is worth naming.** The messaging side already has this shape: the bus reaches its network leg through
`ITransportProvider`, with ActiveMQ, Kafka, Redis, SNS, SQS and Kinesis chosen by configuration. Identity has
the seam and one driver. A second driver is what turns the portability claim into the same kind of fact.

---

### CD-28 -- The sign-in realm should not have to know every deployment

**Today:** the `esq-angular` client carries three hand-kept lists -- `redirectUris`, `webOrigins` and
`post.logout.redirect.uris` -- and each must name EVERY address the system will ever be served from.
The realm is baked into the KeyCloak image (`keycloak/Dockerfile.keycloak` copies `import/esquire.json`
into the image), so a new address costs: edit the shared file, rebuild the image, move the hand-set pins
in `k8s/`, `k8s-compact/` and `k8s-aws-compact/values/keycloak.yaml`, and wipe each KeyCloak's storage --
`--import-realm` is skipped when the realm already exists.

**What it costs, measured (2026-09-06):** `http://esquire.localhost/` sat in two of the three lists and
not the third. Nothing could see it: the browser tier sent itself home after logout without reading the
answer, so KeyCloak had been refusing that address for months while the suite stayed green. It surfaced
only when logout became a real page visit. `https://aws-esquire.mir0n.pro` was in NONE of the three.

**Why it is weak:** a hostname is deployment knowledge being fixed at build time. Every environment's
image also carries every other environment's addresses, so the cloud KeyCloak permits redirects to
`http://localhost:4200`; the list only ever grows. And a missing entry is invisible until someone walks
that exact path in that exact environment.

**The information already exists in the right place.** Each deployment states its own hostname --
`k8s-aws-compact/values/backend.yaml` has `publicBaseUrl`, `k8s-compact/values/keycloak.yaml` has
`hostname`. The deployment knows; the image should not have to.

**Two directions, to be studied before either is chosen:**
- set the client's three lists at bring-up from the hostname the values file already holds, through the
  admin API. FEASIBLE AS FAR AS CHECKED: `esq-kcMaster` holds realm-admin and every bring-up script
  already gates on its secret. Costs one call and leaves the shipped realm carrying only what a fresh
  developer install needs.
- placeholders in the realm import, each deployment supplying its own value. Cleaner, no extra call.
  NOT VERIFIED: whether KeyCloak substitutes environment values into these client attributes during
  `--import-realm` has not been confirmed, and the item should start by settling that.

Either way the aim is the same: adding an environment stops being a realm edit, an image rebuild and a
data wipe.

### CD-29 -- A deploy that ships new seed content, and silently keeps the old

**Today:** the database seed and the sign-in realm both travel inside images, and both are applied only to
empty storage. Postgres runs `/docker-entrypoint-initdb.d/init.sh` -- the `create/all.sql` + `fill/all.sql`
pair -- only when PGDATA is empty; KeyCloak skips `--import-realm` when the realm is already there. The
storage outlives the deploy in every target: a `volumeClaimTemplate` PVC on Kubernetes, a named volume on
docker. So a deploy can pull a new image, report success, show a Running pod carrying the new tag, and serve
the previous seed and the previous realm.

**What it costs, measured (2026-09-06):** an OKE release shipped a corrected realm and kept the old one. The
wipe that followed removed the KeyCloak accounts while the database still held `au_connect_flg='Y'`, which
strands every connected user -- a state `kc-reconcile` reports and never repairs, one Connect off/on per user
to undo. The same shape appeared several times in one afternoon on the local targets, each time only visible
because the realm file inside the running pod was read directly.

**Why it is weak:** nothing in the deploy path compares what the image carries against what the volume holds,
so the failure is green. It is found by walking the exact path that the change was meant to fix.

**The information already exists to detect it.** The database records its own version --
`esq_org_par.DB_VERSION`, seeded from `fill/root.sql` -- and every Esquire-built infra image carries its
release stamp as the label `pro.mir0n.esquire.pin`. An image labelled `v1.2.15-...` over a database reporting
`1.2.12` is a mismatch a script can state in one line. KeyCloak carries no equivalent marker; the realm's user
count against the import is the available stand-in.

**Two parts:**
- a reseed switch on the bring-up scripts, separate from the infra-image flag: never a default, naming the
  target it is about to clear, dropping BOTH volumes in one action, and asserting afterwards that the database
  reports the seed's version and the realm holds the seeded logins. Both together is the point -- dropping
  either one alone produces exactly the drift described above.
- a version comparison on EVERY deploy, which destroys nothing and prints the mismatch when the volume
  predates the image.

The second part is the one that removes the silence; the first only makes the fix a single command.

**What removes the hand-work.** The schema already has this split: a fresh database gets `create` + `fill`,
a running one gets a patch, and `DB_VERSION` says which it needs. Seed data and the realm have only the
initial load, so clearing the storage is the one lever that applies them -- which is why a change of a few
values ends as a wipe, or as an upgrade done by hand. Giving both the same split makes a running deployment
upgradable in place.

This release is the example. On a fresh database it is a reseed; on a running one it is five statements:

```sql
DELETE FROM esq_usr_role WHERE ur_role_pk IN (9, 10);   -- roles handed out by hand while testing
DELETE FROM esq_role_et  WHERE rt_role_pk IN (9, 10);
DELETE FROM esq_role     WHERE role_pk    IN (9, 10);
UPDATE esq_auth    SET au_connect_flg = 'Y' WHERE au_usr_pk = 10;
UPDATE esq_org_par SET opr_value = '1.2.15' WHERE opr_org_pk = 1 AND opr_par_name = 'DB_VERSION';
```

The first line is the part a generated delta would miss: the two roles were added to exercise the access
profile dialog, so a database that has been used may carry assignments the seed never had. The merchant's root
path needed no statement at all -- the database always held `1.2.8.`; the realm was the wrong side.

The realm side has the same shape: a corrected realm value and the removal of `esq-rest` were a few admin-API
calls against a running KeyCloak, with the import file staying the truth for a fresh install. Where the data
is disposable, wiping remains the shortcut.

## Documentation / diagrams

### CD-3 -- Detailed collaboration / sequence diagrams for every async workflow

**Today:** most async workflows are correct and settled, but their step-by-step collaboration lives only in code and
scattered header comments. Recalling exactly how a flow works -- who publishes, who receives, what rides on the same
single-FIFO queue, and in what order -- takes a full re-read across several files each time.

The two costliest flows are documented with sequence diagrams:
- **The enyMan move queue** and the create-while-move repair -- parents-first event ordering, the system lock, the
  single-FIFO worker, the local vs peer reconcile, and the elastic grace -- in the *Path consistency under a move*
  appendix of [Esquire.BizTree.md](Esquire.BizTree.md) (`img/move-race.svg`, `img/move-ordering.svg`).
- **The Taijitu recoverable cache** -- the two-monad apply, off-worker CHECKSUM, night-watch sweep, and
  `onMismatch=SWAP` heal -- in [Esquire.BizTree.md](Esquire.BizTree.md) (`media/BizTreeModel.png`).

**Improvement:** carry the same treatment to the async workflows that still live only in code --
**entity-broadcast apply**, **KC request/response**, and the **audit keep** -- a collaboration / sequence diagram
each showing participants, messages, and ordering guarantees. Deferred because those flows work as-is; this is a
comprehension / maintenance investment.

---

### CD-27 -- An installation guide for the cloud demo

**Today:** `doc/install/` holds two guides in a settled shape -- Prerequisites, Steps, What to expect, Update one
service, Stop / reset -- and both stop at the machine in front of you: [Docker.md](install/Docker.md) and
[LocalK8s.md](install/LocalK8s.md). Standing the demo up on a cloud has no equivalent. What exists is
[Esquire.DevSetup.md](Esquire.DevSetup.md) section 7, which is written for somebody who already knows the system:
7.1 for OCI (OKE) and 7.2 for AWS (EKS), each with its shape, prerequisites, deploy flow and safety notes, plus the
per-target runbooks beside the scripts. That is a reference, not a guide -- it tells a maintainer what the deploy
does, not a newcomer how to get one running.

**Improvement:** one guide, `doc/install/Cloud.md`, in the same shape as the other two, for standing up the
**demo** on a cloud. One guide rather than one per vendor: the steps are the same shape everywhere -- get a
cluster, push the images, install the charts, point a name at the load balancer, register that name with the
sign-in server, run the browser suite -- and only the vendor commands differ. Today that is OKE and EKS; the
sprint's own conclusion was that a cloud other than the demo's is brought up temporarily to answer a question, so
more vendors are expected and the guide should take a third without being rewritten.

**What makes this harder than the other two, and has to be said in it rather than discovered:** a cloud guide
cannot be self-contained. The reader must bring things the repository cannot ship -- an account with a payment
method, a registry token, and a DNS name they control -- and both current paths pause mid-way for a record to be
pointed at a load balancer that does not exist until the cluster does. The existing guides promise "build, start,
open the browser"; this one has to promise something honestly different, and say what it costs to run.

**Deferred because** it is new front-door material rather than a correction: the deploys work, are scripted end to
end, and are documented for a maintainer. This is the pass that makes them followable by somebody who has not
worked on Esquire.

---

## Testing / resilience

### CD-25 -- The "sweet" shutdown: every pending and active task finalised before exit

**A queue is emptied on the way out, not dropped.** That is the contract, and today only half the system keeps
it. `WorkerPool.shutdown(awaitSeconds)` closes intake, lets the workers finish and waits -- the receive pool
drains. `BoundedQueueRig.shutdown()` has no such form: it sets `running = false`, signals the waiters and
interrupts the thread. Whatever is on the deque goes with it, unlogged, uncounted, unaudited. Producers parked
in `put` are released and return without their item and without a word.

**Four owners share that one drain-less shutdown, and they do not lose the same thing:**

- **`AXRod`** -- the transmit feed. `shutdown()` gives the pool five seconds and the feed a bare stop, so a
  restart drops the outbound backlog: audit events, entity broadcasts, KC sync requests. This is the round-4
  audit's M3.
- **`MoveQueueManager`** (enyMan) -- the sharpest one. A queued move, or a create-reconcile waiting to repair a
  path, is dropped at exit and the DATABASE is left wrong. Its own javadoc already names why that is worse than
  the rest: *"the night-watch heals cache-vs-DB, but here the DB itself is wrong, so it cannot."*
- **`KcIdentityGateway`** (kcMaster) -- queued identity work, lost the same way.
- **`AMonadY`** -- the monad queue, and the one that genuinely does not matter: the cache is rebuilt from the
  database on the next bootstrap.

**The shape.** A `BoundedQueueRig.shutdown(awaitSeconds)` mirroring the pool: close intake, let the worker drain,
wait, then interrupt and LOG what is left rather than discarding it in silence. Each owner then drains in its own
right order -- `AXRod` the feed before the pool, so the transport is still open when the last events go out.
`MessagingBus.close()` already stops the idle ticker first, so nothing new is enqueued during teardown.

**What it also settles.** `MessagingBus.close()` says *"in-flight work drains"* in its javadoc; that is true of
the pool and false of the feed. The contract and the sentence would agree again.

**Where the code lives now.** The queue classes left this repository in v2.0.0. `BoundedQueueRig` and
`WorkerPool` are in Armoury ([Armoury.Utils.md](https://github.com/mir0n-pro/armoury/blob/develop/doc/Armoury.Utils.md)), `AMonadY` in Armoury's Taijitu, and `AXRod` in
Herald. So the drain lands in Armoury and Herald first, as releases of their own; `MoveQueueManager` (enyMan)
and `KcIdentityGateway` (kcMaster) then use it here. Herald's backlog asks the same question for the transmit
feed, whether "stopped at shutdown" is a drain rather than a drop: item 5 of
[Herald.MessagingBus.ContinuingDev.md](https://github.com/mir0n-pro/herald/blob/main/doc/Herald.MessagingBus.ContinuingDev.md).

**Raised by:** fresh-mind audit round 4, M3, generalised on 2026-08-26 -- the finding is about how a
QUEUE is shut down, not about a transport, and it is the same question in every queue the system owns.

---
### CD-23 -- The pursuit: a sweep raised by a burst of path events (TBD)

**Today the night watch runs on a clock.** `biztree.taijitu.sweep.interval-ms` re-arms the sweep a fixed delay
after the previous one ends (600000 ms on the deployed shapes), so the time between a cache that is wrong and
the sweep that repairs it is the same constant whatever just happened -- a tree that has been idle for an hour
and a tree that has just re-pathed a whole subtree are checked on the same schedule.

**The idea: let the backstop's latency follow the risk.** The night watch keeps the schedule; the **pursuit**
is what bizTree raises when something large has just gone past. It watches its own event stream: a run of
`UPDATE_PATH` events -- one move re-paths every descendant, so a big move arrives as a burst -- arms a
trigger, and once the stream has been quiet for a short window the director forces a sweep instead of waiting
for the next scheduled one. A quiet tree is never swept extra; a tree that has just absorbed a large move is
checked within about a second of that move settling.

**The shape.** A debounce, not a count of consecutive events: on each qualifying event, raise a counter and
re-schedule a single-shot task; when that task fires, force the sweep if the counter reached the threshold, then
reset. A strict "N in a row" counter is broken by the first unrelated `UPDATE` that lands in the middle of a
move, which is ordinary traffic.

**What it needs:**

- **No new machinery.** `sweepAsync()` is already the force-sweep entry the REST route uses, `nightWatchExec` is
  a single-thread scheduler that can carry the debounce timer, and the `sweeping` guard already drops a forced
  sweep that collides with a running one.
- **A cooldown, which is not optional.** Each sweep is a full shadow `LOAD` plus two checksums. Without a
  minimum gap between forced sweeps, a move-heavy period -- `move-load`, or a real reorganisation -- turns into
  a sweep storm. A third knob beside the threshold and the quiet window, defaulting to the sweep interval.
- **A log line and a meter** (`esq.biz.tree.sweep.forced.total` or similar), so a forced sweep is visible in the
  same places a scheduled one is.

**Decisions still open:**

- Whether the trigger counts `UPDATE_PATH` alone or any burst. A subtree delete and a bulk create also touch
  many rows for one command; the argument is not specific to a move.
- Whether it is bizTree policy (`BizTreeDirectorTaijitu`) or a generic burst-triggered sweep in `ATaijituRig`
  with the subclass naming the event types that count.
- The three defaults: burst threshold, quiet window, cooldown.

**Where the code lives now.** `ATaijituRig` is in Armoury's Taijitu ([Armoury.Taijitu.md](https://github.com/mir0n-pro/armoury/blob/develop/doc/Armoury.Taijitu.md)); bizTree
keeps `BizTreeDirectorTaijitu`. A generic burst trigger would be an Armoury change; a bizTree policy stays here.

**Raised:** 2026-08-26 -- and recorded with the verdict on it: this is a windmill. No move has
been shown to leave the cache wrong since the path broadcast started carrying both change numbers, so the item
defends a class of error that has not been observed. It is written down because it costs the design nothing to
make the backstop react to what happened rather than to the clock, not because something is known to be broken.

---
### CD-22 -- The monad digest kept in the row, maintained as rows change

**Today the night-watch digest is computed from scratch, twice per sweep.** `biztree.cache.sql.repo.checksum`
is an MD5 over a `GROUP_CONCAT` of every column of every row, and each leg runs its own. It rides the monad's
single-threaded queue like any command, so its position in that queue selects exactly which applied events it
covers -- and both legs receive the same items, so both cover the same set. But the scan itself runs detached
on `checksumExec` (see *Off-worker CHECKSUM with cancellation* in [Esquire.BizTree.md](Esquire.BizTree.md)),
which leaves two open ends:

- **The read happens after the position that chose it.** The worker hands the digest to `checksumExec` and
  moves on to the next queue item, so the scan reads the live table while the leg keeps applying. The set is
  chosen at the queue position; the reading is done later.
- **The cost grows with the tree.** A full content-hash scan is already described as taking
  seconds-to-minutes. `biztree.taijitu.sweep.timeout-ms` (10 s) arms a cancel and the leg comes back
  `FAILED` -- the leg's own query threw, which the sweep can only report before retrying. So past a
  certain size every sweep is inconclusive and the anti-entropy check stops answering.

**Improvement: hold the digest in the monad's own row and keep it current as rows change**, so a sweep READS
a value instead of computing one. Both ends close at once -- the value is whatever it was at the queue
position the CHECKSUM occupies, and there is no scan left to time out.

**What it needs:**

- **An order-independent combiner over per-row hashes**, so an insert, an update or a delete adjusts the
  total instead of forcing a rescan: hash the same columns the current digest covers, then ADD the row
  hashes rather than XOR them -- XOR cancels a pair of equal values, and a sum does not.
- **The total moves in the same transaction as the row.** A cache batch already runs in one transaction, so
  the digest is never half-applied against the rows it describes.
- **`LOAD` builds it and `CLEAR` resets it.** A freshly loaded shadow has to arrive with the total already
  summed over the rows the loader inserted, or its first sweep compares a value against a scan.

**Where the code lives now.** The CHECKSUM command and `checksumExec` are in Armoury's Taijitu (`AMonad`,
[Armoury.Taijitu.md](https://github.com/mir0n-pro/armoury/blob/develop/doc/Armoury.Taijitu.md)); the digest SQL is bizTree's. The kept digest changes both: the monad
contract in Armoury and the cache SQL here.

**Raised by:** fresh-mind audit round 4, N7 (2026-08-26). The finding as written does not hold -- the
CHECKSUM rides the same single-threaded queue as the events, so the order of the two submits cannot skew
what each leg covers -- but tracing it surfaced the detached read, and this item answers that together with
the scan cost.

---
### CD-21 -- The service-side move guard, complete -- and a cache that can place what the guard allows

**Today the move is guarded in the UI and only partly on the server.** `EsqMoveDialog` decides three things:
the destination must be an org (`isSelectable` -> `node.kind.org`), it must not be the current parent, and a
moving ORG must not land inside its own subtree. The server enforces the last two -- the same-parent case is
the no-op branch, and `destPath.startsWith(currentPath)` refuses the self-subtree move -- and does not enforce
the first at all. Whether a destination may hold the kind being moved is decided by the picker, not by the
service, so the API accepts a shape the UI would never offer.

**What blocks a general rule: nothing declares the legal tree shape.** `childKinds` looks like the answer and
is not -- it is populated on the FOLDER kinds and means *which kinds this folder holds*, which is exactly how
its one consumer reads it (`BizTreeConstants.folderKindForUsr` searches for the folder whose `childKinds`
contains a user's kind). Kind 20 (`org`) lists `[20]`, so enforcing "the destination must list the moved kind"
would refuse every legitimate user move into an org. A complete guard needs the rule stated somewhere first;
it cannot reuse this attribute.

**What is legal today, and worth writing down because it is not obvious:** users DO live under the root org --
sysadmins and admins -- and only a sysadmin can move an entity there, which the permission set already
enforces. So the root is not a forbidden destination; it is a restricted one, and the restriction is already
in place.

**A settled piece of it: the guard is in the wrong place.** `OrgService.moveOrg` refuses
`destPath.startsWith(currentPath)` -- self and own-subtree both -- but it runs on the MOVE-QUEUE WORKER, after
`EnyManService.esquireCommandMove` has checked permissions, called `submitMove` and returned. So a refused move
is answered to the caller as ACCEPTED, and the refusal is only counted by the rig outcome listeners. Round-4 P4
is what surfaced it: the move-load scenario posts a self-move for its whole run and never sees a failure, so its
`exitHereIfFailed()` cannot fire and the whole measurement is a submit plus an out-of-band refusal.

The fix is small and definite: do the two `orgRepository.orgPath` lookups at submit time -- the worker does them
a moment later anyway -- and throw there, so the caller learns. It carries a cost worth naming: two reads move
onto the request thread, on the one command that is queued precisely to keep work off it. That is the trade to
make deliberately, not the guard to add.

**And that is where the second half of this item comes from.** A legal move produces a path the cache cannot
place. An admin's `ep_path` IS its org's path, so an admin moved to the root carries `1.` -- one segment --
and `BizTreeCacheRepository.moveUsrNode` needs two, because it reads the org from `segs[len-2]`. The accounts
of a client sitting directly under the root carry `1.<usrPk>.`, and `moveAcctNode` needs three. Both now log
an error and skip rather than returning silently (round 3, N2), so the case is visible -- but the apply still
cannot render it, and the tree keeps the node under its old parent until a night-watch reload.

**The fuller form** is one rule declared once and read by both sides: the service refuses what the picker would
not offer, and the cache apply derives the org from the event rather than from a positional slice, so a legal
shallow path places correctly instead of being skipped. Until then the service guard covers orgs only.

**Raised by:** fresh-mind audit round 3, N2 (2026-08-24).

---
### CD-4 -- A chaos / fault-injection harness for the resilience budgets

**Today:** the resilience budgets (timeouts, fail-fast, retries, the redundant fleet) are designed and their
behaviour is reasoned about, but there is no harness that **injects a fault on purpose** -- a killed broker, a
stalled database socket, a paused pod, a dropped network -- and then asserts the budget held (the request failed
fast rather than hanging, the fleet kept serving, no data was lost). Resilience is verified by design review and by
whole-stack load tests that happen to survive, not by a repeatable fault drill.

**Improvement:** a fault-injection harness that scripts each failure and checks the response against the budget it is
supposed to enforce -- so a regression in a timeout or a health gate is caught by a test instead of in production.
Deferred because building it is a real project in its own right and the budgets are sound as designed; it is a
confidence / regression-safety investment, not a fix.

---

### CD-32 -- One generic wrapper instead of a wrapper per composition

**Today:** a composed shape needs a wrapper written for it. Mesnie wraps the entity, credentials and
identity parts; gateWard wraps the gateway and the tree cache. Each is thin -- it imports the configurations of
the parts it carries and owns the process-level pieces (the roles store, the audit bridge, the bus lifecycle) --
but each is still a module, a pom, an image and a chart that exist only to describe one grouping. A third
grouping needs a third wrapper, which is to say new code.

**Improvement:** one generic wrapper that reads the grouping from configuration -- the list of service
configurations to import and which process-level beans to own -- so a new composition is a deployment value
and no extra coding. The existing two wrappers become two values of that configuration.

**What it would settle:** whether composition is genuinely a deployment decision in this codebase, or still a
development one wearing a deployment name. Today the shape is chosen at deployment only among the groupings
someone has already built a host for.

**Where it came from:** writing the decomposition article. The claim "nothing was rewritten" is true of the
services and false of the fleet: two wrappers were added, and the article says so.

---

### CD-31 -- A domain service outside Java, to prove the seam is the contract

**Today:** every service in the tree is Java on Spring Boot, and a domain attaches through three published
surfaces: the REST API the gateway exposes, the messaging bus, and the entity dictionary the frontend reads.
Nothing in those surfaces is Java-specific, but nothing proves it either -- the only domain that has ever been
attached is pacMan, written in the same language and the same build as the framework.

**Improvement:** re-implement pacMan's operations in a second language as an independent service that speaks
the same REST contract, publishes and consumes the same bus messages, carries the same `rootPath` scoping on
its reads, and appears in the same administrative screens through the same dictionary entries. The existing
e2e and accounting smokes become the acceptance test: they must pass unchanged against it.

**Scope, deliberately small:** this is one domain service, not a port of the framework. The platform stays
where it is -- identity at the gateway, the dictionary served by the framework, audit and events on the bus --
and the new service consumes all of it as a client. Go has no equivalent of much of what the Java side uses,
which is the reason the port stops at the domain: if the contracts are enough for a service with none of those
libraries, they are enough.

**What it would settle:** whether "an environment supplies the surroundings, never the domain code" is a
statement about the architecture or only about this codebase. It would also mark exactly which Java-side
helpers a domain currently leans on that the contracts do not carry -- the list of those is the real finding,
whether or not the port is kept.

Distinct from the earlier Go study, which asked whether to port the framework and concluded not to. This asks
only whether a domain service can live outside it.

---

### CD-30 -- A build check that every read passes the caller's position

**Today:** every entity row carries its position as `ep_path`, and every signed-in caller carries theirs as
the `rootPath` claim, taken once into `EsqRequestContext` by `JwtClaimsExtractionFilter` (`common`). The
framework's own reads pass it -- the read methods of `bizTree`'s `IBizTreeCacheRepository`, and `pacMan`'s
`EsqAcctRepository.detailAcct` / `detailAcctForUpdate` -- and its writes follow one pattern: the entity is
found through a scoped read first, then changed by id, so nothing outside the caller's subtree is found or
changed. That pattern is kept by the people who write the code. Nothing checks it: the aspects in `common`
are tracing and timing only, and the gateway's `EsqClaimsValidator` confirms that the token carries a
position, not that a query uses it. A repository read method that ignores the position compiles, runs, and
returns rows from outside the caller's subtree.

**Found, not reasoned:** v1.2.13 found exactly this in `bizTree` -- `findPath(id)` answered for any id until
`findPathScoped(id, rootPath)` was added on 2026-08-26. It was found by reading the code back; no test
covered it.

**Why it matters beyond the code:** the claim that the scope "cannot be forgotten" stood in
`Esquire.Vision.md` and in draft articles, and was corrected on 2026-09-17. This item is what would make that
stronger claim true.

**Direction, not a design.** The check has to fit the house rules: plain SQL per repository method, no ORM
filter, no auto-configuration, explicit wiring. The shape that fits is a **build-time test**: every repository
method that reads entity rows takes the caller's position as a parameter, and its SQL uses it. Methods that
legitimately do not -- a lookup inside an already-scoped operation, such as `findPath` during insert and move,
or `EsqBizPathRepository.bizPath` -- are named in an explicit allow-list: one file, read at review.

**To settle before building (TBD):**
- how the test recognises "a read of entity rows" -- by return type, by the tables in the SQL, or by a marker
  the method carries;
- whether taking the parameter is enough, or the test must also find it in the SQL;
- the refuse-cases and the allow-cases, written first as the test set, before the guard itself -- a guard that
  blocks a legitimate method is worse than the hole it closes.

**Services:** every module with repositories -- `bizTree`, `enyMan`, `keySmith`, `pacMan` -- with the test
living beside the shared request context in `common`, or in a test module of its own.

### CD-36: The money dialogs that stayed half drawn are closed, with a recheck if they return

**Closed, not solved.** The e2e spec `11-deposit` runs the whole money flow on one page: a deposit, a
withdrawal, a deposit for the transfer, the transfer, and a withdrawal. It failed in two ways.

- **A half-drawn dialog.** The Transfer dialog opened, but its labels read ":" and the amount and rate inputs
  never showed. The Explorer runs without zone.js, and `EsqAcctDialog` set its fields in a promise callback
  that asked for no redraw. `markForCheck()` was added there. After that the spec still failed 2 times in
  20 runs right after a frontend rebuild, and in both the dictionary request never reached the backend. So
  the missing redraw was not the whole story.
- **A dark backdrop over the Deposit dialog.** Once, in a k8s pipeline run. A second dialog lay over the
  filled-in Deposit dialog for 60 seconds. Which dialog it was is not known: the snapshot was lost. Three
  dialogs can open there, each with a dark backdrop: the "Confirm" dialog (also opened by the Enter key),
  a "Validation Error" dialog, and the account picker's "Load Error" dialog.

**Why it is closed.** Neither failure has come back. The money flow passed 0 failures in 50 runs, then in
15, then in every full suite run on docker and local k8s, then in 15 runs of the spec with no retries. A
failure that does not happen gives nothing to read.

**The cost of closing it.** If the cause is real, it is still in the code. The next failure is the only
evidence there will be.

**What to do if it returns.** Keep the run's `test-results` before anything else clears them: a later e2e run
deletes the folder. Then loop the spec with traces kept on failure:
`npx playwright test 11-deposit --repeat-each=20 --retries=0 --trace=retain-on-failure`. The trace shows
which dialog lies on top, and whether the dictionary request left the browser.

**A lead, not a cause (2026-12-11).** Spec 14 fakes a failed load. Its trace shows the shape: the dialog that
asked stays open, and a "Load Error" dialog opens on top of it with its own dark backdrop. The 11-29 failure
had the same shape, a dark backdrop over a dialog that was filled in. The account picker's "Load Error" is one
of the three candidates above. If the failure returns, check first whether a load failed just before it.

**Raised:** 2026-11-26, during v2.0.4. **Closed:** 2026-12-11, during v2.0.5.

---

## Database

### CD-5 -- A schema-integrity checker for db.seed

**Today:** `db.seed` ships the schema and the seed data -- a clean starting point -- but nothing **verifies** an
existing database still matches the intended schema (columns, constraints, indexes, the dedup and audit overlays).
Drift between what the seed would create and what a long-lived database actually holds is invisible until something
breaks on it.

**Improvement:** a schema-integrity tool that diffs a live database against the seed's intended shape and reports
drift -- run on demand, not part of the seed. Deferred because the seed is a starting point, not an
integrity-enforcing product, and the config-parity tooling already covers the deployment-config half of this.

---

### CD-16 -- A refused delete answered as a server error

**Today:** deleting an entity that still has children is refused, and refused correctly -- every parent-child
edge carries a blocking foreign key (`esq_org_org_fk`, `esq_usr_org_fk`, `esq_acct_usr_fk`,
`esq_atr_acc_fk`, and the `*_ep_fk` path references). The domain also checks some cases itself and answers
**409**. What differs is where the refusal comes from: the checked cases answer 409, the ones the foreign key
catches answer **500**, because `DataIntegrityViolationException` is a Spring exception and misses the 409
branch in the shared handler. A run of the suites split one delete endpoint 23 x 200 / 8 x 409 / 3 x 500.

**Why this is accepted rather than fixed:** nothing is wrong underneath. The refusal is enforced by the
database, the entity broadcast is published only after the transaction returns, and the audit trail flushes
on commit -- so a refused delete leaves no ghost in the cache, in the identity provider or in the audit. The
cost is honesty, not correctness: a routine refusal wears an outage-shaped status, it lands in the counters
that are supposed to mean something broke, and one condition answers two different ways depending on which
child blocks it.

**The body carries the database's own message.** On Postgres the caller receives `ERROR: update or delete
on table "esq_org" violates foreign key constraint "esq_org_org_fk"` -- the table and the constraint, in
the vendor's words (observed 2026-09-06). Oracle refuses the same delete in its own words, which is normal
and expected. The consequence is simply that this body is not part of any contract: nothing on the other
side should read it, and a caller that did would be depending on a deployment choice it cannot see.
The checked cases have no such property -- they answer 409 in Esquire's own words, the same either way. (The
same response also carries a full Java stack trace when the request arrives with `Esq-Capture-Metrics:
true`, which the gateway sets from its own service-metrics setting; whether that is on for a public
deployment has not been checked.)

**The remedy is known and deliberately not applied:** map `DataIntegrityViolationException` to 409 in
`GlobalExceptionHandler` -- which is also the right answer for a duplicate-key violation on create. It is
left for the persistence rework (CD-9 and the frameworks planned around it), where the DB layer stops
surfacing vendor exceptions to a web handler at all.

**When a pre-check WOULD become necessary** -- none of these is true today, and each is worth re-reading
before that changes:

- work outside the database moves ahead of the commit (removing the identity-provider user, or publishing the
  broadcast, before the row is gone) -- then a failed delete leaves half-work no rollback undoes;
- a child appears that no foreign key covers -- another schema, another database, a soft reference;
- the answer has to name the reason ("three users still under this office"), which a constraint name cannot;
- a delete does substantial work before the failing statement, so failing early is cheaper.

A pre-check never replaces the foreign key in any case: a child can be inserted between the check and the
delete.

---

### CD-20 -- A compensating leg for the transfer saga

**Today:** a transfer reads both accounts before either leg runs -- existence, visibility, and both open -- so
the credit cannot fail on account state, and the debit is never written for a transfer that cannot complete.
That is two extra reads on EVERY transfer, paid on the happy path, to remove a failure that is rare.

**The alternative:** let the credit fail and compensate. The saga gains the leg it does not have today -- a
reversing entry for the debit, posted under the same `pkTx`, so the ledger carries the movement and its
reversal and the balance returns. The pre-read then becomes unnecessary for the plumbing part, and the cost
moves from every transfer to the few that fail.

**What it has to answer before it is worth doing:**

- **the reversal must be at least as reliable as the thing it repairs.** Today the only residual is a process
  dying between two commits, and it is rare because nothing is expected to fail there. With compensation the
  failure path becomes ORDINARY, so a process dying between the failed credit and the reversal stops being
  exceptional -- the window must be closed by a retry the framework owns (the reversal replayed on restart),
  not by hope.
- **the ledger changes shape.** A reversal is a row, not an undo: statements, sums and the audit trail all see
  a movement that happened and was taken back. That is the honest record, and it is a different one from what
  a reader of the account sees today.
- **idempotency.** A replayed reversal must not double-reverse -- the same key discipline the `*_log` dedup
  uses, applied to the ledger.
- **one read may stay regardless.** "Both accounts open" is a BUSINESS rule, not plumbing: refusing a transfer
  into a closed account up front is a different answer from taking the money and giving it back. Whether that
  check keeps its read is a domain decision, not a performance one.

**Why it waits:** the current shape is correct and its cost is two reads. This is an optimisation with a
correctness bill attached, and the bill is paid in the path that is hardest to test.

### CD-19 -- A role held per branch: the Vision's second dimension, finished

**The promise is already stated.** `Esquire.Vision.md` names **hierarchical roles** as a backbone idea beside
tree-shaped visibility: *"authority is positional -- the same person carries different responsibilities at
different nodes across different organizational structures ... authority is not a global property of your
account, but a function of where you sit in the tree."* The landing page says the same.

**Half of that is built.** VISIBILITY is positional today and structurally so: a read is bounded by `ep_path`,
resolved from where the caller sits, with no filter written per query. AUTHORITY is not: an admin role is held
once, for the whole tree, and the gate reads the same per-kind matrix wherever the target sits. CD-19 is the
gap between the two halves.

**Today:** a user holds one administrative role, for the whole tree. The gate reads that role's per-kind matrix
and answers from it; the roles validator refuses an assignment that would give a second one
(`Esquire.Auth.md` 5.2a). `EsqRolesStorage.findAdminPermissions` takes the first admin role it finds in the
token and stops -- correct while there is one, and the reason a hard guard has not been added is below.

**What changes:** a role becomes something a user holds **per branch** -- the same person an operator in one
office and a manager in another, which is what the Vision describes. That replaces the user-to-role relation
itself: the assignment carries the branch it applies to, the gate resolves the role for the branch the
target sits in, and "which role does this user have" stops being a single answer.

**Why nothing is hardened before then:** a database constraint enforcing one-role-per-user, or a resolver that
merged several roles into one matrix, would both be written against the shape this replaces. The reader taking
the first role is safe while the assignment path allows only one, and the assignment path is the thing being
rewritten. **Marshal** (CD-18) is where the new relation gets its administration.

### CD-18 -- Marshal, the reference administration tool

**Today:** reference data is static configuration. The role catalogue is the clearest case -- the roles and
their permission flags are defined in the seed (`db.seed/<vendor>/fill/esq_role.sql`) and in the realm import,
and the two sides match by construction. The only runtime operation is **assigning a user to a role**, through
keySmith and the identity gateway. There is no tool for the reference data itself: adding a role, changing a
permission flag, retiring one, or defining a custom parameter is a seed edit plus a realm edit plus a redeploy.

**Marshal** is the household officer who assigns rank and place -- the name says what the tool does. A Ward
guards something that already stands, which is `gateWard`'s job; the Marshal writes the roll.

**Shape.** A UI plus its service, not a script -- reference data is edited by a person, with the change visible
before it is made. **Modifying reference data requires the system-administration permission**, which is a
higher bar than the `AdminCmd.AUTH` gate that governs assigning a user to a role: assignment is daily
administration, the catalogue behind it is not.

**What it owns when it ships:**

- the catalogue -- create, amend and retire a role and its per-kind permission flags, on both sides at once, so
  the two can never be defined apart;
- the assignment path -- an assignment names a role by **id**, and the server derives `name` and `kind` from the
  resolved row instead of taking them from the request. That also lets the "no more than one administrative role"
  rule count a `kind` the server owns rather than one the caller sent (`Esquire.Q&A.md` section 5 Q5);
- the flag order -- one place that states which position means CREATE and which means UPDATE, so a seed comment
  and an enum ordinal cannot drift apart again;
- **custom parameter definition** -- the same treatment for the rest of the reference data an adopter tailors,
  so the tool is the one door to configuration that today is edited as seed plus realm plus redeploy.

**Why it waits:** the catalogue is not edited in flight, so nothing is blocked by its absence, and hardening the
current assignment path would harden a path this tool replaces.

### CD-17 -- The identity failure line does not name who asked

**Today:** when a KeyCloak sync fails, kcMaster logs the entity id, the command and the error (the develop
log adds the request id, the correlation id and the stack), and the requester logs the URR it receives. The
event carries more than either line prints: `uid`, the acting user, and `rodId`, the instance that asked.
`KcIdentityGateway.answer()` also builds the reply with a null `uid`, so the answer cannot carry it back even
when the request did.

**Why it is deferred:** the chain is recoverable as it stands. `correlationId` is on both lines and pulls the
whole story out of Loki and Tempo -- the BFF call, the service request, the URQ hop, the failure. What the
two fields buy is one step instead of two: the ERROR alone would say who asked and from which instance.

**The remedy:** carry `request.uid()` into the answer event, and add `uid` and `rodId` to the kcMaster
failure line and to the requester's URR line. Three log statements and one constructor argument.

### CD-15 -- A materialized level on `esq_entity_path`, and ordering the move broadcast by it

**Today:** a subtree move publishes one path event per node, and `EsqOrgJpa.listMovedPaths` orders them
parents-first with `ORDER BY ep_et_pk, ep_path` -- kind first, because a child's kind is always at least its
parent's, then the path prefix to separate org-under-org. It works, and it costs a sort over a string column.
The query already carries the note that a materialized level column would be the faster form.

**Improvement:** add `EP_TREE_LEVEL` to `esq_entity_path` -- the segment count, maintained wherever `ep_path`
is written -- with a supporting index, and order the move broadcast `BY ep_et_pk, ep_tree_level`. Both
vendors, both branches of the seed.

**Why it is deferred:** the result set is one moved subtree, so the current ordering is not a measured
problem, and the column is a schema change that has to be maintained by every writer of `ep_path`. It also no
longer carries a correctness argument: the consumer used to depend on that order (a node was placed from its
parent's cached row), and since 2026-08-22 it does not -- each move is derived from its own event. So this is
a performance item for a large tree, not a fix.

---

## Observability

### CD-6 -- Business-statistics collection (a decision record, not a TODO)

Recorded so the next person does not re-litigate it from instinct.

**Where it stands.** `EsqBizMeters` writes each business meter directly (static + registrar), at ~84 ns per call and
0.45 calls per request. At that cost the collection is not a bottleneck -- there is nothing to fix today.

**What was rejected, with evidence.**
- **A queue in front of the meter writes** -- the benchmark dropped ~1.48M events, ran slower single-threaded, and
  could not carry gauges. Batching meter writes through a queue is a net loss here.
- **Raw pre-resolved meter handles** -- premature: they would break the generic-in-`common` facility design to save
  ~0.12 us/s, not worth the coupling.

**If it ever does need speed,** the lever is not the meter path but work-batching in the queue rigs that carry heavy
work (the bizTree cache write, the enyMan move) -- `IQueueListWorker.process(Collection)`, and beyond that a
Disruptor.

---

### CD-14 -- Authorization refusals as audit events, not only as error-log lines

**Priority: good to have.** Not a gap and not a missing capability -- **the information is already
recorded and already recoverable today**, by scanning the error log. What CD-14 buys is convenience and
queryability, not a fact that is otherwise lost. A workaround exists, it works, and nothing is blocked on
this. Schedule it when there is room, not ahead of anything.

**Two things get called "audit" here and only one of them is ours.**

**Not ours: the logon handshake.** Failed passwords, lockouts, MFA, session start and end. Esquire holds no
credential and never authenticates anyone, so recording those would duplicate what the identity provider
already owns -- in a shape that changes with whichever provider is deployed. KeyCloak keeps its own admin
and user event log, and that is where it belongs. **Deployment tooling that follows the IAM implementation
in place, not a framework feature.**

**Ours: the authorization refusal.** No identity provider can know that a request for a given node was
refused because the node sat outside the caller's subtree. Only Esquire knows that.

**Why it is worth more here than in most systems.** Visibility failures answer **404** -- so the server
distinguishes *"does not exist"* from *"exists, but not yours"* while the client deliberately cannot. **The
audit record is the only place that distinction survives.** Repeated concealed 404s from one principal
walking an id space is what probing looks like, and nothing downstream can reconstruct it from the
responses, because the responses were built to be indistinguishable.

**Where it stands: available as an error log, and only as a log scan.** Every refusal already reaches
`GenericExceptionHandler.handleGenericRuntimeException`, which logs class, method, URI and message for each
`GenericRuntimeException` -- so `ResourceNotFoundException` and `PermissionDeniedException` are both there.
Nothing queryable, no event, no retention beyond whatever the log shipper does.

**The shape of the fuller answer.** Everything needed exists except the last hop:

1. **An error-handler routine that posts the event to the bus.** `GenericExceptionHandler` is already the
   single funnel every refusal passes through -- one publish call there covers every service, with no
   per-endpoint work and nothing for a future endpoint to forget. It must be fail-open and off the response
   path: an audit publish that can throw, or that can slow a refusal, is worse than no audit -- the same rule
   as the meter path in CD-6.
2. **Carried on the `audit-x` topology.** The audit bus, the `auKeep` consumer, `AUDIT_BUS_ID` selection and
   topology-by-configuration are all in place already -- see
   [Esquire.AuditLoggingStack.md](Esquire.AuditLoggingStack.md). This is a new event kind on an existing bus,
   not new infrastructure, and it inherits the same off-by-default posture: a deploy with no audit config
   imposes no audit.
3. **An extra table on the keep side.** Principal (the uid), their root path at the time, requested
   kind and id, the guard that refused (**visibility / permission / domain constraint** -- the three-way
   split), resulting status, timestamp, correlation and request id.

**Not available under (a) DB triggers -- and that is not a blocker.** Two reasons, and the second is the
interesting one:

- Under **(a)** the app-side producers are off by design; triggers are database setup and the services stay
  out of it. So nothing in `GenericExceptionHandler` is running to publish from.
- More fundamentally: **a trigger fires on a row change, and a refusal changes no row.** There is nothing
  for a trigger to observe -- a refusal is defined by nothing happening. No configuration of (a) can reach
  it, now or later.

That is consistent with where the seam already sits: the `IAuditLogger` strategies are **0 / b / c / d**,
and (a) was never behind the app-side seam at all. **CD-14 lands on the seam, so it inherits the seam's
coverage exactly** -- no special case, no new asymmetry.

Practically it costs nothing. (a) is the **OKE demo** choice, taken for an always-on zero-extra-pod way to
watch user activity on the Always-Free tier; a deployment that actually wants authorization audit is
configuring b/c/d regardless. Worth stating in the docs so nobody wires (a) expecting refusals to appear in
it.

**The one thing to decide before building it.** Storing the refused id is exactly what makes the record
useful *and* exactly what the 404 was concealing -- so the audit store inherits a confidentiality
requirement the API deliberately sheds. Worth settling who may read that table before there is one; it is
plausibly narrower than who may read the rest of the audit log.

**Whether this belongs in the framework at all is genuinely open** -- a refusal in Esquire is not a
near-miss, since there is no escape hatch to widen, so it records an attempt rather than an avoided breach.
That argues for an adopter's monitoring concern. The argument the other way is that only the framework is
positioned to record it. Recorded here so the choice is made deliberately.

---

## Dependency / upgrade debt -- the time-bomb sweep 

These items **work today and fail on a future upgrade** -- silent, and only visible if you go looking. They are
collected in one place so the eventual bump is one deliberate task, not several surprise build breaks.

### CD-7 -- The startup-log deprecation check (the real deliverable)

Every JVM item below sits in plain text in the container's own startup log and nobody reads it. A CI (or smoke) check
that **fails the build on** `WARNING: .*(terminally deprecated|will be removed|restricted method)` in a service's
startup output turns the whole sweep from archaeology into a build error the day it appears. **This check is the
deliverable**; the items below are the backlog it would have caught.

### CD-8 -- The tracked upgrade-debt items

- **`sun.misc.Unsafe` -- every Java service, terminally deprecated, "will be removed."** Two callers, neither ours:
  OpenTelemetry (`opentelemetry-sdk-trace` -> `Unsafe::objectFieldOffset`, all services) and Netty
  (`netty-common` -> `Unsafe::allocateMemory`, gateway). The fix is an OTel / Netty version bump once they migrate off
  Unsafe; the day the JDK removes it, **every service stops booting**. Our own code is clean
  (`-Xlint:deprecation` reports zero deprecated-API use).
- **JEP 472 restricted native access -- resolved, kept as the pattern.** The gateway launches with
  `--enable-native-access=ALL-UNNAMED` (compose + chart). It is the template for the item above: the JVM says what it
  will break and when, in the log, and nobody reads it.
- **Java version drift: the build targets 24, the runtime is 25.** `pom.xml` sets `<java.version>24</java.version>`
  while the images are `eclipse-temurin:25-jre`. It works (24 bytecode on 25) but the two must move together -- this
  exact gap let the Java-25 JEP-472 behaviour arrive unannounced. Settle on one.
- **Floating image tags -- the build is not reproducible.** `redis:8` (a moving major) and
  `redis/redisinsight:latest`. Pin them, as every other image already is.
- **The BFF (Node) is a major behind on OpenTelemetry, worse on the exporter.** `@opentelemetry/*` core/sdk 1.30.1
  vs 2.9.0, and `exporter-trace-otlp-http` 0.57.2 vs 0.220.0 -- the component that ships the BFF's spans, where a
  protocol change breaks the first hop of every trace. Also `express` 4 -> 5 and `http-proxy-middleware` 3 -> 4 -- and
  that proxy is the `/api/*` token-relay path, so a silent change there is security-shaped.
- **Exporter-vs-target coupling (generalised).** A postgres-exporter pinned against a PG shape the DB had moved past
  fails on every scrape, silently, if no panel uses those metrics. The class is general: every exporter is coupled to
  the version of the thing it observes, and nothing checks it -- any Postgres / KeyCloak / ActiveMQ upgrade must
  re-verify its exporter.
- **The delivery pipeline's actions still target Node 20, and the runner has started forcing them.** GitHub is retiring Node 20 on the Actions runners. `deploy-oke.yml` runs `actions/setup-java@v4`, `docker/login-action@v3`, `docker/setup-buildx-action@v3` and `docker/setup-qemu-action@v3`, all of which declare Node 20 and are now executed on Node 24 with a deprecation warning on every run; `actions/setup-java@v4` carries its own notice that it receives no further updates. `ci.yml` already runs `actions/setup-java@v5`, so the sweep is the rest of `deploy-oke.yml` -- its two `setup-java` steps and the three `docker/*` steps moved together, with `actions/setup-node@v4` and the two `azure/setup-*@v4` steps checked in the same pass. A forced runtime is what this looks like before it becomes a failed run: when the runner stops shimming Node 20, the release pipeline stops and the only path to production goes with it.
- **Infra images to bump as one set** (all pinned and working; listed so it is one task, not several): Grafana,
  Prometheus, Loki, Tempo, OTel Collector, Alloy, Kafka, KeyCloak, ActiveMQ, Postgres.

### CD-34 -- An e2e sign-in that stops on the Keycloak page (recheck on the next Keycloak update)

**A known e2e failure on the docker stack, not followed to its cause.** Now and then a test signs in, the
browser starts to load the Keycloak sign-in page, and the page never finishes loading. There is no answer,
no error, and no redirect. `helpers/auth.ts` waits for that page with `waitForURL`, and after 30 seconds
the test fails.

**What was seen** (Keycloak 26.6.0, docker classic):

- 2 failures in 30 runs of spec `25-oauth-eviction`, with no retries. Spec `11-deposit` failed the same
  way at its sign-in.
- Keycloak logs nothing at that moment.
- A normal sign-in loads the page, its stylesheet, and two icons in about 10 ms.
- With a recorder that timed each Keycloak request, there were 0 failures in 110 runs. Watching it closely
  hides it.
- 600 fresh connections from the host to ports 8081 and 4200, without a browser: none stalled.

**The failure snapshot misleads.** Playwright shows the page that `afterAll` signed in, not the page that
hung. That page reads "Super Vizor", signed in, and looks like a sign-in that skipped Keycloak.

**Seen again in v2.0.5** (Keycloak 26.6.0, docker classic and compact). Spec 25 failed at its sign-in four
times in two days, each time in a full suite run, never when the spec ran alone. The step varied: the login
hint, the Keycloak URL, the name bar. The failing runs were the slow ones, most of them the first run after
a rebuild. Alone, the spec passed 46 times in a row.

**What a network log showed.** Chromium can write its own network log, with no recorder in the page. A
wrapper of `playwright.config.ts` adds the launch argument `--log-net-log=<file>`, with one file per worker
process, so a worker that restarts after a failure does not overwrite the failing one. Three full suite runs
on a freshly rebuilt docker classic, with no retries:

- Spec 25 passed in all three. Its stall was not caught.
- Spec 01 failed twice, in the first seconds after the rebuild, and the log shows the shape of the stall.
  The connection to `[::1]:4200` opens at once. The request goes out. No answer comes back. After exactly
  30.0 seconds the connection is reset (Windows error 10054). The server behind the port logs nothing.
- `ng serve` printed its address at 05:59:31. A request 33 seconds later still stalled. The next test, 30
  seconds after that, was served.
- The other 35,133 requests of the three runs had no reset and no answer slower than 5 seconds.

So a forwarded port can accept a connection and hold it with no answer while the stack is still warming up.
The same reset hit the CI run on local k8s on 2026-12-11, while the docker stack was starting beside it:
ingress-nginx logged no request at all in that window. Spec 25's stall fits this shape: no answer, nothing
logged, a fixed timeout. That is a match in shape, not a proof. Its failing request goes to Keycloak on port
8081, about two minutes into a run, not to the frontend's first page.

**What to do next time it fails.** Run the full suite with the network log on, and keep the log of the run
that fails. Find the spec 25 request that waited 30 seconds, and its host and port. If it is a forwarded
port that held a connection, the cause is in how the stack is reached, not in Keycloak.

**What to do on the next Keycloak update.** Run spec 25 thirty times with no retries, before and after the
update: `npx playwright test 25-oauth --repeat-each=30 --retries=0`. If the rate changes, the update moved
it. If it stays, the cause is on our side.

**Raised:** 2026-11-27, during v2.0.4. **Network log:** 2026-12-11, during v2.0.5.

---

## New-feature directions

Bigger directions -- new capability rather than improving what exists. Any of them can become a sprint target, and
several can run in parallel depending on interest and contributors.

### CD-9 -- Persistence beyond JPA

- Move off JPA -- adopt **DABABERE** (DataBase BEan REpository framework); compare JPA vs DBBR.
- DB API isolation: CRUID vs procedural APIs, DB messaging patterns.
- Use OpenAPI to generate the DB API -- model + queries + repository classes.
- Extend the RDBMS targets beyond Postgres / Oracle: MySQL, MS SQL, Sybase.

### CD-10 -- UI improvements (explorer + ui.lib)

- Nested-tree implementation of the same components (removes the block layout).
- Filtering / search and pagination for list views and tree views.
- An **Options / Settings** item in the logon submenu for user-level preferences: reset stored resize cookies,
  show/hide "deleted" entities, force bizTree cache validation.
- A **permission** sysadmin tool (manage roles and permissions).
- A **custom-parameters** sysadmin tool (manage the custom-field dictionary -- the entity dictionary's custom side).

### CD-33 -- ui.lib dialogs: ESC is ignored while focus sits on a disabled button

**A known bug in `esquire.ui.lib`, accepted for v2.0.0.** The Access Profile dialog and the Details
dialog open with focus on a button that is still disabled. ESC does nothing until the user moves focus
to another control.

**Why it happens.** Both dialogs open non-modal, with no focus trap. They move focus inside on their own,
with `btnClose.focus()` on open, so that their ESC listener can catch the key. A disabled button cannot
take focus. While the data is still loading the button is disabled, the call does nothing, and focus
stays outside the dialog.

**Why only on a slow network.** On a local stack the data arrives at once and the button is enabled in
time. On OKE it is not. The e2e test `07-details` (Details dialog closes with ESC) passes on every
local stack and fails on OKE every time.

**The same class as U1** (v1.2.11), which fixed one way focus missed the dialog: an editable entity had
no `#btnClose` at all. This is the other way: the button is there but disabled at open.

**The fix belongs in ui.lib**, and ships as a ui.lib release: focus a control that is enabled at open,
or move focus in again once loading ends.

**Raised:** 2026-10-18, the v2.0.0 OKE e2e run.

### CD-35 -- The Explorer on the socket

blinkyPostern serves money commands over a WebSocket, and blinky is its client for programs and the command line.
The Explorer still sends every money command over REST. The browser could open the socket too.

- The browser holds only a session cookie, never the token. So the BFF has to read the session at the upgrade
  request and pass the token on, the way it does for `/api/*`.
- explorer `backend` and `frontend`; a TypeScript client with the same interface as blinky's `IBlinkyClient`.

What it would cost: a second path for the same commands in the browser, and a socket held per open Explorer tab.
Two more costs come from how the postern signs in:

- The browser cannot read a refused sign-in. The postern answers 401 or 403 in place of the upgrade, and a
  browser sees only that the socket failed, not why.
- The socket closes with 1008 when its token runs out. The browser holds no token, so it cannot send a token
  frame. The BFF holds the token, so it would have to put a token frame with a fresh token into the socket's
  stream before the old one runs out.

What it would give: the money dialogs could send several commands without waiting for each answer.

### CD-24 -- Biz-domain isolation: the account's fast state kept apart from the account as an entity

**An account carries two states at once, and they have different meanings and different behaviour.** The
ENTITY state is name, description, status and a place in the tree: it changes at human pace, it is what the
tree shows, and it is what the tree cache mirrors. The BIZ state is the balance and the transactions behind
it: it changes at transaction pace, it belongs to the accounting domain, and no part of it appears in the
tree. Two states, two rhythms, two audiences.

**They share one row and one counter today.** `esq_account` holds both faces and a single `acc_change_no`
counts both. bizTree caches that number, because the entity face IS a tree node -- so a deposit raises a
number the tree cache is watching, for a field the tree does not hold.

**The paradigm: give each state its own.** The account as an entity keeps its own change number and its own
slow life. The account as a business-domain object gets its own state and its own number. The two never
share a counter, because they never meant the same thing.

**What it settles.** The entity number moves only when the entity moves, so what bizTree caches stays exact
without a single extra message on the entity broadcast, and a sweep after a transaction has nothing to
disagree about. The account transaction path stays as quiet as it is now, and stays right.

**Draft shape:**: a virtual kind.** A `biz-account` kind, served by auKeep with only the business
updates for the account and carrying a `biz-change-no`. An account action bumps that number and only that
number; `acc_change_no` is left to the entity.

**Full shape: a table of its own, one-to-one, the way a user already has one.** The pattern is in
the schema already. `ESQ_USER` holds the user as an entity; `ESQ_AUTH` holds the access profile
one-to-one beside it -- `AU_USR_PK BIGINT ... 'User primary key, one-to-one FK'` -- with its own
`AU_CHANGE_NO`, its own service (keySmith), its own `ESQ_AUTH_LOG` and trigger, and no presence in the
tree cache. A second state of the same subject, isolated completely.

`ESQ_ACCOUNT` today carries both faces in one row: `ACC_ID`, `ACC_STATUS`, `ACC_DESC`, `ACC_USR_PK` are
the entity, `ACC_BALANCE` (and arguably `ACC_CCY`, `ACC_FUNDED_DT`) are the domain, and one
`ACC_CHANGE_NO` counts them both. Giving the domain its own one-to-one table -- its own change number,
its own log and trigger, owned by pacMan's `acct` and audited by auKeep -- leaves `ESQ_ACCOUNT` genuinely
static, which is what the tree cache assumes about it.

**What that costs, named honestly.** It is schema work: a new table, a new log table, a trigger, a dedup
index, and `ACC_BALANCE` leaving `ESQ_ACCOUNT` and `ACCL_BALANCE` leaving `ESQ_ACCOUNT_LOG`. A release
that both ADDS and REMOVES schema ships as two patches -- additive under the old release, deploy, then
the drops -- and the ERD moves with it. Which columns are domain and which are entity is a decision, not
a reading: the balance is clear, the currency and the funded date are not.

**Open in the draft:** where the biz number lives (a column on `esq_account`, or state of its own); the kind
id for `biz-account` and how it meets the kind-validation rule; whether auKeep writes a log of its own or
tags the existing account log with the kind.

**Raised:** 2026-08-26. A sprint of its own, not a task inside one. Related: **CD-11**, which
redesigns the same processor around per-account concurrency.

---
### CD-11 -- pacMan -> pacMaxRay (event-driven account processor)

The accounting engine redesigned around per-account concurrency and an open, messaging-first surface:

- **pacMax + xy-/xx-Ray** -- a multithreaded, event-driven account-transaction processor.
- One **virtual thread per account**, a queue as the entry point to each account; an **LMAX ring (Disruptor)**
  distributes events from the messaging bus to the account thread (multi-producer -> multi-consumer).
- An **object DB** as the single place for account-state synchronization; an M2M snapshot schema.
- Replication thread(s) for account-change events (logs, account, transaction); `xyRay -> Kafka (or any fan-out
  stream) -> xxRay -> (esq2025, logs, transactions)`.
- **Messaging-only access to pacMax**, and a **WebSocket / async-media facade** (open architecture) as its front.
  The messaging half exists since v2.0.1: paacMan runs pacMan's code and takes the account commands from the
  gateway over Herald's request/response bus instead of HTTP. It is a messaging front for today's processor; the
  processor this item redesigns (a thread per account, the ring, the object DB) is not built.
  The WebSocket half exists since v2.0.4, as its own service rather than in the BFF: blinkyPostern takes money
  commands over a socket and sends them on the bus ([Esquire.WebSocket.md](Esquire.WebSocket.md)). The browser
  on that socket is CD-35.

---

## Completed

Kept as headings only, so the numbering stays a stable reference: a CD number is never reused, and a
finding that cites one still resolves. What each delivered is documented in the design docs, not here.

### CD-2 -- A per-entity change number (out-of-order-safe apply, ordered audit, simpler dedup) (Completed)

Delivered in v1.2.12.

### CD-12 -- "Mesnie": running several services under one roof, to cut the pod count (Completed)

Delivered in v1.2.13, with gateWard alongside it.

### CD-13 -- A freshness guard on the synchronized identity claims (Completed)

Discharged in v2.0.3: KeyCloak holds no Esquire claims, so there is nothing left to guard.

