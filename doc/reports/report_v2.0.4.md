# Release Report: v2.0.3 → HEAD

**Repo:** `esquire.services/develop2`  
**Top commit:** `892c534`

---

## Release Notes

### doc/release_notes.txt


**v2.0.4-2612.0813**  v2.0.4 -- finalization: the docs describe the WebSocket face  
&nbsp;: Doc:         Esquire.Auth.md  
&nbsp;                 Esquire.ContinuingDev.md  
&nbsp;                 Esquire.DevProcess.md  
&nbsp;                 Esquire.DevSetup.md  
&nbsp;                 Esquire.GrafanaGuide.md  
&nbsp;                 Esquire.Haubergeon.md  
&nbsp;                 Esquire.HighAvailability.md  
&nbsp;                 Esquire.TestingStack.md  
&nbsp;                 Esquire.WebSocket.md  
&nbsp;                 services.configuring.md  
&nbsp;                 v2.0.x.Goals.md  
&nbsp;                 v2.0.x.Planning.md  
&nbsp;   Components:   doc,  
&nbsp;                 compose,  
&nbsp;                 compose-compact,  
&nbsp;                 k8s,  
&nbsp;                 k8s-compact  

**v2.0.4-2612.0800**  v2.0.4 -- T8: blinkyPostern on OKE  
&nbsp;: Feature:     blinkyPostern runs on OKE, two instances behind the OKE ingress, at  
&nbsp;                 wss://blinky.esquire.mir0n.pro/socket  
&nbsp;: Doc:         Esquire.WebSocket.md  
&nbsp;   Components:   blinky,  
&nbsp;                 hauberk,  
&nbsp;                 k8s-oci,  
&nbsp;                 k8s-oci-compact,  
&nbsp;                 o11y  

**v2.0.4-2611.2923**  v2.0.4 -- T7: the postern's edge  
&nbsp;: Feature:     blinkyPostern can take its sockets on its own load balancer, with no ingress in front and  
&nbsp;                 its own TLS (wss://); each deployment picks this or the ingress in its settings  
&nbsp;: Config:      local k8s keeps the ingress; a script makes the local certificate for the other way  
&nbsp;: Config:      blinky scripts send a deposit and a withdrawal on docker and local k8s, either way in  
&nbsp;: Doc:         Esquire.WebSocket.md  
&nbsp;   Components:   blinkyPostern,  
&nbsp;                 blinky,  
&nbsp;                 compose,  
&nbsp;                 compose-compact,  
&nbsp;                 k8s,  
&nbsp;                 k8s-compact  

**v2.0.4-2611.2919**  v2.0.4 -- T6: code review  
&nbsp;: Feature:     blinkyPostern limits how many commands one socket has waiting at once; a command over the  
&nbsp;                 limit waits for a free place, or is refused after a set time  
&nbsp;: Fix:         a socket command cut off by its socket closing ends its trace  
&nbsp;: Fix:         blinky reports a command sent while the socket closes as closed, not as unanswered  
&nbsp;: Fix:         blinky's socket stays open when a caller times out its wait for the close  
&nbsp;: Refactoring: the user claims cache and the money command client are one shared copy, used by the  
&nbsp;                 gateway, gateWard and blinkyPostern  
&nbsp;: Refactoring: the error handler of the services sits with the errors it handles  
&nbsp;: Config:      blinkyPostern and gateWard's deploy files list each of the service's own settings; the  
&nbsp;                 message bus settings stay in the bus topology  
&nbsp;: Doc:         Esquire.ContinuingDev.md  
&nbsp;   Components:   common,  
&nbsp;                 gateway,  
&nbsp;                 gateWard,  
&nbsp;                 blinkyPostern,  
&nbsp;                 blinky,  
&nbsp;                 bizTree,  
&nbsp;                 enyMan,  
&nbsp;                 keySmith,  
&nbsp;                 pacMan,  
&nbsp;                 paacMan,  
&nbsp;                 compose,  
&nbsp;                 compose-compact,  
&nbsp;                 k8s,  
&nbsp;                 k8s-compact,  
&nbsp;                 o11y  

**v2.0.4-2611.2900**  v2.0.4 -- the socket in o11y  
&nbsp;: Feature:     blinkyPostern counts its sockets and commands and times each command  
&nbsp;: Feature:     a socket command is one trace, from the postern through paacMan and back  
&nbsp;: Feature:     the socket's answers carry paacMan's two service times  
&nbsp;: Config:      Prometheus collects blinkyPostern on docker and local k8s, classic and compact  
&nbsp;: Config:      the services board has a socket row; the topology board draws blinkyPostern under KeyCloak,  
&nbsp;                 with longer bus lanes and the broker below them  
&nbsp;: Config:      the o11y switches, the o11y check and the health smoke include blinkyPostern  
&nbsp;: Doc:         Esquire.ObservabilityStack.md  
&nbsp;                 Esquire.ObservabilityStack.Inventory.csv  
&nbsp;                 Esquire.ObservabilityStack.Inventory.Compact.csv  
&nbsp;                 Esquire.GrafanaGuide.md  
&nbsp;                 Esquire.TestingStack.md  
&nbsp;   Components:   blinkyPostern,  
&nbsp;                 common,  
&nbsp;                 compose,  
&nbsp;                 compose-compact,  
&nbsp;                 k8s,  
&nbsp;                 k8s-compact,  
&nbsp;                 o11y  

**v2.0.4-2611.2817**  v2.0.4 -- T1-T4: the socket face  
&nbsp;: Feature:     blinkyPostern, a new service: a WebSocket where a user with the BLINKY role sends money  
&nbsp;                 commands and gets each answer back on the same socket  
&nbsp;                 blinky, simple CLI WebSocket client  
&nbsp;   Components:   blinkyPostern,  
&nbsp;                 blinky,  
&nbsp;                 keycloak,  
&nbsp;                 hauberk,  
&nbsp;                 compose,  
&nbsp;                 compose-compact,  
&nbsp;                 k8s,  
&nbsp;                 k8s-compact,  
&nbsp;                 o11y  

**v2.0.4-2611.2712**  v2.0.4 -- T0: the BLINKY role  
&nbsp;: Feature:     the access profile has an Apps tab, listing the apps a user may run  
&nbsp;: Feature:     a kind for app roles and permissions, next to the admin and tool ones  
&nbsp;: Config:      the database image pin moves to v2.0.4-2611.2712, the release of the BLINKY role  
&nbsp;: Doc:         Esquire.ContinuingDev.md  
&nbsp;   Components:   common,  
&nbsp;                 postgres,  
&nbsp;                 doc  

---

## Code Changes

### bizTree/src/main/java/pro/mir0n/esquire/bizTree/changes.txt


**11/29/2026** mir0n  v2.0.4 -- T6: code review -- the shared code in common, the per-socket limit  
BizTreeApplication  
&nbsp;- v2.0.4 -- the scan names backend.error in place of backend.exception (GlobalExceptionHandler moved)  
BizTreeCacheConfig  
&nbsp;- v2.0.4 -- the doc names backend.error in place of backend.exception  

### blinky/src/main/java/pro/mir0n/esquire/blinky/changes.txt

Esquire blinky -- the socket client and its command line  

**11/29/2026** mir0n  v2.0.4 -- T6: code review -- the shared code in common, the per-socket limit  
BlinkyClient  
&nbsp;- v2.0.4 -- send(): the command waits in the map before the closed check; the deadline is orTimeout(), and its  
&nbsp;   TimeoutException becomes the BlinkyException 'no answer within N ms'; closed() returns a copy; BlinkyCommand,  
&nbsp;   BlinkyAnswer and BlinkyClosed from blinky.dto  
IBlinkyClient  
&nbsp;- v2.0.4 -- closed() returns a new copy each call; BlinkyCommand, BlinkyAnswer and BlinkyClosed from blinky.dto  
Blinky  
&nbsp;- v2.0.4 -- the frame types from blinky.dto  
BlinkyFrames  
&nbsp;- v2.0.4 -- the frame types from blinky.dto  
BlinkyLines  
&nbsp;- v2.0.4 -- the frame types from blinky.dto  
dto.BlinkyAnswer  (moved)  
&nbsp;- v2.0.4 -- moved from blinky to blinky.dto  
dto.BlinkyClosed  (moved)  
&nbsp;- v2.0.4 -- moved from blinky to blinky.dto  
dto.BlinkyCommand  (moved)  
&nbsp;- v2.0.4 -- moved from blinky to blinky.dto  

**11/28/2026** mir0n  v2.0.4 -- T2-T3: blinky, the client of blinkyPostern  
Blinky  (new)  
&nbsp;- v2.0.4 -- created: the picocli command line -- signs in (a login id and password on esq-socket, or a client id  
&nbsp;   and secret), opens the socket, sends one command per line from a file or the input, prints each answer; exit 0  
&nbsp;   when every answer is a 2xx, 1 when one is not, 2 when the client could not run. The password and the secret  
&nbsp;   come from the environment or a prompt, never the command line  
BlinkyAnswer  (new)  
&nbsp;- v2.0.4 -- created: one answer frame -- correlationId, status, result or problem, innerMs, outerMs and the frame  
&nbsp;   text; isOk() for a 2xx  
BlinkyClient  (new)  
&nbsp;- v2.0.4 -- created: IBlinkyClient on the JDK WebSocket -- the Bearer token on the upgrade, a correlation id per  
&nbsp;   command, the answers matched back by it, the sends put in a line; the HttpClient pinned to HTTP/1.1  
BlinkyClosed  (new)  
&nbsp;- v2.0.4 -- created: how a socket closed -- the close code and reason; NORMAL 1000, REFUSED 1008, BROKEN -1  
BlinkyCommand  (new)  
&nbsp;- v2.0.4 -- created: one command -- op, kind, id, cmd, fields; money() for an op esq-acct command  
BlinkyException  (new)  
&nbsp;- v2.0.4 -- created: a failure of the client itself  
BlinkyFrames  (new)  
&nbsp;- v2.0.4 -- created: the JSON text frames, the client's side -- commandFrame() and answerOf(), the field names of  
&nbsp;   blinkyPostern  
BlinkyLines  (new)  
&nbsp;- v2.0.4 -- created: one input line as a command -- a JSON command or a money verb (deposit, withdrawal,  
&nbsp;   transfer) with the amount typed positive; null for a blank or # line  
BlinkySignIn  (new)  
&nbsp;- v2.0.4 -- created: the Keycloak token for the socket -- password() on the app client esq-socket, client() on  
&nbsp;   client_credentials  
IBlinkyClient  (new)  
&nbsp;- v2.0.4 -- created: a signed-in socket to blinkyPostern -- send(), closed(), close()  
pom.xml  (new)  
&nbsp;- created: picocli and jackson-databind; maven-shade-plugin builds esquire-blinky.jar with the main class  
&nbsp;   pro.mir0n.esquire.blinky.Blinky  

### blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/changes.txt

Esquire blinkyPostern Microservice  

**11/29/2026** mir0n  v2.0.4 -- T6: code review -- the shared code in common, the per-socket limit  
BlinkyPosternConfig  
&nbsp;- v2.0.4 -- BizBusClient, ClaimsCache, EvictionListener and WebClientUserClaimsClient from common; the claims cache  
&nbsp;   counts under esq.biz.postern.oauth.total; esq.blinky-postern.max-in-flight (default 100) and over-limit-wait-ms  
&nbsp;   (default 0) to the socket handler  
**socket.PosternSocketHandler**  
&nbsp;- v2.0.4 -- maxInFlight and overLimitWaitMs in the constructor: a command over the socket's limit is held until a  
&nbsp;   place frees up, or with a wait answered 429 once it runs out (counted under its op); doOnCancel ends the span of a  
&nbsp;   command its socket closed under; BizBusClient and ClaimsCache from common, SocketCommand from blinkyPostern.dto  
**socket.PosternSession**  
&nbsp;- v2.0.4 -- the per-socket limit: maxInFlight in the constructor (0 = no limit); admit(), hold(), unhold(),  
&nbsp;   heldCount(), release() -- a command over the limit is held, and each command leaving the bus starts the oldest  
&nbsp;   held one; close() drops the held ones  
**socket.PosternMeters**  
&nbsp;- v2.0.4 -- cancelled(span): a command its socket closed under tags esq.status=cancelled and ends its span, nothing  
&nbsp;   counted; openSockets() out; SocketCommand from blinkyPostern.dto  
**socket.PosternFrames**  
&nbsp;- v2.0.4 -- SocketCommand from blinkyPostern.dto  
dto.SocketCommand  (moved)  
&nbsp;- v2.0.4 -- moved from blinkyPostern.socket to blinkyPostern.dto  
bus.BizBusClient  (removed)  
&nbsp;- v2.0.4 -- the copy out; common's backend.messaging.biz.BizBusClient in its place  
oauth.ClaimsCache  (removed)  
&nbsp;- v2.0.4 -- the copy out; common's backend.security.claims.ClaimsCache in its place  
oauth.EvictionListener  (removed)  
&nbsp;- v2.0.4 -- the copy out; common's backend.security.claims.EvictionListener in its place  
oauth.IUserClaimsClient  (removed)  
&nbsp;- v2.0.4 -- the copy out; common's backend.security.claims.IUserClaimsClient in its place  
oauth.WebClientUserClaimsClient  (removed)  
&nbsp;- v2.0.4 -- the copy out; common's backend.security.claims.WebClientUserClaimsClient in its place  
**resources/application.yml**  
&nbsp;- esq.blinky-postern.max-in-flight (BLINKY_POSTERN_MAX_IN_FLIGHT, default 100); esq.blinky-postern.over-limit-wait-ms  
&nbsp;    (BLINKY_POSTERN_OVER_LIMIT_WAIT_MS, default 0)  

**11/29/2026** mir0n  v2.0.4 -- the socket in o11y: meters, traces, the boards  
socket.PosternMeters  (new)  
&nbsp;- v2.0.4 -- created: the socket's meters and its span per command -- the gauge esq.postern.sockets (through  
&nbsp;   Gauges), the counter esq.postern.commands.total (op, status), the timers esq.postern.outer (frame in to answer  
&nbsp;   out) and esq.postern.inner (the bus round trip), both by op; commandSpan() opens the span 'postern '  
&nbsp;   (esq.op, esq.kind) and answered() tags esq.status and ends it. No registry or no tracer -> no-ops  
**socket.PosternSocketHandler**  
&nbsp;- v2.0.4 -- PosternMeters and the service-times flag in the constructor: a socket counts open and closed, every  
&nbsp;   answered frame counts by status with its outer time, a bus answer records the inner time; a span per command  
&nbsp;   goes to the bus client, and with a span the bus correlation id is its trace id; capture follows service-times;  
&nbsp;   a bad frame counts under op bad-frame; statusOf() / detailOf() in place of errorFrame()  
**socket.PosternFrames**  
&nbsp;- v2.0.4 -- statusOf(): the answer body's status, 502 when it has none; answer() reads it  
BlinkyPosternConfig  
&nbsp;- v2.0.4 -- esq.blinky-postern.service-times (default true); the socket handler gets PosternMeters on the meter  
&nbsp;   registry and the tracer, each taken only when observability built it  
**resources/application.yml**  
&nbsp;- esq.blinky-postern.service-times (BLINKY_POSTERN_SERVICE_TIMES, default true);  
&nbsp;   esquire.observability.metrics.histogram-timers: esq.postern.outer, esq.postern.inner  

**11/28/2026** mir0n  v2.0.4 -- T1-T4: blinkyPostern, the socket face of the blinky app  
BlinkyPosternApplication  (new)  
&nbsp;- v2.0.4 -- created: the blinkyPostern process, the side gate of the blinky app; the bus health on  
&nbsp;   /actuator/health, kept out of the readiness group  
BlinkyPosternConfig  (new)  
&nbsp;- v2.0.4 -- created: the beans under esq.blinky-postern -- the biz bus client, the claims cache over keySmith's  
&nbsp;   /esq-claims with its eviction listener, the token decoder on the Keycloak keys (jwk-set-uri), and the socket  
&nbsp;   handler mapped on socket-path  
bus.BizBusClient  (new)  
&nbsp;- v2.0.4 -- created: copied from the gateway's -- the CLIENT end of the biz bus; send() posts a command and  
&nbsp;   returns a Mono completed by the answer with the same correlation id, a deadline sweep, maxPending  
oauth.ClaimsCache  (new)  
&nbsp;- v2.0.4 -- created: copied from the gateway's -- the user claims keyed by login id, evicted by uid, kept while  
&nbsp;   asked for; counts esq.biz.postern.oauth.total (hit / miss / stale)  
oauth.EvictionListener  (new)  
&nbsp;- v2.0.4 -- created: copied from the gateway's -- an access-profile DELETE on the claims bus evicts the user from  
&nbsp;   the claims cache  
oauth.IUserClaimsClient  (new)  
&nbsp;- v2.0.4 -- created: copied from the gateway's -- fetch(loginId) of the user claims  
oauth.WebClientUserClaimsClient  (new)  
&nbsp;- v2.0.4 -- created: copied from the gateway's -- IUserClaimsClient on a WebClient GET to keySmith; a 404 is a  
&nbsp;   BadCredentialsException  
socket.BadFrameException  (new)  
&nbsp;- v2.0.4 -- created: a frame that cannot become a command; carries the status and the client's correlation id  
socket.PosternFrames  (new)  
&nbsp;- v2.0.4 -- created: the JSON text frames -- commandOf() reads a command frame (correlationId, op esq-acct only,  
&nbsp;   kind, id, cmd, fields), answer() and error() write the answer and the problem frames  
socket.PosternSession  (new)  
&nbsp;- v2.0.4 -- created: one signed-in socket -- the login id, the outbound frames on a unicast sink, the commands in  
&nbsp;   flight by client correlation id; close() cancels them  
socket.PosternSocketHandler  (new)  
&nbsp;- v2.0.4 -- created: the WebSocketHandler -- the Bearer token on the upgrade checked on the Keycloak keys, the  
&nbsp;   claims from the cache, the app role required; a refusal closes with 1008 and the reason. Each command frame  
&nbsp;   goes to paacMan over the biz bus with a fresh 32-character bus correlation id and the user's claims; the answer  
&nbsp;   goes back as a frame with the client's correlation id; a repeated in-flight correlation id answers 409. A  
&nbsp;   client gone with no close frame logs as dropped (INFO), any other end of the socket as socket failed (ERROR)  
socket.SignInRefusedException  (new)  
&nbsp;- v2.0.4 -- created: a sign-in the postern refuses; the message is the close reason  
socket.SocketCommand  (new)  
&nbsp;- v2.0.4 -- created: one command frame as it came in -- correlationId, op, kind, id, cmd, fields  
resources/application.yml  (new)  
&nbsp;- created: esq.blinky-postern -- socket-path, app-role, jwk-set-uri, the oauth claims cache (claims-uri on  
&nbsp;   keySmith, cache-idle-ms, timeouts), the biz bus client (timeout, max-pending, sweep); the biz and claims bus  
&nbsp;   refs, the observability switches, the management port and its health groups  
resources/logback-spring.xml  (new)  
&nbsp;- created: the develop and msg channels writing logs/blinkyPostern-develop.log and logs/blinkyPostern-msg.log  
pom.xml  (new)  
&nbsp;- created: depends on esquire-common, herald-messaging, herald-tp-activemq, spring-boot-starter-webflux,  
&nbsp;   spring-boot-starter-actuator and spring-security-oauth2-jose; spring-boot-maven-plugin builds  
&nbsp;   esquire-blinky-postern.jar  
Dockerfile  (new)  
&nbsp;- created: COPY target/esquire-blinky-postern.jar app.jar  
compose.yaml  (new)  
&nbsp;- created: builds the esquire.blinky-postern image from this module  

### common/src/main/java/pro/mir0n/esquire/backend/changes.txt


**11/29/2026** mir0n  v2.0.4 -- T6: code review -- the shared code in common, the per-socket limit  
messaging.biz.BizBusClient  (new)  
&nbsp;- v2.0.4 -- moved from gateway.bus to common backend.messaging.biz: a plain class built by each service's @Bean --  
&nbsp;   constructor (timeoutSeconds, maxPending, sweepMs, ObjectProvider), start() / stop() in place of  
&nbsp;   @PostConstruct / @PreDestroy  
security.claims.ClaimsCache  (new)  
&nbsp;- v2.0.4 -- moved from gateway.oauth to common backend.security.claims; the meter name from the constructor  
&nbsp;   (ClaimsCache(delegate, idleMs, meterName)); size() public  
security.claims.EvictionListener  (new)  
&nbsp;- v2.0.4 -- moved from gateway.oauth to common backend.security.claims  
security.claims.IUserClaimsClient  (new)  
&nbsp;- v2.0.4 -- moved from gateway.oauth to common backend.security.claims; javadoc on the interface and fetch()  
security.claims.WebClientUserClaimsClient  (new)  
&nbsp;- v2.0.4 -- moved from gateway.oauth to common backend.security.claims  
error.GlobalExceptionHandler  (moved)  
&nbsp;- v2.0.4 -- moved from backend.exception to backend.error  
exception.GlobalExceptionHandler  (removed)  
&nbsp;- v2.0.4 -- moved to error.GlobalExceptionHandler  
**pom.xml**  
&nbsp;- spring-webflux, provided scope (the claims cache's WebClient)  

**11/29/2026** mir0n  v2.0.4 -- the socket in o11y: meters, traces, the boards  
**o11y.ObservabilityConfig**  
&nbsp;- v2.0.4 -- esqLatencyHistograms(): a service names its own timers in  
&nbsp;   esquire.observability.metrics.histogram-timers, and they join the gated timers  

### common/src/main/java/pro/mir0n/esquire/common/changes.txt


**11/27/2026** mir0n  v2.0.4 -- the BLINKY role: the Apps permissions  
**esq-entity-dictionaries.xml**  
&nbsp;- v2.0.4 -- access profile layer 5 "Apps" (field apps, tab-iknf-table "App Name,Allowed")  
**esq-object-kinds.xml**  
&nbsp;- v2.0.4 -- kind 984 apps "App permissions" in place of the reserved comment  

### enyMan/src/main/java/pro/mir0n/esquire/enyMan/changes.txt


**11/29/2026** mir0n  v2.0.4 -- T6: code review -- the shared code in common, the per-socket limit  
EnyManConfig  
&nbsp;- v2.0.4 -- the scan names backend.error in place of backend.exception (GlobalExceptionHandler moved)  

### gateWard/src/main/java/pro/mir0n/esquire/gateWard/changes.txt


**11/29/2026** mir0n  v2.0.4 -- T6: code review -- the shared code in common, the per-socket limit  
BizTreeCacheErrorAdvice  
&nbsp;- v2.0.4 -- the doc names backend.error.GlobalExceptionHandler  

### gateway/src/main/java/pro/mir0n/esquire/gateway/changes.txt


**11/29/2026** mir0n  v2.0.4 -- T6: code review -- the shared code in common, the per-socket limit  
GatewayConfig  
&nbsp;- v2.0.4 -- bizBusClient() @Bean: common's BizBusClient on esq.gateway.biz-bus.timeout-seconds / max-pending /  
&nbsp;   sweep-ms, start / stop  
**bus.BizBusRoutingFilter**  
&nbsp;- v2.0.4 -- BizBusClient from common (backend.messaging.biz)  
**config.SecurityConfig**  
&nbsp;- v2.0.4 -- ClaimsCache, EvictionListener and WebClientUserClaimsClient from common (backend.security.claims); the  
&nbsp;   cache counts under esq.biz.gw.oauth.total  
**oauth.AuthenticationConverter**  
&nbsp;- v2.0.4 -- ClaimsCache from common (backend.security.claims)  
bus.BizBusClient  (removed)  
&nbsp;- v2.0.4 -- moved to common backend.messaging.biz  
oauth.ClaimsCache  (removed)  
&nbsp;- v2.0.4 -- moved to common backend.security.claims  
oauth.EvictionListener  (removed)  
&nbsp;- v2.0.4 -- moved to common backend.security.claims  
oauth.IUserClaimsClient  (removed)  
&nbsp;- v2.0.4 -- moved to common backend.security.claims  
oauth.WebClientUserClaimsClient  (removed)  
&nbsp;- v2.0.4 -- moved to common backend.security.claims  

### hauberk/changes.txt


**11/28/2026** mir0n  v2.0.4 -- the socket tx load over blinkyPostern  
chain.SocketFrames  (new)  
&nbsp;- v2.0.4 -- created: what the socket chains share -- newCorrelationId (cid), money() the esq-acct frame on kind  
&nbsp;   50, AWAIT 35 s, answer() the check matching the cid and status 200  
chain.SocketOpen  (new)  
&nbsp;- v2.0.4 -- created: ws connect to postern.socket, then a probe frame with no id that must come back 400 with the  
&nbsp;   same correlationId -- a refused sign-in fails here  
chain.SocketDeposit  (new)  
&nbsp;- v2.0.4 -- created: the deposit (typeId 1) as a socket frame, awaiting its answer  
chain.SocketWithdrawal  (new)  
&nbsp;- v2.0.4 -- created: the withdrawal (typeId 2, the amount negated) as a socket frame, awaiting its answer  
chain.SocketTransfer  (new)  
&nbsp;- v2.0.4 -- created: the transfer (typeId 3, the amount negated, id2 / kind2 / rate 1) as a socket frame,  
&nbsp;   awaiting its answer  
**config.EsqHauberkConfig**  
&nbsp;- v2.0.4 -- POSTERN_SOCKET (postern.socket, optional)  
**simulations.LoadScenarios**  
&nbsp;- v2.0.4 -- SOCKET_TX (load-socket-tx): the tx cycle over the socket, one socket per VU opened after the pool  
&nbsp;   fetch  
simulations.SocketTxLoadSimulation  (new)  
&nbsp;- v2.0.4 -- created: socket-tx-load -- LoadScenarios.SOCKET_TX on super.tx.workers for super.duration.seconds;  
&nbsp;   postern.socket required  
**resources/logback.xml**  
&nbsp;- the header comment reads "Esquire Haubergeon: logging." -- a "--" inside an XML comment made the file  
&nbsp;   unreadable  
**hauberk.properties**  
&nbsp;- postern.socket=ws://localhost:7071/socket  
**hauberk-compact.properties**  
&nbsp;- postern.socket=ws://localhost:7071/socket  
**hauberk-k8s.properties**  
&nbsp;- postern.socket=ws://blinky.esquire.localhost/socket  
**hauberk-k8s-compact.properties**  
&nbsp;- postern.socket=ws://blinky.esquire.localhost/socket  

### keySmith/src/main/java/pro/mir0n/esquire/keySmith/changes.txt


**11/29/2026** mir0n  v2.0.4 -- T6: code review -- the shared code in common, the per-socket limit  
KeySmithConfig  
&nbsp;- v2.0.4 -- the scan names backend.error in place of backend.exception (GlobalExceptionHandler moved)  

### paacMan/src/main/java/pro/mir0n/esquire/paacMan/changes.txt


**11/29/2026** mir0n  v2.0.4 -- T6: code review -- the shared code in common, the per-socket limit  
PaacManApplication  
&nbsp;- v2.0.4 -- the scan names backend.error in place of backend.exception (GlobalExceptionHandler moved)  

### pacMan/src/main/java/pro/mir0n/esquire/pacMan/changes.txt


**11/29/2026** mir0n  v2.0.4 -- T6: code review -- the shared code in common, the per-socket limit  
PacManApplication  
&nbsp;- v2.0.4 -- the scan names backend.error in place of backend.exception (GlobalExceptionHandler moved)  

---

## Commits

```

-- 2026-12-08 | commit: 892c534 | mir0n.the.programmer | v2.0.4 -- finalization: the docs describe the WebSocket face --
M	README.md
M	Releases.md
M	compose-compact/o11y/grafana/gen-topology.py
M	compose/o11y/grafana/gen-topology.py
M	doc/Esquire.Auth.md
M	doc/Esquire.ContinuingDev.md
M	doc/Esquire.DevProcess.md
M	doc/Esquire.DevSetup.md
M	doc/Esquire.GrafanaGuide.md
M	doc/Esquire.Haubergeon.md
M	doc/Esquire.HighAvailability.md
M	doc/Esquire.ObservabilityStack.Inventory.SuperCompact.csv
M	doc/Esquire.TestingStack.md
M	doc/Esquire.WebSocket.md
M	doc/img/ws-big-picture.svg
A	doc/logo/blinky.svg
A	doc/logo/blinkyPostern.svg
D	doc/media/ComponentModel.Compact.png
M	doc/media/ComponentModel.Compact.svg
D	doc/media/ComponentModel.png
M	doc/media/ComponentModel.svg
M	doc/model/ComponentModel.vsdx
M	doc/release_notes.txt
M	doc/services.configuring.md
M	doc/v2.0.x.Goals.md
M	doc/v2.0.x.Planning.md
M	k8s-compact/values/aukeep.yaml
M	k8s-compact/values/backend.yaml
M	k8s-compact/values/blinky-postern.yaml
M	k8s-compact/values/gateward.yaml
M	k8s-compact/values/mesnie.yaml
M	k8s-compact/values/paacman.yaml
M	k8s-compact/values/pacman.yaml
M	k8s/values/activemq.yaml
M	k8s/values/aukeep.yaml
M	k8s/values/backend.yaml
M	k8s/values/biztree.yaml
M	k8s/values/blinky-postern.yaml
M	k8s/values/enyman.yaml
M	k8s/values/gateway.yaml
M	k8s/values/kcmaster.yaml
M	k8s/values/keycloak.yaml
M	k8s/values/keysmith.yaml
M	k8s/values/paacman.yaml
M	k8s/values/pacman.yaml
M	k8s/values/postgres.yaml
 46 files changed, 6344 insertions(+), 1566 deletions(-)

-- 2026-12-08 | commit: f053e91 | mir0n.the.programmer | v2.0.4 -- T8: blinkyPostern on OKE --
M	.github/scripts/deploy-oke.sh
M	.github/scripts/oke-build-push.sh
A	blinky/blinky-money-oke.bat
M	blinky/blinky-money.bat
M	compose-compact/o11y/grafana/gen-topology.py
M	doc/Esquire.WebSocket.md
M	doc/img/ws-edges.svg
M	doc/release_notes.txt
M	hauberk/hauberk-oke.properties
M	k8s-oci-compact/cluster/ingress.yaml
M	k8s-oci-compact/ghcr-push.bat
M	k8s-oci-compact/grafana/esquire-topology.json
M	k8s-oci-compact/oke-down.bat
M	k8s-oci-compact/oke-o11y-off.bat
M	k8s-oci-compact/oke-o11y-on.bat
M	k8s-oci-compact/oke-rebuild.bat
M	k8s-oci-compact/oke-up.bat
A	k8s-oci-compact/values/blinky-postern.yaml
M	k8s-oci/cluster/ingress.yaml
M	k8s-oci/ghcr-push.bat
M	k8s-oci/oke-down.bat
M	k8s-oci/oke-up.bat
A	k8s-oci/values/blinky-postern.yaml
M	test/config-parity/config-parity.py
M	test/o11y/fleet-supercompact-k8s.bat
 25 files changed, 1082 insertions(+), 129 deletions(-)

-- 2026-11-30 | commit: d9305be | mir0n.the.programmer | v2.0.4 -- T7: the postern's edge --
A	blinky/blinky-money-docker.bat
A	blinky/blinky-money-k8s-tls.bat
A	blinky/blinky-money-k8s.bat
A	blinky/blinky-money.bat
A	blinkyPostern/k8s-tls.bat
M	blinkyPostern/src/main/resources/application.yml
M	compose-compact/compose.yaml
M	compose/compose.yaml
A	doc/Esquire.WebSocket.md
A	doc/img/ws-big-picture.svg
A	doc/img/ws-edges.svg
A	doc/img/ws-sign-in-and-command.svg
M	doc/release_notes.txt
M	k8s-compact/charts/esquire-blinky-postern/templates/configmap.yaml
M	k8s-compact/charts/esquire-blinky-postern/templates/deployment.yaml
M	k8s-compact/charts/esquire-blinky-postern/templates/service.yaml
M	k8s-compact/charts/esquire-blinky-postern/values.yaml
M	k8s-compact/values/blinky-postern.yaml
M	k8s/charts/esquire-blinky-postern/templates/configmap.yaml
M	k8s/charts/esquire-blinky-postern/templates/deployment.yaml
M	k8s/charts/esquire-blinky-postern/templates/service.yaml
M	k8s/charts/esquire-blinky-postern/values.yaml
M	k8s/values/blinky-postern.yaml
 23 files changed, 1055 insertions(+), 13 deletions(-)

-- 2026-11-29 | commit: 10eb57a | mir0n.the.programmer | v2.0.4 -- T6: code review --
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/BizTreeApplication.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/BizTreeCacheConfig.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/changes.txt
M	blinky/src/main/java/pro/mir0n/esquire/blinky/Blinky.java
M	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyClient.java
M	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyFrames.java
M	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyLines.java
M	blinky/src/main/java/pro/mir0n/esquire/blinky/IBlinkyClient.java
M	blinky/src/main/java/pro/mir0n/esquire/blinky/changes.txt
R088	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyAnswer.java	blinky/src/main/java/pro/mir0n/esquire/blinky/dto/BlinkyAnswer.java
R087	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyClosed.java	blinky/src/main/java/pro/mir0n/esquire/blinky/dto/BlinkyClosed.java
R089	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyCommand.java	blinky/src/main/java/pro/mir0n/esquire/blinky/dto/BlinkyCommand.java
M	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyClientTest.java
M	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyFramesTest.java
M	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyLinesTest.java
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/BlinkyPosternConfig.java
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/changes.txt
R082	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/SocketCommand.java	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/dto/SocketCommand.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/oauth/ClaimsCache.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/oauth/EvictionListener.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/oauth/IUserClaimsClient.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/oauth/WebClientUserClaimsClient.java
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternFrames.java
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternMeters.java
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSession.java
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketHandler.java
M	blinkyPostern/src/main/resources/application.yml
D	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/bus/BizBusClientTest.java
M	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternFramesTest.java
M	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSessionTest.java
M	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketHandlerTest.java
M	common/pom.xml
M	common/src/main/java/pro/mir0n/esquire/backend/changes.txt
R096	common/src/main/java/pro/mir0n/esquire/backend/exception/GlobalExceptionHandler.java	common/src/main/java/pro/mir0n/esquire/backend/error/GlobalExceptionHandler.java
R084	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/bus/BizBusClient.java	common/src/main/java/pro/mir0n/esquire/backend/messaging/biz/BizBusClient.java
R076	gateway/src/main/java/pro/mir0n/esquire/gateway/oauth/ClaimsCache.java	common/src/main/java/pro/mir0n/esquire/backend/security/claims/ClaimsCache.java
R090	gateway/src/main/java/pro/mir0n/esquire/gateway/oauth/EvictionListener.java	common/src/main/java/pro/mir0n/esquire/backend/security/claims/EvictionListener.java
R052	gateway/src/main/java/pro/mir0n/esquire/gateway/oauth/IUserClaimsClient.java	common/src/main/java/pro/mir0n/esquire/backend/security/claims/IUserClaimsClient.java
R092	gateway/src/main/java/pro/mir0n/esquire/gateway/oauth/WebClientUserClaimsClient.java	common/src/main/java/pro/mir0n/esquire/backend/security/claims/WebClientUserClaimsClient.java
R098	gateway/src/test/java/pro/mir0n/esquire/gateway/bus/BizBusClientTest.java	common/src/test/java/pro/mir0n/esquire/backend/messaging/biz/BizBusClientTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/o11y/O11yMeterDriftTest.java
R090	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/oauth/OAuthTest.java	common/src/test/java/pro/mir0n/esquire/backend/security/claims/ClaimsCacheTest.java
R098	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/oauth/WebClientUserClaimsClientTest.java	common/src/test/java/pro/mir0n/esquire/backend/security/claims/WebClientUserClaimsClientTest.java
M	compose-compact/compose.yaml
M	compose/compose.yaml
M	doc/Esquire.ContinuingDev.md
M	doc/release_notes.txt
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/EnyManConfig.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/changes.txt
M	gateWard/src/main/java/pro/mir0n/esquire/gateWard/BizTreeCacheErrorAdvice.java
M	gateWard/src/main/java/pro/mir0n/esquire/gateWard/changes.txt
M	gateway/src/main/java/pro/mir0n/esquire/gateway/GatewayConfig.java
D	gateway/src/main/java/pro/mir0n/esquire/gateway/bus/BizBusClient.java
M	gateway/src/main/java/pro/mir0n/esquire/gateway/bus/BizBusRoutingFilter.java
M	gateway/src/main/java/pro/mir0n/esquire/gateway/changes.txt
M	gateway/src/main/java/pro/mir0n/esquire/gateway/config/SecurityConfig.java
M	gateway/src/main/java/pro/mir0n/esquire/gateway/oauth/AuthenticationConverter.java
M	gateway/src/test/java/pro/mir0n/esquire/gateway/bus/BizBusRoutingFilterTest.java
M	gateway/src/test/java/pro/mir0n/esquire/gateway/oauth/OAuthTest.java
M	k8s-compact/charts/esquire-blinky-postern/templates/configmap.yaml
M	k8s-compact/charts/esquire-blinky-postern/values.yaml
M	k8s-compact/charts/esquire-gateward/templates/configmap.yaml
M	k8s-compact/charts/esquire-gateward/values.yaml
M	k8s-compact/values/aukeep.yaml
M	k8s-compact/values/backend.yaml
M	k8s-compact/values/blinky-postern.yaml
M	k8s-compact/values/gateward.yaml
M	k8s-compact/values/mesnie.yaml
M	k8s-compact/values/paacman.yaml
M	k8s-compact/values/pacman.yaml
M	k8s/charts/esquire-blinky-postern/templates/configmap.yaml
M	k8s/charts/esquire-blinky-postern/values.yaml
M	keySmith/src/main/java/pro/mir0n/esquire/keySmith/KeySmithConfig.java
M	keySmith/src/main/java/pro/mir0n/esquire/keySmith/changes.txt
M	paacMan/src/main/java/pro/mir0n/esquire/paacMan/PaacManApplication.java
M	paacMan/src/main/java/pro/mir0n/esquire/paacMan/changes.txt
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/PacManApplication.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/changes.txt
M	test/o11y/o11y-inventory.py
 79 files changed, 783 insertions(+), 737 deletions(-)

-- 2026-11-29 | commit: da72599 | mir0n.the.programmer | v2.0.4 -- the socket in o11y --
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/BlinkyPosternConfig.java
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/changes.txt
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternFrames.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternMeters.java
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketHandler.java
M	blinkyPostern/src/main/resources/application.yml
A	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/oauth/OAuthTest.java
A	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/oauth/WebClientUserClaimsClientTest.java
M	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketHandlerTest.java
M	common/src/main/java/pro/mir0n/esquire/backend/changes.txt
M	common/src/main/java/pro/mir0n/esquire/backend/o11y/ObservabilityConfig.java
A	common/src/test/java/pro/mir0n/esquire/backend/o11y/EsqLatencyHistogramsTest.java
M	compose-compact/o11y-log-off.bat
M	compose-compact/o11y-log-on.bat
M	compose-compact/o11y-off.bat
M	compose-compact/o11y-on.bat
M	compose-compact/o11y/grafana/gen-dashboard.py
M	compose-compact/o11y/grafana/gen-topology.py
A	compose-compact/o11y/grafana/icons/blinkypostern.svg
M	compose-compact/o11y/grafana/provisioning/dashboards/esquire-logging.json
M	compose-compact/o11y/grafana/provisioning/dashboards/esquire-services.json
M	compose-compact/o11y/grafana/provisioning/dashboards/esquire-topology.json
M	compose-compact/o11y/prometheus.yml
M	compose/o11y-log-off.bat
M	compose/o11y-log-on.bat
M	compose/o11y-off.bat
M	compose/o11y-on.bat
M	compose/o11y-verify.bat
M	compose/o11y/grafana/gen-dashboard.py
M	compose/o11y/grafana/gen-topology.py
A	compose/o11y/grafana/icons/blinkypostern.svg
M	compose/o11y/grafana/provisioning/dashboards/esquire-logging.json
M	compose/o11y/grafana/provisioning/dashboards/esquire-services.json
M	compose/o11y/grafana/provisioning/dashboards/esquire-topology.json
M	compose/o11y/prometheus.yml
M	doc/Esquire.GrafanaGuide.md
M	doc/Esquire.ObservabilityStack.Inventory.Compact.csv
M	doc/Esquire.ObservabilityStack.Inventory.csv
M	doc/Esquire.ObservabilityStack.md
M	doc/Esquire.TestingStack.md
M	doc/release_notes.txt
M	k8s-compact/charts/infra/grafana/dashboards/esquire-logging.json
M	k8s-compact/charts/infra/grafana/dashboards/esquire-services.json
M	k8s-compact/charts/infra/grafana/dashboards/esquire-topology.json
A	k8s-compact/charts/infra/grafana/icons/blinkypostern.svg
M	k8s-compact/charts/infra/prometheus/templates/configmap.yaml
M	k8s-compact/o11y-full-on.bat
M	k8s-compact/o11y-log-off.bat
M	k8s-compact/o11y-log-on.bat
M	k8s-compact/o11y-off.bat
M	k8s-compact/o11y-on.bat
M	k8s-compact/values/blinky-postern.yaml
M	k8s-oci-compact/grafana/esquire-logging.json
M	k8s-oci-compact/grafana/esquire-services.json
M	k8s-oci/grafana/esquire-logging.json
M	k8s-oci/grafana/esquire-services.json
M	k8s/charts/infra/grafana/dashboards/esquire-logging.json
M	k8s/charts/infra/grafana/dashboards/esquire-services.json
M	k8s/charts/infra/grafana/dashboards/esquire-topology.json
A	k8s/charts/infra/grafana/icons/blinkypostern.svg
M	k8s/charts/infra/prometheus/templates/configmap.yaml
M	k8s/o11y-full-on.bat
M	k8s/o11y-log-off.bat
M	k8s/o11y-log-on.bat
M	k8s/o11y-off.bat
M	k8s/o11y-on.bat
M	k8s/o11y-verify.bat
M	test/health-smoke/README.md
M	test/health-smoke/run.sh
M	test/o11y/fleet-compact-k8s.bat
M	test/o11y/fleet-compact.bat
M	test/o11y/o11y-inventory.py
M	test/o11y/o11y-verify.py
 73 files changed, 5091 insertions(+), 423 deletions(-)

-- 2026-11-28 | commit: cff355b | mir0n.the.programmer | v2.0.4 -- T1-T4: the socket face --
A	blinky/pom.xml
A	blinky/src/main/java/pro/mir0n/esquire/blinky/Blinky.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyAnswer.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyClient.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyClosed.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyCommand.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyException.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyFrames.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyLines.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkySignIn.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/IBlinkyClient.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/changes.txt
A	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyCliTest.java
A	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyClientTest.java
A	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyFramesTest.java
A	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyLinesTest.java
A	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkySignInTest.java
A	blinkyPostern/Dockerfile
A	blinkyPostern/compose.yaml
A	blinkyPostern/pom.xml
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/BlinkyPosternApplication.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/BlinkyPosternConfig.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/bus/BizBusClient.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/changes.txt
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/oauth/ClaimsCache.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/oauth/EvictionListener.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/oauth/IUserClaimsClient.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/oauth/WebClientUserClaimsClient.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/BadFrameException.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternFrames.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSession.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketHandler.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/SignInRefusedException.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/SocketCommand.java
A	blinkyPostern/src/main/resources/application.yml
A	blinkyPostern/src/main/resources/logback-spring.xml
A	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/bus/BizBusClientTest.java
A	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternFramesTest.java
A	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSessionTest.java
A	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketHandlerTest.java
M	compose-compact/compose-rebuild.bat
M	compose-compact/compose.yaml
M	compose/compose-rebuild.bat
M	compose/compose.yaml
M	doc/release_notes.txt
M	hauberk/changes.txt
M	hauberk/hauberk-compact.properties
M	hauberk/hauberk-k8s-compact.properties
M	hauberk/hauberk-k8s.properties
M	hauberk/hauberk.properties
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketDeposit.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketFrames.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketOpen.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketTransfer.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketWithdrawal.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/config/EsqHauberkConfig.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/LoadScenarios.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/SocketTxLoadSimulation.java
M	hauberk/src/main/resources/logback.xml
A	k8s-compact/charts/esquire-blinky-postern/Chart.yaml
A	k8s-compact/charts/esquire-blinky-postern/templates/configmap.yaml
A	k8s-compact/charts/esquire-blinky-postern/templates/deployment.yaml
A	k8s-compact/charts/esquire-blinky-postern/templates/ingress.yaml
A	k8s-compact/charts/esquire-blinky-postern/templates/service.yaml
A	k8s-compact/charts/esquire-blinky-postern/values.yaml
M	k8s-compact/k8s-down.bat
M	k8s-compact/k8s-rebuild.bat
M	k8s-compact/k8s-up.bat
A	k8s-compact/values/blinky-postern.yaml
M	k8s-compact/values/keycloak.yaml
A	k8s/charts/esquire-blinky-postern/Chart.yaml
A	k8s/charts/esquire-blinky-postern/templates/configmap.yaml
A	k8s/charts/esquire-blinky-postern/templates/deployment.yaml
A	k8s/charts/esquire-blinky-postern/templates/ingress.yaml
A	k8s/charts/esquire-blinky-postern/templates/service.yaml
A	k8s/charts/esquire-blinky-postern/values.yaml
M	k8s/k8s-down.bat
M	k8s/k8s-rebuild.bat
M	k8s/k8s-up.bat
A	k8s/values/blinky-postern.yaml
M	keycloak/Dockerfile.keycloak
M	keycloak/import/esquire.json
M	pom.xml
M	test/config-parity/config-parity.py
M	test/o11y/o11y-verify.py
 85 files changed, 4661 insertions(+), 11 deletions(-)

-- 2026-11-27 | commit: 1f07ff5 | mir0n.the.programmer | v2.0.4 -- T0: the BLINKY role --
M	auKeep/pom.xml
M	audit/pom.xml
M	bizTree/pom.xml
M	common/pom.xml
M	common/src/main/java/pro/mir0n/esquire/common/changes.txt
M	common/src/main/resources/esq-entity-dictionaries.xml
M	common/src/main/resources/esq-object-kinds.xml
M	doc/Esquire.ContinuingDev.md
M	doc/release_notes.txt
M	enyMan/pom.xml
M	gateWard/pom.xml
M	gateway/pom.xml
A	hauberk/src/main/resources/logback.xml
M	k8s-compact/values/postgres.yaml
M	kcMaster/pom.xml
M	keySmith/pom.xml
M	mesnie/pom.xml
M	paacMan/pom.xml
M	pacMan/pom.xml
M	pom.xml
M	postgres/Dockerfile
 21 files changed, 158 insertions(+), 58 deletions(-)
```

---

## Files Modified

```
M	.github/scripts/deploy-oke.sh
M	.github/scripts/oke-build-push.sh
M	README.md
M	Releases.md
M	auKeep/pom.xml
M	audit/pom.xml
M	bizTree/pom.xml
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/BizTreeApplication.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/BizTreeCacheConfig.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/changes.txt
A	blinky/blinky-money-docker.bat
A	blinky/blinky-money-k8s-tls.bat
A	blinky/blinky-money-k8s.bat
A	blinky/blinky-money-oke.bat
A	blinky/blinky-money.bat
A	blinky/pom.xml
A	blinky/src/main/java/pro/mir0n/esquire/blinky/Blinky.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyClient.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyException.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyFrames.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyLines.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkySignIn.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/IBlinkyClient.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/changes.txt
A	blinky/src/main/java/pro/mir0n/esquire/blinky/dto/BlinkyAnswer.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/dto/BlinkyClosed.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/dto/BlinkyCommand.java
A	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyCliTest.java
A	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyClientTest.java
A	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyFramesTest.java
A	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyLinesTest.java
A	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkySignInTest.java
A	blinkyPostern/Dockerfile
A	blinkyPostern/compose.yaml
A	blinkyPostern/k8s-tls.bat
A	blinkyPostern/pom.xml
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/BlinkyPosternApplication.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/BlinkyPosternConfig.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/changes.txt
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/dto/SocketCommand.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/BadFrameException.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternFrames.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternMeters.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSession.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketHandler.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/SignInRefusedException.java
A	blinkyPostern/src/main/resources/application.yml
A	blinkyPostern/src/main/resources/logback-spring.xml
A	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternFramesTest.java
A	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSessionTest.java
A	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketHandlerTest.java
M	common/pom.xml
M	common/src/main/java/pro/mir0n/esquire/backend/changes.txt
R096	common/src/main/java/pro/mir0n/esquire/backend/exception/GlobalExceptionHandler.java	common/src/main/java/pro/mir0n/esquire/backend/error/GlobalExceptionHandler.java
R071	gateway/src/main/java/pro/mir0n/esquire/gateway/bus/BizBusClient.java	common/src/main/java/pro/mir0n/esquire/backend/messaging/biz/BizBusClient.java
M	common/src/main/java/pro/mir0n/esquire/backend/o11y/ObservabilityConfig.java
R076	gateway/src/main/java/pro/mir0n/esquire/gateway/oauth/ClaimsCache.java	common/src/main/java/pro/mir0n/esquire/backend/security/claims/ClaimsCache.java
R090	gateway/src/main/java/pro/mir0n/esquire/gateway/oauth/EvictionListener.java	common/src/main/java/pro/mir0n/esquire/backend/security/claims/EvictionListener.java
R052	gateway/src/main/java/pro/mir0n/esquire/gateway/oauth/IUserClaimsClient.java	common/src/main/java/pro/mir0n/esquire/backend/security/claims/IUserClaimsClient.java
R092	gateway/src/main/java/pro/mir0n/esquire/gateway/oauth/WebClientUserClaimsClient.java	common/src/main/java/pro/mir0n/esquire/backend/security/claims/WebClientUserClaimsClient.java
M	common/src/main/java/pro/mir0n/esquire/common/changes.txt
M	common/src/main/resources/esq-entity-dictionaries.xml
M	common/src/main/resources/esq-object-kinds.xml
R098	gateway/src/test/java/pro/mir0n/esquire/gateway/bus/BizBusClientTest.java	common/src/test/java/pro/mir0n/esquire/backend/messaging/biz/BizBusClientTest.java
A	common/src/test/java/pro/mir0n/esquire/backend/o11y/EsqLatencyHistogramsTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/o11y/O11yMeterDriftTest.java
A	common/src/test/java/pro/mir0n/esquire/backend/security/claims/ClaimsCacheTest.java
A	common/src/test/java/pro/mir0n/esquire/backend/security/claims/WebClientUserClaimsClientTest.java
M	compose-compact/compose-rebuild.bat
M	compose-compact/compose.yaml
M	compose-compact/o11y-log-off.bat
M	compose-compact/o11y-log-on.bat
M	compose-compact/o11y-off.bat
M	compose-compact/o11y-on.bat
M	compose-compact/o11y/grafana/gen-dashboard.py
M	compose-compact/o11y/grafana/gen-topology.py
A	compose-compact/o11y/grafana/icons/blinkypostern.svg
M	compose-compact/o11y/grafana/provisioning/dashboards/esquire-logging.json
M	compose-compact/o11y/grafana/provisioning/dashboards/esquire-services.json
M	compose-compact/o11y/grafana/provisioning/dashboards/esquire-topology.json
M	compose-compact/o11y/prometheus.yml
M	compose/compose-rebuild.bat
M	compose/compose.yaml
M	compose/o11y-log-off.bat
M	compose/o11y-log-on.bat
M	compose/o11y-off.bat
M	compose/o11y-on.bat
M	compose/o11y-verify.bat
M	compose/o11y/grafana/gen-dashboard.py
M	compose/o11y/grafana/gen-topology.py
A	compose/o11y/grafana/icons/blinkypostern.svg
M	compose/o11y/grafana/provisioning/dashboards/esquire-logging.json
M	compose/o11y/grafana/provisioning/dashboards/esquire-services.json
M	compose/o11y/grafana/provisioning/dashboards/esquire-topology.json
M	compose/o11y/prometheus.yml
M	doc/Esquire.Auth.md
M	doc/Esquire.ContinuingDev.md
M	doc/Esquire.DevProcess.md
M	doc/Esquire.DevSetup.md
M	doc/Esquire.GrafanaGuide.md
M	doc/Esquire.Haubergeon.md
M	doc/Esquire.HighAvailability.md
M	doc/Esquire.ObservabilityStack.Inventory.Compact.csv
M	doc/Esquire.ObservabilityStack.Inventory.SuperCompact.csv
M	doc/Esquire.ObservabilityStack.Inventory.csv
M	doc/Esquire.ObservabilityStack.md
M	doc/Esquire.TestingStack.md
A	doc/Esquire.WebSocket.md
A	doc/img/ws-big-picture.svg
A	doc/img/ws-edges.svg
A	doc/img/ws-sign-in-and-command.svg
A	doc/logo/blinky.svg
A	doc/logo/blinkyPostern.svg
D	doc/media/ComponentModel.Compact.png
M	doc/media/ComponentModel.Compact.svg
D	doc/media/ComponentModel.png
M	doc/media/ComponentModel.svg
M	doc/model/ComponentModel.vsdx
M	doc/release_notes.txt
M	doc/services.configuring.md
M	doc/v2.0.x.Goals.md
M	doc/v2.0.x.Planning.md
M	enyMan/pom.xml
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/EnyManConfig.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/changes.txt
M	gateWard/pom.xml
M	gateWard/src/main/java/pro/mir0n/esquire/gateWard/BizTreeCacheErrorAdvice.java
M	gateWard/src/main/java/pro/mir0n/esquire/gateWard/changes.txt
M	gateway/pom.xml
M	gateway/src/main/java/pro/mir0n/esquire/gateway/GatewayConfig.java
M	gateway/src/main/java/pro/mir0n/esquire/gateway/bus/BizBusRoutingFilter.java
M	gateway/src/main/java/pro/mir0n/esquire/gateway/changes.txt
M	gateway/src/main/java/pro/mir0n/esquire/gateway/config/SecurityConfig.java
M	gateway/src/main/java/pro/mir0n/esquire/gateway/oauth/AuthenticationConverter.java
M	gateway/src/test/java/pro/mir0n/esquire/gateway/bus/BizBusRoutingFilterTest.java
M	gateway/src/test/java/pro/mir0n/esquire/gateway/oauth/OAuthTest.java
M	hauberk/changes.txt
M	hauberk/hauberk-compact.properties
M	hauberk/hauberk-k8s-compact.properties
M	hauberk/hauberk-k8s.properties
M	hauberk/hauberk-oke.properties
M	hauberk/hauberk.properties
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketDeposit.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketFrames.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketOpen.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketTransfer.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketWithdrawal.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/config/EsqHauberkConfig.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/LoadScenarios.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/SocketTxLoadSimulation.java
A	hauberk/src/main/resources/logback.xml
A	k8s-compact/charts/esquire-blinky-postern/Chart.yaml
A	k8s-compact/charts/esquire-blinky-postern/templates/configmap.yaml
A	k8s-compact/charts/esquire-blinky-postern/templates/deployment.yaml
A	k8s-compact/charts/esquire-blinky-postern/templates/ingress.yaml
A	k8s-compact/charts/esquire-blinky-postern/templates/service.yaml
A	k8s-compact/charts/esquire-blinky-postern/values.yaml
M	k8s-compact/charts/esquire-gateward/templates/configmap.yaml
M	k8s-compact/charts/esquire-gateward/values.yaml
M	k8s-compact/charts/infra/grafana/dashboards/esquire-logging.json
M	k8s-compact/charts/infra/grafana/dashboards/esquire-services.json
M	k8s-compact/charts/infra/grafana/dashboards/esquire-topology.json
A	k8s-compact/charts/infra/grafana/icons/blinkypostern.svg
M	k8s-compact/charts/infra/prometheus/templates/configmap.yaml
M	k8s-compact/k8s-down.bat
M	k8s-compact/k8s-rebuild.bat
M	k8s-compact/k8s-up.bat
M	k8s-compact/o11y-full-on.bat
M	k8s-compact/o11y-log-off.bat
M	k8s-compact/o11y-log-on.bat
M	k8s-compact/o11y-off.bat
M	k8s-compact/o11y-on.bat
M	k8s-compact/values/aukeep.yaml
M	k8s-compact/values/backend.yaml
A	k8s-compact/values/blinky-postern.yaml
M	k8s-compact/values/gateward.yaml
M	k8s-compact/values/keycloak.yaml
M	k8s-compact/values/mesnie.yaml
M	k8s-compact/values/paacman.yaml
M	k8s-compact/values/pacman.yaml
M	k8s-compact/values/postgres.yaml
M	k8s-oci-compact/cluster/ingress.yaml
M	k8s-oci-compact/ghcr-push.bat
M	k8s-oci-compact/grafana/esquire-logging.json
M	k8s-oci-compact/grafana/esquire-services.json
M	k8s-oci-compact/grafana/esquire-topology.json
M	k8s-oci-compact/oke-down.bat
M	k8s-oci-compact/oke-o11y-off.bat
M	k8s-oci-compact/oke-o11y-on.bat
M	k8s-oci-compact/oke-rebuild.bat
M	k8s-oci-compact/oke-up.bat
A	k8s-oci-compact/values/blinky-postern.yaml
M	k8s-oci/cluster/ingress.yaml
M	k8s-oci/ghcr-push.bat
M	k8s-oci/grafana/esquire-logging.json
M	k8s-oci/grafana/esquire-services.json
M	k8s-oci/oke-down.bat
M	k8s-oci/oke-up.bat
A	k8s-oci/values/blinky-postern.yaml
A	k8s/charts/esquire-blinky-postern/Chart.yaml
A	k8s/charts/esquire-blinky-postern/templates/configmap.yaml
A	k8s/charts/esquire-blinky-postern/templates/deployment.yaml
A	k8s/charts/esquire-blinky-postern/templates/ingress.yaml
A	k8s/charts/esquire-blinky-postern/templates/service.yaml
A	k8s/charts/esquire-blinky-postern/values.yaml
M	k8s/charts/infra/grafana/dashboards/esquire-logging.json
M	k8s/charts/infra/grafana/dashboards/esquire-services.json
M	k8s/charts/infra/grafana/dashboards/esquire-topology.json
A	k8s/charts/infra/grafana/icons/blinkypostern.svg
M	k8s/charts/infra/prometheus/templates/configmap.yaml
M	k8s/k8s-down.bat
M	k8s/k8s-rebuild.bat
M	k8s/k8s-up.bat
M	k8s/o11y-full-on.bat
M	k8s/o11y-log-off.bat
M	k8s/o11y-log-on.bat
M	k8s/o11y-off.bat
M	k8s/o11y-on.bat
M	k8s/o11y-verify.bat
M	k8s/values/activemq.yaml
M	k8s/values/aukeep.yaml
M	k8s/values/backend.yaml
M	k8s/values/biztree.yaml
A	k8s/values/blinky-postern.yaml
M	k8s/values/enyman.yaml
M	k8s/values/gateway.yaml
M	k8s/values/kcmaster.yaml
M	k8s/values/keycloak.yaml
M	k8s/values/keysmith.yaml
M	k8s/values/paacman.yaml
M	k8s/values/pacman.yaml
M	k8s/values/postgres.yaml
M	kcMaster/pom.xml
M	keySmith/pom.xml
M	keySmith/src/main/java/pro/mir0n/esquire/keySmith/KeySmithConfig.java
M	keySmith/src/main/java/pro/mir0n/esquire/keySmith/changes.txt
M	keycloak/Dockerfile.keycloak
M	keycloak/import/esquire.json
M	mesnie/pom.xml
M	paacMan/pom.xml
M	paacMan/src/main/java/pro/mir0n/esquire/paacMan/PaacManApplication.java
M	paacMan/src/main/java/pro/mir0n/esquire/paacMan/changes.txt
M	pacMan/pom.xml
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/PacManApplication.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/changes.txt
M	pom.xml
M	postgres/Dockerfile
M	test/config-parity/config-parity.py
M	test/health-smoke/README.md
M	test/health-smoke/run.sh
M	test/o11y/fleet-compact-k8s.bat
M	test/o11y/fleet-compact.bat
M	test/o11y/fleet-supercompact-k8s.bat
M	test/o11y/o11y-inventory.py
M	test/o11y/o11y-verify.py
 255 files changed, 18519 insertions(+), 2282 deletions(-)
```

---

*From `v2.0.3` till `HEAD`*
