<table style="width: 100%; table-layout: fixed;">
  <tr>
    <td style="width: 12%"><img src="../favicon.ico" alt="Esquire logo" align="right" valign="middle" width="64"></td>
    <td style="width: 88%;">
       <h1>Esquire Application Frameworks(tm) 2.0</h1>
    </td>
  </tr>
</table>

# Esquire WebSocket: the blinky socket, from sign-in to answer

Esquire has a second way in for money commands: a WebSocket. An app opens one socket, signs in once, and then
sends deposits, withdrawals, and transfers as JSON frames. The answers come back on the same socket.

The first app on it is **blinky**. Its gate on the server side is **blinkyPostern**. A postern is a side gate
next to the main one. Each app that talks to the money services gets its own postern, guarded by its own app
role.

This page explains how the socket works, how it is configured, and how to run it. It is written for a reader
who has not seen the code.

## Contents

- [The parts, in one table](#the-parts-in-one-table)
- [The big picture](#the-big-picture)
- [Signing in happens once, on the upgrade request](#signing-in-happens-once-on-the-upgrade-request)
- [One command, from frame to answer](#one-command-from-frame-to-answer)
- [The frames are plain JSON](#the-frames-are-plain-json)
- [Many commands can wait at once, up to a limit](#many-commands-can-wait-at-once-up-to-a-limit)
- [Where the socket is reached depends on the deployment](#where-the-socket-is-reached-depends-on-the-deployment)
- [The postern's settings](#the-posterns-settings)
- [The WebSocket server is Netty, inside the postern](#the-websocket-server-is-netty-inside-the-postern)
- [Scaling and what limits it](#scaling-and-what-limits-it)
- [What you can watch](#what-you-can-watch)
- [Running it by hand](#running-it-by-hand)
- [What was measured](#what-was-measured)
- [What it does not do yet](#what-it-does-not-do-yet)

---

## The parts, in one table

| part | what it is | where it lives |
|---|---|---|
| <img src="logo/blinkyPostern.svg" alt="blinkyPostern logo" height="22" valign="middle"> blinkyPostern | the socket server: signs callers in and passes money commands to the bus | module `blinkyPostern`, image `esquire.blinky-postern`, chart `esquire-blinky-postern` |
| <img src="logo/blinky.svg" alt="blinky logo" height="22" valign="middle"> blinky | the client: a small Java library and a command line on top of it | module `blinky`, jar `esquire-blinky.jar` |
| <img src="logo/keycloak.svg" alt="Keycloak logo" height="22" valign="middle"> Keycloak client `esq-socket` | where blinky gets its token with a login id and password | `keycloak/import/esquire.json` |
| <img src="logo/esquire.svg" alt="Esquire logo" height="22" valign="middle"> role `BLINKY` | the app role a caller needs; type 984 (Apps), permission 110 | the seed (`db.seed2`) |
| <img src="logo/keySmith.svg" alt="keySmith logo" height="22" valign="middle"> keySmith | gives the postern a user's claims: roles and root paths | as for the gateway |
| <img src="logo/herald.5.svg" alt="Herald logo" height="22" valign="middle"> the request-response bus `esquire.rr` | carries each command to paacMan (slot `biz`) and the claims lookup to keySmith (slot `claims`), and their answers back | the bus topology |
| <img src="logo/pac-man.svg" alt="paacMan logo" height="22" valign="middle"> paacMan | runs the money command | as for the explorer |
| <img src="logo/hauberk.svg" alt="hauberk logo" height="22" valign="middle"> hauberk `socket-tx-load` | the load test over the socket | module `hauberk` |

Only the money commands pass: the operation `esq-acct`. Reads stay on REST, through the gateway.

## The big picture

![The blinky socket. A client (blinky, or the hauberk sim) gets a token from Keycloak, then opens a socket through the edge of its deployment: ingress-nginx, or the postern's own load balancer with TLS in the postern. On docker there is no edge; the port is 7071 on the host. blinkyPostern (one to ten replicas) checks the token, takes the user's claims from keySmith once over the request-response bus, and listens on the claims bus for evictions. Each money frame becomes a command on the request-response bus to paacMan, and the answer comes back to the same replica. The gateway sends the explorer's money commands on the same bus, so one paacMan serves both gates.](img/ws-big-picture.svg)

The postern never calls paacMan by address. It puts a command on the request-response bus, and paacMan picks it up. The
gateway does the same for the explorer, so both gates share one paacMan.

## Signing in happens once, on the upgrade request

A WebSocket starts as an HTTP request that asks to "upgrade" the connection. The postern reads the token from
that request and signs the caller in before it answers. Only a caller who passes gets the upgrade.

1. The client asks Keycloak for a token. A person uses a login id and password on the client `esq-socket`. A
   service account uses its client id and secret.
2. The client opens the socket with the header `Authorization: Bearer <token>`.
3. The postern checks the token against Keycloak's public keys. It reads the login id from the token.
4. The postern asks keySmith for the user's claims and keeps them in a cache.
5. If the claims hold the role `BLINKY`, the postern upgrades the connection and the socket opens. If not, it
   answers the request with an HTTP error, and no socket opens.

The postern never sees a password. It sees only the token, and the token carries only the login id. The roles
come from keySmith, as they do for the gateway.

A refused sign-in is a plain HTTP answer in place of the upgrade. The reason is in the body, as text.

| status | meaning |
|---|---|
| 401 | no token, a bad token, a token with no login id, or a login id with no access profile |
| 403 | the claims hold no `BLINKY` role |
| 503 | the sign-in could not be checked: keySmith did not answer, the bus is down, or the Keycloak keys could not be reached |
| 502, 500 | keySmith gave an answer the postern could not read, or the postern failed on its own |

A 5xx answer says only that the server could not finish the sign-in, with the request id. The cause is in the
postern's log under that id: it can name internal hosts, so it does not go to the client.

A client certificate is the other way in, where the postern serves TLS itself (the profile `tls`, below). The
client presents the certificate in the TLS handshake, and the upgrade request carries no `Authorization`
header. The handshake checks that a known client CA signed the certificate and that it has not expired; a
certificate from another CA ends the handshake. The postern then takes the login id from the certificate's
subject CN and goes on from step 4: the claims from keySmith, the `BLINKY` role, the same statuses. Keycloak
takes no part. When a request carries both, the token signs in.

The certificate's end date plays the token's expiry: the postern closes the socket at that moment with 1008.
Such a connection takes no token frame (403): a token would move that end, earlier or past it. A certificate
is not checked for revocation; a user removed or a role taken away is refused on the next command by the
claims.

The cost is on the browser side. A browser does not show the status of a refused upgrade to the page. `blinky`
and hauberk read it, and the explorer does not use the socket.

Once the socket is open, a close code says how it ended. 1000 (normal) means the client or the server closed it
on purpose. 1008 (policy violation) with the reason `token expired` means the token ran out.

The token sets how long the socket lives. The postern keeps the token's expiry and closes the socket at that
moment, idle or not. A client that wants to stay sends a fresh token on the open socket before then, in a token
frame (below). The postern checks it the same way as at sign-in and requires the same login id. A pass moves the
expiry, only ever later: of two token frames checked out of order, the later expiry holds. The socket and the
commands waiting on it stay. A refused token changes nothing, and the socket still closes at the old expiry. The cost is one Keycloak token request and one claims check per token life, per
socket.

The claims stay current while the socket is open. When keySmith or enyMan changes a user, they send an
eviction on the claims bus. Every postern replica drops that user's claims, and the next command reads them
again. A role taken away shows on the next command as a 403, on the same socket.

## One command, from frame to answer

![The sequence. Sign-in, once per socket: blinky asks Keycloak for a token, opens the socket with it, the postern checks it on Keycloak's keys and takes the claims from keySmith on the bus; with no BLINKY role or a bad token, the postern answers 401 or 403 and does not upgrade. Then for each command: blinky sends a frame, the postern checks it, puts a command on esquire.rr.request with a fresh bus id, the answer comes back to this replica's rod id, and the postern sends the answer frame. Many commands overlap, and the client matches the answers by correlationId. On the postern's own TLS a client certificate can sign in instead, with no token. To stay open, blinky sends a token frame with a fresh token for the same login id before the old one runs out; the postern checks it the same way and answers 200 with the expiry that holds, or refuses it and keeps the old expiry; a certificate connection takes no token frame (403). At the expiry the postern closes the socket with 1008 token expired.](img/ws-sign-in-and-command.svg)

Here is what happens to one frame.

1. The client sends a frame with its own `correlationId`.
2. The postern checks the frame. It must be JSON, carry a `correlationId`, have `op` `esq-acct`, a numeric
   `kind`, an `id`, and `fields` as an object.
3. The postern checks the per-socket limit (the next section).
4. It builds the same money command the gateway builds for the explorer, with the user's claims in it.
5. It sends the command on `esquire.rr.request` under a fresh bus id of 32 characters. The client's own id
   stays in the postern.
6. paacMan runs the command and sends the answer on `esquire.rr.response`. The answer goes to the replica
   that sent the command: each replica has its own rod id, `<app>.<instanceNo>.<slot>`.
7. The postern turns the answer into a frame with the client's `correlationId` and sends it on the socket.

A bad frame does not close the socket. It gets an error frame, and the socket stays open.

## The frames are plain JSON

A command:

```json
{"correlationId":"c-1","op":"esq-acct","kind":52,"id":"11",
 "fields":{"typeId":1,"amount":5,"refCode2":"my-ref"}}
```

- `correlationId`: set by the client; the answer carries it back.
- `op`: always `esq-acct`.
- `kind` and `id`: the account. Kind 50 is a client account, kind 52 a merchant account.
- `cmd`: optional; when it is set, the postern passes it into the command unchanged.
- `fields`: the same fields the explorer's money dialogs send. `typeId` is 1 for a deposit, 2 for a withdrawal,
  and 3 for a transfer. A withdrawal and a transfer send the amount negative. A transfer also needs `id2` and
  `kind2`, and may carry `rate`. paacMan checks the fields as it does for the explorer; for example, a deposit
  on the seed's account 11 needs the reference `refCode2`.

An answer:

```json
{"correlationId":"c-1","status":200,"result":{"id":"1f09...","typeId":1,"amount":5.0,"refCode2":"my-ref"},
 "innerMs":5,"outerMs":8}
```

- `result` on success, or `problem` on an error. The problem has the same shape as a REST error.
- `innerMs` and `outerMs`: paacMan's own two service times for this command.

An error with no command behind it, for example a frame that is not JSON, has `status` and `problem`, and a
`correlationId` when the frame had one.

A token frame, and its answer:

```json
{"correlationId":"t-1","op":"token","token":"<a fresh access token>"}
{"correlationId":"t-1","status":200,"result":{"expiresAt":1797100000}}
```

`expiresAt` is the expiry that holds now, in epoch seconds, as in the token's own `exp`. A refused token answers
401 (not valid, no login id, no access profile), 403 (no `BLINKY` role, a token for another login id, or a
connection a client certificate signed in) or a 5xx (503 when keySmith or the Keycloak keys could not be
reached), with a `problem`; a 5xx names only the socket.

The statuses a client can see:

| status | when |
|---|---|
| 200 | done |
| 400 | a bad frame: not JSON, no `correlationId`, no `kind` or `id`, `fields` not an object; or a field paacMan rejects |
| 403 | not a money command (and not a token frame), or the user has lost the right |
| 404 | the account is outside the user's root path |
| 409 | the same `correlationId` is already waiting on this socket |
| 429 | over the per-socket limit, and no place freed up within the set wait |
| 500 | an error with no better status; the answer names only the socket, and the cause is in the postern's log |
| 502 | paacMan's answer had no status |
| 503 | the bus or keySmith could not be reached, or the replica already has too many commands waiting |
| 504 | paacMan gave no answer within the time limit; the answer names only the socket |

## Many commands can wait at once, up to a limit

A socket does not have to wait for one answer before it sends the next command. It can have many on the bus
at once, and the answers come back in any order. The client matches them by `correlationId`.

There is a limit per socket, so one client cannot fill the bus alone.

- `max-in-flight` (default 100): how many commands one socket can have on the bus at once. 0 means no limit.
- A command over the limit is held in the postern, in order. When a command on the bus gets its answer, the
  oldest held one goes out.
- `over-limit-wait-ms` (default 0) says how long a held command may wait. 0 means until a place frees up.
  A number above 0 means that many milliseconds; after that the command is answered 429.

There is also a limit per replica: `biz-bus.max-pending` (default 10,000) commands waiting for an answer
across all its sockets. Over that, a command is answered 503 at once.

When a socket closes, its held commands are dropped, and its commands on the bus are cancelled. Their answers,
if they come, are thrown away.

## Where the socket is reached depends on the deployment

![Three ways in. On docker (compose) the client connects straight to the container at ws://localhost:7071/socket: no edge, no TLS, one TCP connection per socket. On local k8s with the ingress (the default) the client goes to ingress-nginx on the host blinky.esquire.localhost, which connects to one of two postern pods through a ClusterIP Service: ws://blinky.esquire.localhost/socket, two TCP connections per socket. On local k8s with its own load balancer the client goes to a LoadBalancer Service on port 7443, straight to a postern pod with TLS on: wss://blinky.esquire.localhost:7443/socket, one TCP connection per socket. The overlay picks the way with five plain values; the loadBalancer way needs the certificate Secret first. OKE uses the ingress way.](img/ws-edges.svg)

| target | address | in front | TLS |
|---|---|---|---|
| docker, classic or compact | `ws://localhost:7071/socket` | nothing: compose publishes the port | no |
| local k8s, the ingress way (default) | `ws://blinky.esquire.localhost/socket` | ingress-nginx, then a ClusterIP Service | no |
| local k8s, the load balancer way | `wss://blinky.esquire.localhost:7443/socket` | the postern's own LoadBalancer Service | yes, in the postern |
| OKE | `wss://blinky.esquire.mir0n.pro/socket` | the OKE ingress | yes, in the ingress |

On Windows, `blinky.esquire.localhost` needs a line in the hosts file, next to the other two names:

```
127.0.0.1   esquire.localhost   api.esquire.localhost   blinky.esquire.localhost
```

### The two ways on k8s, and what each costs

**The ingress way.** ingress-nginx holds the client's connection and opens a second one to a postern pod. It
copies the frames between the two. Every app comes in at one address, and TLS is handled in one place for
every host. The price is the extra hop: each socket holds two connections for its whole life, so nginx's
connection limit is part of the socket's capacity. The Ingress carries long timeouts for this host only:
nginx closes a socket that is silent for 3600 seconds.

**The load balancer way.** The postern gets its own Service of type `LoadBalancer`. The load balancer passes
the packets straight to a pod, so there is one connection and nothing between. The price is TLS: the postern
serves `wss://` itself, with a certificate it must be given. It is one more address and one more load balancer.

Measured on one machine, the two ways were the same within the spread between runs (see
[What was measured](#what-was-measured)).

### How a deployment picks its way

The chart has no switch of its own. The environment's overlay, `values/blinky-postern.yaml`, sets five plain
values, and the chart uses them as they are.

| value | the ingress way | the load balancer way |
|---|---|---|
| `service.type` | `ClusterIP` | `LoadBalancer` |
| `service.port` | `7071` | `7443` |
| `ingress.enabled` | `true` | `false` |
| `springProfilesActive` | `""` | `"tls"` |
| `tls.secret` | `""` | `esquire-blinky-postern-tls` |

The overlays in `k8s/` and `k8s-compact/` write out the ingress set, with the load balancer set in a comment
next to it. `k8s-up.bat` keeps the values of the last deploy, so the overlay always names all five. A switch
back to the ingress then leaves nothing behind.

For the load balancer way on local k8s, make the certificate first:

```
blinkyPostern\k8s-tls.bat
```

It runs `blinkyPostern\postern-certs.bat`, which makes every file for a test, valid 30 days:

- a self-signed server certificate for `blinky.esquire.localhost` and `localhost`, and `truststore.p12` for a
  Java client;
- a test client CA, and a client certificate and key per login id (CN = the login id): `mainadmin`,
  `merchant` and the Test Driver `esq-hauberk@mir0n.pro` by default, or the login ids given to it;
- the Test Driver's certificate once more as a PKCS12 keystore for hauberk, under `postern.keystore.password`
  from `hauberk.properties`.

`k8s-tls.bat` then loads the server certificate, its key and the client CA into the cluster as the Secret
`esquire-blinky-postern-tls`. The files stay in `%LOCALAPPDATA%\esquire\postern-tls`, outside the source trees,
so no key reaches git. Run it again to renew: the postern picks up the new files without a restart.

Docker serves plain `ws://`. For a test of TLS and the certificate sign-in on docker, run
`postern-certs.bat`, then lay the overlay `compose.postern-tls.yaml` over the stack (in `compose\` or
`compose-compact\`); its head says how, and how to go back. The socket is then `wss://localhost:7071/socket`.

Docker Desktop publishes a LoadBalancer Service's port on the host's localhost. That is why the address is
`blinky.esquire.localhost:7443` and not the MetalLB address. Port 7071 on the host belongs to compose.

### Why OKE uses the ingress way

On OKE the socket comes in through the same ingress-nginx and the same Network Load Balancer as the admin
tool and its REST API. TLS ends in nginx, on the one Let's Encrypt certificate for all three hosts.

The load balancer way keeps the socket apart from the admin path: its own address, its own load balancer, no
shared nginx. That is why it exists. On OKE it takes more than the five values above:

- **The certificate.** Let's Encrypt proves a host by fetching a file over plain HTTP, on port 80. On OKE nginx
  answers that request. A host on its own load balancer has nothing on port 80, so its certificate can be
  neither issued nor renewed. The other proof is a DNS record, and it needs a DNS provider that cert-manager
  can write to. The domain's provider is not one. So the domain moves, or a second DNS service and a
  cert-manager plug-in are added for this one name.
- **The kind of load balancer.** The chart's Service takes no annotations. Without the `nlb` annotation, OKE
  makes a Flexible Load Balancer, not a Network Load Balancer like the one in front of the ingress.

OKE is a demo setup, and it skips that work. The socket shares the edge with the admin path; the two still
run in separate pods. A deployment that needs them apart takes the load balancer way and pays for it.

## The postern's settings

`blinkyPostern/src/main/resources/application.yml` is the source of truth. compose and the charts set the same
variables.

| setting | variable | default | what it does |
|---|---|---|---|
| `server.port` | `BLINKY_POSTERN_PORT` | 7071 | the socket's port |
| `esq.blinky-postern.socket-path` | `BLINKY_POSTERN_SOCKET_PATH` | `/socket` | the socket's path |
| `esq.blinky-postern.app-role` | `BLINKY_POSTERN_APP_ROLE` | `BLINKY` | the role a caller needs |
| `esq.blinky-postern.jwk-set-uri` | `KEYCLOAK_HOST`, `KEYCLOAK_PORT`, `KEYCLOAK_PATH`, `KEYCLOAK_REALM` | `keycloak`, 8080, none, `esquire` | where the token's keys are read |
| `oauth.cache-idle-ms` | `BLINKY_POSTERN_OAUTH_CACHE_IDLE_MS` | 60000 | how long unused claims stay in the cache |
| `oauth.claims-timeout-seconds` | `BLINKY_POSTERN_OAUTH_CLAIMS_TIMEOUT_S` | 5 | the wait for keySmith's claims, then the sign-in, or a command, answers 503 |
| `oauth.claims-max-pending` | `BLINKY_POSTERN_OAUTH_CLAIMS_MAX_PENDING` | 10000 | claims lookups waiting per replica |
| `oauth.claims-sweep-ms` | `BLINKY_POSTERN_OAUTH_CLAIMS_SWEEP_MS` | 500 | how often the waiting lookups are checked for time |
| `biz-bus.timeout-seconds` | `BLINKY_POSTERN_BIZ_TIMEOUT_S` | 30 | the wait for paacMan's answer, then 504 |
| `biz-bus.max-pending` | `BLINKY_POSTERN_BIZ_MAX_PENDING` | 10000 | commands waiting per replica; more is a 503 |
| `biz-bus.sweep-ms` | `BLINKY_POSTERN_BIZ_SWEEP_MS` | 500 | how often the waiting commands are checked for time |
| `service-times` | `BLINKY_POSTERN_SERVICE_TIMES` | true | the answer carries `innerMs` and `outerMs` |
| `max-in-flight` | `BLINKY_POSTERN_MAX_IN_FLIGHT` | 100 | commands on the bus per socket; 0 = no limit |
| `over-limit-wait-ms` | `BLINKY_POSTERN_OVER_LIMIT_WAIT_MS` | 0 | how long a held command waits; 0 = until a place frees up |
| `management.server.port` | `MANAGEMENT_SERVER_PORT` | 8090 | Actuator: health, info, metrics |

The settings under `esq.blinky-postern` are short above: `oauth.*`, `biz-bus.*`, `service-times`,
`max-in-flight`, and `over-limit-wait-ms` all sit under it.

### TLS is a profile

TLS is a second section of `application.yml`, read only under the Spring profile `tls`:

| setting | variable | default |
|---|---|---|
| the certificate | `BLINKY_POSTERN_TLS_CERT` | `file:/etc/esquire-tls/tls.crt` |
| the key | `BLINKY_POSTERN_TLS_KEY` | `file:/etc/esquire-tls/tls.key` |
| the client CA | `BLINKY_POSTERN_TLS_CLIENT_CA` | `file:/etc/esquire-tls/ca.crt` |

`SPRING_PROFILES_ACTIVE=tls` turns it on. The postern then serves `wss://` on its port, from a PEM bundle that
is watched for changes. It asks each client for a certificate signed by the client CA, and does not require
one (`client-auth: want`), so a token client connects as before. Actuator stays plain HTTP on 8090, so the health checks and the metrics scrape do not
change.

The setting is a profile for a reason. Spring Boot reads a bundle's files at startup even when TLS is off,
and fails if they are missing. Without the profile, the bundle is not defined at all, and docker runs without
any certificate.

### The bus settings live in the topology

The postern joins two buses. On the request-response bus it is a CLIENT twice, once per slot: `biz` for the
commands, `claims` for the claims lookup. On the claims bus it hears evictions. `application.yml`
names their settings, but the values come from the bus topology (`compose/topology/esquire-topology.yml` on
docker, the `esquire-topology` ConfigMap on k8s). The broker address, the queue names, and the time a command
may sit on the queue (10 seconds) are set there. See [Esquire.Messaging.md](Esquire.Messaging.md).

### The chart's own values

| value | default | what it does |
|---|---|---|
| `replicaCount` | 1 (2 in the local overlays) | the postern pods; at most 10 |
| `containerPort` | 7071 | the port inside the pod |
| `ingress.host` | `blinky.esquire.localhost` | the socket's host on the ingress way |
| `ingress.timeoutSeconds` | 3600 | nginx closes a socket silent this long |
| `tls.mountPath` | `/etc/esquire-tls` | where the Secret is mounted |
| `socket.*`, `oauth.*`, `biz.*` | as in `application.yml` | passed to the variables above |

## The WebSocket server is Netty, inside the postern

There is no separate server to install. Netty is a library in the postern's jar. Spring Boot starts it on
`server.port` because the postern is a Spring WebFlux application.

- One process per container or pod: Netty, Spring WebFlux, the postern's code, the bus client, and the claims
  cache share one JVM. A frame reaches the handler as a method call, with no network hop.
- Netty runs every socket on a few event-loop threads, about one per CPU core. There is no thread per
  connection. A socket that is open and quiet costs some memory and no thread.
- The handler only hands a command to the bus and returns. The answer arrives on a bus thread, goes into the
  socket's outgoing queue, and Netty writes it out. Frames leave one at a time, since one socket cannot take
  two writes at once.
- Actuator is a second, small server in the same process, on 8090.

Why Netty and not Tomcat: the postern is a gate, like the gateway and gateWard, and shares their code. The
bus client, the claims cache, and the claims client are all non-blocking. On Netty the wait for paacMan holds
no thread. The price is that reactive code is harder to read and debug. A blocking call made by mistake on an
event-loop thread stalls every socket that thread serves. Tomcat with virtual threads stays a fair choice for
a service that is not a gate.

The postern has no idle timeout of its own and sends no pings. A client that disappears without a close frame
is noticed when the connection breaks; it is logged as `POSTERN | dropped`, not as an error.

## Scaling and what limits it

More users means more replicas. `replicaCount` goes up to 10, because the rod id `<app>.<instanceNo>` takes
one digit. The load balancer spreads new connections over the replicas, not single commands. A socket stays
on the replica it opened on, so a new replica takes new sockets only.

The code puts no limit on the number of open sockets. What limits them in practice:

1. **paacMan.** Every command ends there, so the commands per second matter more than the number of sockets.
   Commands on one account wait for each other on the account's row; see
   [Many commands on one account](#many-commands-on-one-account).
2. **Signing in.** Each user needs a token from Keycloak and, on the first command, a claims read from
   keySmith. Many users signing in at the same moment is a burst on both.
3. **The edge.** On the ingress way, nginx holds two connections per socket and has its own connection
   limit. On the load balancer way, the load balancer's limits apply.
4. **The machine.** Memory per socket and open file handles, on the pod and on the client's machine.

None of these has been measured with thousands of sockets yet. The load test opens one socket per worker and
sends commands back to back, so it measures commands per second, not open sockets.

## What you can watch

The postern has its own meters, scraped like every service's:

| meter | what it counts |
|---|---|
| `esq.postern.sockets` | sockets open now |
| `esq.postern.commands.total` (tags `op`, `status`) | frames answered, by status; token frames under `op` `token` |
| `esq.postern.outer` (tag `op`) | the time from frame in to answer out, token frames too |
| `esq.postern.inner` (tag `op`) | the bus round trip, from the send to paacMan's answer |
| `esq.biz.postern.oauth.total` (tag `result`) | the claims cache: `hit`, `miss`, or `stale` |

Each command is also a span in the trace. Its trace id is the bus id, so one command can be followed from the
postern to paacMan and back. A command whose socket closed first ends its span as `cancelled`. Each token frame
is a span of its own, `postern token`, with the claims lookup under it.

The postern's log lines start with `POSTERN |`. Those marked "the develop log" go to the postern's develop
log, not its main log; see [`Esquire.ObservabilityStack.Logging.md`](Esquire.ObservabilityStack.Logging.md).

| line | when |
|---|---|
| `refused` | a sign-in refused with 401 or 403 |
| `sign-in failed` | a sign-in the server could not finish (5xx); the request id is the one in the answer |
| `open`, `close` | a socket opened, a socket closed (with the commands it dropped) |
| `expired` | a socket closed with 1008 because its token or certificate ran out |
| `renewed` | a token frame that passed, with the expiry that holds (the develop log) |
| `renewal failed` | a token frame the server could not check (5xx) |
| `claims timed out` | keySmith did not answer a command's claims lookup; the command answers 503 |
| `command failed` | a command that failed on a fault (5xx); the socket id is the one in the answer |
| `held` | a command over the per-socket limit, waiting for a place (the develop log) |
| `bad frame` | a frame the postern could not read (the develop log) |
| `dropped`, `socket failed` | a connection that broke, or failed while serving |
| `not signed in` | a socket that reached the handler with no sign-in: a wiring fault |
| `jwkSetUri=`, `socketPath=` | at start: the settings in force |
| `<name> is not set` | at start: a required setting is missing (error), and the postern stops |

The topology board shows load that lasts minutes, not seconds. Its commands per second is a 5-minute rate,
and the open sockets are read every 15 seconds. A burst that is over in one second barely moves either.

## Running it by hand

### The blinky command line

```
java -jar blinky\target\esquire-blinky.jar --login <loginId> | --client <clientId> | --cert <pem> --key <pem>
     [--socket <ws-url>] [--token-url <url>] [--file <path>] [--timeout <seconds>]
```

- `--login` signs in with a password. The password comes from `BLINKY_PASSWORD`, or the console asks for it.
- `--client` signs in as a service account. The secret comes from `BLINKY_SECRET`.
- Neither ever goes on the command line, where it would stay in the shell history.
- `--cert` and `--key` sign in with a client certificate, on a `wss://` socket: the two PEM files from
  `postern-certs.bat`. No token, no password. `--key` goes with `--cert` only, and the other way round. A self-signed server needs
  `-Djavax.net.ssl.trustStore=<truststore.p12>` on the java line.
- `--socket` defaults to docker, `ws://localhost:7071/socket`; `--token-url` to docker's Keycloak.
- The commands come one per line from `--file`, or from the input.

A line is a money verb or a JSON command. The amount is typed positive, as in the explorer's dialogs:

```
deposit 52 11 5 refCode2=my-ref
withdrawal 52 11 5 refCode2=my-ref
transfer 52 11 10 id2=12 kind2=52 rate=1.18
{"op":"esq-acct","kind":52,"id":"11","fields":{"typeId":1,"amount":5,"refCode2":"my-ref"}}
```

Lines starting with `#` are skipped. The exit code is 0 when every answer is a 2xx, 1 when one is not or the
sign-in is refused, and 2 when the client could not run. A refused sign-in prints `refused`, the status, and the
reason.

The commands in one run go out together and may be served in any order. A withdrawal that depends on a
deposit belongs in a second run.

The command line and the library under it renew the token on the open socket by themselves: 60 s before the
expiry, or halfway through what is left when that is later. A renewal that fails on the way (no token from
Keycloak, no answer, a 5xx) is tried again every 10 s while the token in force lasts; one the postern refuses
(401, 403) is not. A run of a few seconds never gets there. A program
that holds a socket for hours, through the library (`BlinkyClient.connect` with a sign-in), keeps it open the
same way; `renew(token)` sends one token frame by hand.

### The ready-made scripts

| script | what it does |
|---|---|
| `blinky\blinky-money.bat docker\|k8s\|k8s-tls\|oke [account] [amount]` | signs in as mainadmin, deposits, then withdraws the same amount (default account 11, amount 5) |
| `blinky\blinky-money-docker.bat` | the same on docker |
| `blinky\blinky-money-k8s.bat` | the same on local k8s, the ingress way |
| `blinky\blinky-money-k8s-tls.bat` | the same on local k8s, the load balancer way, over `wss://` |
| `blinky\blinky-money-oke.bat` | the same on OKE, `wss://blinky.esquire.mir0n.pro/socket`, with the token from OKE's Keycloak |
| `blinkyPostern\postern-certs.bat` | the server certificate, the truststore, the test client CA and the client certificates |
| `blinkyPostern\k8s-tls.bat` | the same files, and the Secret for the load balancer way |

The money script reads the password from `E2E_PASSWORD` in `explorer2\e2e-test\.env`. The local k8s targets
stop unless the kubectl context is `docker-desktop`; the `oke` target needs no context, since it goes over the
internet. OKE's certificate is a public one, so it needs no truststore. The `k8s-tls` target runs Java with
`-Djavax.net.ssl.trustStore` pointing at the truststore, so the self-signed certificate is trusted.

### The load test

`socket-tx-load` in hauberk runs the money cycle over the socket: deposit, a transfer there and back, and a
withdrawal, so the balances end where they started. Each worker opens one socket and waits for each answer
before it sends the next command.

```
hauberk\hauberk.cmd run socket-tx-load --config hauberk-k8s-compact.properties
```

- `super.tx.workers` sets the sockets (default 4), `super.duration.seconds` the length (default 60).
- `postern.socket` in each target's properties file is the address; the sim refuses to start without it.
- It signs in as the Test Driver, with a client id and secret. With `--set postern.keystore=<the Test Driver's
  .p12>` and a `wss://` address it signs in with the Test Driver's client certificate instead, and renews
  nothing.
- The connect is the sign-in. A refused one answers 401 or 403 in place of the upgrade, the connect fails,
  and the worker stops.
- Each worker renews its socket's token: once on its first pass, then 60 s before the expiry, or halfway through
  what is left when that is later. Each renewal fetches a fresh Test Driver token from Keycloak.
- Gatling trusts any server certificate, so a `wss://` address needs no extra setting.
- The accounts come from a playground: each worker reads the account pool over REST first. Make the playground
  with `prepare-for-anything --prep-accounts N` and remove it after with `clean-house`. The sim does not touch
  the seed accounts.
- The Gatling report has one line per frame kind: `WS /socket (open)`, `WS token (renew)`, and
  `WS esq-acct (deposit / transfer / withdrawal)`.

On OKE, the same three steps with the OKE settings:

```
hauberk\hauberk.cmd run prepare-for-anything --config hauberk-oke.properties --prep-depth 5 --prep-clients 5 --prep-accounts 2
hauberk\hauberk.cmd run socket-tx-load --config hauberk-oke.properties --tx=4 --duration=300
hauberk\hauberk.cmd run clean-house --config hauberk-oke.properties
```

More on hauberk in [Esquire.Haubergeon.md](Esquire.Haubergeon.md).

## What was measured

All on one laptop, with the test and the whole stack sharing one CPU. `socket-tx-load`, 60 seconds, 0 failed in
every run. These numbers describe that machine, not the capacity of the design.

| where | sockets | commands per second | p95 / p99 (ms) |
|---|---|---|---|
| docker classic | 4 | 1,325 | 8 / 11 |
| local k8s compact, the ingress way | 4 | 1,509 to 1,571 | 7-8 / 9-10 |
| local k8s compact, the load balancer way | 4 | 1,563 | 7 / 9 |
| local k8s compact, the ingress way | 1 | 508 to 512 | 5-6 / 7 |
| local k8s compact, the load balancer way | 1 | 495 | 6 / 7 |

A command takes about 2 to 3 ms either way. Most of it is the bus and paacMan, so the choice of edge barely
shows. The first run after the postern pods restart is slower while the JVM warms up. Those runs are left out
of the table.

### On OKE

OKE runs on four small Always-Free nodes: one for the infrastructure, three for the services. The client ran
on a laptop, across the internet, so every number below includes that path.

- **One command at a time:** the postern's round trip on the bus took 23 ms. paacMan's own part was 11 ms, and
  8 ms of that was the database. The bus between the postern and paacMan took about 11.5 ms, against 1 to 2 ms
  on the laptop.
- **The load test, 4 sockets for 5 minutes, with o11y on:** 35,280 requests, 0 failed, p95 78 ms, p99 106 ms.

### Many commands on one account

Bursts of deposits, then the same number of withdrawals, all on account 11. The round trip is the postern's
`esq.postern.inner`; paacMan's time comes from its answers.

| burst | round trip, o11y off | round trip, o11y on | paacMan, o11y off | paacMan, o11y on |
|---|---|---|---|---|
| 40 deposits, 1 socket | 113 ms | 203 ms | 77 ms | 73 ms |
| 40 withdrawals, 1 socket | 38 ms | 140 ms | 27 ms | 80 ms |
| 100 deposits, 4 sockets | 258 ms | 380 ms | 62 ms | 76 ms |
| 100 withdrawals, 4 sockets | 286 ms | 403 ms | 76 ms | 83 ms |

All 560 commands answered 200, and the balance came back to zero. The limit is paacMan, but not its CPU,
which stayed under 26%. A money command locks the account's row in the database, so commands on one account
run one at a time. paacMan's own time is almost all that wait. Once its receivers (4 per replica, 8 in all)
wait on the same row, the next commands queue on the bus. At 100 at once, that queue was about 200 ms of
the round trip. With o11y on it grew to about 300 ms, while paacMan's own time barely moved. One account took
about 180 to 200 commands a second.

The first burst ran right after a restart, so part of its time is the JVM warming up. The o11y-on means come
from Prometheus, over 1-minute windows.

## What it does not do yet

- **No certificate sign-in on OKE.** OKE takes the ingress way, and TLS ends in nginx, so the postern never sees
  a client certificate. It needs the load balancer way, or nginx passing TLS through to the postern.
- **No certificate revocation.** A certificate is good to its end date; see the sign-in above.
- **No pings, no idle timeout in the postern.** On docker and on the load balancer way, nothing closes a
  silent socket.
- **Thousands of sockets are not tested.** See [Scaling and what limits it](#scaling-and-what-limits-it).
- **Local load balancer and TLS handshakes.** Through Docker Desktop's load balancer forward, several sockets
  opened at the same moment from one Java process sometimes timed out in the TLS handshake. The same test
  through a `kubectl port-forward` was clean. It points at the local forward, not the postern, but that is not
  proven. OKE does not use this way.
- **No socket in the explorer.** The browser does not use the socket today.

Related: [Esquire.Auth.md](Esquire.Auth.md) for the sign-in and the claims,
[Esquire.Messaging.md](Esquire.Messaging.md) for the buses.

---

*Esquire Frameworks(tm) 2.0, mir0n&co, mir0n.the.programmer@gmail.com*
