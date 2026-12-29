
---

# Esquire Application Frameworks(tm) 2.0

<img src="./helm.svg" alt="Rod logo" align="left" width="256" height="256">

***Every framework promises "you write only business logic". Esquire is the one where nothing else is left to
write.***

Esquire is a **business entity framework** — the structural backbone for any backoffice system. It organizes
people, organizations, and resources in a single tree, and runs your business operations against it.

What you write is the domain: place an entity on the tree and describe what it *means* — its fields, its rules,
its commands. Storage, identity and sign-in, permissions, the messaging between services, the audit trail,
metrics, logs and traces are in the framework already, and already wired to each other. **Three things make that
possible.**

**Tree-shaped authorization.** Authorization comes from the tree itself, in two dimensions at once: **role-based
rules** for what a user may *do*, and **tree-based scope** for what a user may *see*. A user's position resolves
both, on every read and every write — so there is no permission filter to write by hand, and none to forget.

**The server defines the UI.** Describe what an entity *means* — its fields, its rules, its commands — and the
server serves that description. The **administration UI** that ships with Esquire **renders it at runtime**, so
a new field is a change to the description and not to the frontend code. That same UI is the worked example of
using the REST API: any end-user app you write yourself reads the same descriptions the same way.

**Open, portable architecture.** The parts are the **widely used stack** — a relational database, Spring Boot,
Node.js with Angular, Grafana/Prometheus — and none of them is a commitment: the database dialect and the
message broker are settings. The same code and the same settings run as nine programs, as six, or as five, on
a laptop, on Kubernetes, or in the cloud. The shape is a deployment choice, and nothing about the framework
changes with it.

**Only the domain to develop: the proof.** The Esquire services are published as finished images. They carry no
business domain, only a small mock one, so they start and run on their own. A domain is built on top of them, apart from
the framework. The example is a simplified accounting, in a repository of its own,
[esquire.pacman](https://github.com/mir0n-pro/esquire.pacman): onboarding, profile maintenance, permissions, and
accounts. Its build takes the published images and adds the library of the domain to the services that run domain code.
That is one extra layer for each such image, and nothing more. How to build your own, step by step:
[Esquire domain customization](doc/Esquire.DomainCustomization.md).

**What it does not do.** Esquire is a framework for developers who build platforms. It is not a no-code tool, not a
hosted service, and not an ERP. It gives you no workflow automation, reporting dashboards, or content management. It
does not replace your database, your message broker, or your identity server; it brings them together into one working
system. The user interface it ships is for administration. An application for your end users is yours to write, over the
same API.

**It is running, not promised.** The stack is used to the end of what it can do: a REST and event-driven engine,
messaging that is not tied to a vendor, every service redundant across machines, and metrics, logs, and traces that can
be switched on in any environment. The live demo runs on **Oracle OKE**, and a pipeline releases it.

**See it live: [esquire.mir0n.pro](https://esquire.mir0n.pro).** Sign in, browse the tree, run the operations. The
framework also ran on **Amazon EKS**; that deployment is turned down until it is renewed on the 2.0 line.

---
> 
> **v2.0.6: a domain of your own, step by step.** The repository of the framework now holds the framework only. It runs
> with a mock domain, and it publishes its images and its common library. The demonstration domain, pacMan, moved to
> [esquire.pacman](https://github.com/mir0n-pro/esquire.pacman) with its services, its tests, its deployments, and the
> pipeline that brings the whole system to the public site. pacMan reads no source of the framework: it puts its library
> on the published images. The main result is a guide, [domain customization](doc/Esquire.DomainCustomization.md): 15 steps
> from an empty project to a running domain, with pacMan as the example. The price is an order: a change in the
> framework has to be published before a domain can use it.
> 
> The 1.2 line goes on in parallel. Its last release is
> [v1.2.16](https://github.com/mir0n-pro/esquire.services/tree/release/v1.2.16?tab=readme-ov-file).
> 
> What comes next on this line is in the [plan](doc/v2.0.x.Planning.md). See [Release History](#release-history).

---

## Installation

Esquire runs as a whole framework on your own machine — the services, the browser tier, the
messaging bus, a seeded demo database, and identity, all together. Two step-by-step routines bring up
the same application, each with an optional one-click view of what the running system is doing:

- **[Install & Run — Docker sandbox](doc/install/Docker.md)** — the fast single-instance stack: build,
  start, open the browser.
- **[Install & Run — Local Kubernetes](doc/install/LocalK8s.md)** (Docker Desktop) — the same
  application in its redundant deploy shape, every service running twice.

Both seed a demo organization tree with its users, so there is something to click through the moment it is up.
They run the mock domain: organizations and users. The system with the accounting example is started from
[esquire.pacman](https://github.com/mir0n-pro/esquire.pacman), which has the same scripts. Background, the architecture, and the developer workflow are in
[Developer Setup](doc/Esquire.DevSetup.md).

---

## Project Structure

| Repository | Description |
|---|---|
| [esquire.services](https://github.com/mir0n-pro/esquire.services) | Backend microservices and API gateway |
| [esquire.explorer](https://github.com/mir0n-pro/esquire.explorer) | The browser side of the domain example: the entity tree explorer, its dialogs, and its backend |
| [esquire.ui.lib](https://github.com/mir0n-pro/esquire.ui.lib) | Shared Angular UI library (`@mir0n-pro/esquire.ui`) |
| [esquire.db.seed](https://github.com/mir0n-pro/esquire.db.seed) | Database schema and seed scripts (Oracle and Postgres) |
| [esquire.pacman](https://github.com/mir0n-pro/esquire.pacman) | The demonstration domain: the accounts, their services, and the deployments of the whole system |
| [armoury](https://github.com/mir0n-pro/armoury) | The utility library, the recoverable cache and the load-test harness Esquire is built on |
| [herald](https://github.com/mir0n-pro/herald) | The messaging bus and its transports, which carry Esquire's events and commands |

---

## Release History

**[Releases.md](Releases.md)** -- every version, plus the milestone reports across all five repositories.

**[release_notes.txt](doc/release_notes.txt)** -- the release notes, newest first: the 2.0 line, then the whole 1.2 history.

**[report_v2.0.6.md](doc/reports/report_v2.0.6.md)**: the report of this release.

---

## Documentation

### Architecture & Design
- [Esquire Messaging Bus — the vendor-agnostic bus subframework](https://github.com/mir0n-pro/herald/blob/main/doc/Herald.MessagingBus.md) *(topology catalog, x-rod frontend, and a pluggable transport-provider SPI: tp-activemq / tp-kafka / tp-redis / tp-sqns / tp-kinesis)* — suite: [how Esquire uses the bus](doc/Esquire.Messaging.md), [message structure](https://github.com/mir0n-pro/herald/blob/main/doc/Herald.MessagingBus.MessageStructure.md), [integration guides](https://github.com/mir0n-pro/herald/blob/main/doc/Herald.MessagingBus.Guides.md), [design Q&A](https://github.com/mir0n-pro/herald/blob/main/doc/Herald.MessagingBus.Q&A.md), [continuing development](https://github.com/mir0n-pro/herald/blob/main/doc/Herald.MessagingBus.ContinuingDev.md)
- [Observability Stack](doc/Esquire.ObservabilityStack.md) *(metrics, tracing, and logging as common tooling)* — suite: [logging strategy](doc/Esquire.ObservabilityStack.Logging.md), [Grafana dashboards guide](doc/Esquire.GrafanaGuide.md)
- [Authentication & Authorization -- the tree-shaped security model](doc/Esquire.Auth.md) *(the login id in the token, the claims from keySmith; the keySmith / kcMaster / KeyCloak collaboration; `ep_path` visibility + role-based authority)* -- suite: [token patterns](doc/Esquire.Auth.TokenPatterns.md) (the patterns weighed for the edge, and why the token carries the login id only) and [keySmith credential routines](doc/Esquire.Auth.keySmithRoutine.md)
- [The WebSocket: the blinky socket, from sign-in to answer](doc/Esquire.WebSocket.md) *(blinkyPostern and its client blinky: the sign-in, the frames, the two ways to reach the socket, the settings, the load test, and what was measured)*
- [bizTree — Taijitu Recoverable Cache Architecture](doc/Esquire.BizTree.md) *(the Supreme Ultimate Cache: two-monad anti-entropy double-buffer + night-watch sweep)*
- [Aggregation](doc/Esquire.Aggregation.md) *(several services in one process: how to decide, how a service joins Mesnie, and the limits)*
- [Entity Status](doc/Esquire.EntityStatus.md) *(from a letter in the database to an icon in the tree, and what a domain writes to have statuses of its own)*
- [Audit Logging Stack](doc/Esquire.AuditLoggingStack.md) *(pluggable audit seam over the generic keep engine; selectable strategies, ActiveMQ / Kafka / Redis / Amazon Kinesis transport, the auKeep consumer service)*
- [High Availability](doc/Esquire.HighAvailability.md) *(replica topology, the resilience budget, and how each delivery channel survives duplication)*
- [Design Q&A](doc/Esquire.Q&A.md) *(cross-cutting design questions and how they were resolved)*

### Domain & Data Model
- [Entity Dictionary](doc/EntityDictionary.md) *(what an entity says about itself: its fields, labels, allowed values, defaults, and how the screens are built from them; the full kind enumeration is its appendix)*
- [Database Dictionary](doc/DatabaseDictionary.md)
- [Domain Customization](doc/Esquire.DomainCustomization.md) *(how to put a domain on Esquire: the ideas, then 15 steps with pacMan as the example)*

### Testing
- [Testing Stack — frameworks, scope, coverage](doc/Esquire.TestingStack.md) *(every framework in use across all Esquire projects, what it covers, current test counts)*
- [Haubergeon — Gatling harness reference](doc/Esquire.Haubergeon.md)

### Deployment & Setup
- [Developer Setup](doc/Esquire.DevSetup.md) *(local build, the docker stack, and the cloud setup for Oracle OKE and Amazon EKS)*
- [CI/CD — Automated Build and Release Pipeline](doc/Esquire.GitHubActions.md) *(what runs in which repository: build and test on every change, the publish of the framework, the local deployment, and the cloud release that a person approves)*
- [Configuration Reference — every service parameter, logging, gateway routes, audit-logging modes/options](doc/services.configuring.md)

### AWS
- [CloudWatch for Esquire](doc/research/CloudWatch.for.Esquire.md) *(AWS-native observability: what it supports, what it costs)*
- [Cognito for Esquire](doc/research/Cognito.for.Esquire.md) *(AWS-native identity: what it would take, and why not yet)*

### Development Process
- [Development Process](doc/Esquire.DevProcess.md) *(the sprint lifecycle, the documentation routine, and the release flow)*
- [The Process in Scrum Terms](doc/Esquire.Scrum.Process.md) *(the same process in Scrum vocabulary, with the numbers from the four repositories behind every claim)*
- [Continuing Development](doc/Esquire.ContinuingDev.md) *(cross-cutting backlog and deferred design notes)*

### Value Proposition & Roadmap
- [Esquire Application Frameworks — What, Why, and for Whom](doc/Esquire.Vision.md)
- [v2.0.x Goals](doc/v2.0.x.Goals.md) *(the goal of the 2.0 line, its horizons, and what Esquire is)*

---

## Component Model

![Component Model](doc/media/ComponentModel.svg)

The light orange parts are the domain: pacman, the accounting example. Domain logic is pluggable. It is a
library of its own, **pacman.lib**, and each service that runs domain code loads it next to its own.

---

The two gates, the **gateway** and **blinkyPostern**, the six backend **services** (bizTree, enyMan, paacMan, keySmith, kcMaster, auKeep), and the
**BFF** each run **redundant, with (optional) autoscale**, for high availability — spread across separate
nodes so losing one keeps the site up. The databases, Keycloak, the message broker, and the Session Store
run as a single instance here; each is a third-party platform that brings its **own** high-availability
(clustering / replication), set up by the operator when wanted — outside Esquire's concern.

<table style="width: 100%; table-layout: fixed;">
  <tr></tr>
  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr></tr>
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>Esq2025</b></td>
        <td style="width: 8%;"><img src="./doc/logo/postgres.svg" alt="postgres logo" title="PostgreSQL" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/oracle.svg" alt="oracle logo" title="Oracle Database" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/RDS-cd.svg" alt="Amazon RDS logo" title="Amazon RDS" valign="middle" height="24"></td>
        <td style="width: 100%;"><img src="./doc/logo/aurora-cd.svg" alt="Amazon Aurora logo" title="Amazon Aurora" valign="middle" height="24"></td>
      </tr>
    </table>
    The database; persistent store for all entity data,
       transactions, permissions, configuration parameters, and the audit log (when triggers are enabled).
       <br><br>Supported databases: Postgres, Oracle. With AWS you can use RDS for PostgreSQL or
       Aurora PostgreSQL.
  </td></tr>

  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>Esq2025 audit</b></td>
        <td style="width: 8%;"><img src="./doc/logo/postgres.svg" alt="postgres logo" title="PostgreSQL" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/oracle.svg" alt="oracle logo" title="Oracle Database" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/RDS-cd.svg" alt="Amazon RDS logo" title="Amazon RDS" valign="middle" height="24"></td>
        <td style="width: 100%;"><img src="./doc/logo/aurora-cd.svg" alt="Amazon Aurora logo" title="Amazon Aurora" valign="middle" height="24"></td>
      </tr>
    </table>
    Optional, the database (Postgres or Oracle); persistent store for the entity audit log (<code>*_log</code> tables).
  </td></tr>

  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr></tr>
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>Herald Messaging Bus</b></td>
        <td style="width: 8%;"><img src="./doc/logo/herald.5.svg" alt="Herald logo" title="Herald: the messaging library" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/activemq.svg" alt="ActiveMQ logo" title="ActiveMQ: a message broker" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/redis.svg" alt="Redis logo" title="Redis" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/kafka.svg" alt="Kafka logo" title="Apache Kafka" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/MQ-cd.svg" alt="Amazon MQ logo" title="Amazon MQ" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/sns-cd.svg" alt="Amazon SNS logo" title="Amazon SNS" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/sqs-cd.svg" alt="Amazon SQS logo" title="Amazon SQS" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/kinesis-cd.svg" alt="Amazon Kinesis logo" title="Amazon Kinesis" valign="middle" height="24"></td>
        <td style="width: 100%;"><img src="./doc/logo/msk-cd.svg" alt="Amazon MSK logo" title="Amazon MSK: managed Kafka" valign="middle" height="24"></td>
      </tr>
    </table>
    Five logical channels:
       <br> - <i>Request-Response Bus</i> -- carries the account commands (deposit, withdrawal, transfer,
         account reads) from the gateway and blinkyPostern to paacMan, and each answer back to the copy that
         sent it. It also carries the gates' question to keySmith: what may this user do
       <br> - <i>IAM Request-Response Bus</i> -- carries sign-in commands (create / update / delete user)
         from keySmith to kcMaster, and acknowledgement replies back
       <br> - <i>Entity Broadcast Bus</i> -- enyMan and paacMan publish entity change events on every mutation;
         bizTree and other interested consumers subscribe
       <br> - <i>Claim Broadcast Bus</i>: keySmith and enyMan tell every gateway and postern copy that a
         user's roles or place changed, so the next request reads the new ones
       <br> - <i>Audit Broadcast Bus</i> -- optional (off by default); the entity-updating services (enyMan, paacMan, keySmith)
         publish each committed change event.
       <br><br>Supported messaging vendors / brokers: ActiveMQ, Kafka or Redis. With AWS you can use
         SNS, SQS, Kinesis, MQ for ActiveMQ or MSK (managed Kafka).
  </td></tr>

  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>paacMan</b></td>
        <td style="width: 8%;"><img src="./doc/logo/java.svg" alt="Java logo" title="Java" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/spring-boot.svg" alt="Spring Boot logo" title="Spring Boot" valign="middle" height="24"></td>
        <td style="width: 100%;"><img src="./doc/logo/pac-man.svg" alt="paacMan logo" title="paacMan: the accounting service of the domain example" valign="middle" height="24"></td>
      </tr>
    </table>
    Domain specific: the accounting service of the domain example. Primitive Accounting Manager; manages
       account balance operations: deposit, withdrawal, cross-currency transfer. It takes its commands from
       the gateway and blinkyPostern over the Request-Response Bus.
       <br><br>paacMan runs pacMan's code, but takes its commands from the Request-Response Bus instead
       of HTTP. Every HTTP call between services costs time: a connection, the servlet chain, a second token
       check. Processing a business request has to be fast. HTTP is the first bottleneck removed.
  </td></tr>

  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr></tr>
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>bizTree</b></td>
        <td style="width: 8%;"><img src="./doc/logo/java.svg" alt="Java logo" title="Java" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/spring-boot.svg" alt="Spring Boot logo" title="Spring Boot" valign="middle"  height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/h2.svg" alt="H2 logo" title="H2: the in-memory cache database" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/bizTree.svg" alt="bizTree logo" title="bizTree: the entity tree cache service" valign="middle" height="24"></td>
        <td style="width: 100%;"><img src="./doc/logo/pacman.lib.svg" alt="pacman.lib logo" title="pacman.lib: the domain business logic plugin" valign="middle" height="24"></td>
      </tr>
    </table>
    The entity tree service; maintains an H2 database in-memory cache of the business entity
       tree; serves tree navigation to the frontend; stays current by consuming the broadcast bus.
       A <b>recoverable cache service</b>: a two-buffer anti-entropy design whose periodic
       night-watch rebuilds a shadow from the database, compares the two, and self-heals any drift —
       so an event missed while the service was down is reconciled automatically, with no restart.
  </td></tr>

  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>enyMan</b></td>
        <td style="width: 8%;"><img src="./doc/logo/java.svg" alt="Java logo" title="Java" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/spring-boot.svg" alt="Spring Boot logo" title="Spring Boot" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/enyMan.svg" alt="enyMan logo" title="enyMan: the entity manager" valign="middle" height="28"></td>
        <td style="width: 100%;"><img src="./doc/logo/pacman.lib.svg" alt="pacman.lib logo" title="pacman.lib: the domain business logic plugin" valign="middle" height="24"></td>
      </tr>
    </table>
    Entity Manager; manages organizations and users; handles create, update, delete,
       and move operations; publishes entity change events to the entity broadcast bus, and also
       receives from it — a two-way link, so the redundant copies stay coordinated, each aware of the
       entity changes the other makes.
  </td></tr>

  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr></tr>
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>keySmith</b></td>
        <td style="width: 8%;"><img src="./doc/logo/java.svg" alt="Java logo" title="Java" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/spring-boot.svg" alt="Spring Boot logo" title="Spring Boot" valign="middle" height="24"></td>
        <td style="width: 100%;"><img src="./doc/logo/keySmith.svg" alt="keySmith logo" title="keySmith: roles and permissions" valign="middle" height="40"></td>
      </tr>
    </table>
    The access profile service; keeps each user's login, email, roles and sign-in state; serves access
       profiles to the frontend; answers the gates on the Request-Response Bus when they ask what a caller may do;
       publishes sign-in changes to the IAM bus, and tells the gateways over the Claim Broadcast Bus when a user's
       rights change.
  </td></tr>

  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>kcMaster</b></td>
        <td style="width: 8%;"><img src="./doc/logo/java.svg" alt="Java logo" title="Java" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/spring-boot.svg" alt="Spring Boot logo" title="Spring Boot" valign="middle" height="24"></td>
        <td style="width: 100%;"><img src="./doc/logo/kcMaster.svg" alt="kcMaster logo" title="kcMaster: the Keycloak user writer" valign="middle" height="24"></td>
      </tr>
    </table>
    Keycloak IAS sync coordinator; the only service that writes to Keycloak directly;
       consumes sign-in commands from the IAM bus and executes create / update / delete in the IAM: the
       login, the email and the sign-in state. Esquire's own data stays in Esq2025.
  </td></tr>

  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr></tr>
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>auKeep</b></td>
        <td style="width: 8%;"><img src="./doc/logo/java.svg" alt="Java logo" title="Java" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/spring-boot.svg" alt="Spring Boot logo" title="Spring Boot" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/keep.svg" alt="auKeep logo" title="auKeep: the audit consumer" valign="middle" height="24"></td>
        <td style="width: 100%;"><img src="./doc/logo/pacman.lib.svg" alt="pacman.lib logo" title="pacman.lib: the domain business logic plugin" valign="middle" height="24"></td>
      </tr>
    </table>
    Optional, the audit consumer service, writes audit events to the <code>*_log</code> tables.
  </td></tr>

  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>Redis DB</b></td>
        <td style="width: 100%;"><img src="./doc/logo/redis.svg" alt="Redis logo" title="Redis" valign="middle" height="24"></td>
      </tr>
    </table>
    Optional, the alternative non-SQL (document-DB) audit sink; the Redis stream itself holds the
       audit trail (the stream <i>is</i> the log). Feeding it from the Kafka transport needs one extra component, a
       <b>Kafka Connect Redis Sink</b>
       <img src="./doc/logo/kafka.svg" alt="Kafka logo" title="Apache Kafka" valign="middle" height="16">.
  </td></tr>

  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr></tr>
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>gateway</b></td>
        <td style="width: 8%;"><img src="./doc/logo/java.svg" alt="Java logo" title="Java" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/spring-boot.svg" alt="Spring Boot logo" title="Spring Boot" valign="middle" width="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/gateway.svg" alt="Gateway logo" title="gateway: the REST API gate" valign="middle" width="24"></td>
        <td style="width: 100%;"><img src="./doc/logo/pacman.lib.svg" alt="pacman.lib logo" title="pacman.lib: the domain business logic plugin" valign="middle" height="24"></td>
      </tr>
    </table>
    Spring Cloud Gateway; the API router; routes requests to the appropriate
       backend service by path and entity kind; validates JWT tokens on every request. The token names the
       caller; the gateway asks keySmith over the message bus what that caller may see and do, keeps the answer in a cache, and
       passes it to the services with the request. Reachable two ways: in-cluster
       from the BFF on <code>/api/*</code>, and externally at <code>https://api.esquire.mir0n.pro</code> —
       the <code>public REST API</code> for non-browser callers.
  </td></tr>

  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr></tr>
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>blinkyPostern</b></td>
        <td style="width: 8%;"><img src="./doc/logo/java.svg" alt="Java logo" title="Java" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/spring-boot.svg" alt="Spring Boot logo" title="Spring Boot" valign="middle" width="24"></td>
        <td style="width: 100%;"><img src="./doc/logo/blinkyPostern.svg" alt="blinkyPostern logo" title="blinkyPostern: the WebSocket gate of the domain example" valign="middle" width="24"></td>
      </tr>
    </table>
    Domain specific: the WebSocket gate of the domain example, next to the gateway. A caller signs in once per socket with a
       token; the postern asks keySmith what that caller may do, as the gateway does, and lets in only a
       holder of the app role BLINKY. Each money command on the socket goes on the Request-Response Bus
       to paacMan, and the answer comes back on the same socket. Reachable at
       <code>wss://blinky.esquire.mir0n.pro/socket</code>. Its client, <b>blinky</b>, is a Java library with
       a command line. See <a href="doc/Esquire.WebSocket.md">the WebSocket</a>.
  </td></tr>

  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>Keycloak</b></td>
        <td style="width: 100%;"><img src="./doc/logo/keycloak.svg" alt="Keycloak logo" title="Keycloak: the identity server" valign="middle" height="24"></td>
      </tr>
    </table>
    External IAM; signs users in and issues JWT access tokens that name the user; holds the login, the
       email and the credential, including TOTP, and no Esquire data; runs as a containerized service.
  </td></tr>

  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr></tr>
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>Esquire Explorer Backend</b></td>
        <td style="width: 100%;"><img src="./doc/logo/node.js.svg" alt="Node.js logo" title="Node.js" valign="middle" height="24"></td>
      </tr>
    </table>
    Node.js BFF tier — Backend-for-Frontend; the <br>administrative GUI entry point</b>
       at <code>https://esquire.mir0n.pro</code>. 
       Owns the OIDC code+PKCE flow with Keycloak
       (<code>/auth/login</code>, <code>/callback</code>, <code>/logout</code>, <code>/me</code>); 
       proxies <code>/api/*</code>to the gateway with bearer
       injection; caches static entity dictionaries (<code>/esq-kinds</code>, <code>/esq-dictionary</code>) per pod,
       shared across users; bakes the Angular SPA into its image at build time and serves it on <code>/</code>.
       The  browser never sees the access token — it holds an opaque session cookie. When run redundant, login
       sessions are kept in the <b>Session Store</b> so any copy can serve any request.
  </td></tr>

  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>Session Store</b></td>
        <td style="width: 100%;"><img src="./doc/logo/redis.svg" alt="Redis logo" title="Redis" valign="middle" height="24"></td>
      </tr>
    </table>
    Optional; a Redis instance holding the BFF's login sessions, so the redundant BFF copies share them —
       any copy can serve any request. Only needed when the BFF runs as more than one copy; distinct from the
       audit-sink Redis.
  </td></tr>

  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr></tr>
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>Esquire Explorer Frontend</b></td>
        <td style="width: 8%;"><img src="./doc/logo/node.js.svg" alt="Node.js logo" title="Node.js" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/angular.svg" alt="Angular logo" title="Angular" valign="middle" height="24"></td>
        <td style="width: 100%;"><img src="./doc/logo/esquire.svg" alt="Esquire logo" title="esquire.ui: the Esquire UI library" valign="middle" height="24"></td>
      </tr>
    </table>
    Domain specific: the domain example's GUI. Its Esquire part is the <code>@mir0n-pro/esquire.ui</code>
       library; the accounting dialogs and dictionary handling are the domain's own.
       Angular SPA — the user-facing tree explorer and operations UI; consumes the <code>@mir0n-pro/esquire.ui</code> library;
       communicates only with the BFF via same-origin <code>/auth/*</code> and <code>/api/*</code>, never directly with the gateway or Keycloak.
       Shipped baked into the BFF image; one deployable.
  </td></tr>

  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>Public REST API</b></td>
        <td style="width: 8%;"><img src="./doc/logo/hauberk.svg" alt="Hauberk logo" title="hauberk: the load and smoke test module" valign="middle" height="24"></td>
        <td style="width: 100%;"><img src="./doc/logo/gatling.svg" alt="Gatling logo" title="Gatling: the load test engine" valign="middle" height="24"></td>
      </tr>
    </table>
    Exposed for gatling-based load / smoke harnesses and other integrations.
  </td></tr>

  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>Public WebSocket API</b></td>
        <td style="width: 8%;"><img src="./doc/logo/blinky.svg" alt="blinky logo" title="blinky: the WebSocket CLI client" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/hauberk.svg" alt="Hauberk logo" title="hauberk: the load and smoke test module" valign="middle" height="24"></td>
        <td style="width: 100%;"><img src="./doc/logo/gatling.svg" alt="Gatling logo" title="Gatling: the load test engine" valign="middle" height="24"></td>
      </tr>
    </table>
    The money-command socket of blinkyPostern, for the blinky CLI client and the gatling-based load test.
       One sign-in per socket with a bearer token. See <a href="doc/Esquire.WebSocket.md">the WebSocket</a>.
  </td></tr>
</table>

**The three public hosts at a glance:**

| Host | Purpose | Auth shape | Who talks to it |
|---|---|---|---|
| `esquire.mir0n.pro` | Administrative GUI (BFF + SPA) | OIDC code+PKCE -> opaque session cookie | Humans in a browser |
| `api.esquire.mir0n.pro` | Public REST API (gateway direct) | Bearer JWT on every request | Service-to-service callers, integrations, load / smoke harnesses |
| `blinky.esquire.mir0n.pro` | Public WebSocket API (blinkyPostern direct) | Bearer JWT once per socket | The blinky CLI client, the socket load test |


**Observability Stack**

Every piece below is open-source, and any of it can be swapped out — no lock-in, the same rule as the rest of the platform.
<img src="doc/media/o11yStack.png" alt="Observability Stack" width="600">

<table style="width: 100%; table-layout: fixed;">
  <tr></tr>
  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
        <tr></tr>
        <tr>
        <td style="width: auto; white-space: nowrap;"><b>Postgres Exporter</b></td>
        <td style="width: 8%;"><img src="doc/logo/prometheus_logo.svg" alt="Prometheus logo" title="Prometheus: metrics" valign="middle" height="24"></td>
        <td style="width: 100%;"><img src="doc/logo/postgres.svg" alt="Postgres logo" title="PostgreSQL" valign="middle" height="24"></td>
      </tr>
    </table>
    Turns the database's own statistics into numbers the metrics store can read.
  </td></tr>

  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>Prometheus</b></td>
        <td style="width: 100%;"><img src="doc/logo/prometheus_logo.svg" alt="Prometheus logo" title="Prometheus: metrics" valign="middle" height="24"></td>
      </tr>
    </table>
    The metrics store — collects the numbers (rates, timings, counts) from every service and keeps their history.
  </td></tr>
  
  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr></tr>
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>OpenTelemetry Collector</b></td>
        <td style="width: 100%;"><img src="doc/logo/OTelCollector.png" alt="OpenTelemetry Collector logo" title="OpenTelemetry Collector: traces" valign="middle" height="24"></td>
      </tr>
    </table>
    The traces hub — a separate service that gathers each request's trace from every service, passes it to the trace store, and builds the live map of which service calls which.
  </td></tr>
  
  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>Grafana Tempo</b></td>
        <td style="width: 100%;"><img src="doc/logo/tempo_logo.svg" alt="Tempo logo" title="Grafana Tempo: traces" valign="middle" height="24"></td>
      </tr>
    </table>
    The trace store — keeps each request's end-to-end trace, found by the same id as its logs.
  </td></tr>
  
  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr></tr>
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>Grafana Alloy</b></td>
        <td style="width: 100%;"><img src="doc/logo/alloy_icon.png" alt="Alloy logo" title="Grafana Alloy: the log collector" valign="middle" height="24"></td>
      </tr>
    </table>
    The log collector — gathers the log lines from every service and passes them to the log store.
  </td></tr>
  
  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>Grafana Loki</b></td>
        <td style="width: 100%;"><img src="doc/logo/loki_icon.svg" alt="Loki logo" title="Grafana Loki: logs" valign="middle" height="24"></td>
      </tr>
    </table>
    The log store — keeps all the logs, searchable, and serves them to the dashboard.
  </td></tr>

  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr></tr>
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>Grafana</b></td>
        <td style="width: 100%;"><img src="doc/logo/grafana_icon.svg" alt="Grafana logo" title="Grafana: dashboards" valign="middle" height="24"></td>
      </tr>
    </table>
    The one screen — dashboards for logs, traces, and numbers together; because everything shares one id, a log line, its trace, and its numbers are one click apart.</td></tr>
  </td></tr>
</table>

For how the pieces connect — the protocols, the ports, and the full detail — see the [Observability Stack](doc/Esquire.ObservabilityStack.md) design doc.

**AWS Observability Stack**

Running on AWS, the same three signals can go to Amazon's own tools instead.

<table style="width: 100%; table-layout: fixed;">
  <tr></tr>
  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr></tr>
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>AWS X-Ray</b></td>
        <td style="width: 100%;"><img src="doc/logo/x-ray-cd.svg" alt="AWS X-Ray logo" title="AWS X-Ray: traces" valign="middle" height="24"></td>
      </tr>
    </table>
    The trace store — keeps the traces and shows the path one request took through the services.
  </td></tr>

  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>Amazon CloudWatch</b></td>
        <td style="width: 100%;"><img src="doc/logo/cw-cd.svg" alt="Amazon CloudWatch logo" title="Amazon CloudWatch: metrics and logs" valign="middle" height="24"></td>
      </tr>
    </table>
    The numbers and the logs — keeps the metrics and the log lines, searchable, and draws the dashboards.
  </td></tr>
</table>

**Compact topology**

The same framework in fewer programs. Services that always run together are placed in one program — nothing
is removed, nothing is rewritten, and every path, message and screen behaves exactly as before. The model at
the top of this page stays the default; this is the second shape, and which one to run is chosen per
installation. Nine programs become six, or five in the cloud, where the audit trail is written by the
database itself and the program that drains it is not needed. A small deployment stops paying for a large
one.

Two programs carry the change, and both hold framework parts only. **paacMan**, the accounting service, is
never a candidate: it is the business domain built *on* the framework, not a part *of* it. A domain grows
and changes at its own pace, and tying it to the backbone would take that freedom away — so it stays its own
program in every shape, exactly as any domain you build on Esquire would. The audit keeper stays on its own
for a different reason: in the cloud shape it is not there at all, because the database writes the audit
trail itself. The browser tier is its own program as always.

Measured, not assumed: on the cloud deployment the same load rig turns **27% more work** with the watching
switched off and **42% more** with metrics, logs and traces fully on, the whole application uses **1.5 GiB**
of memory. The shape is **10 application pods instead of 16**. Every running-stack test suite passes on both shapes,
unchanged.

The cost is worth saying plainly: services that share a program restart together, scale together, and one
crash takes all of them down at once. The work itself does not change — the same requests and the same
messages, carried by fewer machines. It is a deployment choice, and it can be reversed.

<img src="doc/media/ComponentModel.Compact.svg" alt="Esquire component model, compact shape" width="650">

<table style="width: 100%; table-layout: fixed;">
  <tr></tr>
  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr></tr>
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>Mesnie</b></td>
        <td style="width: 8%;"><img src="./doc/logo/java.svg" alt="Java logo" title="Java" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/spring-boot.svg" alt="Spring Boot logo" title="Spring Boot" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/mesnie.svg" alt="Mesnie logo" title="Mesnie: the compact core program" valign="middle" height="28"></td>
        <td style="width: 8%;"><img src="./doc/logo/enyMan.svg" alt="enyMan logo" title="enyMan: the entity manager" valign="middle" height="28"></td>
        <td style="width: 8%;"><img src="./doc/logo/keySmith.svg" alt="keySmith logo" title="keySmith: roles and permissions" valign="middle" height="28"></td>
        <td style="width: 8%;"><img src="./doc/logo/kcMaster.svg" alt="kcMaster logo" title="kcMaster: the Keycloak user writer" valign="middle" height="28"></td>
        <td style="width: 100%;"><img src="./doc/logo/pacman.lib.svg" alt="pacman.lib logo" title="pacman.lib: the domain business logic plugin" valign="middle" height="24"></td>
      </tr>
    </table>
    The write side in one program: the entity manager, the identity service and the Keycloak agent.
       Identity work that used to travel over the message bus is a call inside the program, so a whole round
       trip disappears while the commands and the events on the outside stay the same.
  </td></tr>

  <tr><td style="width: 100%;">
    <table style="width: 100%; table-layout: fixed;">
      <tr></tr>
      <tr>
        <td style="width: auto; white-space: nowrap;"><b>gateWard</b></td>
        <td style="width: 8%;"><img src="./doc/logo/java.svg" alt="Java logo" title="Java" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/spring-boot.svg" alt="Spring Boot logo" title="Spring Boot" valign="middle" height="24"></td>
        <td style="width: 8%;"><img src="./doc/logo/gateward.svg" alt="gateWard logo" title="gateWard: the compact gate program" valign="middle" height="28"></td>
        <td style="width: 8%;"><img src="./doc/logo/gateway.svg" alt="Gateway logo" title="gateway: the REST API gate" valign="middle" height="28"></td>
        <td style="width: 8%;"><img src="./doc/logo/bizTree.svg" alt="bizTree logo" title="bizTree: the entity tree cache service" valign="middle" height="28"></td>
        <td style="width: 8%;"><img src="./doc/logo/h2.svg" alt="H2 logo" title="H2: the in-memory cache database" valign="middle" height="24"></td>
        <td style="width: 100%;"><img src="./doc/logo/pacman.lib.svg" alt="pacman.lib logo" title="pacman.lib: the domain business logic plugin" valign="middle" height="24"></td>
      </tr>
    </table>
    The read side in one program: the API router together with the business-tree cache and the in-memory H2
       database that holds it. A tree read is answered in the program that received it, so the request never
       leaves the machine to be served.
  </td></tr>
</table>

