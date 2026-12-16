# Release Report: v2.0.4 → HEAD

**Repo:** `esquire.services/develop2`  
**Top commit:** `0f625d9`

---

## Release Notes

### doc/release_notes.txt


**v2.0.5-2612.1522**  v2.0.5 -- finalization: the docs describe the domain out of the framework  
&nbsp;: Doc:         Esquire.ContinuingDev.md  
&nbsp;                 Esquire.TestingStack.md  
&nbsp;                 v2.0.x.Goals.md  
&nbsp;                 v2.0.x.Planning.md  

**v2.0.5-2612.1518**  v2.0.5 -- T11: OKE setup  
&nbsp;: Config:      the OKE gateway values no longer name the biz service; the gateway's default (paacman) applies,  
&nbsp;                 as on the local setups  
&nbsp;   Components:   k8s-oci,  
&nbsp;                 k8s-oci-compact  

**v2.0.5-2612.1500**  v2.0.5 -- T10: /esq-kinds returns the kinds dictionary  
&nbsp;: Refactoring: /esq-kinds returns the kinds dictionary: the declared biz families, then the kinds  
&nbsp;   Components:   common,  
&nbsp;                 enyMan  

**v2.0.5-2612.1400**  v2.0.5 -- T9: the domain's queries in the domain's library; the audit bridge in Herald  
&nbsp;: Refactoring: the queries that read the accounts moved from enyMan and bizTree to pacMan.lib; the account's  
&nbsp;                 audit statement moved there too  
&nbsp;: Feature:     the mock has its own queries, with organizations and users only  
&nbsp;: Feature:     a service with the wrong queries for its domain does not start; the same audit statement in two  
&nbsp;                 libraries stops the start too  
&nbsp;: Refactoring: pacMan.lib moved to its own repository, esquire.pacman; the services build it from the sibling  
&nbsp;                 folder pacman  
&nbsp;: Refactoring: the audit bridge moved from the audit library to Herald (CommitBridge)  
&nbsp;: Refactoring: pacMan and paacMan no longer use the audit library; the account's audit is described in pacMan.lib  
&nbsp;: Config:      the GitHub workflows check out esquire.pacman next to this repository  
&nbsp;: Config:      esquire.biz.queries names the folder with the domain's queries (enyMan, mesnie, bizTree, gateWard)  
&nbsp;: Config:      the in-process audit of pacMan and paacMan names PacKeepDirector  
&nbsp;: Fix:         compose.oracle.yaml puts paacMan and the audit on Oracle too  
&nbsp;: Doc:         Esquire.AuditLoggingStack.md  
&nbsp;                 Esquire.DevSetup.md  
&nbsp;                 Esquire.DomainCustomization.md (draft)  
&nbsp;                 Esquire.GitHubActions.md  
&nbsp;                 Esquire.TestingStack.md  
&nbsp;                 services.configuring.md  
&nbsp;   Components:   common,  
&nbsp;                 audit,  
&nbsp;                 bizTree,  
&nbsp;                 enyMan,  
&nbsp;                 gateWard,  
&nbsp;                 keySmith,  
&nbsp;                 mesnie,  
&nbsp;                 pacMan,  
&nbsp;                 paacMan  

**v2.0.5-2612.1317**  v2.0.5 -- T8: the domain behind one biz interface, the folder by kind  
&nbsp;: Refactoring: the framework services reach the account domain through one interface (IEsqBiz) and one class  
&nbsp;                 that answers for the domain (PacBiz in pacMan.lib)  
&nbsp;: Feature:     a service names its domain's class in its configuration; a missing or wrong class stops the  
&nbsp;                 service at start, and a mock class runs the service with no domain  
&nbsp;: Feature:     the kinds file says which folder lists the shortcuts of a domain's entities  
&nbsp;: Refactoring: the gateway and gateWard routes, and their circuit breakers, carry general names (biz-*) in  
&nbsp;                 place of pacman-*  
&nbsp;: Config:      esquire.biz.module names the domain's class; esquire.audit.biz-families is gone  
&nbsp;: Config:      GW_BIZ_SERVICE in place of PACMAN_SERVICE; in the gateway and gateWard charts, backends.bizService  
&nbsp;                 in place of backends.pacmanService  
&nbsp;: Doc:         Esquire.DomainCustomization.md (draft)  
&nbsp;                 EntityDictionary.md  
&nbsp;                 Esquire.Auth.md  
&nbsp;                 Esquire.ContinuingDev.md  
&nbsp;                 Esquire.HighAvailability.md  
&nbsp;                 Esquire.Messaging.md  
&nbsp;                 services.configuring.md  
&nbsp;   Components:   common,  
&nbsp;                 pacMan.lib,  
&nbsp;                 audit,  
&nbsp;                 auKeep,  
&nbsp;                 bizTree,  
&nbsp;                 enyMan,  
&nbsp;                 gateway,  
&nbsp;                 gateWard,  
&nbsp;                 mesnie,  
&nbsp;                 pacMan,  
&nbsp;                 paacMan,  
&nbsp;                 hauberk,  

**v2.0.5-2612.1121**  v2.0.5 -- T7: the socket sign-in before the upgrade, the token frame, the client certificate sign-in  
&nbsp;: Feature:     the blinky server endpoint checks the sign-in before it opens the socket; a refused  
&nbsp;                 sign-in is answered 401 or 403, and no socket opens  
&nbsp;: Feature:     a socket closes when its token runs out; a fresh token sent on the open socket keeps it  
&nbsp;: Feature:     on the postern's own TLS a client certificate signs in, with no Keycloak token  
&nbsp;: Feature:     blinky renews its token by itself and signs in with a client certificate (--cert, --key)  
&nbsp;: Feature:     hauberk socket-tx-load renews the token on the open socket, and signs in with a client  
&nbsp;                 certificate when postern.keystore is set  
&nbsp;: Fix:         a server fault on the socket answers with a plain text and the socket or request id; the  
&nbsp;                 cause stays in the log  
&nbsp;: Fix:         keySmith not answering a command's claims lookup answers 503  
&nbsp;: Config:      the postern asks for a client certificate on its own TLS and trusts the test client CA  
&nbsp;                 (BLINKY_POSTERN_TLS_CLIENT_CA); compose.postern-tls.yaml turns its TLS on in docker;  
&nbsp;                 postern-certs.bat makes the test certificates, and k8s-tls.bat puts the client CA in the  
&nbsp;                 Secret  
&nbsp;: Doc:         Esquire.WebSocket.md  
&nbsp;                 Esquire.Auth.md  
&nbsp;                 Esquire.Auth.TokenPatterns.md  
&nbsp;                 Esquire.ContinuingDev.md  
&nbsp;   Components:   blinkyPostern,  
&nbsp;                 blinky,  
&nbsp;                 hauberk  

**v2.0.5-2612.1023**  v2.0.5 -- pacMan.lib: the account domain out of the framework  
&nbsp;: Refactoring: a new library, pacMan.lib, holds the account domain: the account entity, its operations,  
&nbsp;                 its kinds and its permission; the common library names no account  
&nbsp;: Refactoring: a kind's family (org, user, or a domain's own) is declared in the kinds file; the tree  
&nbsp;                 cache, the audit and the gateway routes go by the family, not by the account  
&nbsp;: Refactoring: enyMan reads a user's accounts through its account service  
&nbsp;: Config:      the audit keep maps a domain's family to its statement (esquire.audit.biz-families); the  
&nbsp;                 gateway and gateWard routes name the family (EntityKind=acct)  
&nbsp;: Doc:         EntityDictionary.md  
&nbsp;                 Esquire.Auth.md  
&nbsp;                 services.configuring.md  
&nbsp;   Components:   common,  
&nbsp;                 pacMan.lib,  
&nbsp;                 audit,  
&nbsp;                 auKeep,  
&nbsp;                 bizTree,  
&nbsp;                 blinkyPostern,  
&nbsp;                 enyMan,  
&nbsp;                 gateway,  
&nbsp;                 gateWard,  
&nbsp;                 mesnie,  
&nbsp;                 pacMan,  
&nbsp;                 paacMan  

**v2.0.5-2612.0919**  v2.0.5 -- the claims lookup on the request-response bus  
&nbsp;: Feature:     the gateway, gateWard and blinkyPostern ask keySmith (Mesnie on compact) for a user's  
&nbsp;                 claims on the message bus; the claims REST call is gone  
&nbsp;: Refactoring: the money command bus is a request-response bus for any request, esquire.rr, with two  
&nbsp;                 slots: the money commands and the claims lookup  
&nbsp;: Refactoring: the claims read and its answer on the bus are one shared copy in the common library  
&nbsp;: Feature:     the claims lookup shows in the request's trace; the bus panels and the topology boards  
&nbsp;                 show each slot of a bus apart  
&nbsp;: Doc:         Esquire.Auth.md  
&nbsp;                 Esquire.Auth.TokenPatterns.md  
&nbsp;                 Esquire.GrafanaGuide.md  
&nbsp;                 Esquire.Messaging.md  
&nbsp;                 Esquire.ObservabilityStack.md  
&nbsp;                 Esquire.Q&A.md  
&nbsp;                 Esquire.TestingStack.md  
&nbsp;                 Esquire.WebSocket.md  
&nbsp;                 services.configuring.md  
&nbsp;   Components:   doc,  
&nbsp;                 common,  
&nbsp;                 gateway,  
&nbsp;                 gateWard,  
&nbsp;                 blinkyPostern,  
&nbsp;                 keySmith,  
&nbsp;                 mesnie,  
&nbsp;                 paacMan,  
&nbsp;                 compose,  
&nbsp;                 compose-compact,  
&nbsp;                 k8s,  
&nbsp;                 k8s-compact,  
&nbsp;                 k8s-oci,  
&nbsp;                 k8s-oci-compact,  
&nbsp;                 o11y  

---

## Code Changes

### auKeep/src/main/java/pro/mir0n/esquire/auKeep/changes.txt


**12/13/2026** mir0n  v2.0.5 -- T8: the domain behind one biz interface, the folder by kind  
AuKeepApplication  
&nbsp;- v2.0.5 -- BizLogicLifecycleRegistrar added to the listeners  
**messaging.AuditConsumerConfig**  
&nbsp;- v2.0.5 -- esquire.audit.biz-families and its check removed; AuditKeepDirector built with no argument  

**12/10/2026** mir0n  v2.0.5 -- pacMan.lib: the account domain out of the framework  
**messaging.AuditConsumerConfig**  
&nbsp;- v2.0.5 -- esquire.audit.biz-families (biz family -> statement key) bound and handed to AuditKeepDirector; a  
&nbsp;   family the kinds file does not declare fails the start  

### audit/src/main/java/pro/mir0n/esquire/audit/changes.txt


**12/14/2026** mir0n  v2.0.5 -- T9: the domain's queries in the domain's library; the audit bridge in Herald  
AuditBusBridge  (removed)  
&nbsp;- v2.0.5 -- removed: CommitBridge in herald-messaging, messaging.bridge  
**resources/META-INF/audit/postgres.xml**  
&nbsp;- v2.0.5 -- the statement account moved to pacMan.lib  
**resources/META-INF/audit/oracle.xml**  
&nbsp;- v2.0.5 -- the statement account moved to pacMan.lib  

**12/13/2026** mir0n  v2.0.5 -- T8: the domain behind one biz interface, the folder by kind  
AuditKeepDirector  
&nbsp;- v2.0.5 -- no constructor argument (bizFamilyKeys removed)  
AuditKinds  
&nbsp;- v2.0.5 -- all(storage): the statement key of a biz family comes from the biz module's auditKey()  

**12/10/2026** mir0n  v2.0.5 -- pacMan.lib: the account domain out of the framework  
AuditKeepDirector  
&nbsp;- v2.0.5 -- AuditKeepDirector(bizFamilyKeys); kinds() hands the biz family keys to AuditKinds.all()  
AuditKinds  
&nbsp;- v2.0.5 -- ACCOUNT removed; all(storage, bizFamilyKeys): a kind in a biz family maps to that family's  
&nbsp;   statement key  

### bizTree/src/main/java/pro/mir0n/esquire/bizTree/changes.txt


**12/14/2026** mir0n  v2.0.5 -- T9: the domain's queries in the domain's library; the audit bridge in Herald  
resources/META-INF/postgres-acct.xml  (removed)  
&nbsp;- v2.0.5 -- removed: its query moved to pacMan.lib, META-INF/biz/postgres-biztree.xml  
resources/META-INF/biz/mock/postgres-biztree.xml  (new)  
&nbsp;- v2.0.5 -- created: no query; the file the mock setting loads  
resources/META-INF/oracle-acct.xml  (removed)  
&nbsp;- v2.0.5 -- removed: its query moved to pacMan.lib, META-INF/biz/oracle-biztree.xml  
resources/META-INF/biz/mock/oracle-biztree.xml  (new)  
&nbsp;- v2.0.5 -- created: no query; the file the mock setting loads  

**12/13/2026** mir0n  v2.0.5 -- T8: the domain behind one biz interface, the folder by kind  
BizTreeApplication  
&nbsp;- v2.0.5 -- BizLogicLifecycleRegistrar added to the listeners  
BizTreeCacheConfig  
&nbsp;- v2.0.5 -- bizTreeFolders() @Bean; pro.mir0n.esquire.pacMan.jpa.entity out of @EntityScan  
BizTreeConstants  
&nbsp;- v2.0.5 -- FOLDER_ACCOUNT, FOLDER_ACCOUNT_NAME and FOLDER_ACCOUNT_DESC removed  
**access.BizTreeDirectorConfig**  
&nbsp;- v2.0.5 -- BizTreeFolders handed to the cache repository and the loader; EsqAcctRepository removed  
**access.MessageHandlerHub**  
&nbsp;- v2.0.5 -- the biz handlers are registered for each declared family the biz module owns, in place of  
&nbsp;   PacKinds.ACCT  
**cache.BizTreeCacheLoader**  
&nbsp;- v2.0.5 -- buildBizRows() in place of buildAccountRows(): the rows come from the biz module's treeNodes(), the  
&nbsp;   folders and the shortcuts from BizTreeFolders  
**cache.BizTreeCacheSql**  
&nbsp;- v2.0.5 -- moveAcctLink renamed to moveBizLink  
cache.BizTreeFolders  (new)  
&nbsp;- v2.0.5 -- created: the org folders that list biz shortcut kinds, read from childKinds in the kinds file: all(),  
&nbsp;   folderKindFor(kind), linkKind(kind); a kind with no folder is logged as a warning  
**cache.CacheSqlSet**  
&nbsp;- v2.0.5 -- moveAcctLink renamed to moveBizLink  
**cache.IBizTreeCacheRepository**  
&nbsp;- v2.0.5 -- insertAcctNode() renamed to insertBizNode(); moveAcctNode(acctPk, path) replaced by moveBizNode(bizPk,  
&nbsp;   kind, path)  
**cache.impl.BizTreeCacheRepository**  
&nbsp;- v2.0.5 -- insertBizNode() and moveBizNode(): the shortcut's folder comes from BizTreeFolders, no shortcut when  
&nbsp;   no folder lists its kind; a new org gets the folders of BizTreeFolders  
**h2.BizTreeH2Config**  
&nbsp;- v2.0.5 -- reads biztree.cache.sql.repo.move-biz-link in place of move-acct-link  
jpa.EsqAcctRepository  (removed)  
&nbsp;- v2.0.5 -- removed: the rows come from the biz module's treeNodes()  
**messaging.handler.CreateBizHandler**  
&nbsp;- v2.0.5 -- renamed from CreateAcctHandler: the CREATE of any biz family's kind, on insertBizNode()  
**messaging.handler.MoveBizHandler**  
&nbsp;- v2.0.5 -- renamed from MoveAcctHandler: the move of any biz family's kind, on moveBizNode() with the kind  
**resources/META-INF/h2-cache-sql.properties**  
&nbsp;- v2.0.5 -- move-acct-link renamed to move-biz-link  
resources/META-INF/postgres-acct.xml  (new)  
&nbsp;- v2.0.5 -- created: EsqAcctJpa.findAllForTree and EsqAcctJpaTreeMapping (from postgres-entity.xml); EsqAcctJpa  
&nbsp;   declared as an entity  
resources/META-INF/oracle-acct.xml  (new)  
&nbsp;- v2.0.5 -- created: EsqAcctJpa.findAllForTree and EsqAcctJpaTreeMapping (from oracle-entity.xml); EsqAcctJpa  
&nbsp;   declared as an entity  
**resources/META-INF/postgres-entity.xml**  
&nbsp;- v2.0.5 -- EsqAcctJpa.findAllForTree and EsqAcctJpaTreeMapping moved to postgres-acct.xml  
**resources/META-INF/oracle-entity.xml**  
&nbsp;- v2.0.5 -- EsqAcctJpa.findAllForTree and EsqAcctJpaTreeMapping moved to oracle-acct.xml  

**12/10/2026** mir0n  v2.0.5 -- pacMan.lib: the account domain out of the framework  
BizTreeCacheConfig  
&nbsp;- v2.0.5 -- @EntityScan adds pro.mir0n.esquire.pacMan.jpa.entity  
**access.MessageHandlerHub**  
&nbsp;- v2.0.5 -- HandlerKey(eventType, family) in place of (eventType, kindBits): FAMILY_ORG, FAMILY_USR,  
&nbsp;   PacKinds.ACCT; the dispatch reads EsqObjectKind.getFamily()  
**cache.BizTreeCacheLoader**  
&nbsp;- v2.0.5 -- EsqAcctJpa from pacMan.lib (pro.mir0n.esquire.pacMan.jpa.entity)  
**jpa.EsqAcctRepository**  
&nbsp;- v2.0.5 -- EsqAcctJpa from pacMan.lib (pro.mir0n.esquire.pacMan.jpa.entity)  
**resources/META-INF/postgres-entity.xml**  
&nbsp;- v2.0.5 -- EsqAcctJpaTreeMapping: entity-class pro.mir0n.esquire.pacMan.jpa.entity.EsqAcctJpa  
**resources/META-INF/oracle-entity.xml**  
&nbsp;- v2.0.5 -- EsqAcctJpaTreeMapping: entity-class pro.mir0n.esquire.pacMan.jpa.entity.EsqAcctJpa  

### blinky/src/main/java/pro/mir0n/esquire/blinky/changes.txt


**12/11/2026** mir0n  v2.0.5 -- T7: the socket sign-in before the upgrade, the token frame, the client certificate sign-in  
Blinky  
&nbsp;- v2.0.5 -- --cert / --key: the client certificate sign-in (BlinkyClient.openWithCertificate); --key goes with  
&nbsp;- -cert only; a refused sign-in (BlinkyRefusedException) prints 'refused  ' and exits 1; the wait  
&nbsp;   for a close after the upgrade out  
BlinkyCertificate  (new)  
&nbsp;- v2.0.5 -- created: an SSLContext from a client certificate and its unencrypted PKCS#8 PEM key -- sslContextOf(),  
&nbsp;   keyManagersOf()  
BlinkyClient  
&nbsp;- v2.0.5 -- connect() renews the token on the open socket: 60 s before its exp, or halfway through what is left when  
&nbsp;   that is later; a renewal that fails on the way is tried again every 10 s while the token lasts, a refused one is  
&nbsp;   not; renew(token) sends the token frame; openWithCertificate(): a wss:// socket with a client certificate and no  
&nbsp;   token; a refused upgrade throws BlinkyRefusedException with the status and the reason  
BlinkyFrames  
&nbsp;- v2.0.5 -- tokenFrame(): the op token frame; expiryOf(): the token's exp claim, read with no signature check, -1  
&nbsp;   when none  
BlinkyRefusedException  (new)  
&nbsp;- v2.0.5 -- created: a sign-in refused before the upgrade -- the HTTP status and the reason  
IBlinkyClient  
&nbsp;- v2.0.5 -- renew(token): a fresh token for the open socket, answered 200 with the new expiry or the refusal's  
&nbsp;   status; a refused sign-in fails the connect with a BlinkyRefusedException  

### blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/changes.txt


**12/11/2026** mir0n  v2.0.5 -- T7: the socket sign-in before the upgrade, the token frame, the client certificate sign-in  
BlinkyPosternConfig  
&nbsp;- v2.0.5 -- posternSignInCheck() and posternSignInFilter() beans; posternSocketHandler() takes the  
&nbsp;   PosternSignInCheck in place of the JWT decoder; socketService(): a WebFluxConfigurer hands WebFlux a  
&nbsp;   PosternSocketService around HandshakeWebSocketService, the webSocketHandlerAdapter() bean out  
dto.TokenRenewal  (new)  
&nbsp;- v2.0.5 -- created: a token frame -- the client's correlation id and the fresh token  
**socket.PosternFrames**  
&nbsp;- v2.0.5 -- read(): a frame parsed to a map; isToken() and renewalOf() for the token frame (op token, 400 when it  
&nbsp;   carries no token); commandOf(Map); renewed(): the 200 answer with result.expiresAt in epoch seconds  
**socket.PosternMeters**  
&nbsp;- v2.0.5 -- tokenSpan(): the span of a token frame, 'postern token', tag esq.op=token  
**socket.PosternSession**  
&nbsp;- v2.0.5 -- expireWith(at, timer): one expiry timer per socket, only a later expiry replaces it, returns the expiry  
&nbsp;   that holds; getExpiresAt(); close() disposes the timer  
socket.PosternSignIn  (new)  
&nbsp;- v2.0.5 -- created: a passed sign-in -- the login id, its expiry (the token's exp or the client certificate's end)  
&nbsp;   and whether a client certificate signed it in  
socket.PosternSignInCheck  (new)  
&nbsp;- v2.0.5 -- created: the sign-in check for the upgrade and the token frame -- check(token), checkRenewal(token,  
&nbsp;   span), checkCertificate(certificate) (the subject CN is the login id); the claims from the ClaimsCache, the app  
&nbsp;   role required; statusOf(error): 401, 403, 503 or 500  
socket.PosternSignInFilter  (new)  
&nbsp;- v2.0.5 -- created: a WebFilter on the socket path that signs in before the upgrade -- the bearer token, or the  
&nbsp;   client certificate when the request carries no Authorization; a pass puts the PosternSignIn in the exchange  
&nbsp;   attributes, a refusal answers 401 or 403 with the reason, a 5xx a fixed text with the request id  
**socket.PosternSocketHandler**  
&nbsp;- v2.0.5 -- the sign-in out (PosternSignInFilter); the PosternSignIn comes with the WebSocket session, none closes  
&nbsp;   it with 1011 'not signed in'; an expiry timer closes the socket with 1008 'token expired'; the token frame:  
&nbsp;   PosternSignInCheck.checkRenewal() under its own span, 200 with the expiry that holds, 403 for another login id or  
&nbsp;   a certificate connection, a 5xx detail kept in the log; a claims TimeoutException answers 503, logged 'claims  
&nbsp;   timed out'; a 5xx command fault other than a ResponseStatusException answers a fixed detail with the socket id  
socket.PosternSocketService  (new)  
&nbsp;- v2.0.5 -- created: a WebSocketService around the plain one -- the PosternSignIn from the exchange attributes goes  
&nbsp;   on to the WebSocket session attributes  
**socket.SignInRefusedException**  
&nbsp;- v2.0.5 -- carries the HttpStatus (401 or 403): the constructors take it, getStatus()  

**12/10/2026** mir0n  v2.0.5 -- pacMan.lib: the account domain out of the framework  
**socket.PosternFrames**  
&nbsp;- v2.0.5 -- BIZ_OP_ACCT from PacManConstants (pacMan.lib)  

**12/09/2026** mir0n  v2.0.5 -- the claims lookup on the request-response bus  
BlinkyPosternApplication  
&nbsp;- v2.0.5 -- the bus keys add rr-claims  
BlinkyPosternConfig  
&nbsp;- v2.0.5 -- claimsCache(Environment, ObjectMapper, ObjectProvider): common's ClaimsCache  
&nbsp;   on the request-response bus, its settings read under esq.blinky-postern.oauth; the cache-idle-ms,  
&nbsp;   claims-uri, claims-timeout-ms and connect-timeout-ms fields, the WebClient building and the  
&nbsp;   EvictionListener bean out; bizBusClient() on BUS_KEY_BIZ  
**socket.PosternSocketHandler**  
&nbsp;- v2.0.5 -- the sign-in hands the request span from the Reactor context (EsqReactiveTrace.spanOf) to  
&nbsp;   claimsOf, a command its command span; the WebClientRequestException -> 503 branch out  

### common/src/main/java/pro/mir0n/esquire/backend/changes.txt


**12/15/2026** mir0n  v2.0.5 -- T10: /esq-kinds returns the kinds dictionary  
**storage.EsqObjectKindStorage**  
&nbsp;- v2.0.5 -- getObjectKinds(): the kinds dictionary, an EsqObjectKinds with the declared biz families and the kinds  

**12/14/2026** mir0n  v2.0.5 -- T9: the domain's queries in the domain's library; the audit bridge in Herald  
jpa.IMappable  (removed)  
&nbsp;- v2.0.5 -- removed: moved to herald-messaging, messaging.bridge  
**jpa.EsqEntityJpa**  
&nbsp;- v2.0.5 -- IMappable from herald-messaging  
**jpa.entity.EsqParRow**  
&nbsp;- v2.0.5 -- IMappable from herald-messaging  
service.EsqEventContext  (new)  
&nbsp;- v2.0.5 -- created: IEventContext (herald-messaging) over EsqContextHolder  
**biz.BizLogic**  
&nbsp;- v2.0.5 -- esquire.biz.queries: start() fails when the setting is not the folder the module's queries() names; no  
&nbsp;   setting, no check  
**biz.EsqBizMock**  
&nbsp;- v2.0.5 -- queries(): biz/mock  
**biz.IEsqBiz**  
&nbsp;- v2.0.5 -- queries(): the folder under META-INF with the module's query files  

**12/13/2026** mir0n  v2.0.5 -- T8: the domain behind one biz interface, the folder by kind  
biz.BizLogic  (new)  
&nbsp;- v2.0.5 -- created: the service's one biz module, created from the class name in esquire.biz.module; start()  
&nbsp;   checks it against the declared biz families (a family with no module, or one the module does not own, fails the  
&nbsp;   start), stop(); EsqBizMock before the start and after the stop  
biz.BizLogicLifecycleRegistrar  (new)  
&nbsp;- v2.0.5 -- created: application listener: starts BizLogic on ApplicationEnvironmentPreparedEvent, attaches the  
&nbsp;   EntityManager on ApplicationStartedEvent, stops BizLogic with the context's beans  
biz.EsqBizMock  (new)  
&nbsp;- v2.0.5 -- created: IEsqBiz with no domain: owns no family, creates nothing, returns empty lists  
biz.IEsqBiz  (new)  
&nbsp;- v2.0.5 -- created: the biz module interface: ownsFamily(), attach(), stop(), createEntity(), createEntityJpa(),  
&nbsp;   insert(), children(), treeNodes(), auditKey()  
biz.IEsqBizNode  (new)  
&nbsp;- v2.0.5 -- created: one entity of a biz module as the tree cache reads it: id, kind, name, desc, parentId, path,  
&nbsp;   status, changeNo, pathChangeNo  
**dto.EsqEntityFactory**  
&nbsp;- v2.0.5 -- install() removed, the constructor private, itSelf final; createEntity() takes a kind that is not org  
&nbsp;   or usr from BizLogic's module  
**dto.EsqObjectKind**  
&nbsp;- v2.0.5 -- inFamily(biz): true for any biz family; declareBizFamily() refuses org, usr and biz;  
&nbsp;   isBizFamilyDeclared() replaced by getDeclaredBizFamilies(); @Schema description of childKinds: for a folder, the  
&nbsp;   kinds it lists  

**12/10/2026** mir0n  v2.0.5 -- pacMan.lib: the account domain out of the framework  
**dto.EsqEntity**  
&nbsp;- v2.0.5 -- @Schema description: EsqOrg, EsqUsr and a domain's own entities (EsqAcct no longer named)  
**dto.EsqEntityDictionary**  
&nbsp;- v2.0.5 -- findChildListField(): the name of the first tab-ikn-list field, null when none  
**dto.EsqEntityFactory**  
&nbsp;- v2.0.5 -- install(factory), a protected constructor, itSelf volatile; the account branch out of  
&nbsp;   createEntity()  
**dto.EsqObjectKind**  
&nbsp;- v2.0.5 -- acct removed; pathParentOnly read from the kinds file in place of the hardcoded  
&nbsp;   isPathParentOnly(); the biz family: declareBizFamily(), isBizFamilyDeclared(), inFamily() (by identity),  
&nbsp;   isEntity(), getFamily(), getBizFamily(); an element common does not know is a biz family flag (setFamily():  
&nbsp;   true or false only, declared, one per kind, never org or usr); getBizFamiliesAsFields() writes the declared  
&nbsp;   families to the JSON  
**dto.EsqObjectKinds**  
&nbsp;- v2.0.5 -- bizFamilies (), each declared as the list is read  
**dto.access.EsqPermission**  
&nbsp;- v2.0.5 -- @Schema example of the flags: the domain's own after security  
**dto.entity.EsqUsr**  
&nbsp;- v2.0.5 -- accounts -> children (@JsonIgnore); getAttributesAsFields() writes the children under the name of  
&nbsp;   the kind's dictionary list field (findChildListField())  
dto.entity.EsqAcct  (removed)  
&nbsp;- v2.0.5 -- moved to pacMan.lib (pro.mir0n.esquire.pacMan.dto.entity)  
jpa.entity.EsqAcctJpa  (removed)  
&nbsp;- v2.0.5 -- moved to pacMan.lib (pro.mir0n.esquire.pacMan.jpa.entity)  
**storage.EsqObjectKindStorage**  
&nbsp;- v2.0.5 -- UNKNOWN on the new EsqObjectKind constructor; the load fails on a biz family on an org or user  
&nbsp;   kind  
**storage.EsqRolesStorage**  
&nbsp;- v2.0.5 -- AdminCmd.ACCT removed; isFlagPermitted(permission, flag, cmdName) reads a flag by position,  
&nbsp;   isAdminCmdPermitted() calls it  

**12/09/2026** mir0n  v2.0.5 -- the claims lookup on the request-response bus  
**messaging.biz.BizBusClient**  
&nbsp;- v2.0.5 -- the constructor takes the bus key (busKey, timeoutSeconds, maxPending, sweepMs,  
&nbsp;   ObjectProvider); the sweep thread and the error texts name the bus key  
o11y.EsqReactiveTrace  (new)  
&nbsp;- v2.0.5 -- created: spanOf(ContextView), the span of the server observation in the Reactor context  
**o11y.EsqRodObserver**  
&nbsp;- v2.0.5 -- retryBackoff(busId, slotId, backoffMs) and retryDropped(busId, slotId, msgType):  
&nbsp;   messaging.retry.backoff and messaging.retry.dropped tagged with slot  
**security.SecurityConfiguration**  
&nbsp;- v2.0.5 -- /esq-claims no longer permitted with no token  
security.claims.BusUserClaimsClient  (new)  
&nbsp;- v2.0.5 -- created: IUserClaimsClient on the request-response bus: the esq-claims request with the  
&nbsp;   login id, the trace id as its correlation id; 404 -> BadCredentialsException, any other status but  
&nbsp;   200 -> 502  
security.claims.ClaimsBusServer  (new)  
&nbsp;- v2.0.5 -- created: IBusServer for the esq-claims request: EsqRequestScope MDC, INCOMING / OUTGOING,  
&nbsp;   esq.srv.outer / esq.srv.inner meters; answers 200 with the claims, 404 with no access profile, 400  
&nbsp;   with no login id, statusOf(ex) on an error  
**security.claims.ClaimsCache**  
&nbsp;- v2.0.5 -- ClaimsCache(PropertyResolver, prefix, ObjectMapper, ObjectProvider, meterName):  
&nbsp;   .claims-timeout-seconds (5) / claims-max-pending (10000) / claims-sweep-ms (500) /  
&nbsp;   cache-idle-ms (60000) read here; its own BizBusClient on rr-claims and a BusUserClaimsClient;  
&nbsp;   start() / stop() run that bus client, start() turns on the EvictionListener; claimsOf(loginId, span)  
&nbsp;   hands the caller's span to the lookup  
**security.claims.IUserClaimsClient**  
&nbsp;- v2.0.5 -- fetch(loginId, span): the caller's span, null when there is no trace  
security.claims.WebClientUserClaimsClient  (removed)  
&nbsp;- v2.0.5 -- removed  
storage.claims.IClaimsService  (new)  
&nbsp;- v2.0.5 -- created: claimsOf(loginId), the user's claims from the access profile, null when none  
storage.claims.JpaClaimsRepository  (new)  
&nbsp;- v2.0.5 -- created: claims(loginId) and claimRoles(id), native queries on  
&nbsp;   EsqAccessProfileJpa / EsqRoleJpa  
storage.claims.JpaClaimsService  (new)  
&nbsp;- v2.0.5 -- created: IClaimsService on JpaClaimsRepository: the profile by login id, then its role  
&nbsp;   names, as EsqUserClaims  
resources/META-INF/postgres-claims.xml  (new)  
&nbsp;- v2.0.5 -- EsqAccessProfileJpa.claims (moved from keySmith's postgres-access-profile.xml) and  
&nbsp;   EsqAccessProfileJpa.claimRoles, with their result-set mappings  
resources/META-INF/oracle-claims.xml  (new)  
&nbsp;- v2.0.5 -- EsqAccessProfileJpa.claims (moved from keySmith's oracle-access-profile.xml) and  
&nbsp;   EsqAccessProfileJpa.claimRoles, with their result-set mappings  

### common/src/main/java/pro/mir0n/esquire/common/changes.txt


**12/13/2026** mir0n  v2.0.5 -- T8: the domain behind one biz interface, the folder by kind  
EsqConstants  
&nbsp;- v2.0.5 -- FAMILY_BIZ (biz) added  
**esq-object-kinds.xml**  
&nbsp;- v2.0.5 -- kind 6: childKinds 51, 53 and 55; desc "Accounts folder"  

**12/10/2026** mir0n  v2.0.5 -- pacMan.lib: the account domain out of the framework  
EsqConstants  
&nbsp;- v2.0.5 -- FAMILY_ORG and FAMILY_USR added; BIZ_OP_ACCT, BIZ_OP_CMD, BIZ_OP_CMD_SAVE and BIZ_OP_CMD_DEL moved  
&nbsp;   to pacMan.lib (PacManConstants)  
**esq-object-kinds.xml**  
&nbsp;- v2.0.5 -- acct; true on kinds  
&nbsp;   30, 32 and 50 to 55  

**12/09/2026** mir0n  v2.0.5 -- the claims lookup on the request-response bus  
EsqConstants  
&nbsp;- v2.0.5 -- BUS_KEY_RR_CLAIMS (rr-claims), RR_OP_CLAIMS (esq-claims), RR_KEY_LOGIN_ID  

### enyMan/src/main/java/pro/mir0n/esquire/enyMan/changes.txt


**12/15/2026** mir0n  v2.0.5 -- T10: /esq-kinds returns the kinds dictionary  
**controller.EnyManController**  
&nbsp;- v2.0.5 -- /esq-kinds returns EsqObjectKinds (EsqObjectKindStorage.getObjectKinds()) in place of a list of  
&nbsp;   EsqObjectKind  

**12/14/2026** mir0n  v2.0.5 -- T9: the domain's queries in the domain's library; the audit bridge in Herald  
**audit.AuditConfig**  
&nbsp;- v2.0.5 -- the audit @Bean is an ICommitBridge: a CommitBridge (herald-messaging) with the audit message type and  
&nbsp;   EsqEventContext, in place of AuditBusBridge  
**queue.MoveQueueManager**  
&nbsp;- v2.0.5 -- ICommitBridge (herald-messaging) in place of AuditBusBridge  
**service.impl.BizService**  
&nbsp;- v2.0.5 -- ICommitBridge (herald-messaging) in place of AuditBusBridge  
**service.impl.EnyManService**  
&nbsp;- v2.0.5 -- ICommitBridge (herald-messaging) in place of AuditBusBridge  
**service.impl.OrgService**  
&nbsp;- v2.0.5 -- ICommitBridge (herald-messaging) in place of AuditBusBridge  
**service.impl.UsrService**  
&nbsp;- v2.0.5 -- ICommitBridge (herald-messaging) in place of AuditBusBridge  
resources/META-INF/postgres-acct.xml  (removed)  
&nbsp;- v2.0.5 -- removed: its queries moved to pacMan.lib, META-INF/biz/postgres-enyman.xml  
**resources/META-INF/postgres-entity.xml**  
&nbsp;- v2.0.5 -- EsqUsrJpa.listMovedPaths, EsqOrgJpa.listMovedPaths, EsqUsrJpa.listAdminMovedPath,  
&nbsp;   EsqSubtreeRow.subtreeFromOrg, EsqSubtreeRow.subtreeFromUsr, EsqSubtreeRow.subtreeFromBiz and  
&nbsp;   EsqOrgJpa.entityChangeNoFor moved to pacMan.lib, META-INF/biz/postgres-enyman.xml  
resources/META-INF/biz/mock/postgres-enyman.xml  (new)  
&nbsp;- v2.0.5 -- created: the same seven queries over the organizations and the users only; subtreeFromBiz returns no  
&nbsp;   row  
resources/META-INF/oracle-acct.xml  (removed)  
&nbsp;- v2.0.5 -- removed: its queries moved to pacMan.lib, META-INF/biz/oracle-enyman.xml  
**resources/META-INF/oracle-entity.xml**  
&nbsp;- v2.0.5 -- EsqUsrJpa.listMovedPaths, EsqOrgJpa.listMovedPaths, EsqUsrJpa.listAdminMovedPath,  
&nbsp;   EsqSubtreeRow.subtreeFromOrg, EsqSubtreeRow.subtreeFromUsr, EsqSubtreeRow.subtreeFromBiz and  
&nbsp;   EsqOrgJpa.entityChangeNoFor moved to pacMan.lib, META-INF/biz/oracle-enyman.xml  
resources/META-INF/biz/mock/oracle-enyman.xml  (new)  
&nbsp;- v2.0.5 -- created: the same seven queries over the organizations and the users only; subtreeFromBiz returns no  
&nbsp;   row  

**12/13/2026** mir0n  v2.0.5 -- T8: the domain behind one biz interface, the folder by kind  
EnyManApplication  
&nbsp;- v2.0.5 -- BizLogicLifecycleRegistrar added to the listeners; PacManLib.install() removed  
EnyManConfig  
&nbsp;- v2.0.5 -- pro.mir0n.esquire.pacMan.jpa.entity out of @EntityScan  
**jpa.EsqBizPathRepository**  
&nbsp;- v2.0.5 -- renamed from EsqAcctRepository, on EsqOrgJpa: acctPath() and insertAcctPath() renamed to bizPath() and  
&nbsp;   insertBizPath(); userChildren() and insertAcct() removed (PacBiz)  
**jpa.EsqSubtreeRepository**  
&nbsp;- v2.0.5 -- subtreeFromAcct() renamed to subtreeFromBiz()  
**queue.MoveQueueManager**  
&nbsp;- v2.0.5 -- EsqAcctRepository out of the constructor; the UsrService is built without an AcctService  
**service.impl.BizService**  
&nbsp;- v2.0.5 -- renamed from AcctService: the CREATE of any biz entity; the empty row and its insert come from the biz  
&nbsp;   module, a kind the module does not own is a ResourceNotFoundException; userChildren() removed  
**service.impl.EnyManService**  
&nbsp;- v2.0.5 -- BizService in place of AcctService; any entity kind that is not org or usr goes to it  
**service.impl.UsrService**  
&nbsp;- v2.0.5 -- AcctService out of the constructor; the child nodes come from the biz module's children()  
**resources/META-INF/postgres-acct.xml**  
&nbsp;- v2.0.5 -- EsqAcctJpa.acctPath and insertAcctPath moved to postgres-entity.xml; EsqAcctJpa declared as an entity  
**resources/META-INF/oracle-acct.xml**  
&nbsp;- v2.0.5 -- EsqAcctJpa.acctPath and insertAcctPath moved to oracle-entity.xml; EsqAcctJpa declared as an entity  
**resources/META-INF/postgres-entity.xml**  
&nbsp;- v2.0.5 -- EsqOrgJpa.bizPath and insertBizPath (from postgres-acct.xml); EsqSubtreeRow.subtreeFromAcct renamed to  
&nbsp;   subtreeFromBiz  
**resources/META-INF/oracle-entity.xml**  
&nbsp;- v2.0.5 -- EsqOrgJpa.bizPath and insertBizPath (from oracle-acct.xml); EsqSubtreeRow.subtreeFromAcct renamed to  
&nbsp;   subtreeFromBiz  

**12/10/2026** mir0n  v2.0.5 -- pacMan.lib: the account domain out of the framework  
EnyManApplication  
&nbsp;- v2.0.5 -- PacManLib.install() after the kinds load  
EnyManConfig  
&nbsp;- v2.0.5 -- @EntityScan adds pro.mir0n.esquire.pacMan.jpa.entity  
**controller.EnyManController**  
&nbsp;- v2.0.5 -- /esq-dict 200 documented as an array of EsqEntityLayer (the oneOf list out)  
**jpa.EntityPathLookup**  
&nbsp;- v2.0.5 -- JpaRepository in place of EsqAcctJpa  
**jpa.EsqAcctRepository**  
&nbsp;- v2.0.5 -- userChildren(id, rootPath) added (in place of EsqUsrRepository.userAccts()); EsqAcctJpa from  
&nbsp;   pacMan.lib  
**jpa.EsqUsrRepository**  
&nbsp;- v2.0.5 -- userAccts() removed  
**queue.MoveQueueManager**  
&nbsp;- v2.0.5 -- the constructor takes EsqAcctRepository; the UsrService is built with an AcctService  
**service.impl.AcctService**  
&nbsp;- v2.0.5 -- userChildren(id, rootPath): a user's child nodes as List; EsqAcctJpa from pacMan.lib  
**service.impl.EnyManService**  
&nbsp;- v2.0.5 -- the AcctService handed to UsrService; isEntity() in place of isOrg / isUsr / isAcct in  
&nbsp;   esquireCommandNew() and esquireCommandTree(); PacKinds.isAcct() routes the account create  
**service.impl.UsrService**  
&nbsp;- v2.0.5 -- the constructor takes AcctService; the child nodes come from acctService.userChildren()  
**resources/META-INF/postgres-entity.xml**  
&nbsp;- v2.0.5 -- EsqUsrJpa.userAccts and EsqAcctJpaMapping removed; EsqOrgJpa.pathFor, updatePath, pathChangeNoFor  
&nbsp;   and entityChangeNoFor (from postgres-acct.xml)  
**resources/META-INF/oracle-entity.xml**  
&nbsp;- v2.0.5 -- EsqUsrJpa.userAccts and EsqAcctJpaMapping removed; EsqOrgJpa.pathFor, updatePath, pathChangeNoFor  
&nbsp;   and entityChangeNoFor (from oracle-acct.xml)  
**resources/META-INF/postgres-acct.xml**  
&nbsp;- v2.0.5 -- EsqAcctJpa.userChildren (the SQL of EsqUsrJpa.userAccts) and EsqAcctNodeMapping; pathFor,  
&nbsp;   updatePath, pathChangeNoFor and entityChangeNoFor moved to postgres-entity.xml  
**resources/META-INF/oracle-acct.xml**  
&nbsp;- v2.0.5 -- EsqAcctJpa.userChildren (the SQL of EsqUsrJpa.userAccts) and EsqAcctNodeMapping; pathFor,  
&nbsp;   updatePath, pathChangeNoFor and entityChangeNoFor moved to oracle-entity.xml  

### gateWard/src/main/java/pro/mir0n/esquire/gateWard/changes.txt


**12/13/2026** mir0n  v2.0.5 -- T8: the domain behind one biz interface, the folder by kind  
GateWardApplication  
&nbsp;- v2.0.5 -- BizLogicLifecycleRegistrar added to the listeners  

**12/09/2026** mir0n  v2.0.5 -- the claims lookup on the request-response bus  
GateWardApplication  
&nbsp;- v2.0.5 -- the bus keys add rr-claims  

### gateway/src/main/java/pro/mir0n/esquire/gateway/changes.txt


**12/13/2026** mir0n  v2.0.5 -- T8: the domain behind one biz interface, the folder by kind  
**config.ResilienceConfig**  
&nbsp;- v2.0.5 -- the slow breaker pacman-acct-cb renamed to biz-trx-cb  

**12/10/2026** mir0n  v2.0.5 -- pacMan.lib: the account domain out of the framework  
**config.EntityKindRoutePredicateFactory**  
&nbsp;- v2.0.5 -- EntityKind=: the kind's EsqObjectKind.inFamily() on the family, interned once; the CHECKS  
&nbsp;   map (isAcct, isOrg, isUsr) removed  

**12/09/2026** mir0n  v2.0.5 -- the claims lookup on the request-response bus  
GatewayApplication  
&nbsp;- v2.0.5 -- the bus keys add rr-claims  
GatewayConfig  
&nbsp;- v2.0.5 -- bizBusClient() on BUS_KEY_BIZ  
**config.SecurityConfig**  
&nbsp;- v2.0.5 -- claimsCache(Environment, ObjectMapper, ObjectProvider): common's ClaimsCache  
&nbsp;   on the request-response bus, its settings read under esq.gateway.oauth; the cache-idle-ms,  
&nbsp;   claims-uri, claims-timeout-ms and connect-timeout fields, assertOAuthWiring(), the WebClient  
&nbsp;   building and the EvictionListener bean out  
**oauth.AuthenticationConverter**  
&nbsp;- v2.0.5 -- claimsOf takes the request span from the Reactor context (EsqReactiveTrace.spanOf)  

### hauberk/changes.txt


**12/13/2026** mir0n  v2.0.5 -- T8: the domain behind one biz interface, the folder by kind  
**chain.CompareTrees**  
&nbsp;- v2.0.5 -- the missing shortcut report names the accounts folder in place of FOLDER_ACCOUNT  

**12/11/2026** mir0n  v2.0.5 -- T7: the socket sign-in before the upgrade, the token frame, the client certificate sign-in  
**chain.SocketOpen**  
&nbsp;- v2.0.5 -- the probe frame out -- a refused sign-in answers 401 or 403 in place of the upgrade; with  
&nbsp;   postern.keystore set, the connect drops the Authorization header (ignoreProtocolHeaders) and signs in with the  
&nbsp;   certificate  
chain.SocketRenew  (new)  
&nbsp;- v2.0.5 -- created: ifDue -- a token frame with a fresh Test Driver token on the open socket, checked for 200 and  
&nbsp;   result.expiresAt; due on the first pass, then 60 s before the expiry or halfway through what is left; never with  
&nbsp;   the certificate sign-in  
**cli.EsqRunCommand**  
&nbsp;- v2.0.5 -- certificateToGatling(): with postern.keystore set, hands Gatling its TLS key store  
&nbsp;   (gatling.ssl.keyStore.file, type PKCS12, the password from postern.keystore.password) before the run  
**config.EsqHauberkConfig**  
&nbsp;- v2.0.5 -- KEY_POSTERN_KEYSTORE, KEY_POSTERN_KEYSTORE_PASSWORD; POSTERN_KEYSTORE (postern.keystore, optional)  
**simulations.LoadScenarios**  
&nbsp;- v2.0.5 -- SOCKET_TX: SocketRenew.ifDue at the top of each loop pass  

### keySmith/src/main/java/pro/mir0n/esquire/keySmith/changes.txt


**12/14/2026** mir0n  v2.0.5 -- T9: the domain's queries in the domain's library; the audit bridge in Herald  
**audit.AuditConfig**  
&nbsp;- v2.0.5 -- the audit @Bean is an ICommitBridge: a CommitBridge (herald-messaging) with the audit message type and  
&nbsp;   EsqEventContext, in place of AuditBusBridge  
**service.impl.KeySmithService**  
&nbsp;- v2.0.5 -- ICommitBridge (herald-messaging) in place of AuditBusBridge  

**12/09/2026** mir0n  v2.0.5 -- the claims lookup on the request-response bus  
KeySmithApplication  
&nbsp;- v2.0.5 -- the bus keys add rr-claims  
KeySmithConfig  
&nbsp;- v2.0.5 -- the JPA scan adds backend.storage.claims; claimsService() @Bean (JpaClaimsService);  
&nbsp;   claimsBus() @Bean: a BusServerAdapter on rr-claims over  
&nbsp;   ClaimsBusServer(keySmithService::esquireClaims)  
**controller.KeySmithController**  
&nbsp;- v2.0.5 -- GET /esq-claims out  
**jpa.EsqAccessProfileRepository**  
&nbsp;- v2.0.5 -- claims(loginId) out (moved to common backend.storage.claims.JpaClaimsRepository)  
**service.impl.KeySmithService**  
&nbsp;- v2.0.5 -- esquireClaims() reads the claims from IClaimsService; its 404, meter and trace kept  
**resources/META-INF/postgres-access-profile.xml**  
&nbsp;- v2.0.5 -- the EsqAccessProfileJpa.claims query out (moved to common META-INF/postgres-claims.xml)  
**resources/META-INF/oracle-access-profile.xml**  
&nbsp;- v2.0.5 -- the EsqAccessProfileJpa.claims query out (moved to common META-INF/oracle-claims.xml)  

### mesnie/src/main/java/pro/mir0n/esquire/mesnie/changes.txt


**12/14/2026** mir0n  v2.0.5 -- T9: the domain's queries in the domain's library; the audit bridge in Herald  
MesnieApplication  
&nbsp;- v2.0.5 -- the audit @Bean is an ICommitBridge: a CommitBridge (herald-messaging) with the audit message type and  
&nbsp;   EsqEventContext, in place of AuditBusBridge  

**12/13/2026** mir0n  v2.0.5 -- T8: the domain behind one biz interface, the folder by kind  
MesnieApplication  
&nbsp;- v2.0.5 -- BizLogicLifecycleRegistrar added to the listeners; PacManLib.install() removed  

**12/10/2026** mir0n  v2.0.5 -- pacMan.lib: the account domain out of the framework  
MesnieApplication  
&nbsp;- v2.0.5 -- PacManLib.install() after the kinds load  

**12/09/2026** mir0n  v2.0.5 -- the claims lookup on the request-response bus  
MesnieApplication  
&nbsp;- v2.0.5 -- the bus keys add rr-claims  

### paacMan/src/main/java/pro/mir0n/esquire/paacMan/changes.txt


**12/13/2026** mir0n  v2.0.5 -- T8: the domain behind one biz interface, the folder by kind  
PaacManApplication  
&nbsp;- v2.0.5 -- BizLogicLifecycleRegistrar added to the listeners; pro.mir0n.esquire.pacMan.jpa.entity out of  
&nbsp;   @EntityScan  

**12/10/2026** mir0n  v2.0.5 -- pacMan.lib: the account domain out of the framework  
PaacManApplication  
&nbsp;- v2.0.5 -- @EntityScan adds pro.mir0n.esquire.pacMan.jpa.entity  
**messaging.BizRequestHandler**  
&nbsp;- v2.0.5 -- BIZ_OP_ACCT, BIZ_OP_CMD, BIZ_OP_CMD_SAVE and BIZ_OP_CMD_DEL from PacManConstants (pacMan.lib)  

### pacMan/src/main/java/pro/mir0n/esquire/pacMan/changes.txt


**12/14/2026** mir0n  v2.0.5 -- T9: the domain's queries in the domain's library; the audit bridge in Herald  
**audit.AuditConfig**  
&nbsp;- v2.0.5 -- the audit @Bean is an ICommitBridge: a CommitBridge (herald-messaging) with the audit message type and  
&nbsp;   EsqEventContext, in place of AuditBusBridge  
**acct.service.AcctTransactionProcessorSingle**  
&nbsp;- v2.0.5 -- ICommitBridge (herald-messaging) in place of AuditBusBridge  
**acct.service.AcctTransactionProcessorTransfer**  
&nbsp;- v2.0.5 -- ICommitBridge (herald-messaging) in place of AuditBusBridge  
**acct.service.AcctTransactionService**  
&nbsp;- v2.0.5 -- ICommitBridge (herald-messaging) in place of AuditBusBridge  
**service.impl.PacManService**  
&nbsp;- v2.0.5 -- ICommitBridge (herald-messaging) in place of AuditBusBridge  

**12/13/2026** mir0n  v2.0.5 -- T8: the domain behind one biz interface, the folder by kind  
PacManApplication  
&nbsp;- v2.0.5 -- BizLogicLifecycleRegistrar added to the listeners; PacManLib.install() removed;  
&nbsp;   pro.mir0n.esquire.pacMan.jpa.entity out of @EntityScan  
**resources/META-INF/postgres-acct.xml**  
&nbsp;- v2.0.5 -- EsqAcctJpa declared as an entity  
**resources/META-INF/oracle-acct.xml**  
&nbsp;- v2.0.5 -- EsqAcctJpa declared as an entity  

**12/10/2026** mir0n  v2.0.5 -- pacMan.lib: the account domain out of the framework  
PacManApplication  
&nbsp;- v2.0.5 -- @EntityScan adds pro.mir0n.esquire.pacMan.jpa.entity; PacManLib.install() after the kinds load  
**acct.AcctOperation**  
&nbsp;- v2.0.5 -- ACCT_KIND_PAPER removed (PacKinds.KIND_P_ACCT)  
**acct.service.AcctTransactionProcessorSingle**  
&nbsp;- v2.0.5 -- PacKinds.isAcct() and PacPermissions.isAcctPermitted() in place of isAcct() and AdminCmd.ACCT;  
&nbsp;   EsqAcctJpa from pacMan.lib  
**acct.service.AcctTransactionProcessorTransfer**  
&nbsp;- v2.0.5 -- PacKinds.KIND_P_ACCT in place of AcctOperation.ACCT_KIND_PAPER; EsqAcctJpa from pacMan.lib  
**controller.PacManController**  
&nbsp;- v2.0.5 -- EsqAcct from pacMan.lib  
**jpa.EsqAcctRepository**  
&nbsp;- v2.0.5 -- EsqAcctJpa from pacMan.lib  
**service.BizValidatorFactory**  
&nbsp;- v2.0.5 -- PacKinds.KIND_CL_ACCT, KIND_MR_ACCT and KIND_P_ACCT in place of IPacManService's; EsqAcctJpa from  
&nbsp;   pacMan.lib  
**service.IPacManService**  
&nbsp;- v2.0.5 -- KIND_CL_ACCT, KIND_MR_ACCT and KIND_P_ACCT removed (PacKinds)  
**service.impl.PacManService**  
&nbsp;- v2.0.5 -- PacKinds.isAcct() in place of isAcct(); EsqAcctJpa from pacMan.lib  
**resources/META-INF/postgres-acct.xml**  
&nbsp;- v2.0.5 -- EsqAcctJpaMapping: entity-class pro.mir0n.esquire.pacMan.jpa.entity.EsqAcctJpa  
**resources/META-INF/oracle-acct.xml**  
&nbsp;- v2.0.5 -- EsqAcctJpaMapping: entity-class pro.mir0n.esquire.pacMan.jpa.entity.EsqAcctJpa  

---

## Commits

```

-- 2026-12-15 | commit: 0f625d9 | mir0n.the.programmer | v2.0.5 -- finalization: --
M	README.md
M	Releases.md
M	doc/Esquire.ContinuingDev.md
M	doc/Esquire.TestingStack.md
M	doc/release_notes.txt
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
 27 files changed, 123 insertions(+), 123 deletions(-)

-- 2026-12-15 | commit: 47a483a | mir0n.the.programmer | v2.0.5 -- T11: OKE setup --
M	doc/release_notes.txt
M	k8s-oci-compact/values/gateward.yaml
M	k8s-oci/values/gateway.yaml
 3 files changed, 6 insertions(+), 4 deletions(-)

-- 2026-12-15 | commit: bfc7207 | mir0n.the.programmer | v2.0.5 -- T10: /esq-kinds returns the kinds dictionary --
M	common/src/main/java/pro/mir0n/esquire/backend/changes.txt
M	common/src/main/java/pro/mir0n/esquire/backend/storage/EsqObjectKindStorage.java
M	common/src/test/java/pro/mir0n/esquire/backend/dto/EsqObjectKindFamilyTest.java
M	doc/release_notes.txt
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/changes.txt
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/controller/EnyManController.java
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/controller/EnyManControllerTest.java
M	test/o11y/o11y-drive.py
 8 files changed, 48 insertions(+), 6 deletions(-)

-- 2026-12-14 | commit: 9bcf764 | mir0n.the.programmer | v2.0.5 -- T9: the domain's queries in the domain's library; the audit bridge in Herald --
M	.github/scripts/deploy-local.cmd
M	.github/scripts/oke-build-push.sh
M	.github/workflows/ci.yml
M	.github/workflows/deploy-local.yml
M	.github/workflows/deploy-oke.yml
M	README.md
M	auKeep/pom.xml
M	audit/pom.xml
D	audit/src/main/java/pro/mir0n/esquire/audit/AuditBusBridge.java
M	audit/src/main/java/pro/mir0n/esquire/audit/changes.txt
M	audit/src/main/resources/META-INF/audit/oracle.xml
M	audit/src/main/resources/META-INF/audit/postgres.xml
D	audit/src/test/java/pro/mir0n/esquire/audit/AuditBusBridgeTest.java
M	audit/src/test/java/pro/mir0n/esquire/audit/AuditSqlTest.java
M	bizTree/pom.xml
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/changes.txt
A	bizTree/src/main/resources/META-INF/biz/mock/oracle-biztree.xml
A	bizTree/src/main/resources/META-INF/biz/mock/postgres-biztree.xml
D	bizTree/src/main/resources/META-INF/oracle-acct.xml
D	bizTree/src/main/resources/META-INF/postgres-acct.xml
M	bizTree/src/main/resources/application.yml
M	blinkyPostern/pom.xml
M	common/src/main/java/pro/mir0n/esquire/backend/biz/BizLogic.java
M	common/src/main/java/pro/mir0n/esquire/backend/biz/EsqBizMock.java
M	common/src/main/java/pro/mir0n/esquire/backend/biz/IEsqBiz.java
M	common/src/main/java/pro/mir0n/esquire/backend/changes.txt
M	common/src/main/java/pro/mir0n/esquire/backend/jpa/EsqEntityJpa.java
D	common/src/main/java/pro/mir0n/esquire/backend/jpa/IMappable.java
M	common/src/main/java/pro/mir0n/esquire/backend/jpa/entity/EsqParRow.java
A	common/src/main/java/pro/mir0n/esquire/backend/service/EsqEventContext.java
M	common/src/test/java/pro/mir0n/esquire/backend/biz/BizLogicTest.java
A	common/src/test/java/pro/mir0n/esquire/backend/service/EsqEventContextTest.java
M	compose/compose.oracle.yaml
M	doc/Esquire.AuditLoggingStack.md
M	doc/Esquire.DevSetup.md
M	doc/Esquire.DomainCustomization.md
M	doc/Esquire.GitHubActions.md
M	doc/Esquire.TestingStack.md
M	doc/release_notes.txt
M	doc/services.configuring.md
M	enyMan/pom.xml
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/audit/AuditConfig.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/changes.txt
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/queue/MoveQueueManager.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/impl/BizService.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/impl/EnyManService.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/impl/OrgService.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/impl/UsrService.java
A	enyMan/src/main/resources/META-INF/biz/mock/oracle-enyman.xml
A	enyMan/src/main/resources/META-INF/biz/mock/postgres-enyman.xml
D	enyMan/src/main/resources/META-INF/oracle-acct.xml
M	enyMan/src/main/resources/META-INF/oracle-entity.xml
D	enyMan/src/main/resources/META-INF/postgres-acct.xml
M	enyMan/src/main/resources/META-INF/postgres-entity.xml
M	enyMan/src/main/resources/application.yml
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/queue/MoveQueueManagerTest.java
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/service/DenialStatusRuleTest.java
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/service/EnyManServiceTest.java
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/service/MoveDestinationGuardTest.java
M	gateWard/src/main/resources/application.yml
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
M	keySmith/src/main/java/pro/mir0n/esquire/keySmith/audit/AuditConfig.java
M	keySmith/src/main/java/pro/mir0n/esquire/keySmith/changes.txt
M	keySmith/src/main/java/pro/mir0n/esquire/keySmith/service/impl/KeySmithService.java
M	keySmith/src/test/java/pro/mir0n/esquire/keySmith/service/KeySmithServiceTest.java
M	mesnie/pom.xml
M	mesnie/src/main/java/pro/mir0n/esquire/mesnie/MesnieApplication.java
M	mesnie/src/main/java/pro/mir0n/esquire/mesnie/changes.txt
M	mesnie/src/main/resources/application.yml
M	paacMan/pom.xml
M	paacMan/src/main/resources/application.yml
D	pacMan.lib/pom.xml
D	pacMan.lib/src/main/java/pro/mir0n/esquire/pacMan/PacBiz.java
D	pacMan.lib/src/main/java/pro/mir0n/esquire/pacMan/PacKinds.java
D	pacMan.lib/src/main/java/pro/mir0n/esquire/pacMan/PacManConstants.java
D	pacMan.lib/src/main/java/pro/mir0n/esquire/pacMan/PacPermissions.java
D	pacMan.lib/src/main/java/pro/mir0n/esquire/pacMan/changes.txt
D	pacMan.lib/src/main/java/pro/mir0n/esquire/pacMan/dto/entity/EsqAcct.java
D	pacMan.lib/src/main/java/pro/mir0n/esquire/pacMan/jpa/entity/EsqAcctJpa.java
D	pacMan.lib/src/test/java/pro/mir0n/esquire/pacMan/PacBizTest.java
D	pacMan.lib/src/test/java/pro/mir0n/esquire/pacMan/jpa/entity/EsqAcctJpaTest.java
M	pacMan/pom.xml
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionProcessorSingle.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionProcessorTransfer.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionService.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/audit/AuditConfig.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/changes.txt
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/service/impl/PacManService.java
M	pacMan/src/main/resources/application.yml
M	pacMan/src/test/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionProcessorTransferTest.java
M	pacMan/src/test/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionServiceTest.java
M	pacMan/src/test/java/pro/mir0n/esquire/pacMan/service/PacManServiceTest.java
M	pom.xml
 112 files changed, 876 insertions(+), 1628 deletions(-)

-- 2026-12-13 | commit: a2ac0e4 | mir0n.the.programmer | v2.0.5 -- T8: the domain behind one biz interface, the folder by kind --
M	auKeep/pom.xml
M	auKeep/src/main/java/pro/mir0n/esquire/auKeep/AuKeepApplication.java
M	auKeep/src/main/java/pro/mir0n/esquire/auKeep/changes.txt
M	auKeep/src/main/java/pro/mir0n/esquire/auKeep/messaging/AuditConsumerConfig.java
M	auKeep/src/main/resources/application.yml
M	auKeep/src/test/java/pro/mir0n/esquire/auKeep/RodBusIntegrationTest.java
M	audit/pom.xml
M	audit/src/main/java/pro/mir0n/esquire/audit/AuditKeepDirector.java
M	audit/src/main/java/pro/mir0n/esquire/audit/AuditKinds.java
M	audit/src/main/java/pro/mir0n/esquire/audit/changes.txt
M	audit/src/test/java/pro/mir0n/esquire/audit/AuditKeepDirectorTest.java
M	audit/src/test/java/pro/mir0n/esquire/audit/AuditKindsTest.java
M	bizTree/pom.xml
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/BizTreeApplication.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/BizTreeCacheConfig.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/BizTreeConstants.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/access/BizTreeDirectorConfig.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/access/MessageHandlerHub.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/cache/BizTreeCacheLoader.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/cache/BizTreeCacheSql.java
A	bizTree/src/main/java/pro/mir0n/esquire/bizTree/cache/BizTreeFolders.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/cache/CacheSqlSet.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/cache/IBizTreeCacheRepository.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/cache/impl/BizTreeCacheRepository.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/changes.txt
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/h2/BizTreeH2Config.java
D	bizTree/src/main/java/pro/mir0n/esquire/bizTree/jpa/EsqAcctRepository.java
D	bizTree/src/main/java/pro/mir0n/esquire/bizTree/messaging/handler/CreateAcctHandler.java
A	bizTree/src/main/java/pro/mir0n/esquire/bizTree/messaging/handler/CreateBizHandler.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/messaging/handler/DeleteEntityHandler.java
R066	bizTree/src/main/java/pro/mir0n/esquire/bizTree/messaging/handler/MoveAcctHandler.java	bizTree/src/main/java/pro/mir0n/esquire/bizTree/messaging/handler/MoveBizHandler.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/messaging/handler/UpdateEntityHandler.java
M	bizTree/src/main/resources/META-INF/h2-cache-sql.properties
A	bizTree/src/main/resources/META-INF/oracle-acct.xml
M	bizTree/src/main/resources/META-INF/oracle-entity.xml
A	bizTree/src/main/resources/META-INF/postgres-acct.xml
M	bizTree/src/main/resources/META-INF/postgres-entity.xml
M	bizTree/src/main/resources/application.yml
A	bizTree/src/test/java/pro/mir0n/esquire/bizTree/access/MessageHandlerHubBizTest.java
M	bizTree/src/test/java/pro/mir0n/esquire/bizTree/cache/BizTreeCacheLoaderTest.java
A	bizTree/src/test/java/pro/mir0n/esquire/bizTree/cache/BizTreeFoldersTest.java
M	bizTree/src/test/java/pro/mir0n/esquire/bizTree/cache/MoveNodeOrderTest.java
A	common/src/main/java/pro/mir0n/esquire/backend/biz/BizLogic.java
A	common/src/main/java/pro/mir0n/esquire/backend/biz/BizLogicLifecycleRegistrar.java
A	common/src/main/java/pro/mir0n/esquire/backend/biz/EsqBizMock.java
A	common/src/main/java/pro/mir0n/esquire/backend/biz/IEsqBiz.java
A	common/src/main/java/pro/mir0n/esquire/backend/biz/IEsqBizNode.java
M	common/src/main/java/pro/mir0n/esquire/backend/changes.txt
M	common/src/main/java/pro/mir0n/esquire/backend/dto/EsqEntityFactory.java
M	common/src/main/java/pro/mir0n/esquire/backend/dto/EsqObjectKind.java
M	common/src/main/java/pro/mir0n/esquire/common/EsqConstants.java
M	common/src/main/java/pro/mir0n/esquire/common/changes.txt
M	common/src/main/resources/esq-object-kinds.xml
A	common/src/test/java/pro/mir0n/esquire/backend/biz/BizLogicLifecycleRegistrarTest.java
A	common/src/test/java/pro/mir0n/esquire/backend/biz/BizLogicTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/dto/EsqObjectKindFamilyTest.java
M	compose-compact/compose.yaml
M	compose/compose.yaml
M	doc/EntityDictionary.md
M	doc/Esquire.Auth.md
M	doc/Esquire.ContinuingDev.md
A	doc/Esquire.DomainCustomization.md
M	doc/Esquire.HighAvailability.md
M	doc/Esquire.Messaging.md
M	doc/release_notes.txt
M	doc/services.configuring.md
M	enyMan/pom.xml
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/EnyManApplication.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/EnyManConfig.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/changes.txt
R054	enyMan/src/main/java/pro/mir0n/esquire/enyMan/jpa/EsqAcctRepository.java	enyMan/src/main/java/pro/mir0n/esquire/enyMan/jpa/EsqBizPathRepository.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/jpa/EsqSubtreeRepository.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/queue/MoveQueueManager.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/queue/PathRule.java
R063	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/impl/AcctService.java	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/impl/BizService.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/impl/EnyManService.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/impl/UsrService.java
M	enyMan/src/main/resources/META-INF/oracle-acct.xml
M	enyMan/src/main/resources/META-INF/oracle-entity.xml
M	enyMan/src/main/resources/META-INF/postgres-acct.xml
M	enyMan/src/main/resources/META-INF/postgres-entity.xml
M	enyMan/src/main/resources/application.yml
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/queue/MoveQueueManagerTest.java
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/service/DenialStatusRuleTest.java
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/service/EnyManServiceTest.java
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/service/MoveDestinationGuardTest.java
M	gateWard/src/main/java/pro/mir0n/esquire/gateWard/GateWardApplication.java
M	gateWard/src/main/java/pro/mir0n/esquire/gateWard/changes.txt
M	gateWard/src/main/resources/application.yml
M	gateway/src/main/java/pro/mir0n/esquire/gateway/changes.txt
M	gateway/src/main/java/pro/mir0n/esquire/gateway/config/EntityKindRoutePredicateFactory.java
M	gateway/src/main/java/pro/mir0n/esquire/gateway/config/ResilienceConfig.java
M	gateway/src/main/resources/application.yml
M	gateway/src/test/java/pro/mir0n/esquire/gateway/config/EntityKindRoutePredicateFactoryTest.java
M	hauberk/changes.txt
M	hauberk/perf-matrix.ps1
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CompareTrees.java
M	k8s-compact/charts/esquire-gateward/templates/configmap.yaml
M	k8s-compact/charts/esquire-gateward/values.yaml
M	k8s-compact/values/aukeep.yaml
M	k8s-compact/values/backend.yaml
M	k8s-compact/values/blinky-postern.yaml
M	k8s-compact/values/gateward.yaml
M	k8s-compact/values/mesnie.yaml
M	k8s-compact/values/paacman.yaml
M	k8s-compact/values/pacman.yaml
M	k8s-oci-compact/values/gateward.yaml
M	k8s-oci/values/gateway.yaml
M	k8s/charts/esquire-gateway/templates/configmap.yaml
M	k8s/charts/esquire-gateway/values.yaml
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
M	mesnie/pom.xml
M	mesnie/src/main/java/pro/mir0n/esquire/mesnie/MesnieApplication.java
M	mesnie/src/main/java/pro/mir0n/esquire/mesnie/changes.txt
M	mesnie/src/main/resources/application.yml
M	paacMan/src/main/java/pro/mir0n/esquire/paacMan/PaacManApplication.java
M	paacMan/src/main/java/pro/mir0n/esquire/paacMan/changes.txt
M	paacMan/src/main/resources/application.yml
A	pacMan.lib/src/main/java/pro/mir0n/esquire/pacMan/PacBiz.java
D	pacMan.lib/src/main/java/pro/mir0n/esquire/pacMan/PacEntityFactory.java
D	pacMan.lib/src/main/java/pro/mir0n/esquire/pacMan/PacManLib.java
M	pacMan.lib/src/main/java/pro/mir0n/esquire/pacMan/changes.txt
M	pacMan.lib/src/main/java/pro/mir0n/esquire/pacMan/jpa/entity/EsqAcctJpa.java
A	pacMan.lib/src/test/java/pro/mir0n/esquire/pacMan/PacBizTest.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/PacManApplication.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/changes.txt
M	pacMan/src/main/resources/META-INF/oracle-acct.xml
M	pacMan/src/main/resources/META-INF/postgres-acct.xml
M	pacMan/src/main/resources/application.yml
 141 files changed, 2358 insertions(+), 691 deletions(-)

-- 2026-12-11 | commit: dd08bf8 | mir0n.the.programmer | v2.0.5 -- T7: the socket sign-in before the upgrade, the token frame, the client certificate sign-in --
M	blinky/src/main/java/pro/mir0n/esquire/blinky/Blinky.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyCertificate.java
M	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyClient.java
M	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyFrames.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyRefusedException.java
M	blinky/src/main/java/pro/mir0n/esquire/blinky/IBlinkyClient.java
M	blinky/src/main/java/pro/mir0n/esquire/blinky/changes.txt
M	blinky/src/main/java/pro/mir0n/esquire/blinky/dto/BlinkyClosed.java
A	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyCertificateTest.java
M	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyCliTest.java
M	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyClientTest.java
M	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyFramesTest.java
M	blinkyPostern/k8s-tls.bat
A	blinkyPostern/postern-certs.bat
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/BlinkyPosternConfig.java
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/changes.txt
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/dto/TokenRenewal.java
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternFrames.java
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternMeters.java
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSession.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSignIn.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSignInCheck.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSignInFilter.java
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketHandler.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketService.java
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/SignInRefusedException.java
M	blinkyPostern/src/main/resources/application.yml
M	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSessionTest.java
A	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSignInFilterTest.java
M	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketHandlerTest.java
A	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketServiceTest.java
A	compose-compact/compose.postern-tls.yaml
M	compose-compact/compose.yaml
A	compose/compose.postern-tls.yaml
M	compose/compose.yaml
M	doc/Esquire.Auth.TokenPatterns.md
M	doc/Esquire.Auth.md
M	doc/Esquire.ContinuingDev.md
M	doc/Esquire.WebSocket.md
M	doc/img/ws-sign-in-and-command.svg
M	doc/release_notes.txt
M	hauberk/changes.txt
M	hauberk/hauberk.properties
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketOpen.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketRenew.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/cli/EsqRunCommand.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/config/EsqHauberkConfig.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/LoadScenarios.java
M	k8s-compact/charts/esquire-blinky-postern/templates/configmap.yaml
M	k8s-compact/values/aukeep.yaml
M	k8s-compact/values/backend.yaml
M	k8s-compact/values/blinky-postern.yaml
M	k8s-compact/values/gateward.yaml
M	k8s-compact/values/mesnie.yaml
M	k8s-compact/values/paacman.yaml
M	k8s-compact/values/pacman.yaml
M	k8s/charts/esquire-blinky-postern/templates/configmap.yaml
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
 70 files changed, 2388 insertions(+), 341 deletions(-)

-- 2026-12-11 | commit: 3abbd59 | mir0n.the.programmer | v2.0.5 -- pacMan.lib: the account domain out of the framework --
M	auKeep/src/main/java/pro/mir0n/esquire/auKeep/changes.txt
M	auKeep/src/main/java/pro/mir0n/esquire/auKeep/messaging/AuditConsumerConfig.java
M	auKeep/src/main/resources/application.yml
M	audit/src/main/java/pro/mir0n/esquire/audit/AuditKeepDirector.java
M	audit/src/main/java/pro/mir0n/esquire/audit/AuditKinds.java
M	audit/src/main/java/pro/mir0n/esquire/audit/changes.txt
M	audit/src/test/java/pro/mir0n/esquire/audit/AuditKeepDirectorTest.java
M	audit/src/test/java/pro/mir0n/esquire/audit/AuditKindsTest.java
M	audit/src/test/java/pro/mir0n/esquire/audit/AuditSqlTest.java
M	bizTree/pom.xml
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/BizTreeCacheConfig.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/access/MessageHandlerHub.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/cache/BizTreeCacheLoader.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/changes.txt
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/jpa/EsqAcctRepository.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/messaging/IBizTreeEventHandler.java
M	bizTree/src/main/resources/META-INF/oracle-entity.xml
M	bizTree/src/main/resources/META-INF/postgres-entity.xml
M	bizTree/src/test/java/pro/mir0n/esquire/bizTree/cache/BizTreeCacheLoaderTest.java
M	blinkyPostern/pom.xml
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/changes.txt
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternFrames.java
M	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternFramesTest.java
M	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketHandlerTest.java
M	common/src/main/java/pro/mir0n/esquire/backend/changes.txt
M	common/src/main/java/pro/mir0n/esquire/backend/dto/EsqEntity.java
M	common/src/main/java/pro/mir0n/esquire/backend/dto/EsqEntityDictionary.java
M	common/src/main/java/pro/mir0n/esquire/backend/dto/EsqEntityFactory.java
M	common/src/main/java/pro/mir0n/esquire/backend/dto/EsqObjectKind.java
M	common/src/main/java/pro/mir0n/esquire/backend/dto/EsqObjectKinds.java
M	common/src/main/java/pro/mir0n/esquire/backend/dto/access/EsqPermission.java
M	common/src/main/java/pro/mir0n/esquire/backend/dto/entity/EsqUsr.java
M	common/src/main/java/pro/mir0n/esquire/backend/storage/EsqObjectKindStorage.java
M	common/src/main/java/pro/mir0n/esquire/backend/storage/EsqRolesStorage.java
M	common/src/main/java/pro/mir0n/esquire/common/EsqConstants.java
M	common/src/main/java/pro/mir0n/esquire/common/changes.txt
M	common/src/main/resources/esq-object-kinds.xml
M	common/src/test/java/pro/mir0n/esquire/backend/dto/EsqEntityDictionaryTest.java
A	common/src/test/java/pro/mir0n/esquire/backend/dto/EsqObjectKindFamilyTest.java
A	common/src/test/java/pro/mir0n/esquire/backend/dto/entity/EsqUsrChildListTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/jpa/EntityFillMapTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/messaging/biz/BizBusClientTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/service/EntityFieldUtilsTest.java
M	doc/EntityDictionary.md
M	doc/Esquire.Auth.md
M	doc/release_notes.txt
M	doc/services.configuring.md
M	enyMan/pom.xml
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/EnyManApplication.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/EnyManConfig.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/changes.txt
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/controller/EnyManController.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/jpa/EntityPathLookup.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/jpa/EsqAcctRepository.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/jpa/EsqUsrRepository.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/queue/MoveQueueManager.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/impl/AcctService.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/impl/EnyManService.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/impl/UsrService.java
M	enyMan/src/main/resources/META-INF/oracle-acct.xml
M	enyMan/src/main/resources/META-INF/oracle-entity.xml
M	enyMan/src/main/resources/META-INF/postgres-acct.xml
M	enyMan/src/main/resources/META-INF/postgres-entity.xml
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/controller/EnyManControllerTest.java
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/queue/MoveQueueManagerTest.java
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/service/DenialStatusRuleTest.java
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/service/EnyManServiceTest.java
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/service/MoveDestinationGuardTest.java
M	gateWard/src/main/resources/application.yml
M	gateway/src/main/java/pro/mir0n/esquire/gateway/changes.txt
M	gateway/src/main/java/pro/mir0n/esquire/gateway/config/EntityKindRoutePredicateFactory.java
M	gateway/src/main/resources/application.yml
M	gateway/src/test/java/pro/mir0n/esquire/gateway/bus/BizBusRoutingFilterTest.java
M	gateway/src/test/java/pro/mir0n/esquire/gateway/config/EntityKindRoutePredicateFactoryTest.java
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
M	mesnie/pom.xml
M	mesnie/src/main/java/pro/mir0n/esquire/mesnie/MesnieApplication.java
M	mesnie/src/main/java/pro/mir0n/esquire/mesnie/changes.txt
M	paacMan/pom.xml
M	paacMan/src/main/java/pro/mir0n/esquire/paacMan/PaacManApplication.java
M	paacMan/src/main/java/pro/mir0n/esquire/paacMan/changes.txt
M	paacMan/src/main/java/pro/mir0n/esquire/paacMan/messaging/BizRequestHandler.java
M	paacMan/src/test/java/pro/mir0n/esquire/paacMan/messaging/BizRequestHandlerTest.java
A	pacMan.lib/pom.xml
A	pacMan.lib/src/main/java/pro/mir0n/esquire/pacMan/PacEntityFactory.java
A	pacMan.lib/src/main/java/pro/mir0n/esquire/pacMan/PacKinds.java
A	pacMan.lib/src/main/java/pro/mir0n/esquire/pacMan/PacManConstants.java
A	pacMan.lib/src/main/java/pro/mir0n/esquire/pacMan/PacManLib.java
A	pacMan.lib/src/main/java/pro/mir0n/esquire/pacMan/PacPermissions.java
A	pacMan.lib/src/main/java/pro/mir0n/esquire/pacMan/changes.txt
R087	common/src/main/java/pro/mir0n/esquire/backend/dto/entity/EsqAcct.java	pacMan.lib/src/main/java/pro/mir0n/esquire/pacMan/dto/entity/EsqAcct.java
R085	common/src/main/java/pro/mir0n/esquire/backend/jpa/entity/EsqAcctJpa.java	pacMan.lib/src/main/java/pro/mir0n/esquire/pacMan/jpa/entity/EsqAcctJpa.java
A	pacMan.lib/src/test/java/pro/mir0n/esquire/pacMan/jpa/entity/EsqAcctJpaTest.java
M	pacMan/pom.xml
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/PacManApplication.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/AcctOperation.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionProcessorSingle.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionProcessorTransfer.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/changes.txt
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/controller/PacManController.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/jpa/EsqAcctRepository.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/service/BizValidatorFactory.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/service/IPacManService.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/service/impl/PacManService.java
M	pacMan/src/main/resources/META-INF/oracle-acct.xml
M	pacMan/src/main/resources/META-INF/postgres-acct.xml
M	pacMan/src/test/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionProcessorTransferTest.java
M	pacMan/src/test/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionServiceTest.java
M	pacMan/src/test/java/pro/mir0n/esquire/pacMan/service/PacManServiceTest.java
M	pom.xml
 122 files changed, 1381 insertions(+), 388 deletions(-)

-- 2026-12-09 | commit: 937abae | mir0n.the.programmer | v2.0.5 -- the claims lookup on the request-response bus --
M	.github/scripts/deploy-oke.sh
M	README.md
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/BlinkyPosternApplication.java
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/BlinkyPosternConfig.java
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/changes.txt
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketHandler.java
M	blinkyPostern/src/main/resources/application.yml
M	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketHandlerTest.java
M	common/src/main/java/pro/mir0n/esquire/backend/changes.txt
M	common/src/main/java/pro/mir0n/esquire/backend/messaging/biz/BizBusClient.java
A	common/src/main/java/pro/mir0n/esquire/backend/o11y/EsqReactiveTrace.java
M	common/src/main/java/pro/mir0n/esquire/backend/o11y/EsqRodObserver.java
M	common/src/main/java/pro/mir0n/esquire/backend/security/SecurityConfiguration.java
A	common/src/main/java/pro/mir0n/esquire/backend/security/claims/BusUserClaimsClient.java
A	common/src/main/java/pro/mir0n/esquire/backend/security/claims/ClaimsBusServer.java
M	common/src/main/java/pro/mir0n/esquire/backend/security/claims/ClaimsCache.java
M	common/src/main/java/pro/mir0n/esquire/backend/security/claims/IUserClaimsClient.java
D	common/src/main/java/pro/mir0n/esquire/backend/security/claims/WebClientUserClaimsClient.java
A	common/src/main/java/pro/mir0n/esquire/backend/storage/claims/IClaimsService.java
A	common/src/main/java/pro/mir0n/esquire/backend/storage/claims/JpaClaimsRepository.java
A	common/src/main/java/pro/mir0n/esquire/backend/storage/claims/JpaClaimsService.java
M	common/src/main/java/pro/mir0n/esquire/common/EsqConstants.java
M	common/src/main/java/pro/mir0n/esquire/common/changes.txt
A	common/src/main/resources/META-INF/oracle-claims.xml
A	common/src/main/resources/META-INF/postgres-claims.xml
M	common/src/test/java/pro/mir0n/esquire/backend/messaging/biz/BizBusClientTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/o11y/EsqRodObserverTest.java
A	common/src/test/java/pro/mir0n/esquire/backend/security/claims/BusUserClaimsClientTest.java
A	common/src/test/java/pro/mir0n/esquire/backend/security/claims/ClaimsBusServerTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/security/claims/ClaimsCacheTest.java
D	common/src/test/java/pro/mir0n/esquire/backend/security/claims/WebClientUserClaimsClientTest.java
A	common/src/test/java/pro/mir0n/esquire/backend/storage/claims/JpaClaimsServiceTest.java
M	compose-compact/compose.yaml
M	compose-compact/o11y/grafana/gen-dashboard.py
M	compose-compact/o11y/grafana/gen-topology.py
M	compose-compact/o11y/grafana/provisioning/dashboards/esquire-services.json
M	compose-compact/o11y/grafana/provisioning/dashboards/esquire-topology.json
M	compose-compact/topology/esquire-topology.yml
M	compose/compose.yaml
M	compose/o11y/grafana/gen-dashboard.py
M	compose/o11y/grafana/gen-topology.py
M	compose/o11y/grafana/provisioning/dashboards/esquire-services.json
M	compose/o11y/grafana/provisioning/dashboards/esquire-topology.json
M	compose/topology/esquire-topology.yml
M	doc/Esquire.Auth.TokenPatterns.md
M	doc/Esquire.Auth.md
M	doc/Esquire.GrafanaGuide.md
M	doc/Esquire.Messaging.md
M	doc/Esquire.ObservabilityStack.md
M	doc/Esquire.Q&A.md
M	doc/Esquire.TestingStack.md
M	doc/Esquire.WebSocket.md
M	doc/img/auth-collaboration.svg
M	doc/img/auth-move.svg
M	doc/img/ws-big-picture.svg
M	doc/img/ws-sign-in-and-command.svg
M	doc/media/ComponentModel.Compact.svg
M	doc/media/ComponentModel.svg
M	doc/model/ComponentModel.vsdx
M	doc/release_notes.txt
M	doc/services.configuring.md
M	gateWard/src/main/java/pro/mir0n/esquire/gateWard/GateWardApplication.java
M	gateWard/src/main/java/pro/mir0n/esquire/gateWard/changes.txt
M	gateWard/src/main/resources/application.yml
M	gateway/src/main/java/pro/mir0n/esquire/gateway/GatewayApplication.java
M	gateway/src/main/java/pro/mir0n/esquire/gateway/GatewayConfig.java
M	gateway/src/main/java/pro/mir0n/esquire/gateway/changes.txt
M	gateway/src/main/java/pro/mir0n/esquire/gateway/config/SecurityConfig.java
M	gateway/src/main/java/pro/mir0n/esquire/gateway/oauth/AuthenticationConverter.java
M	gateway/src/main/resources/application.yml
M	gateway/src/test/java/pro/mir0n/esquire/gateway/oauth/OAuthTest.java
M	k8s-compact/charts/esquire-blinky-postern/templates/configmap.yaml
M	k8s-compact/charts/esquire-blinky-postern/values.yaml
M	k8s-compact/charts/esquire-gateward/templates/configmap.yaml
M	k8s-compact/charts/esquire-gateward/values.yaml
M	k8s-compact/charts/esquire-paacman/templates/configmap.yaml
M	k8s-compact/charts/esquire-paacman/values.yaml
M	k8s-compact/charts/esquire-topology/esquire-topology.yml
M	k8s-compact/charts/infra/grafana/dashboards/esquire-services.json
M	k8s-compact/charts/infra/grafana/dashboards/esquire-topology.json
M	k8s-compact/values/aukeep.yaml
M	k8s-compact/values/backend.yaml
M	k8s-compact/values/blinky-postern.yaml
M	k8s-compact/values/gateward.yaml
M	k8s-compact/values/mesnie.yaml
M	k8s-compact/values/paacman.yaml
M	k8s-compact/values/pacman.yaml
M	k8s-oci-compact/esquire-topology.yml
M	k8s-oci-compact/grafana/esquire-services.json
M	k8s-oci-compact/grafana/esquire-topology.json
M	k8s-oci-compact/oke-up.bat
M	k8s-oci-compact/values/blinky-postern.yaml
M	k8s-oci-compact/values/paacman.yaml
M	k8s-oci/esquire-topology.yml
M	k8s-oci/grafana/esquire-services.json
M	k8s-oci/grafana/esquire-topology.json
M	k8s-oci/values/blinky-postern.yaml
M	k8s/charts/esquire-blinky-postern/templates/configmap.yaml
M	k8s/charts/esquire-blinky-postern/values.yaml
M	k8s/charts/esquire-gateway/templates/configmap.yaml
M	k8s/charts/esquire-gateway/values.yaml
M	k8s/charts/esquire-paacman/templates/configmap.yaml
M	k8s/charts/esquire-paacman/values.yaml
M	k8s/charts/esquire-topology/esquire-topology.yml
M	k8s/charts/infra/grafana/dashboards/esquire-services.json
M	k8s/charts/infra/grafana/dashboards/esquire-topology.json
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
M	keySmith/src/main/java/pro/mir0n/esquire/keySmith/KeySmithApplication.java
M	keySmith/src/main/java/pro/mir0n/esquire/keySmith/KeySmithConfig.java
M	keySmith/src/main/java/pro/mir0n/esquire/keySmith/changes.txt
M	keySmith/src/main/java/pro/mir0n/esquire/keySmith/controller/KeySmithController.java
M	keySmith/src/main/java/pro/mir0n/esquire/keySmith/jpa/EsqAccessProfileRepository.java
M	keySmith/src/main/java/pro/mir0n/esquire/keySmith/service/impl/KeySmithService.java
M	keySmith/src/main/resources/META-INF/oracle-access-profile.xml
M	keySmith/src/main/resources/META-INF/postgres-access-profile.xml
M	keySmith/src/main/resources/application.yml
M	keySmith/src/test/java/pro/mir0n/esquire/keySmith/controller/KeySmithControllerTest.java
M	keySmith/src/test/java/pro/mir0n/esquire/keySmith/service/KeySmithServiceTest.java
M	mesnie/src/main/java/pro/mir0n/esquire/mesnie/MesnieApplication.java
M	mesnie/src/main/java/pro/mir0n/esquire/mesnie/changes.txt
M	mesnie/src/main/resources/application.yml
M	paacMan/src/main/resources/application.yml
M	pom.xml
 135 files changed, 3087 insertions(+), 2066 deletions(-)
```

---

## Files Modified

```
M	.github/scripts/deploy-local.cmd
M	.github/scripts/deploy-oke.sh
M	.github/scripts/oke-build-push.sh
M	.github/workflows/ci.yml
M	.github/workflows/deploy-local.yml
M	.github/workflows/deploy-oke.yml
M	README.md
M	Releases.md
M	auKeep/pom.xml
M	auKeep/src/main/java/pro/mir0n/esquire/auKeep/AuKeepApplication.java
M	auKeep/src/main/java/pro/mir0n/esquire/auKeep/changes.txt
M	auKeep/src/main/java/pro/mir0n/esquire/auKeep/messaging/AuditConsumerConfig.java
M	auKeep/src/main/resources/application.yml
M	auKeep/src/test/java/pro/mir0n/esquire/auKeep/RodBusIntegrationTest.java
M	audit/pom.xml
D	audit/src/main/java/pro/mir0n/esquire/audit/AuditBusBridge.java
M	audit/src/main/java/pro/mir0n/esquire/audit/AuditKeepDirector.java
M	audit/src/main/java/pro/mir0n/esquire/audit/AuditKinds.java
M	audit/src/main/java/pro/mir0n/esquire/audit/changes.txt
M	audit/src/main/resources/META-INF/audit/oracle.xml
M	audit/src/main/resources/META-INF/audit/postgres.xml
D	audit/src/test/java/pro/mir0n/esquire/audit/AuditBusBridgeTest.java
M	audit/src/test/java/pro/mir0n/esquire/audit/AuditKeepDirectorTest.java
M	audit/src/test/java/pro/mir0n/esquire/audit/AuditKindsTest.java
M	audit/src/test/java/pro/mir0n/esquire/audit/AuditSqlTest.java
M	bizTree/pom.xml
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/BizTreeApplication.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/BizTreeCacheConfig.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/BizTreeConstants.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/access/BizTreeDirectorConfig.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/access/MessageHandlerHub.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/cache/BizTreeCacheLoader.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/cache/BizTreeCacheSql.java
A	bizTree/src/main/java/pro/mir0n/esquire/bizTree/cache/BizTreeFolders.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/cache/CacheSqlSet.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/cache/IBizTreeCacheRepository.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/cache/impl/BizTreeCacheRepository.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/changes.txt
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/h2/BizTreeH2Config.java
D	bizTree/src/main/java/pro/mir0n/esquire/bizTree/jpa/EsqAcctRepository.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/messaging/IBizTreeEventHandler.java
D	bizTree/src/main/java/pro/mir0n/esquire/bizTree/messaging/handler/CreateAcctHandler.java
A	bizTree/src/main/java/pro/mir0n/esquire/bizTree/messaging/handler/CreateBizHandler.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/messaging/handler/DeleteEntityHandler.java
R066	bizTree/src/main/java/pro/mir0n/esquire/bizTree/messaging/handler/MoveAcctHandler.java	bizTree/src/main/java/pro/mir0n/esquire/bizTree/messaging/handler/MoveBizHandler.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/messaging/handler/UpdateEntityHandler.java
A	bizTree/src/main/resources/META-INF/biz/mock/oracle-biztree.xml
A	bizTree/src/main/resources/META-INF/biz/mock/postgres-biztree.xml
M	bizTree/src/main/resources/META-INF/h2-cache-sql.properties
M	bizTree/src/main/resources/META-INF/oracle-entity.xml
M	bizTree/src/main/resources/META-INF/postgres-entity.xml
M	bizTree/src/main/resources/application.yml
A	bizTree/src/test/java/pro/mir0n/esquire/bizTree/access/MessageHandlerHubBizTest.java
M	bizTree/src/test/java/pro/mir0n/esquire/bizTree/cache/BizTreeCacheLoaderTest.java
A	bizTree/src/test/java/pro/mir0n/esquire/bizTree/cache/BizTreeFoldersTest.java
M	bizTree/src/test/java/pro/mir0n/esquire/bizTree/cache/MoveNodeOrderTest.java
M	blinky/src/main/java/pro/mir0n/esquire/blinky/Blinky.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyCertificate.java
M	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyClient.java
M	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyFrames.java
A	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyRefusedException.java
M	blinky/src/main/java/pro/mir0n/esquire/blinky/IBlinkyClient.java
M	blinky/src/main/java/pro/mir0n/esquire/blinky/changes.txt
M	blinky/src/main/java/pro/mir0n/esquire/blinky/dto/BlinkyClosed.java
A	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyCertificateTest.java
M	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyCliTest.java
M	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyClientTest.java
M	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyFramesTest.java
M	blinkyPostern/k8s-tls.bat
M	blinkyPostern/pom.xml
A	blinkyPostern/postern-certs.bat
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/BlinkyPosternApplication.java
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/BlinkyPosternConfig.java
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/changes.txt
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/dto/TokenRenewal.java
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternFrames.java
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternMeters.java
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSession.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSignIn.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSignInCheck.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSignInFilter.java
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketHandler.java
A	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketService.java
M	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/SignInRefusedException.java
M	blinkyPostern/src/main/resources/application.yml
M	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternFramesTest.java
M	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSessionTest.java
A	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSignInFilterTest.java
M	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketHandlerTest.java
A	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketServiceTest.java
A	common/src/main/java/pro/mir0n/esquire/backend/biz/BizLogic.java
A	common/src/main/java/pro/mir0n/esquire/backend/biz/BizLogicLifecycleRegistrar.java
A	common/src/main/java/pro/mir0n/esquire/backend/biz/EsqBizMock.java
A	common/src/main/java/pro/mir0n/esquire/backend/biz/IEsqBiz.java
A	common/src/main/java/pro/mir0n/esquire/backend/biz/IEsqBizNode.java
M	common/src/main/java/pro/mir0n/esquire/backend/changes.txt
M	common/src/main/java/pro/mir0n/esquire/backend/dto/EsqEntity.java
M	common/src/main/java/pro/mir0n/esquire/backend/dto/EsqEntityDictionary.java
M	common/src/main/java/pro/mir0n/esquire/backend/dto/EsqEntityFactory.java
M	common/src/main/java/pro/mir0n/esquire/backend/dto/EsqObjectKind.java
M	common/src/main/java/pro/mir0n/esquire/backend/dto/EsqObjectKinds.java
M	common/src/main/java/pro/mir0n/esquire/backend/dto/access/EsqPermission.java
D	common/src/main/java/pro/mir0n/esquire/backend/dto/entity/EsqAcct.java
M	common/src/main/java/pro/mir0n/esquire/backend/dto/entity/EsqUsr.java
M	common/src/main/java/pro/mir0n/esquire/backend/jpa/EsqEntityJpa.java
D	common/src/main/java/pro/mir0n/esquire/backend/jpa/IMappable.java
D	common/src/main/java/pro/mir0n/esquire/backend/jpa/entity/EsqAcctJpa.java
M	common/src/main/java/pro/mir0n/esquire/backend/jpa/entity/EsqParRow.java
M	common/src/main/java/pro/mir0n/esquire/backend/messaging/biz/BizBusClient.java
A	common/src/main/java/pro/mir0n/esquire/backend/o11y/EsqReactiveTrace.java
M	common/src/main/java/pro/mir0n/esquire/backend/o11y/EsqRodObserver.java
M	common/src/main/java/pro/mir0n/esquire/backend/security/SecurityConfiguration.java
A	common/src/main/java/pro/mir0n/esquire/backend/security/claims/BusUserClaimsClient.java
A	common/src/main/java/pro/mir0n/esquire/backend/security/claims/ClaimsBusServer.java
M	common/src/main/java/pro/mir0n/esquire/backend/security/claims/ClaimsCache.java
M	common/src/main/java/pro/mir0n/esquire/backend/security/claims/IUserClaimsClient.java
D	common/src/main/java/pro/mir0n/esquire/backend/security/claims/WebClientUserClaimsClient.java
A	common/src/main/java/pro/mir0n/esquire/backend/service/EsqEventContext.java
M	common/src/main/java/pro/mir0n/esquire/backend/storage/EsqObjectKindStorage.java
M	common/src/main/java/pro/mir0n/esquire/backend/storage/EsqRolesStorage.java
A	common/src/main/java/pro/mir0n/esquire/backend/storage/claims/IClaimsService.java
A	common/src/main/java/pro/mir0n/esquire/backend/storage/claims/JpaClaimsRepository.java
A	common/src/main/java/pro/mir0n/esquire/backend/storage/claims/JpaClaimsService.java
M	common/src/main/java/pro/mir0n/esquire/common/EsqConstants.java
M	common/src/main/java/pro/mir0n/esquire/common/changes.txt
A	common/src/main/resources/META-INF/oracle-claims.xml
A	common/src/main/resources/META-INF/postgres-claims.xml
M	common/src/main/resources/esq-object-kinds.xml
A	common/src/test/java/pro/mir0n/esquire/backend/biz/BizLogicLifecycleRegistrarTest.java
A	common/src/test/java/pro/mir0n/esquire/backend/biz/BizLogicTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/dto/EsqEntityDictionaryTest.java
A	common/src/test/java/pro/mir0n/esquire/backend/dto/EsqObjectKindFamilyTest.java
A	common/src/test/java/pro/mir0n/esquire/backend/dto/entity/EsqUsrChildListTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/jpa/EntityFillMapTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/messaging/biz/BizBusClientTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/o11y/EsqRodObserverTest.java
A	common/src/test/java/pro/mir0n/esquire/backend/security/claims/BusUserClaimsClientTest.java
A	common/src/test/java/pro/mir0n/esquire/backend/security/claims/ClaimsBusServerTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/security/claims/ClaimsCacheTest.java
D	common/src/test/java/pro/mir0n/esquire/backend/security/claims/WebClientUserClaimsClientTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/service/EntityFieldUtilsTest.java
A	common/src/test/java/pro/mir0n/esquire/backend/service/EsqEventContextTest.java
A	common/src/test/java/pro/mir0n/esquire/backend/storage/claims/JpaClaimsServiceTest.java
A	compose-compact/compose.postern-tls.yaml
M	compose-compact/compose.yaml
M	compose-compact/o11y/grafana/gen-dashboard.py
M	compose-compact/o11y/grafana/gen-topology.py
M	compose-compact/o11y/grafana/provisioning/dashboards/esquire-services.json
M	compose-compact/o11y/grafana/provisioning/dashboards/esquire-topology.json
M	compose-compact/topology/esquire-topology.yml
M	compose/compose.oracle.yaml
A	compose/compose.postern-tls.yaml
M	compose/compose.yaml
M	compose/o11y/grafana/gen-dashboard.py
M	compose/o11y/grafana/gen-topology.py
M	compose/o11y/grafana/provisioning/dashboards/esquire-services.json
M	compose/o11y/grafana/provisioning/dashboards/esquire-topology.json
M	compose/topology/esquire-topology.yml
M	doc/EntityDictionary.md
M	doc/Esquire.AuditLoggingStack.md
M	doc/Esquire.Auth.TokenPatterns.md
M	doc/Esquire.Auth.md
M	doc/Esquire.ContinuingDev.md
M	doc/Esquire.DevSetup.md
A	doc/Esquire.DomainCustomization.md
M	doc/Esquire.GitHubActions.md
M	doc/Esquire.GrafanaGuide.md
M	doc/Esquire.HighAvailability.md
M	doc/Esquire.Messaging.md
M	doc/Esquire.ObservabilityStack.md
M	doc/Esquire.Q&A.md
M	doc/Esquire.TestingStack.md
M	doc/Esquire.WebSocket.md
M	doc/img/auth-collaboration.svg
M	doc/img/auth-move.svg
M	doc/img/ws-big-picture.svg
M	doc/img/ws-sign-in-and-command.svg
M	doc/media/ComponentModel.Compact.svg
M	doc/media/ComponentModel.svg
M	doc/model/ComponentModel.vsdx
M	doc/release_notes.txt
M	doc/services.configuring.md
M	doc/v2.0.x.Goals.md
M	doc/v2.0.x.Planning.md
M	enyMan/pom.xml
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/EnyManApplication.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/EnyManConfig.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/audit/AuditConfig.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/changes.txt
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/controller/EnyManController.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/jpa/EntityPathLookup.java
R054	enyMan/src/main/java/pro/mir0n/esquire/enyMan/jpa/EsqAcctRepository.java	enyMan/src/main/java/pro/mir0n/esquire/enyMan/jpa/EsqBizPathRepository.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/jpa/EsqSubtreeRepository.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/jpa/EsqUsrRepository.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/queue/MoveQueueManager.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/queue/PathRule.java
R059	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/impl/AcctService.java	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/impl/BizService.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/impl/EnyManService.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/impl/OrgService.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/impl/UsrService.java
A	enyMan/src/main/resources/META-INF/biz/mock/oracle-enyman.xml
A	enyMan/src/main/resources/META-INF/biz/mock/postgres-enyman.xml
D	enyMan/src/main/resources/META-INF/oracle-acct.xml
M	enyMan/src/main/resources/META-INF/oracle-entity.xml
D	enyMan/src/main/resources/META-INF/postgres-acct.xml
M	enyMan/src/main/resources/META-INF/postgres-entity.xml
M	enyMan/src/main/resources/application.yml
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/controller/EnyManControllerTest.java
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/queue/MoveQueueManagerTest.java
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/service/DenialStatusRuleTest.java
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/service/EnyManServiceTest.java
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/service/MoveDestinationGuardTest.java
M	gateWard/src/main/java/pro/mir0n/esquire/gateWard/GateWardApplication.java
M	gateWard/src/main/java/pro/mir0n/esquire/gateWard/changes.txt
M	gateWard/src/main/resources/application.yml
M	gateway/src/main/java/pro/mir0n/esquire/gateway/GatewayApplication.java
M	gateway/src/main/java/pro/mir0n/esquire/gateway/GatewayConfig.java
M	gateway/src/main/java/pro/mir0n/esquire/gateway/changes.txt
M	gateway/src/main/java/pro/mir0n/esquire/gateway/config/EntityKindRoutePredicateFactory.java
M	gateway/src/main/java/pro/mir0n/esquire/gateway/config/ResilienceConfig.java
M	gateway/src/main/java/pro/mir0n/esquire/gateway/config/SecurityConfig.java
M	gateway/src/main/java/pro/mir0n/esquire/gateway/oauth/AuthenticationConverter.java
M	gateway/src/main/resources/application.yml
M	gateway/src/test/java/pro/mir0n/esquire/gateway/bus/BizBusRoutingFilterTest.java
M	gateway/src/test/java/pro/mir0n/esquire/gateway/config/EntityKindRoutePredicateFactoryTest.java
M	gateway/src/test/java/pro/mir0n/esquire/gateway/oauth/OAuthTest.java
M	hauberk/changes.txt
M	hauberk/hauberk.properties
M	hauberk/perf-matrix.ps1
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CompareTrees.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketOpen.java
A	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketRenew.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/cli/EsqRunCommand.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/config/EsqHauberkConfig.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/LoadScenarios.java
M	k8s-compact/charts/esquire-blinky-postern/templates/configmap.yaml
M	k8s-compact/charts/esquire-blinky-postern/values.yaml
M	k8s-compact/charts/esquire-gateward/templates/configmap.yaml
M	k8s-compact/charts/esquire-gateward/values.yaml
M	k8s-compact/charts/esquire-paacman/templates/configmap.yaml
M	k8s-compact/charts/esquire-paacman/values.yaml
M	k8s-compact/charts/esquire-topology/esquire-topology.yml
M	k8s-compact/charts/infra/grafana/dashboards/esquire-services.json
M	k8s-compact/charts/infra/grafana/dashboards/esquire-topology.json
M	k8s-compact/values/aukeep.yaml
M	k8s-compact/values/backend.yaml
M	k8s-compact/values/blinky-postern.yaml
M	k8s-compact/values/gateward.yaml
M	k8s-compact/values/mesnie.yaml
M	k8s-compact/values/paacman.yaml
M	k8s-compact/values/pacman.yaml
M	k8s-oci-compact/esquire-topology.yml
M	k8s-oci-compact/grafana/esquire-services.json
M	k8s-oci-compact/grafana/esquire-topology.json
M	k8s-oci-compact/oke-up.bat
M	k8s-oci-compact/values/blinky-postern.yaml
M	k8s-oci-compact/values/gateward.yaml
M	k8s-oci-compact/values/paacman.yaml
M	k8s-oci/esquire-topology.yml
M	k8s-oci/grafana/esquire-services.json
M	k8s-oci/grafana/esquire-topology.json
M	k8s-oci/values/blinky-postern.yaml
M	k8s-oci/values/gateway.yaml
M	k8s/charts/esquire-blinky-postern/templates/configmap.yaml
M	k8s/charts/esquire-blinky-postern/values.yaml
M	k8s/charts/esquire-gateway/templates/configmap.yaml
M	k8s/charts/esquire-gateway/values.yaml
M	k8s/charts/esquire-paacman/templates/configmap.yaml
M	k8s/charts/esquire-paacman/values.yaml
M	k8s/charts/esquire-topology/esquire-topology.yml
M	k8s/charts/infra/grafana/dashboards/esquire-services.json
M	k8s/charts/infra/grafana/dashboards/esquire-topology.json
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
M	keySmith/src/main/java/pro/mir0n/esquire/keySmith/KeySmithApplication.java
M	keySmith/src/main/java/pro/mir0n/esquire/keySmith/KeySmithConfig.java
M	keySmith/src/main/java/pro/mir0n/esquire/keySmith/audit/AuditConfig.java
M	keySmith/src/main/java/pro/mir0n/esquire/keySmith/changes.txt
M	keySmith/src/main/java/pro/mir0n/esquire/keySmith/controller/KeySmithController.java
M	keySmith/src/main/java/pro/mir0n/esquire/keySmith/jpa/EsqAccessProfileRepository.java
M	keySmith/src/main/java/pro/mir0n/esquire/keySmith/service/impl/KeySmithService.java
M	keySmith/src/main/resources/META-INF/oracle-access-profile.xml
M	keySmith/src/main/resources/META-INF/postgres-access-profile.xml
M	keySmith/src/main/resources/application.yml
M	keySmith/src/test/java/pro/mir0n/esquire/keySmith/controller/KeySmithControllerTest.java
M	keySmith/src/test/java/pro/mir0n/esquire/keySmith/service/KeySmithServiceTest.java
M	mesnie/pom.xml
M	mesnie/src/main/java/pro/mir0n/esquire/mesnie/MesnieApplication.java
M	mesnie/src/main/java/pro/mir0n/esquire/mesnie/changes.txt
M	mesnie/src/main/resources/application.yml
M	paacMan/pom.xml
M	paacMan/src/main/java/pro/mir0n/esquire/paacMan/PaacManApplication.java
M	paacMan/src/main/java/pro/mir0n/esquire/paacMan/changes.txt
M	paacMan/src/main/java/pro/mir0n/esquire/paacMan/messaging/BizRequestHandler.java
M	paacMan/src/main/resources/application.yml
M	paacMan/src/test/java/pro/mir0n/esquire/paacMan/messaging/BizRequestHandlerTest.java
M	pacMan/pom.xml
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/PacManApplication.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/AcctOperation.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionProcessorSingle.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionProcessorTransfer.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionService.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/audit/AuditConfig.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/changes.txt
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/controller/PacManController.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/jpa/EsqAcctRepository.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/service/BizValidatorFactory.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/service/IPacManService.java
M	pacMan/src/main/java/pro/mir0n/esquire/pacMan/service/impl/PacManService.java
M	pacMan/src/main/resources/META-INF/oracle-acct.xml
M	pacMan/src/main/resources/META-INF/postgres-acct.xml
M	pacMan/src/main/resources/application.yml
M	pacMan/src/test/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionProcessorTransferTest.java
M	pacMan/src/test/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionServiceTest.java
M	pacMan/src/test/java/pro/mir0n/esquire/pacMan/service/PacManServiceTest.java
M	pom.xml
M	test/o11y/o11y-drive.py
 328 files changed, 9338 insertions(+), 4318 deletions(-)
```

---

*From `v2.0.4` till `HEAD`*
