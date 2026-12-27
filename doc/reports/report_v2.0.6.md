# Release Report: v2.0.5 → HEAD

**Repo:** `esquire.services/develop2`  
**Top commit:** `e7cff7c`

---

## Release Notes

### doc/release_notes.txt


**v2.0.6-2612.2621**  v2.0.6 -- finalization: the docs describe the framework, the domain, and the release in two repositories  
&nbsp;: Config:      the database image pin moves to v2.0.6-2612.2621, the seed without the flags of the entity types  
&nbsp;: Doc:         Esquire.DevProcess.md  
&nbsp;                 Esquire.DevSetup.md  
&nbsp;                 Esquire.GitHubActions.md  
&nbsp;                 Esquire.Messaging.md  
&nbsp;                 Esquire.ObservabilityStack.md  
&nbsp;                 Esquire.TestingStack.md  
&nbsp;                 install/Docker.md  
&nbsp;                 install/LocalK8s.md  
&nbsp;                 v2.0.x.Goals.md  
&nbsp;                 v2.0.x.Planning.md  

**v2.0.6-2612.2620**  v2.0.6 -- T6: a release tag publishes the images and the jars  
&nbsp;: Config:      a pushed v2.* tag publishes the images to GHCR and the jars to GitHub Packages  
&nbsp;: Config:      jar-publish.bat removes the version from GitHub Packages when it is already there, then publishes it  
&nbsp;: Doc:         Esquire.Q&A.md,  
&nbsp;                 Esquire.DevProcess.md  

**v2.0.6-2612.2613**  v2.0.6 -- T5: the trace links of the gateway timer, the night-watch digest of the tree  
&nbsp;: Fix:         the gateway timer has its trace links in Grafana  
&nbsp;: Fix:         the night watch of the tree does not take a new account balance for a difference  
&nbsp;: Fix:         the night watch of the tree does not take the folders of a new organization for a difference  
&nbsp;: Doc:         Esquire.BizTree.md,  
&nbsp;                 Esquire.ContinuingDev.md  
&nbsp;   Components:   common,  
&nbsp;                 bizTree,  
&nbsp;                 gateway,  
&nbsp;                 gateWard  

**v2.0.6-2612.2420**  v2.0.6 -- T5: a domain brings its tree folders, ids and queries; the guide  
&nbsp;: Feature:     the tree folders of an organization, with their names and descriptions, come from the kinds file  
&nbsp;: Feature:     a domain can make the ids of all new entities  
&nbsp;: Fix:         a create without a required field is refused  
&nbsp;: Fix:         the tree sends the entity id as a string, like all other ids  
&nbsp;: Config:      enyMan, bizTree, keySmith, mesnie and gateWard read their own query files from the folder in  
&nbsp;                 esquire.native.queries  
&nbsp;: Doc:         Esquire.DomainCustomization.md,  
&nbsp;                 DatabaseDictionary.md,  
&nbsp;                 EntityDictionary.md,  
&nbsp;                 Esquire.Messaging.md,  
&nbsp;                 Esquire.DevSetup.md,  
&nbsp;                 Esquire.Auth.md,  
&nbsp;                 Esquire.BizTree.md,  
&nbsp;                 Esquire.AuditLoggingStack.md,  
&nbsp;                 Esquire.Haubergeon.md,  
&nbsp;                 Esquire.TestingStack.md,  
&nbsp;                 Esquire.ObservabilityStack.Logging.md,  
&nbsp;                 services.configuring.md  
&nbsp;   Components:   common,  
&nbsp;                 bizTree,  
&nbsp;                 enyMan,  
&nbsp;                 keySmith,  
&nbsp;                 mesnie,  
&nbsp;                 gateWard,  
&nbsp;                 hauberk  

**v2.0.6-2612.1915**  v2.0.6 -- T4: the native code, the hauberk and the test scripts free of the domain  
&nbsp;: Refactoring: the API documentation of the tree reads and of the kinds names no domain  
&nbsp;: Config:      the hauberk runs the native routines only; the account and socket routines stay in  
&nbsp;                 esquire.pacman's hauberk; the standard super-load is 136 users (read, update, create, move)  
&nbsp;: Config:      health-smoke, audit-smoke and the o11y checks drive the native services only; audit-smoke counts  
&nbsp;                 four log tables  
&nbsp;: Config:      config-parity moved to esquire.pacman  
&nbsp;   Components:   common,  
&nbsp;                 bizTree,  
&nbsp;                 enyMan,  
&nbsp;                 hauberk,  
&nbsp;                 test  

**v2.0.6-2612.1722**  v2.0.6 -- T3: the native images and jars published for a domain to build on  
&nbsp;: Config:      the native service images are named esquire.-mock on compose, compose-compact, k8s and  
&nbsp;                 k8s-compact  
&nbsp;: Feature:     ghcr-publish.bat publishes the eight native images, postgres, activemq and keycloak to GHCR,  
&nbsp;                 tagged with the version and the release stamp  
&nbsp;: Config:      a CI workflow builds and tests every push; a publish workflow, run by hand, puts the parent pom  
&nbsp;                 and common on GitHub Packages and the images on GHCR  
&nbsp;: Doc:         Esquire.DomainCustomization.md  

**v2.0.6-2612.1623**  v2.0.6 -- T1: the domain out of esquire.services; the services run the mock  
&nbsp;: Refactoring: the demonstration domain (pacMan, paacMan, blinkyPostern, blinky) moved to its own repository,  
&nbsp;                 esquire.pacman; esquire.services no longer builds it  
&nbsp;: Feature:     a domain library brings its own kinds, dictionaries and service settings (META-INF/domain); without  
&nbsp;                 one, the services read the native ones  
&nbsp;: Feature:     a service loads the jars in its library folder (LOADER_PATH) at start  
&nbsp;: Config:      the services run the mock: no biz module, the mock queries; the gateways send the biz routes to the  
&nbsp;                 biz bus, and the account route is gone  
&nbsp;: Config:      the native kinds and dictionaries only: no account kinds, no Accounts tab, no Acct permission column  
&nbsp;: Config:      compose, compose-compact, k8s and k8s-compact deploy the native services only; the domain's charts  
&nbsp;                 and values and the socket TLS overlays are gone  
&nbsp;: Config:      the OCI deployments and the hauberk OKE files moved to esquire.pacman  
&nbsp;: Config:      the AWS deployments, the AWS tests and the GitHub workflows are out of esquire.services  
&nbsp;: Config:      the o11y boards and their generators draw the native services only; the o11y test scripts check  
&nbsp;                 the native signals only; the JaCoCo index lists the native modules only  
&nbsp;: Doc:         v2.0.x.Planning.md  
&nbsp;   Components:   common,  
&nbsp;                 auKeep,  
&nbsp;                 bizTree,  
&nbsp;                 enyMan,  
&nbsp;                 gateway,  
&nbsp;                 gateWard,  
&nbsp;                 kcMaster,  
&nbsp;                 keySmith,  
&nbsp;                 mesnie,  
&nbsp;                 test  

---

## Code Changes

### bizTree/src/main/java/pro/mir0n/esquire/bizTree/changes.txt


**12/26/2026** mir0n  v2.0.6 -- T5: the trace links of the gateway timer, the night-watch digest of the tree  
**cache.impl.BizTreeCacheRepository**  
&nbsp;- v2.0.6 -- row(): a folder is inserted with no change numbers  
**resources/META-INF/h2-cache-sql.properties**  
&nbsp;- v2.0.6 -- checksum: TREE_ENTITY_CHANGE_NO is out of the digest  

**12/24/2026** mir0n  v2.0.6 -- T5: the tree folders from the kinds file; a domain's own ids and native queries  
BizTreeConstants  
&nbsp;- v2.0.6 -- FOLDER_CLIENT, FOLDER_MERCHANT and the FOLDER_*_NAME and FOLDER_*_DESC constants removed  
**cache.BizTreeCacheLoader**  
&nbsp;- v2.0.6 -- buildOrgRows(): the folders of an org, their names and descriptions come from  
&nbsp;   BizTreeFolders.foldersOf()  
**cache.BizTreeFolders**  
&nbsp;- v2.0.6 -- the folders that list user kinds come from the kinds file too; foldersOf(orgKind) in place of  
&nbsp;   all(): the root org has the system admins folder only; homeFolderFor(kind): the folder that lists the entity  
&nbsp;   kind itself; no warning for a kind whose parent is an org  
**cache.IBizTreeCacheRepository**  
&nbsp;- v2.0.6 -- insertBizNode(): the parameter usrPk renamed to parentPk, a user or an org  
**cache.impl.BizTreeCacheRepository**  
&nbsp;- v2.0.6 -- a new org gets the folders of BizTreeFolders.foldersOf(); insertBizNode() and moveBizNode(): an  
&nbsp;   entity of an org goes to the org's folder for its kind, with no shortcut  
&nbsp;- v2.0.6 -- the node mapper reads the entity id as a String  

**12/19/2026** mir0n  v2.0.6 -- T4: the native code, the hauberk and the test scripts free of the domain  
**controller.BizTreeController**  
&nbsp;- v2.0.6 -- GET /esq-tree @Operation description: biz entity shortcuts in place of account shortcuts  

### blinky/src/main/java/pro/mir0n/esquire/blinky/changes.txt


### blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/changes.txt


### common/src/main/java/pro/mir0n/esquire/backend/changes.txt


**12/26/2026** mir0n  v2.0.6 -- T5: the trace links of the gateway timer, the night-watch digest of the tree  
**o11y.EsqReactiveTrace**  
&nbsp;- v2.0.6 -- record(Timer, millis, ContextView): the timer is recorded in the scope of the observation in the  
&nbsp;   Reactor context  

**12/24/2026** mir0n  v2.0.6 -- T5: the tree folders from the kinds file; a domain's own ids and native queries  
**biz.EsqBizMock**  
&nbsp;- v2.0.6 -- newEntityId(): null  
**biz.IEsqBiz**  
&nbsp;- v2.0.6 -- newEntityId(): the id of a new entity, or null when the module has no rule of its own; null by  
&nbsp;   default  
**dto.EsqTreeNode**  
&nbsp;- v2.0.6 -- entityId is a String  
**jpa.EsqTreeNodeJpa**  
&nbsp;- v2.0.6 -- entityId is a String  
**service.EntityFieldUtils**  
&nbsp;- v2.0.6 -- requireFields(): an InvalidValueException for a required field with no default that is not in the  
&nbsp;   request  

**12/19/2026** mir0n  v2.0.6 -- T4: the native code, the hauberk and the test scripts free of the domain  
**dto.EsqObjectKind**  
&nbsp;- v2.0.6 -- the @Schema example of listHeaders: [[name,Name], [desc,Description]]  

**12/16/2026** mir0n  v2.0.6 -- T1: the domain out of esquire.services; the services run the mock  
**storage.EsqEntityDictionaryStorage**  
&nbsp;- v2.0.6 -- init(null): META-INF/domain/esq-entity-dictionaries.xml from the class path when present, else  
&nbsp;   esq-entity-dictionaries.xml  
**storage.EsqObjectKindStorage**  
&nbsp;- v2.0.6 -- init(null): META-INF/domain/esq-object-kinds.xml from the class path when present, else  
&nbsp;   esq-object-kinds.xml  

### enyMan/src/main/java/pro/mir0n/esquire/enyMan/changes.txt


**12/24/2026** mir0n  v2.0.6 -- T5: the tree folders from the kinds file; a domain's own ids and native queries  
**jpa.EsqSubtreeRow**  
&nbsp;- v2.0.6 -- entityId is a String  
**service.EntityIdGenerator**  
&nbsp;- v2.0.6 -- newEntityId(): the id the biz module gives, else generateEntityId()  
**service.impl.BizService**  
&nbsp;- v2.0.6 -- newEntityId() in place of generateEntityId(); requireFields() at a create  
**service.impl.OrgService**  
&nbsp;- v2.0.6 -- newEntityId() in place of generateEntityId(); requireFields() at a create, which reads the dictionary  
&nbsp;   with the custom fields  
**service.impl.UsrService**  
&nbsp;- v2.0.6 -- newEntityId() in place of generateEntityId(); requireFields() at a create, for the user and the person  

**12/19/2026** mir0n  v2.0.6 -- T4: the native code, the hauberk and the test scripts free of the domain  
**controller.EnyManController**  
&nbsp;- v2.0.6 -- GET /esq-cmd-tree @Operation description: esq_org/esq_user and the domain's tables in place of  
&nbsp;   esq_account; the kind @Parameter: an org, user or biz kind  

### gateWard/src/main/java/pro/mir0n/esquire/gateWard/changes.txt


**12/26/2026** mir0n  v2.0.6 -- T5: the trace links of the gateway timer, the night-watch digest of the tree  
TreeRouteTimingFilter  
&nbsp;- v2.0.6 -- esq.gw.outer is recorded with EsqReactiveTrace.record(), in the scope of the request's observation  

### gateway/src/main/java/pro/mir0n/esquire/gateway/changes.txt


**12/26/2026** mir0n  v2.0.6 -- T5: the trace links of the gateway timer, the night-watch digest of the tree  
**filters.ResponseTraceFilter**  
&nbsp;- v2.0.6 -- esq.gw.outer is recorded with EsqReactiveTrace.record(), in the scope of the request's observation  

### hauberk/changes.txt


**12/24/2026** mir0n  v2.0.6 -- T5: the entity id of a tree node is a string  
**simulations.RaceCacheLoadSimulation**  
&nbsp;- v2.0.6 -- the entityId of a tree node is read from a String  
**simulations.RaceMoveCreateSimulation**  
&nbsp;- v2.0.6 -- the entityId of a tree node is read from a String  

**12/19/2026** mir0n  v2.0.6 -- T4: the native code, the hauberk and the test scripts free of the domain  
**chain.CompareTrees**  
&nbsp;- v2.0.6 -- the account kinds, the shortcut missing check and cmpShortcutMissing out; kind 6 out of FOLDER_KINDS  
**chain.PickRandomFromPool**  
&nbsp;- v2.0.6 -- acctChain out  
**cli.EsqRunCommand**  
&nbsp;- v2.0.6 -- --tx, --readacct, --prep-accounts, --move-accounts and certificateToGatling() out  
**config.EntityKinds**  
&nbsp;- v2.0.6 -- ACCT_CLIENT, TX_DEPOSIT, TX_WITHDRAW and TX_TRANSFER out  
**config.EsqHauberkConfig**  
&nbsp;- v2.0.6 -- POSTERN_SOCKET, KEY_POSTERN_KEYSTORE, KEY_POSTERN_KEYSTORE_PASSWORD, POSTERN_KEYSTORE,  
&nbsp;   PREPARE_ACCOUNTS_PER_CLIENT, MOVE_ACCOUNTS_PER_CLIENT, SUPER_TX_WORKERS and SUPER_READACCT_WORKERS out  
**simulations.EntitySmokeSimulation**  
&nbsp;- v2.0.6 -- CreateAccount, Deposit and ReadAccounts out: the walk is office, user, reads, cleanup  
**simulations.LoadScenarios**  
&nbsp;- v2.0.6 -- TX, SOCKET_TX, READ_ACCT and TX_AMOUNT out  
**simulations.MoveSmokeSimulation**  
&nbsp;- v2.0.6 -- the accounts per user (move.accounts.per.client) out  
**simulations.PrepareForAnythingSimulation**  
&nbsp;- v2.0.6 -- the accounts per user (prepare.accounts.per.client) out: D offices x N users  
**simulations.SuperLoadSimulation**  
&nbsp;- v2.0.6 -- the tx and readacct workers out  
chain.CloseAccount  (removed)  
&nbsp;- v2.0.6 -- removed; esquire.pacman's hauberk keeps it  
chain.CreateAccount  (removed)  
&nbsp;- v2.0.6 -- removed; esquire.pacman's hauberk keeps it  
chain.Deposit  (removed)  
&nbsp;- v2.0.6 -- removed; esquire.pacman's hauberk keeps it  
chain.Withdrawal  (removed)  
&nbsp;- v2.0.6 -- removed; esquire.pacman's hauberk keeps it  
chain.Transfer  (removed)  
&nbsp;- v2.0.6 -- removed; esquire.pacman's hauberk keeps it  
chain.ReadAccounts  (removed)  
&nbsp;- v2.0.6 -- removed; esquire.pacman's hauberk keeps it  
chain.ReadAcctDetail  (removed)  
&nbsp;- v2.0.6 -- removed; esquire.pacman's hauberk keeps it  
chain.PoolFetchAccounts  (removed)  
&nbsp;- v2.0.6 -- removed; esquire.pacman's hauberk keeps it  
chain.SocketDeposit  (removed)  
&nbsp;- v2.0.6 -- removed; esquire.pacman's hauberk keeps it  
chain.SocketFrames  (removed)  
&nbsp;- v2.0.6 -- removed; esquire.pacman's hauberk keeps it  
chain.SocketOpen  (removed)  
&nbsp;- v2.0.6 -- removed; esquire.pacman's hauberk keeps it  
chain.SocketRenew  (removed)  
&nbsp;- v2.0.6 -- removed; esquire.pacman's hauberk keeps it  
chain.SocketTransfer  (removed)  
&nbsp;- v2.0.6 -- removed; esquire.pacman's hauberk keeps it  
chain.SocketWithdrawal  (removed)  
&nbsp;- v2.0.6 -- removed; esquire.pacman's hauberk keeps it  
simulations.TxLoadSimulation  (removed)  
&nbsp;- v2.0.6 -- removed; esquire.pacman's hauberk keeps it  
simulations.SocketTxLoadSimulation  (removed)  
&nbsp;- v2.0.6 -- removed; esquire.pacman's hauberk keeps it  

### paacMan/src/main/java/pro/mir0n/esquire/paacMan/changes.txt


### pacMan/src/main/java/pro/mir0n/esquire/pacMan/changes.txt


---

## Commits

```

-- 2026-12-26 | commit: e7cff7c | mir0n.the.programmer | v2.0.6 -- finalization: the docs describe the framework, the domain, and the release in two repositories --
M	README.md
M	Releases.md
M	doc/Esquire.DevProcess.md
M	doc/Esquire.DevSetup.md
M	doc/Esquire.GitHubActions.md
M	doc/Esquire.Messaging.md
M	doc/Esquire.ObservabilityStack.md
M	doc/Esquire.TestingStack.md
M	doc/install/Docker.md
M	doc/install/LocalK8s.md
M	doc/media/ComponentModel.Compact.svg
M	doc/media/ComponentModel.svg
M	doc/model/ComponentModel.vsdx
M	doc/model/ESQ.2026.ERD.png
M	doc/release_notes.txt
M	doc/v2.0.x.Goals.md
M	doc/v2.0.x.Planning.md
M	k8s-compact/values/aukeep.yaml
M	k8s-compact/values/backend.yaml
M	k8s-compact/values/gateward.yaml
M	k8s-compact/values/mesnie.yaml
M	k8s-compact/values/postgres.yaml
M	k8s/values/activemq.yaml
M	k8s/values/aukeep.yaml
M	k8s/values/backend.yaml
M	k8s/values/biztree.yaml
M	k8s/values/enyman.yaml
M	k8s/values/gateway.yaml
M	k8s/values/kcmaster.yaml
M	k8s/values/keycloak.yaml
M	k8s/values/keysmith.yaml
M	k8s/values/postgres.yaml
M	postgres/Dockerfile
 33 files changed, 6785 insertions(+), 8015 deletions(-)

-- 2026-12-26 | commit: 9c82342 | mir0n.the.programmer | v2.0.6 -- T6: a release tag publishes the images and the jars --
M	.github/workflows/publish.yml
M	doc/Esquire.DevProcess.md
M	doc/release_notes.txt
M	jar-publish.bat
A	jar-remove.ps1
 5 files changed, 152 insertions(+), 22 deletions(-)

-- 2026-12-26 | commit: d9f92d5 | mir0n.the.programmer | v2.0.6 -- T5: the trace links of the gateway timer, the night-watch digest of the tree --
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/cache/impl/BizTreeCacheRepository.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/changes.txt
M	bizTree/src/main/resources/META-INF/h2-cache-sql.properties
M	bizTree/src/test/java/pro/mir0n/esquire/bizTree/cache/BizNodeInOrgFolderTest.java
M	bizTree/src/test/java/pro/mir0n/esquire/bizTree/cache/ChecksumSqlTest.java
M	bizTree/src/test/java/pro/mir0n/esquire/bizTree/cache/MoveNodeOrderTest.java
M	common/src/main/java/pro/mir0n/esquire/backend/changes.txt
M	common/src/main/java/pro/mir0n/esquire/backend/o11y/EsqReactiveTrace.java
A	common/src/test/java/pro/mir0n/esquire/backend/o11y/EsqReactiveTraceTest.java
M	doc/Esquire.BizTree.md
M	doc/Esquire.ContinuingDev.md
M	doc/Esquire.Q&A.md
M	doc/release_notes.txt
M	gateWard/src/main/java/pro/mir0n/esquire/gateWard/TreeRouteTimingFilter.java
M	gateWard/src/main/java/pro/mir0n/esquire/gateWard/changes.txt
M	gateway/src/main/java/pro/mir0n/esquire/gateway/changes.txt
M	gateway/src/main/java/pro/mir0n/esquire/gateway/filters/ResponseTraceFilter.java
 17 files changed, 334 insertions(+), 53 deletions(-)

-- 2026-12-24 | commit: fbf7ab2 | mir0n.the.programmer | Temurin down --
M	.github/workflows/ci.yml
M	.github/workflows/publish.yml
 2 files changed, 6 insertions(+), 6 deletions(-)

-- 2026-12-24 | commit: b2af253 | mir0n.the.programmer | v2.0.6 -- T5: a domain brings its tree folders, ids and queries; the guide --
M	README.md
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/BizTreeConstants.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/cache/BizTreeCacheLoader.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/cache/BizTreeFolders.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/cache/IBizTreeCacheRepository.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/cache/impl/BizTreeCacheRepository.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/changes.txt
M	bizTree/src/main/resources/application.yml
A	bizTree/src/test/java/pro/mir0n/esquire/bizTree/cache/BizNodeInOrgFolderTest.java
M	bizTree/src/test/java/pro/mir0n/esquire/bizTree/cache/BizTreeCacheLoaderTest.java
M	bizTree/src/test/java/pro/mir0n/esquire/bizTree/cache/MoveNodeOrderTest.java
M	common/src/main/java/pro/mir0n/esquire/backend/biz/EsqBizMock.java
M	common/src/main/java/pro/mir0n/esquire/backend/biz/IEsqBiz.java
M	common/src/main/java/pro/mir0n/esquire/backend/changes.txt
M	common/src/main/java/pro/mir0n/esquire/backend/dto/EsqTreeNode.java
M	common/src/main/java/pro/mir0n/esquire/backend/jpa/EsqTreeNodeJpa.java
M	common/src/main/java/pro/mir0n/esquire/backend/service/EntityFieldUtils.java
M	common/src/test/java/pro/mir0n/esquire/backend/biz/BizLogicTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/service/EntityFieldUtilsTest.java
M	compose-compact/topology/esquire-topology.yml
M	compose/topology/esquire-topology.yml
M	doc/DatabaseDictionary.md
M	doc/EntityDictionary.md
M	doc/Esquire.AuditLoggingStack.md
M	doc/Esquire.Auth.md
M	doc/Esquire.BizTree.md
M	doc/Esquire.DevSetup.md
M	doc/Esquire.DomainCustomization.md
M	doc/Esquire.Haubergeon.md
M	doc/Esquire.Messaging.md
M	doc/Esquire.ObservabilityStack.Logging.md
M	doc/Esquire.TestingStack.md
A	doc/img/domain-access.svg
A	doc/img/domain-biz-layer.svg
A	doc/img/domain-image.svg
A	doc/img/domain-requests.svg
A	doc/img/domain-steps.svg
A	doc/img/domain-tree.svg
M	doc/logo/angular.svg
A	doc/logo/pacman.lib.svg
M	doc/release_notes.txt
M	doc/services.configuring.md
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/changes.txt
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/jpa/EsqSubtreeRow.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/EntityIdGenerator.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/impl/BizService.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/impl/OrgService.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/impl/UsrService.java
M	enyMan/src/main/resources/application.yml
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/service/EntityIdGeneratorTest.java
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/service/EnyManServiceTest.java
M	gateWard/src/main/resources/application.yml
M	hauberk/changes.txt
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/RaceCacheLoadSimulation.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/RaceMoveCreateSimulation.java
M	keySmith/src/main/resources/application.yml
M	mesnie/src/main/resources/application.yml
 57 files changed, 2340 insertions(+), 548 deletions(-)

-- 2026-12-19 | commit: 9932d56 | mir0n.the.programmer | v2.0.6 -- T4: the native code, the hauberk and the test scripts free of the domain --
M	audit/src/test/java/pro/mir0n/esquire/audit/AuditKeepDirectorTest.java
M	audit/src/test/java/pro/mir0n/esquire/audit/AuditKindsTest.java
M	audit/src/test/resources/META-INF/domain/esq-object-kinds.xml
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/cache/BizTreeCacheLoader.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/changes.txt
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/controller/BizTreeController.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/messaging/handler/UpdateEntityHandler.java
M	bizTree/src/main/resources/application.yml
M	bizTree/src/test/java/pro/mir0n/esquire/bizTree/cache/BizTreeCacheLoaderTest.java
M	bizTree/src/test/java/pro/mir0n/esquire/bizTree/cache/MoveNodeOrderTest.java
M	common/src/main/java/pro/mir0n/esquire/backend/changes.txt
M	common/src/main/java/pro/mir0n/esquire/backend/dto/EsqObjectKind.java
M	common/src/main/java/pro/mir0n/esquire/backend/dto/EsqTreeNodeMapper.java
M	common/src/main/java/pro/mir0n/esquire/backend/error/MissingRequestIdException.java
M	common/src/main/java/pro/mir0n/esquire/backend/o11y/ObservabilityConfig.java
M	common/src/main/java/pro/mir0n/esquire/backend/storage/EsqObjectKindStorage.java
M	common/src/test/java/pro/mir0n/esquire/backend/biz/BizLogicLifecycleRegistrarTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/biz/BizLogicTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/dto/EsqEntityDictionaryTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/dto/EsqObjectKindFamilyTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/dto/entity/EsqUsrChildListTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/messaging/biz/BizBusClientTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/o11y/O11yMeterDriftTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/security/claims/ClaimsCacheTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/service/EntityFieldUtilsTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/service/EsqRequestScopeTest.java
M	compose-compact/topology/esquire-topology.yml
M	compose/topology/esquire-topology.yml
M	doc/release_notes.txt
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/changes.txt
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/controller/EnyManController.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/queue/CreateReconcileItem.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/EntityIdGenerator.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/impl/UsrService.java
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/queue/MoveQueueManagerTest.java
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/service/EnyManServiceTest.java
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/service/MoveDestinationGuardTest.java
M	gateWard/src/main/java/pro/mir0n/esquire/gateWard/GateWardApplication.java
M	gateWard/src/main/resources/application.yml
M	gateway/src/main/java/pro/mir0n/esquire/gateway/config/ResilienceConfig.java
M	gateway/src/main/java/pro/mir0n/esquire/gateway/config/SecurityConfig.java
M	gateway/src/main/resources/application.yml
M	gateway/src/test/java/pro/mir0n/esquire/gateway/bus/BizBusRoutingFilterTest.java
M	gateway/src/test/java/pro/mir0n/esquire/gateway/config/EntityKindRoutePredicateFactoryTest.java
M	hauberk/README.md
M	hauberk/changes.txt
M	hauberk/hauberk-compact.properties
M	hauberk/hauberk-k8s-compact.properties
M	hauberk/hauberk-k8s.properties
M	hauberk/hauberk.properties
M	hauberk/perf-matrix.ps1
M	hauberk/perf-pairs.ps1
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CleanupOfficeByName.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CloseAccount.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CompareTrees.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CreateAccount.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/DeleteEntity.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/Deposit.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/PickRandomFromPool.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/PoolFetchAccounts.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ReadAccounts.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ReadAcctDetail.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketDeposit.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketFrames.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketOpen.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketRenew.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketTransfer.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketWithdrawal.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/Transfer.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/Withdrawal.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/cli/EsqRunCommand.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/config/EntityKinds.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/config/EsqHauberkConfig.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/EntitySmokeSimulation.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/KcIntegrationSmokeSimulation.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/LoadScenarios.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/MoveSmokeSimulation.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/PrepareForAnythingSimulation.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/RaceCacheLoadSimulation.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/RaceMoveCreateSimulation.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/SocketTxLoadSimulation.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/SuperLoadSimulation.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/TxLoadSimulation.java
M	k8s-compact/charts/esquire-topology/esquire-topology.yml
M	k8s/charts/esquire-topology/esquire-topology.yml
M	test/audit-smoke/README.md
M	test/audit-smoke/run.sh
D	test/config-parity/config-parity.py
M	test/health-smoke/README.md
M	test/health-smoke/run.sh
M	test/o11y/o11y-aspects.py
M	test/o11y/o11y-inventory.py
 92 files changed, 456 insertions(+), 1593 deletions(-)

-- 2026-12-18 | commit: fec1970 | mir0n.the.programmer | v2.0.6 -- T3: the native images and jars published for a domain to build on --
A	.github/scripts/ci.sh
A	.github/scripts/publish-images.sh
A	.github/workflows/ci.yml
A	.github/workflows/publish.yml
M	auKeep/compose.yaml
M	bizTree/compose.yaml
M	compose-compact/compose.yaml
M	compose/compose.yaml
M	doc/Esquire.DomainCustomization.md
M	doc/release_notes.txt
M	enyMan/compose.yaml
M	gateWard/compose.yaml
M	gateway/compose.yaml
A	ghcr-publish.bat
A	jar-publish.bat
M	k8s-compact/charts/esquire-aukeep/values.yaml
M	k8s-compact/charts/esquire-gateward/values.yaml
M	k8s-compact/charts/esquire-mesnie/values.yaml
M	k8s-compact/k8s-rebuild.bat
M	k8s-compact/k8s-up.bat
M	k8s-compact/values/aukeep.yaml
M	k8s-compact/values/backend.yaml
M	k8s-compact/values/gateward.yaml
M	k8s-compact/values/mesnie.yaml
M	k8s/charts/esquire-aukeep/values.yaml
M	k8s/charts/esquire-biztree/values.yaml
M	k8s/charts/esquire-enyman/values.yaml
M	k8s/charts/esquire-gateway/values.yaml
M	k8s/charts/esquire-kcmaster/values.yaml
M	k8s/charts/esquire-keysmith/values.yaml
M	k8s/k8s-rebuild.bat
M	k8s/k8s-up.bat
M	k8s/values/activemq.yaml
M	k8s/values/aukeep.yaml
M	k8s/values/backend.yaml
M	k8s/values/biztree.yaml
M	k8s/values/enyman.yaml
M	k8s/values/gateway.yaml
M	k8s/values/kcmaster.yaml
M	k8s/values/keycloak.yaml
M	k8s/values/keysmith.yaml
M	k8s/values/postgres.yaml
M	kcMaster/compose.yaml
M	keySmith/compose.yaml
M	mesnie/compose.yaml
M	pom.xml
 46 files changed, 577 insertions(+), 57 deletions(-)

-- 2026-12-17 | commit: 4ca1a77 | mir0n.the.programmer | v2.0.6 -- T1: the domain out of esquire.services; the services run the mock --
D	.github/scripts/ci.sh
D	.github/scripts/deploy-compose.cmd
D	.github/scripts/deploy-local.cmd
D	.github/scripts/deploy-oke.sh
D	.github/scripts/oke-build-push.sh
D	.github/workflows/ci.yml
D	.github/workflows/deploy-local.yml
D	.github/workflows/deploy-oke.yml
M	auKeep/pom.xml
M	auKeep/src/main/resources/application.yml
M	auKeep/src/test/java/pro/mir0n/esquire/auKeep/RodBusIntegrationTest.java
D	auKeep/src/test/resources/it-account-log.sql
A	auKeep/src/test/resources/it-org-log.sql
A	audit/src/test/resources/META-INF/domain/esq-object-kinds.xml
M	bizTree/Dockerfile.lx
M	bizTree/pom.xml
M	bizTree/src/main/resources/application.yml
D	blinky/blinky-money-docker.bat
D	blinky/blinky-money-k8s-tls.bat
D	blinky/blinky-money-k8s.bat
D	blinky/blinky-money-oke.bat
D	blinky/blinky-money.bat
D	blinky/pom.xml
D	blinky/src/main/java/pro/mir0n/esquire/blinky/Blinky.java
D	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyCertificate.java
D	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyClient.java
D	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyException.java
D	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyFrames.java
D	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyLines.java
D	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyRefusedException.java
D	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkySignIn.java
D	blinky/src/main/java/pro/mir0n/esquire/blinky/IBlinkyClient.java
D	blinky/src/main/java/pro/mir0n/esquire/blinky/changes.txt
D	blinky/src/main/java/pro/mir0n/esquire/blinky/dto/BlinkyAnswer.java
D	blinky/src/main/java/pro/mir0n/esquire/blinky/dto/BlinkyClosed.java
D	blinky/src/main/java/pro/mir0n/esquire/blinky/dto/BlinkyCommand.java
D	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyCertificateTest.java
D	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyCliTest.java
D	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyClientTest.java
D	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyFramesTest.java
D	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyLinesTest.java
D	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkySignInTest.java
D	blinkyPostern/Dockerfile
D	blinkyPostern/compose.yaml
D	blinkyPostern/k8s-tls.bat
D	blinkyPostern/pom.xml
D	blinkyPostern/postern-certs.bat
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/BlinkyPosternApplication.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/BlinkyPosternConfig.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/changes.txt
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/dto/SocketCommand.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/dto/TokenRenewal.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/BadFrameException.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternFrames.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternMeters.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSession.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSignIn.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSignInCheck.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSignInFilter.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketHandler.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketService.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/SignInRefusedException.java
D	blinkyPostern/src/main/resources/application.yml
D	blinkyPostern/src/main/resources/logback-spring.xml
D	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternFramesTest.java
D	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSessionTest.java
D	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSignInFilterTest.java
D	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketHandlerTest.java
D	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketServiceTest.java
M	build.all.bat
M	common/src/main/java/pro/mir0n/esquire/backend/changes.txt
M	common/src/main/java/pro/mir0n/esquire/backend/storage/EsqEntityDictionaryStorage.java
M	common/src/main/java/pro/mir0n/esquire/backend/storage/EsqObjectKindStorage.java
M	common/src/main/resources/esq-entity-dictionaries.xml
M	common/src/main/resources/esq-object-kinds.xml
M	common/src/test/java/pro/mir0n/esquire/backend/dto/EsqObjectKindFamilyTest.java
D	compose-aws/aws-spec.bat
D	compose-aws/compose-rebuild.bat
D	compose-aws/compose.ha-smoke.yaml
D	compose-aws/compose.yaml
D	compose-aws/data/keycloak/-placeholder-
D	compose-aws/data/localstack/-placeholder-
D	compose-aws/docker-compose-down.bat
D	compose-aws/docker-compose-start.bat
D	compose-aws/docker-compose-stop.bat
D	compose-aws/docker-compose-up.bat
D	compose-aws/logs/-placeholder-
D	compose-aws/o11y-debug.bat
D	compose-aws/o11y-full.bat
D	compose-aws/o11y-off.bat
D	compose-aws/o11y-verify.bat
D	compose-aws/o11y/alloy-config.alloy
D	compose-aws/o11y/grafana/gen-dashboard.py
D	compose-aws/o11y/grafana/gen-datasources.py
D	compose-aws/o11y/grafana/gen-topology.py
D	compose-aws/o11y/grafana/icons/aukeep.svg
D	compose-aws/o11y/grafana/icons/biztree.svg
D	compose-aws/o11y/grafana/icons/enyman.svg
D	compose-aws/o11y/grafana/icons/explorer.svg
D	compose-aws/o11y/grafana/icons/gateway.svg
D	compose-aws/o11y/grafana/icons/kcmaster.svg
D	compose-aws/o11y/grafana/icons/keycloak.svg
D	compose-aws/o11y/grafana/icons/keysmith.svg
D	compose-aws/o11y/grafana/icons/kinesis.svg
D	compose-aws/o11y/grafana/icons/pacman.svg
D	compose-aws/o11y/grafana/icons/postgres.svg
D	compose-aws/o11y/grafana/icons/sns.svg
D	compose-aws/o11y/grafana/icons/sqs.svg
D	compose-aws/o11y/grafana/provisioning/dashboards/dashboards.yaml
D	compose-aws/o11y/grafana/provisioning/dashboards/esquire-logging.json
D	compose-aws/o11y/grafana/provisioning/dashboards/esquire-services.json
D	compose-aws/o11y/grafana/provisioning/dashboards/esquire-topology.json
D	compose-aws/o11y/grafana/provisioning/datasources/loki.yaml
D	compose-aws/o11y/grafana/provisioning/datasources/prometheus.yaml
D	compose-aws/o11y/grafana/provisioning/datasources/tempo.yaml
D	compose-aws/o11y/loki-config.yaml
D	compose-aws/o11y/otel-collector-config.yaml
D	compose-aws/o11y/prometheus.yml
D	compose-aws/o11y/rules.yml
D	compose-aws/o11y/tempo-config.yaml
D	compose-aws/request-for-region.ps
D	compose-aws/topology/esquire-topology.aws.yml
D	compose-aws/topology/esquire-topology.yml
M	compose-compact/compose-rebuild.bat
D	compose-compact/compose.postern-tls.yaml
M	compose-compact/compose.yaml
M	compose-compact/o11y-log-off.bat
M	compose-compact/o11y-log-on.bat
M	compose-compact/o11y-off.bat
M	compose-compact/o11y-on.bat
M	compose-compact/o11y/grafana/gen-dashboard.py
M	compose-compact/o11y/grafana/gen-topology.py
M	compose-compact/o11y/grafana/provisioning/dashboards/esquire-logging.json
M	compose-compact/o11y/grafana/provisioning/dashboards/esquire-services.json
M	compose-compact/o11y/grafana/provisioning/dashboards/esquire-topology.json
M	compose-compact/o11y/prometheus.yml
M	compose-compact/topology/esquire-topology.yml
M	compose/compose-rebuild.bat
M	compose/compose.oracle.yaml
D	compose/compose.postern-tls.yaml
M	compose/compose.yaml
M	compose/o11y-log-off.bat
M	compose/o11y-log-on.bat
M	compose/o11y-off.bat
M	compose/o11y-on.bat
M	compose/o11y-test.bat
M	compose/o11y-verify.bat
M	compose/o11y/grafana/gen-dashboard.py
M	compose/o11y/grafana/gen-topology.py
M	compose/o11y/grafana/provisioning/dashboards/esquire-logging.json
M	compose/o11y/grafana/provisioning/dashboards/esquire-services.json
M	compose/o11y/grafana/provisioning/dashboards/esquire-topology.json
M	compose/o11y/prometheus.yml
M	compose/topology/esquire-topology.yml
M	doc/release_notes.txt
M	doc/v2.0.x.Planning.md
M	enyMan/Dockerfile.lx
M	enyMan/pom.xml
M	enyMan/src/main/resources/application.yml
M	gateWard/src/main/resources/application.yml
M	gateway/Dockerfile.lx
M	gateway/pom.xml
M	gateway/src/main/resources/application.yml
M	hauberk/hauberk-compact.properties
D	hauberk/hauberk-oke.properties
M	hauberk/hauberk.properties
D	hauberk/oke-perf-matrix.bat
D	hauberk/oke-perf-matrix.ps1
D	k8s-aws-compact/aws-cluster-up.bat
D	k8s-aws-compact/aws-down.bat
D	k8s-aws-compact/aws-e2e-public.bat
D	k8s-aws-compact/aws-images-push.bat
D	k8s-aws-compact/aws-login.bat
D	k8s-aws-compact/aws-public-origin.ps1
D	k8s-aws-compact/aws-release.bat
D	k8s-aws-compact/aws-up.bat
D	k8s-aws-compact/charts/esquire-gateward/Chart.yaml
D	k8s-aws-compact/charts/esquire-gateward/templates/configmap.yaml
D	k8s-aws-compact/charts/esquire-gateward/templates/deployment.yaml
D	k8s-aws-compact/charts/esquire-gateward/templates/secret.yaml
D	k8s-aws-compact/charts/esquire-gateward/templates/service.yaml
D	k8s-aws-compact/charts/esquire-gateward/values.yaml
D	k8s-aws-compact/charts/esquire-mesnie/Chart.yaml
D	k8s-aws-compact/charts/esquire-mesnie/templates/configmap.yaml
D	k8s-aws-compact/charts/esquire-mesnie/templates/deployment.yaml
D	k8s-aws-compact/charts/esquire-mesnie/templates/secret.yaml
D	k8s-aws-compact/charts/esquire-mesnie/templates/service.yaml
D	k8s-aws-compact/charts/esquire-mesnie/values.schema.json
D	k8s-aws-compact/charts/esquire-mesnie/values.yaml
D	k8s-aws-compact/charts/esquire-pacman/Chart.yaml
D	k8s-aws-compact/charts/esquire-pacman/templates/configmap.yaml
D	k8s-aws-compact/charts/esquire-pacman/templates/deployment.yaml
D	k8s-aws-compact/charts/esquire-pacman/templates/secret.yaml
D	k8s-aws-compact/charts/esquire-pacman/templates/service.yaml
D	k8s-aws-compact/charts/esquire-pacman/values.yaml
D	k8s-aws-compact/cluster-issuer.yaml
D	k8s-aws-compact/cluster.yaml
D	k8s-aws-compact/cluster/ingress.yaml
D	k8s-aws-compact/esquire-bus-policy.json
D	k8s-aws-compact/esquire-topology.yml
D	k8s-aws-compact/show.them.all.bat
D	k8s-aws-compact/storageclass-gp3.yaml
D	k8s-aws-compact/values/backend.yaml
D	k8s-aws-compact/values/gateward.yaml
D	k8s-aws-compact/values/keycloak.yaml
D	k8s-aws-compact/values/mesnie.yaml
D	k8s-aws-compact/values/pacman.yaml
D	k8s-aws-compact/values/postgres.yaml
D	k8s-aws/Dockerfile.tp-aws
D	k8s-aws/aws-deploy.bat
D	k8s-aws/aws-down.bat
D	k8s-aws/aws-e2e-public.bat
D	k8s-aws/aws-images-push.bat
D	k8s-aws/aws-login.bat
D	k8s-aws/aws-mq-persistent.bat
D	k8s-aws/aws-o11y-cw-off.bat
D	k8s-aws/aws-o11y-cw-on.bat
D	k8s-aws/aws-o11y-full.bat
D	k8s-aws/aws-o11y-off.bat
D	k8s-aws/aws-o11y-on.bat
D	k8s-aws/aws-public-origin.ps1
D	k8s-aws/aws-seed-db.bat
D	k8s-aws/charts/cw/fluent-bit/Chart.yaml
D	k8s-aws/charts/cw/fluent-bit/templates/configmap.yaml
D	k8s-aws/charts/cw/fluent-bit/templates/daemonset.yaml
D	k8s-aws/charts/cw/fluent-bit/templates/rbac.yaml
D	k8s-aws/charts/cw/fluent-bit/values.yaml
D	k8s-aws/charts/cw/otel-cw/Chart.yaml
D	k8s-aws/charts/cw/otel-cw/templates/configmap.yaml
D	k8s-aws/charts/cw/otel-cw/templates/deployment.yaml
D	k8s-aws/charts/cw/otel-cw/templates/rbac.yaml
D	k8s-aws/charts/cw/otel-cw/templates/service.yaml
D	k8s-aws/charts/cw/otel-cw/values.yaml
D	k8s-aws/charts/esquire-aukeep/Chart.yaml
D	k8s-aws/charts/esquire-aukeep/templates/configmap.yaml
D	k8s-aws/charts/esquire-aukeep/templates/deployment.yaml
D	k8s-aws/charts/esquire-aukeep/templates/secret.yaml
D	k8s-aws/charts/esquire-aukeep/templates/service.yaml
D	k8s-aws/charts/esquire-aukeep/values.yaml
D	k8s-aws/charts/esquire-backend/Chart.yaml
D	k8s-aws/charts/esquire-backend/templates/configmap.yaml
D	k8s-aws/charts/esquire-backend/templates/deployment.yaml
D	k8s-aws/charts/esquire-backend/templates/secret.yaml
D	k8s-aws/charts/esquire-backend/templates/service.yaml
D	k8s-aws/charts/esquire-backend/templates/spa-config.yaml
D	k8s-aws/charts/esquire-backend/values.yaml
D	k8s-aws/charts/esquire-biztree/Chart.yaml
D	k8s-aws/charts/esquire-biztree/templates/configmap.yaml
D	k8s-aws/charts/esquire-biztree/templates/deployment.yaml
D	k8s-aws/charts/esquire-biztree/templates/secret.yaml
D	k8s-aws/charts/esquire-biztree/templates/service.yaml
D	k8s-aws/charts/esquire-biztree/values.yaml
D	k8s-aws/charts/esquire-enyman/Chart.yaml
D	k8s-aws/charts/esquire-enyman/templates/configmap.yaml
D	k8s-aws/charts/esquire-enyman/templates/deployment.yaml
D	k8s-aws/charts/esquire-enyman/templates/secret.yaml
D	k8s-aws/charts/esquire-enyman/templates/service.yaml
D	k8s-aws/charts/esquire-enyman/values.schema.json
D	k8s-aws/charts/esquire-enyman/values.yaml
D	k8s-aws/charts/esquire-gateway/Chart.yaml
D	k8s-aws/charts/esquire-gateway/templates/configmap.yaml
D	k8s-aws/charts/esquire-gateway/templates/deployment.yaml
D	k8s-aws/charts/esquire-gateway/templates/secret.yaml
D	k8s-aws/charts/esquire-gateway/templates/service.yaml
D	k8s-aws/charts/esquire-gateway/values.yaml
D	k8s-aws/charts/esquire-kcmaster/Chart.yaml
D	k8s-aws/charts/esquire-kcmaster/templates/configmap.yaml
D	k8s-aws/charts/esquire-kcmaster/templates/deployment.yaml
D	k8s-aws/charts/esquire-kcmaster/templates/secret.yaml
D	k8s-aws/charts/esquire-kcmaster/templates/service.yaml
D	k8s-aws/charts/esquire-kcmaster/values.yaml
D	k8s-aws/charts/esquire-keysmith/Chart.yaml
D	k8s-aws/charts/esquire-keysmith/templates/configmap.yaml
D	k8s-aws/charts/esquire-keysmith/templates/deployment.yaml
D	k8s-aws/charts/esquire-keysmith/templates/secret.yaml
D	k8s-aws/charts/esquire-keysmith/templates/service.yaml
D	k8s-aws/charts/esquire-keysmith/values.yaml
D	k8s-aws/charts/esquire-pacman/Chart.yaml
D	k8s-aws/charts/esquire-pacman/templates/configmap.yaml
D	k8s-aws/charts/esquire-pacman/templates/deployment.yaml
D	k8s-aws/charts/esquire-pacman/templates/secret.yaml
D	k8s-aws/charts/esquire-pacman/templates/service.yaml
D	k8s-aws/charts/esquire-pacman/values.yaml
D	k8s-aws/charts/esquire-topology/Chart.yaml
D	k8s-aws/charts/esquire-topology/esquire-topology.yml
D	k8s-aws/charts/esquire-topology/templates/configmap.yaml
D	k8s-aws/charts/esquire-topology/values.yaml
D	k8s-aws/charts/infra/activemq/Chart.yaml
D	k8s-aws/charts/infra/activemq/templates/service.yaml
D	k8s-aws/charts/infra/activemq/templates/statefulset.yaml
D	k8s-aws/charts/infra/activemq/values.yaml
D	k8s-aws/charts/infra/alloy/Chart.yaml
D	k8s-aws/charts/infra/alloy/templates/configmap.yaml
D	k8s-aws/charts/infra/alloy/templates/deployment.yaml
D	k8s-aws/charts/infra/alloy/templates/pvc.yaml
D	k8s-aws/charts/infra/alloy/templates/rbac.yaml
D	k8s-aws/charts/infra/alloy/values.yaml
D	k8s-aws/charts/infra/grafana/Chart.yaml
D	k8s-aws/charts/infra/grafana/dashboards/esquire-logging.json
D	k8s-aws/charts/infra/grafana/dashboards/esquire-services.json
D	k8s-aws/charts/infra/grafana/dashboards/esquire-topology.json
D	k8s-aws/charts/infra/grafana/icons/aukeep.svg
D	k8s-aws/charts/infra/grafana/icons/biztree.svg
D	k8s-aws/charts/infra/grafana/icons/enyman.svg
D	k8s-aws/charts/infra/grafana/icons/explorer.svg
D	k8s-aws/charts/infra/grafana/icons/gateway.svg
D	k8s-aws/charts/infra/grafana/icons/kcmaster.svg
D	k8s-aws/charts/infra/grafana/icons/keycloak.svg
D	k8s-aws/charts/infra/grafana/icons/keysmith.svg
D	k8s-aws/charts/infra/grafana/icons/kinesis.svg
D	k8s-aws/charts/infra/grafana/icons/pacman.svg
D	k8s-aws/charts/infra/grafana/icons/postgres.svg
D	k8s-aws/charts/infra/grafana/icons/sns.svg
D	k8s-aws/charts/infra/grafana/icons/sqs.svg
D	k8s-aws/charts/infra/grafana/templates/configmap-dashboards.yaml
D	k8s-aws/charts/infra/grafana/templates/configmap-datasource.yaml
D	k8s-aws/charts/infra/grafana/templates/configmap-icons.yaml
D	k8s-aws/charts/infra/grafana/templates/deployment.yaml
D	k8s-aws/charts/infra/grafana/templates/ingress.yaml
D	k8s-aws/charts/infra/grafana/templates/pvc.yaml
D	k8s-aws/charts/infra/grafana/templates/service.yaml
D	k8s-aws/charts/infra/grafana/values.yaml
D	k8s-aws/charts/infra/kafka/Chart.yaml
D	k8s-aws/charts/infra/kafka/templates/deployment.yaml
D	k8s-aws/charts/infra/kafka/templates/service.yaml
D	k8s-aws/charts/infra/kafka/values.yaml
D	k8s-aws/charts/infra/keycloak/Chart.yaml
D	k8s-aws/charts/infra/keycloak/templates/secret.yaml
D	k8s-aws/charts/infra/keycloak/templates/service.yaml
D	k8s-aws/charts/infra/keycloak/templates/statefulset.yaml
D	k8s-aws/charts/infra/keycloak/values.yaml
D	k8s-aws/charts/infra/loki/Chart.yaml
D	k8s-aws/charts/infra/loki/templates/configmap.yaml
D	k8s-aws/charts/infra/loki/templates/deployment.yaml
D	k8s-aws/charts/infra/loki/templates/pvc.yaml
D	k8s-aws/charts/infra/loki/templates/service.yaml
D	k8s-aws/charts/infra/loki/values.yaml
D	k8s-aws/charts/infra/otel-collector/Chart.yaml
D	k8s-aws/charts/infra/otel-collector/templates/configmap.yaml
D	k8s-aws/charts/infra/otel-collector/templates/deployment.yaml
D	k8s-aws/charts/infra/otel-collector/templates/service.yaml
D	k8s-aws/charts/infra/otel-collector/values.yaml
D	k8s-aws/charts/infra/postgres-exporter/Chart.yaml
D	k8s-aws/charts/infra/postgres-exporter/templates/deployment.yaml
D	k8s-aws/charts/infra/postgres-exporter/templates/service.yaml
D	k8s-aws/charts/infra/postgres-exporter/values.yaml
D	k8s-aws/charts/infra/postgres/Chart.yaml
D	k8s-aws/charts/infra/postgres/templates/secret.yaml
D	k8s-aws/charts/infra/postgres/templates/service.yaml
D	k8s-aws/charts/infra/postgres/templates/statefulset.yaml
D	k8s-aws/charts/infra/postgres/values.yaml
D	k8s-aws/charts/infra/prometheus/Chart.yaml
D	k8s-aws/charts/infra/prometheus/rules.yml
D	k8s-aws/charts/infra/prometheus/templates/configmap.yaml
D	k8s-aws/charts/infra/prometheus/templates/deployment.yaml
D	k8s-aws/charts/infra/prometheus/templates/pvc.yaml
D	k8s-aws/charts/infra/prometheus/templates/rbac.yaml
D	k8s-aws/charts/infra/prometheus/templates/service.yaml
D	k8s-aws/charts/infra/prometheus/values.yaml
D	k8s-aws/charts/infra/redis/Chart.yaml
D	k8s-aws/charts/infra/redis/templates/deployment.yaml
D	k8s-aws/charts/infra/redis/templates/service.yaml
D	k8s-aws/charts/infra/redis/values.yaml
D	k8s-aws/charts/infra/tempo/Chart.yaml
D	k8s-aws/charts/infra/tempo/templates/configmap.yaml
D	k8s-aws/charts/infra/tempo/templates/deployment.yaml
D	k8s-aws/charts/infra/tempo/templates/pvc.yaml
D	k8s-aws/charts/infra/tempo/templates/service.yaml
D	k8s-aws/charts/infra/tempo/values.yaml
D	k8s-aws/cluster-issuer.yaml
D	k8s-aws/cluster.yaml
D	k8s-aws/cognito/pre-token.py
D	k8s-aws/cognito/probe-ids.txt
D	k8s-aws/cognito/trust-policy.json
D	k8s-aws/cognito/user-pool.json
D	k8s-aws/coredns-mir0n-pro.md
D	k8s-aws/db-seed-job.yaml
D	k8s-aws/esquire-bus-policy.json
D	k8s-aws/esquire-cw-policy.json
D	k8s-aws/esquire-topology.yml
D	k8s-aws/ingress.yaml
D	k8s-aws/mq-probe/MqSendProbe.java
D	k8s-aws/msk-cluster.json
D	k8s-aws/msk-probe/MskTopicProbe.java
D	k8s-aws/show.them.all.bat
D	k8s-aws/storageclass-gp3.yaml
D	k8s-aws/values/activemq.yaml
D	k8s-aws/values/aukeep.yaml
D	k8s-aws/values/backend.yaml
D	k8s-aws/values/biztree.yaml
D	k8s-aws/values/cw-fluent-bit.yaml
D	k8s-aws/values/cw-otel.yaml
D	k8s-aws/values/enyman.yaml
D	k8s-aws/values/gateway.yaml
D	k8s-aws/values/grafana.yaml
D	k8s-aws/values/kcmaster.yaml
D	k8s-aws/values/keycloak.yaml
D	k8s-aws/values/keysmith.yaml
D	k8s-aws/values/pacman.yaml
D	k8s-aws/values/postgres-exporter.yaml
D	k8s-aws/values/postgres.yaml
D	k8s-compact/charts/esquire-blinky-postern/Chart.yaml
D	k8s-compact/charts/esquire-blinky-postern/templates/configmap.yaml
D	k8s-compact/charts/esquire-blinky-postern/templates/deployment.yaml
D	k8s-compact/charts/esquire-blinky-postern/templates/ingress.yaml
D	k8s-compact/charts/esquire-blinky-postern/templates/service.yaml
D	k8s-compact/charts/esquire-blinky-postern/values.yaml
M	k8s-compact/charts/esquire-gateward/templates/configmap.yaml
M	k8s-compact/charts/esquire-gateward/values.yaml
D	k8s-compact/charts/esquire-paacman/Chart.yaml
D	k8s-compact/charts/esquire-paacman/templates/configmap.yaml
D	k8s-compact/charts/esquire-paacman/templates/deployment.yaml
D	k8s-compact/charts/esquire-paacman/templates/secret.yaml
D	k8s-compact/charts/esquire-paacman/templates/service.yaml
D	k8s-compact/charts/esquire-paacman/values.yaml
D	k8s-compact/charts/esquire-pacman/Chart.yaml
D	k8s-compact/charts/esquire-pacman/templates/configmap.yaml
D	k8s-compact/charts/esquire-pacman/templates/deployment.yaml
D	k8s-compact/charts/esquire-pacman/templates/secret.yaml
D	k8s-compact/charts/esquire-pacman/templates/service.yaml
D	k8s-compact/charts/esquire-pacman/values.yaml
M	k8s-compact/charts/esquire-topology/esquire-topology.yml
M	k8s-compact/charts/infra/grafana/dashboards/esquire-logging.json
M	k8s-compact/charts/infra/grafana/dashboards/esquire-services.json
M	k8s-compact/charts/infra/grafana/dashboards/esquire-topology.json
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
D	k8s-compact/values/blinky-postern.yaml
M	k8s-compact/values/gateward.yaml
M	k8s-compact/values/mesnie.yaml
D	k8s-compact/values/paacman.yaml
D	k8s-compact/values/pacman.yaml
D	k8s-oci-compact/cluster/ingress.yaml
D	k8s-oci-compact/esquire-topology.yml
D	k8s-oci-compact/ghcr-push.bat
D	k8s-oci-compact/grafana/esquire-logging.json
D	k8s-oci-compact/grafana/esquire-services.json
D	k8s-oci-compact/grafana/esquire-topology.json
D	k8s-oci-compact/oke-config-parity.bat
D	k8s-oci-compact/oke-down.bat
D	k8s-oci-compact/oke-grafana-forward.bat
D	k8s-oci-compact/oke-login.bat
D	k8s-oci-compact/oke-o11y-off.bat
D	k8s-oci-compact/oke-o11y-on.bat
D	k8s-oci-compact/oke-o11y-test.bat
D	k8s-oci-compact/oke-o11y-verify.bat
D	k8s-oci-compact/oke-pg-forward.bat
D	k8s-oci-compact/oke-rebuild.bat
D	k8s-oci-compact/oke-up.bat
D	k8s-oci-compact/values/activemq.yaml
D	k8s-oci-compact/values/backend.yaml
D	k8s-oci-compact/values/blinky-postern.yaml
D	k8s-oci-compact/values/gateward.yaml
D	k8s-oci-compact/values/keycloak.yaml
D	k8s-oci-compact/values/mesnie.yaml
D	k8s-oci-compact/values/paacman.yaml
D	k8s-oci-compact/values/pacman.yaml
D	k8s-oci-compact/values/postgres.yaml
D	k8s-oci-compact/values/redis.yaml
D	k8s-oci/README.md
D	k8s-oci/add-oke-security-rules.bat
D	k8s-oci/cluster/create-nodepool-placement.json
D	k8s-oci/cluster/create-nodepool-source.json
D	k8s-oci/cluster/ingress.yaml
D	k8s-oci/cluster/letsencrypt-prod.yaml
D	k8s-oci/cluster/node-labels.bat
D	k8s-oci/cluster/oke-egress-rules.json
D	k8s-oci/cluster/oke-ingress-rules.json
D	k8s-oci/cluster/pod-network-options.json
D	k8s-oci/cluster/service-lb-subnets.json
D	k8s-oci/create-basic-cluster.bat
D	k8s-oci/create-nodepool.bat
D	k8s-oci/esquire-topology.yml
D	k8s-oci/fix.bat
D	k8s-oci/ghcr-push.bat
D	k8s-oci/grafana/esquire-logging.json
D	k8s-oci/grafana/esquire-services.json
D	k8s-oci/grafana/esquire-topology.json
D	k8s-oci/oke-bootstrap.bat
D	k8s-oci/oke-config-parity.bat
D	k8s-oci/oke-down.bat
D	k8s-oci/oke-grafana-forward.bat
D	k8s-oci/oke-login.bat
D	k8s-oci/oke-o11y-off.bat
D	k8s-oci/oke-o11y-on.bat
D	k8s-oci/oke-o11y-test.bat
D	k8s-oci/oke-o11y-verify.bat
D	k8s-oci/oke-pg-forward.bat
D	k8s-oci/oke-rebuild.bat
D	k8s-oci/oke-up.bat
D	k8s-oci/policy-statements.json
D	k8s-oci/publish.bat
D	k8s-oci/show.them.all.bat
D	k8s-oci/values/activemq.yaml
D	k8s-oci/values/backend.yaml
D	k8s-oci/values/biztree.yaml
D	k8s-oci/values/blinky-postern.yaml
D	k8s-oci/values/enyman.yaml
D	k8s-oci/values/gateway.yaml
D	k8s-oci/values/kcmaster.yaml
D	k8s-oci/values/keycloak.yaml
D	k8s-oci/values/keysmith.yaml
D	k8s-oci/values/paacman.yaml
D	k8s-oci/values/pacman.yaml
D	k8s-oci/values/postgres.yaml
D	k8s-oci/values/redis.yaml
D	k8s/charts/esquire-blinky-postern/Chart.yaml
D	k8s/charts/esquire-blinky-postern/templates/configmap.yaml
D	k8s/charts/esquire-blinky-postern/templates/deployment.yaml
D	k8s/charts/esquire-blinky-postern/templates/ingress.yaml
D	k8s/charts/esquire-blinky-postern/templates/service.yaml
D	k8s/charts/esquire-blinky-postern/values.yaml
M	k8s/charts/esquire-gateway/templates/configmap.yaml
M	k8s/charts/esquire-gateway/values.yaml
D	k8s/charts/esquire-paacman/Chart.yaml
D	k8s/charts/esquire-paacman/templates/configmap.yaml
D	k8s/charts/esquire-paacman/templates/deployment.yaml
D	k8s/charts/esquire-paacman/templates/secret.yaml
D	k8s/charts/esquire-paacman/templates/service.yaml
D	k8s/charts/esquire-paacman/values.yaml
D	k8s/charts/esquire-pacman/Chart.yaml
D	k8s/charts/esquire-pacman/templates/configmap.yaml
D	k8s/charts/esquire-pacman/templates/deployment.yaml
D	k8s/charts/esquire-pacman/templates/secret.yaml
D	k8s/charts/esquire-pacman/templates/service.yaml
D	k8s/charts/esquire-pacman/values.yaml
M	k8s/charts/esquire-topology/esquire-topology.yml
M	k8s/charts/infra/grafana/dashboards/esquire-logging.json
M	k8s/charts/infra/grafana/dashboards/esquire-services.json
M	k8s/charts/infra/grafana/dashboards/esquire-topology.json
M	k8s/charts/infra/prometheus/templates/configmap.yaml
M	k8s/k8s-down.bat
M	k8s/k8s-rebuild.bat
M	k8s/k8s-up.bat
M	k8s/o11y-full-on.bat
M	k8s/o11y-log-off.bat
M	k8s/o11y-log-on.bat
M	k8s/o11y-off.bat
M	k8s/o11y-on.bat
M	k8s/o11y-test.bat
M	k8s/o11y-verify.bat
M	k8s/values/activemq.yaml
M	k8s/values/aukeep.yaml
M	k8s/values/backend.yaml
M	k8s/values/biztree.yaml
D	k8s/values/blinky-postern.yaml
M	k8s/values/enyman.yaml
M	k8s/values/gateway.yaml
M	k8s/values/kcmaster.yaml
M	k8s/values/keycloak.yaml
M	k8s/values/keysmith.yaml
D	k8s/values/paacman.yaml
D	k8s/values/pacman.yaml
M	k8s/values/postgres.yaml
M	kcMaster/Dockerfile.lx
M	kcMaster/src/main/resources/application.yml
M	keySmith/Dockerfile.lx
M	keySmith/src/main/resources/application.yml
M	mesnie/pom.xml
M	mesnie/src/main/resources/application.yml
D	paacMan/Dockerfile
D	paacMan/Dockerfile.lx
D	paacMan/Dockerfile.win
D	paacMan/compose.yaml
D	paacMan/docker-compose-build.bat
D	paacMan/pom.xml
D	paacMan/src/main/java/pro/mir0n/esquire/paacMan/PaacManApplication.java
D	paacMan/src/main/java/pro/mir0n/esquire/paacMan/changes.txt
D	paacMan/src/main/java/pro/mir0n/esquire/paacMan/messaging/BizRequestHandler.java
D	paacMan/src/main/resources/application.yml
D	paacMan/src/main/resources/logback-spring.xml
D	paacMan/src/test/java/pro/mir0n/esquire/paacMan/messaging/BizRequestHandlerTest.java
D	paacMan/src/test/resources/logback-test.xml
D	pacMan/Dockerfile
D	pacMan/Dockerfile.lx
D	pacMan/Dockerfile.win
D	pacMan/compose.yaml
D	pacMan/docker-compose-build.bat
D	pacMan/pom.xml
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/PacManApplication.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/AcctOperation.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/IAcctTransactionProcessor.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/dto/AcctTransactionSingle.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/jpa/EsqAcctTransactionJpa.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/jpa/EsqAcctTransactionRepository.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionProcessorSingle.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionProcessorTransfer.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionService.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/audit/AuditConfig.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/changes.txt
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/controller/PacManController.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/jpa/EsqAcctRepository.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/messaging/EntityBusAdapter.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/service/BizValidatorFactory.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/service/IPacManService.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/service/PacManCommands.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/service/impl/PacManService.java
D	pacMan/src/main/resources/META-INF/oracle-acct-transaction.xml
D	pacMan/src/main/resources/META-INF/oracle-acct.xml
D	pacMan/src/main/resources/META-INF/postgres-acct-transaction.xml
D	pacMan/src/main/resources/META-INF/postgres-acct.xml
D	pacMan/src/main/resources/application.yml
D	pacMan/src/main/resources/logback-spring.xml
D	pacMan/src/test/java/pro/mir0n/esquire/pacMan/MappingXmlWellFormedTest.java
D	pacMan/src/test/java/pro/mir0n/esquire/pacMan/acct/jpa/AcctTransactionSqlTest.java
D	pacMan/src/test/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionProcessorTransferTest.java
D	pacMan/src/test/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionServiceTest.java
D	pacMan/src/test/java/pro/mir0n/esquire/pacMan/controller/PacManControllerTest.java
D	pacMan/src/test/java/pro/mir0n/esquire/pacMan/service/PacManServiceTest.java
D	pacMan/src/test/resources/logback-test.xml
M	pom.xml
M	test/JaCoCo/framed.html
D	test/aws/aws-spec.py
M	test/o11y/fleet-compact-k8s.bat
M	test/o11y/fleet-compact.bat
D	test/o11y/fleet-supercompact-k8s.bat
M	test/o11y/o11y-drive.py
M	test/o11y/o11y-inventory.py
M	test/o11y/o11y-verify.py
 628 files changed, 2261 insertions(+), 88864 deletions(-)
```

---

## Files Modified

```
M	.github/scripts/ci.sh
D	.github/scripts/deploy-compose.cmd
D	.github/scripts/deploy-local.cmd
D	.github/scripts/deploy-oke.sh
D	.github/scripts/oke-build-push.sh
A	.github/scripts/publish-images.sh
M	.github/workflows/ci.yml
D	.github/workflows/deploy-local.yml
D	.github/workflows/deploy-oke.yml
A	.github/workflows/publish.yml
M	README.md
M	Releases.md
M	auKeep/compose.yaml
M	auKeep/pom.xml
M	auKeep/src/main/resources/application.yml
M	auKeep/src/test/java/pro/mir0n/esquire/auKeep/RodBusIntegrationTest.java
D	auKeep/src/test/resources/it-account-log.sql
A	auKeep/src/test/resources/it-org-log.sql
M	audit/src/test/java/pro/mir0n/esquire/audit/AuditKeepDirectorTest.java
M	audit/src/test/java/pro/mir0n/esquire/audit/AuditKindsTest.java
A	audit/src/test/resources/META-INF/domain/esq-object-kinds.xml
M	bizTree/Dockerfile.lx
M	bizTree/compose.yaml
M	bizTree/pom.xml
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/BizTreeConstants.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/cache/BizTreeCacheLoader.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/cache/BizTreeFolders.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/cache/IBizTreeCacheRepository.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/cache/impl/BizTreeCacheRepository.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/changes.txt
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/controller/BizTreeController.java
M	bizTree/src/main/java/pro/mir0n/esquire/bizTree/messaging/handler/UpdateEntityHandler.java
M	bizTree/src/main/resources/META-INF/h2-cache-sql.properties
M	bizTree/src/main/resources/application.yml
A	bizTree/src/test/java/pro/mir0n/esquire/bizTree/cache/BizNodeInOrgFolderTest.java
M	bizTree/src/test/java/pro/mir0n/esquire/bizTree/cache/BizTreeCacheLoaderTest.java
M	bizTree/src/test/java/pro/mir0n/esquire/bizTree/cache/ChecksumSqlTest.java
M	bizTree/src/test/java/pro/mir0n/esquire/bizTree/cache/MoveNodeOrderTest.java
D	blinky/blinky-money-docker.bat
D	blinky/blinky-money-k8s-tls.bat
D	blinky/blinky-money-k8s.bat
D	blinky/blinky-money-oke.bat
D	blinky/blinky-money.bat
D	blinky/pom.xml
D	blinky/src/main/java/pro/mir0n/esquire/blinky/Blinky.java
D	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyCertificate.java
D	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyClient.java
D	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyException.java
D	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyFrames.java
D	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyLines.java
D	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkyRefusedException.java
D	blinky/src/main/java/pro/mir0n/esquire/blinky/BlinkySignIn.java
D	blinky/src/main/java/pro/mir0n/esquire/blinky/IBlinkyClient.java
D	blinky/src/main/java/pro/mir0n/esquire/blinky/changes.txt
D	blinky/src/main/java/pro/mir0n/esquire/blinky/dto/BlinkyAnswer.java
D	blinky/src/main/java/pro/mir0n/esquire/blinky/dto/BlinkyClosed.java
D	blinky/src/main/java/pro/mir0n/esquire/blinky/dto/BlinkyCommand.java
D	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyCertificateTest.java
D	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyCliTest.java
D	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyClientTest.java
D	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyFramesTest.java
D	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkyLinesTest.java
D	blinky/src/test/java/pro/mir0n/esquire/blinky/BlinkySignInTest.java
D	blinkyPostern/Dockerfile
D	blinkyPostern/compose.yaml
D	blinkyPostern/k8s-tls.bat
D	blinkyPostern/pom.xml
D	blinkyPostern/postern-certs.bat
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/BlinkyPosternApplication.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/BlinkyPosternConfig.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/changes.txt
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/dto/SocketCommand.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/dto/TokenRenewal.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/BadFrameException.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternFrames.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternMeters.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSession.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSignIn.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSignInCheck.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSignInFilter.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketHandler.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketService.java
D	blinkyPostern/src/main/java/pro/mir0n/esquire/blinkyPostern/socket/SignInRefusedException.java
D	blinkyPostern/src/main/resources/application.yml
D	blinkyPostern/src/main/resources/logback-spring.xml
D	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternFramesTest.java
D	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSessionTest.java
D	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSignInFilterTest.java
D	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketHandlerTest.java
D	blinkyPostern/src/test/java/pro/mir0n/esquire/blinkyPostern/socket/PosternSocketServiceTest.java
M	build.all.bat
M	common/src/main/java/pro/mir0n/esquire/backend/biz/EsqBizMock.java
M	common/src/main/java/pro/mir0n/esquire/backend/biz/IEsqBiz.java
M	common/src/main/java/pro/mir0n/esquire/backend/changes.txt
M	common/src/main/java/pro/mir0n/esquire/backend/dto/EsqObjectKind.java
M	common/src/main/java/pro/mir0n/esquire/backend/dto/EsqTreeNode.java
M	common/src/main/java/pro/mir0n/esquire/backend/dto/EsqTreeNodeMapper.java
M	common/src/main/java/pro/mir0n/esquire/backend/error/MissingRequestIdException.java
M	common/src/main/java/pro/mir0n/esquire/backend/jpa/EsqTreeNodeJpa.java
M	common/src/main/java/pro/mir0n/esquire/backend/o11y/EsqReactiveTrace.java
M	common/src/main/java/pro/mir0n/esquire/backend/o11y/ObservabilityConfig.java
M	common/src/main/java/pro/mir0n/esquire/backend/service/EntityFieldUtils.java
M	common/src/main/java/pro/mir0n/esquire/backend/storage/EsqEntityDictionaryStorage.java
M	common/src/main/java/pro/mir0n/esquire/backend/storage/EsqObjectKindStorage.java
M	common/src/main/resources/esq-entity-dictionaries.xml
M	common/src/main/resources/esq-object-kinds.xml
M	common/src/test/java/pro/mir0n/esquire/backend/biz/BizLogicLifecycleRegistrarTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/biz/BizLogicTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/dto/EsqEntityDictionaryTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/dto/EsqObjectKindFamilyTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/dto/entity/EsqUsrChildListTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/messaging/biz/BizBusClientTest.java
A	common/src/test/java/pro/mir0n/esquire/backend/o11y/EsqReactiveTraceTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/o11y/O11yMeterDriftTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/security/claims/ClaimsCacheTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/service/EntityFieldUtilsTest.java
M	common/src/test/java/pro/mir0n/esquire/backend/service/EsqRequestScopeTest.java
D	compose-aws/aws-spec.bat
D	compose-aws/compose-rebuild.bat
D	compose-aws/compose.ha-smoke.yaml
D	compose-aws/compose.yaml
D	compose-aws/data/keycloak/-placeholder-
D	compose-aws/data/localstack/-placeholder-
D	compose-aws/docker-compose-down.bat
D	compose-aws/docker-compose-start.bat
D	compose-aws/docker-compose-stop.bat
D	compose-aws/docker-compose-up.bat
D	compose-aws/logs/-placeholder-
D	compose-aws/o11y-debug.bat
D	compose-aws/o11y-full.bat
D	compose-aws/o11y-off.bat
D	compose-aws/o11y-verify.bat
D	compose-aws/o11y/alloy-config.alloy
D	compose-aws/o11y/grafana/gen-dashboard.py
D	compose-aws/o11y/grafana/gen-datasources.py
D	compose-aws/o11y/grafana/gen-topology.py
D	compose-aws/o11y/grafana/icons/aukeep.svg
D	compose-aws/o11y/grafana/icons/biztree.svg
D	compose-aws/o11y/grafana/icons/enyman.svg
D	compose-aws/o11y/grafana/icons/explorer.svg
D	compose-aws/o11y/grafana/icons/gateway.svg
D	compose-aws/o11y/grafana/icons/kcmaster.svg
D	compose-aws/o11y/grafana/icons/keycloak.svg
D	compose-aws/o11y/grafana/icons/keysmith.svg
D	compose-aws/o11y/grafana/icons/kinesis.svg
D	compose-aws/o11y/grafana/icons/pacman.svg
D	compose-aws/o11y/grafana/icons/postgres.svg
D	compose-aws/o11y/grafana/icons/sns.svg
D	compose-aws/o11y/grafana/icons/sqs.svg
D	compose-aws/o11y/grafana/provisioning/dashboards/dashboards.yaml
D	compose-aws/o11y/grafana/provisioning/dashboards/esquire-logging.json
D	compose-aws/o11y/grafana/provisioning/dashboards/esquire-services.json
D	compose-aws/o11y/grafana/provisioning/dashboards/esquire-topology.json
D	compose-aws/o11y/grafana/provisioning/datasources/loki.yaml
D	compose-aws/o11y/grafana/provisioning/datasources/prometheus.yaml
D	compose-aws/o11y/grafana/provisioning/datasources/tempo.yaml
D	compose-aws/o11y/loki-config.yaml
D	compose-aws/o11y/otel-collector-config.yaml
D	compose-aws/o11y/prometheus.yml
D	compose-aws/o11y/rules.yml
D	compose-aws/o11y/tempo-config.yaml
D	compose-aws/request-for-region.ps
D	compose-aws/topology/esquire-topology.aws.yml
D	compose-aws/topology/esquire-topology.yml
M	compose-compact/compose-rebuild.bat
D	compose-compact/compose.postern-tls.yaml
M	compose-compact/compose.yaml
M	compose-compact/o11y-log-off.bat
M	compose-compact/o11y-log-on.bat
M	compose-compact/o11y-off.bat
M	compose-compact/o11y-on.bat
M	compose-compact/o11y/grafana/gen-dashboard.py
M	compose-compact/o11y/grafana/gen-topology.py
M	compose-compact/o11y/grafana/provisioning/dashboards/esquire-logging.json
M	compose-compact/o11y/grafana/provisioning/dashboards/esquire-services.json
M	compose-compact/o11y/grafana/provisioning/dashboards/esquire-topology.json
M	compose-compact/o11y/prometheus.yml
M	compose-compact/topology/esquire-topology.yml
M	compose/compose-rebuild.bat
M	compose/compose.oracle.yaml
D	compose/compose.postern-tls.yaml
M	compose/compose.yaml
M	compose/o11y-log-off.bat
M	compose/o11y-log-on.bat
M	compose/o11y-off.bat
M	compose/o11y-on.bat
M	compose/o11y-test.bat
M	compose/o11y-verify.bat
M	compose/o11y/grafana/gen-dashboard.py
M	compose/o11y/grafana/gen-topology.py
M	compose/o11y/grafana/provisioning/dashboards/esquire-logging.json
M	compose/o11y/grafana/provisioning/dashboards/esquire-services.json
M	compose/o11y/grafana/provisioning/dashboards/esquire-topology.json
M	compose/o11y/prometheus.yml
M	compose/topology/esquire-topology.yml
M	doc/DatabaseDictionary.md
M	doc/EntityDictionary.md
M	doc/Esquire.AuditLoggingStack.md
M	doc/Esquire.Auth.md
M	doc/Esquire.BizTree.md
M	doc/Esquire.ContinuingDev.md
M	doc/Esquire.DevProcess.md
M	doc/Esquire.DevSetup.md
M	doc/Esquire.DomainCustomization.md
M	doc/Esquire.GitHubActions.md
M	doc/Esquire.Haubergeon.md
M	doc/Esquire.Messaging.md
M	doc/Esquire.ObservabilityStack.Logging.md
M	doc/Esquire.ObservabilityStack.md
M	doc/Esquire.Q&A.md
M	doc/Esquire.TestingStack.md
A	doc/img/domain-access.svg
A	doc/img/domain-biz-layer.svg
A	doc/img/domain-image.svg
A	doc/img/domain-requests.svg
A	doc/img/domain-steps.svg
A	doc/img/domain-tree.svg
M	doc/install/Docker.md
M	doc/install/LocalK8s.md
M	doc/logo/angular.svg
A	doc/logo/pacman.lib.svg
M	doc/media/ComponentModel.Compact.svg
M	doc/media/ComponentModel.svg
M	doc/model/ComponentModel.vsdx
M	doc/model/ESQ.2026.ERD.png
M	doc/release_notes.txt
M	doc/services.configuring.md
M	doc/v2.0.x.Goals.md
M	doc/v2.0.x.Planning.md
M	enyMan/Dockerfile.lx
M	enyMan/compose.yaml
M	enyMan/pom.xml
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/changes.txt
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/controller/EnyManController.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/jpa/EsqSubtreeRow.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/queue/CreateReconcileItem.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/EntityIdGenerator.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/impl/BizService.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/impl/OrgService.java
M	enyMan/src/main/java/pro/mir0n/esquire/enyMan/service/impl/UsrService.java
M	enyMan/src/main/resources/application.yml
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/queue/MoveQueueManagerTest.java
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/service/EntityIdGeneratorTest.java
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/service/EnyManServiceTest.java
M	enyMan/src/test/java/pro/mir0n/esquire/enyMan/service/MoveDestinationGuardTest.java
M	gateWard/compose.yaml
M	gateWard/src/main/java/pro/mir0n/esquire/gateWard/GateWardApplication.java
M	gateWard/src/main/java/pro/mir0n/esquire/gateWard/TreeRouteTimingFilter.java
M	gateWard/src/main/java/pro/mir0n/esquire/gateWard/changes.txt
M	gateWard/src/main/resources/application.yml
M	gateway/Dockerfile.lx
M	gateway/compose.yaml
M	gateway/pom.xml
M	gateway/src/main/java/pro/mir0n/esquire/gateway/changes.txt
M	gateway/src/main/java/pro/mir0n/esquire/gateway/config/ResilienceConfig.java
M	gateway/src/main/java/pro/mir0n/esquire/gateway/config/SecurityConfig.java
M	gateway/src/main/java/pro/mir0n/esquire/gateway/filters/ResponseTraceFilter.java
M	gateway/src/main/resources/application.yml
M	gateway/src/test/java/pro/mir0n/esquire/gateway/bus/BizBusRoutingFilterTest.java
M	gateway/src/test/java/pro/mir0n/esquire/gateway/config/EntityKindRoutePredicateFactoryTest.java
A	ghcr-publish.bat
M	hauberk/README.md
M	hauberk/changes.txt
M	hauberk/hauberk-compact.properties
M	hauberk/hauberk-k8s-compact.properties
M	hauberk/hauberk-k8s.properties
D	hauberk/hauberk-oke.properties
M	hauberk/hauberk.properties
D	hauberk/oke-perf-matrix.bat
D	hauberk/oke-perf-matrix.ps1
M	hauberk/perf-matrix.ps1
M	hauberk/perf-pairs.ps1
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CleanupOfficeByName.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CloseAccount.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CompareTrees.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/CreateAccount.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/DeleteEntity.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/Deposit.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/PickRandomFromPool.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/PoolFetchAccounts.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ReadAccounts.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/ReadAcctDetail.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketDeposit.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketFrames.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketOpen.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketRenew.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketTransfer.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/SocketWithdrawal.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/Transfer.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/chain/Withdrawal.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/cli/EsqRunCommand.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/config/EntityKinds.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/config/EsqHauberkConfig.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/EntitySmokeSimulation.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/KcIntegrationSmokeSimulation.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/LoadScenarios.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/MoveSmokeSimulation.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/PrepareForAnythingSimulation.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/RaceCacheLoadSimulation.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/RaceMoveCreateSimulation.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/SocketTxLoadSimulation.java
M	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/SuperLoadSimulation.java
D	hauberk/src/main/java/pro/mir0n/esquire/hauberk/simulations/TxLoadSimulation.java
A	jar-publish.bat
A	jar-remove.ps1
D	k8s-aws-compact/aws-cluster-up.bat
D	k8s-aws-compact/aws-down.bat
D	k8s-aws-compact/aws-e2e-public.bat
D	k8s-aws-compact/aws-images-push.bat
D	k8s-aws-compact/aws-login.bat
D	k8s-aws-compact/aws-public-origin.ps1
D	k8s-aws-compact/aws-release.bat
D	k8s-aws-compact/aws-up.bat
D	k8s-aws-compact/charts/esquire-gateward/Chart.yaml
D	k8s-aws-compact/charts/esquire-gateward/templates/configmap.yaml
D	k8s-aws-compact/charts/esquire-gateward/templates/deployment.yaml
D	k8s-aws-compact/charts/esquire-gateward/templates/secret.yaml
D	k8s-aws-compact/charts/esquire-gateward/templates/service.yaml
D	k8s-aws-compact/charts/esquire-gateward/values.yaml
D	k8s-aws-compact/charts/esquire-mesnie/Chart.yaml
D	k8s-aws-compact/charts/esquire-mesnie/templates/configmap.yaml
D	k8s-aws-compact/charts/esquire-mesnie/templates/deployment.yaml
D	k8s-aws-compact/charts/esquire-mesnie/templates/secret.yaml
D	k8s-aws-compact/charts/esquire-mesnie/templates/service.yaml
D	k8s-aws-compact/charts/esquire-mesnie/values.schema.json
D	k8s-aws-compact/charts/esquire-mesnie/values.yaml
D	k8s-aws-compact/charts/esquire-pacman/Chart.yaml
D	k8s-aws-compact/charts/esquire-pacman/templates/configmap.yaml
D	k8s-aws-compact/charts/esquire-pacman/templates/deployment.yaml
D	k8s-aws-compact/charts/esquire-pacman/templates/secret.yaml
D	k8s-aws-compact/charts/esquire-pacman/templates/service.yaml
D	k8s-aws-compact/charts/esquire-pacman/values.yaml
D	k8s-aws-compact/cluster-issuer.yaml
D	k8s-aws-compact/cluster.yaml
D	k8s-aws-compact/cluster/ingress.yaml
D	k8s-aws-compact/esquire-bus-policy.json
D	k8s-aws-compact/esquire-topology.yml
D	k8s-aws-compact/show.them.all.bat
D	k8s-aws-compact/storageclass-gp3.yaml
D	k8s-aws-compact/values/backend.yaml
D	k8s-aws-compact/values/gateward.yaml
D	k8s-aws-compact/values/keycloak.yaml
D	k8s-aws-compact/values/mesnie.yaml
D	k8s-aws-compact/values/pacman.yaml
D	k8s-aws-compact/values/postgres.yaml
D	k8s-aws/Dockerfile.tp-aws
D	k8s-aws/aws-deploy.bat
D	k8s-aws/aws-down.bat
D	k8s-aws/aws-e2e-public.bat
D	k8s-aws/aws-images-push.bat
D	k8s-aws/aws-login.bat
D	k8s-aws/aws-mq-persistent.bat
D	k8s-aws/aws-o11y-cw-off.bat
D	k8s-aws/aws-o11y-cw-on.bat
D	k8s-aws/aws-o11y-full.bat
D	k8s-aws/aws-o11y-off.bat
D	k8s-aws/aws-o11y-on.bat
D	k8s-aws/aws-public-origin.ps1
D	k8s-aws/aws-seed-db.bat
D	k8s-aws/charts/cw/fluent-bit/Chart.yaml
D	k8s-aws/charts/cw/fluent-bit/templates/configmap.yaml
D	k8s-aws/charts/cw/fluent-bit/templates/daemonset.yaml
D	k8s-aws/charts/cw/fluent-bit/templates/rbac.yaml
D	k8s-aws/charts/cw/fluent-bit/values.yaml
D	k8s-aws/charts/cw/otel-cw/Chart.yaml
D	k8s-aws/charts/cw/otel-cw/templates/configmap.yaml
D	k8s-aws/charts/cw/otel-cw/templates/deployment.yaml
D	k8s-aws/charts/cw/otel-cw/templates/rbac.yaml
D	k8s-aws/charts/cw/otel-cw/templates/service.yaml
D	k8s-aws/charts/cw/otel-cw/values.yaml
D	k8s-aws/charts/esquire-aukeep/Chart.yaml
D	k8s-aws/charts/esquire-aukeep/templates/configmap.yaml
D	k8s-aws/charts/esquire-aukeep/templates/deployment.yaml
D	k8s-aws/charts/esquire-aukeep/templates/secret.yaml
D	k8s-aws/charts/esquire-aukeep/templates/service.yaml
D	k8s-aws/charts/esquire-aukeep/values.yaml
D	k8s-aws/charts/esquire-backend/Chart.yaml
D	k8s-aws/charts/esquire-backend/templates/configmap.yaml
D	k8s-aws/charts/esquire-backend/templates/deployment.yaml
D	k8s-aws/charts/esquire-backend/templates/secret.yaml
D	k8s-aws/charts/esquire-backend/templates/service.yaml
D	k8s-aws/charts/esquire-backend/templates/spa-config.yaml
D	k8s-aws/charts/esquire-backend/values.yaml
D	k8s-aws/charts/esquire-biztree/Chart.yaml
D	k8s-aws/charts/esquire-biztree/templates/configmap.yaml
D	k8s-aws/charts/esquire-biztree/templates/deployment.yaml
D	k8s-aws/charts/esquire-biztree/templates/secret.yaml
D	k8s-aws/charts/esquire-biztree/templates/service.yaml
D	k8s-aws/charts/esquire-biztree/values.yaml
D	k8s-aws/charts/esquire-enyman/Chart.yaml
D	k8s-aws/charts/esquire-enyman/templates/configmap.yaml
D	k8s-aws/charts/esquire-enyman/templates/deployment.yaml
D	k8s-aws/charts/esquire-enyman/templates/secret.yaml
D	k8s-aws/charts/esquire-enyman/templates/service.yaml
D	k8s-aws/charts/esquire-enyman/values.schema.json
D	k8s-aws/charts/esquire-enyman/values.yaml
D	k8s-aws/charts/esquire-gateway/Chart.yaml
D	k8s-aws/charts/esquire-gateway/templates/configmap.yaml
D	k8s-aws/charts/esquire-gateway/templates/deployment.yaml
D	k8s-aws/charts/esquire-gateway/templates/secret.yaml
D	k8s-aws/charts/esquire-gateway/templates/service.yaml
D	k8s-aws/charts/esquire-gateway/values.yaml
D	k8s-aws/charts/esquire-kcmaster/Chart.yaml
D	k8s-aws/charts/esquire-kcmaster/templates/configmap.yaml
D	k8s-aws/charts/esquire-kcmaster/templates/deployment.yaml
D	k8s-aws/charts/esquire-kcmaster/templates/secret.yaml
D	k8s-aws/charts/esquire-kcmaster/templates/service.yaml
D	k8s-aws/charts/esquire-kcmaster/values.yaml
D	k8s-aws/charts/esquire-keysmith/Chart.yaml
D	k8s-aws/charts/esquire-keysmith/templates/configmap.yaml
D	k8s-aws/charts/esquire-keysmith/templates/deployment.yaml
D	k8s-aws/charts/esquire-keysmith/templates/secret.yaml
D	k8s-aws/charts/esquire-keysmith/templates/service.yaml
D	k8s-aws/charts/esquire-keysmith/values.yaml
D	k8s-aws/charts/esquire-pacman/Chart.yaml
D	k8s-aws/charts/esquire-pacman/templates/configmap.yaml
D	k8s-aws/charts/esquire-pacman/templates/deployment.yaml
D	k8s-aws/charts/esquire-pacman/templates/secret.yaml
D	k8s-aws/charts/esquire-pacman/templates/service.yaml
D	k8s-aws/charts/esquire-pacman/values.yaml
D	k8s-aws/charts/esquire-topology/Chart.yaml
D	k8s-aws/charts/esquire-topology/esquire-topology.yml
D	k8s-aws/charts/esquire-topology/templates/configmap.yaml
D	k8s-aws/charts/esquire-topology/values.yaml
D	k8s-aws/charts/infra/activemq/Chart.yaml
D	k8s-aws/charts/infra/activemq/templates/service.yaml
D	k8s-aws/charts/infra/activemq/templates/statefulset.yaml
D	k8s-aws/charts/infra/activemq/values.yaml
D	k8s-aws/charts/infra/alloy/Chart.yaml
D	k8s-aws/charts/infra/alloy/templates/configmap.yaml
D	k8s-aws/charts/infra/alloy/templates/deployment.yaml
D	k8s-aws/charts/infra/alloy/templates/pvc.yaml
D	k8s-aws/charts/infra/alloy/templates/rbac.yaml
D	k8s-aws/charts/infra/alloy/values.yaml
D	k8s-aws/charts/infra/grafana/Chart.yaml
D	k8s-aws/charts/infra/grafana/dashboards/esquire-logging.json
D	k8s-aws/charts/infra/grafana/dashboards/esquire-services.json
D	k8s-aws/charts/infra/grafana/dashboards/esquire-topology.json
D	k8s-aws/charts/infra/grafana/icons/aukeep.svg
D	k8s-aws/charts/infra/grafana/icons/biztree.svg
D	k8s-aws/charts/infra/grafana/icons/enyman.svg
D	k8s-aws/charts/infra/grafana/icons/explorer.svg
D	k8s-aws/charts/infra/grafana/icons/gateway.svg
D	k8s-aws/charts/infra/grafana/icons/kcmaster.svg
D	k8s-aws/charts/infra/grafana/icons/keycloak.svg
D	k8s-aws/charts/infra/grafana/icons/keysmith.svg
D	k8s-aws/charts/infra/grafana/icons/kinesis.svg
D	k8s-aws/charts/infra/grafana/icons/pacman.svg
D	k8s-aws/charts/infra/grafana/icons/postgres.svg
D	k8s-aws/charts/infra/grafana/icons/sns.svg
D	k8s-aws/charts/infra/grafana/icons/sqs.svg
D	k8s-aws/charts/infra/grafana/templates/configmap-dashboards.yaml
D	k8s-aws/charts/infra/grafana/templates/configmap-datasource.yaml
D	k8s-aws/charts/infra/grafana/templates/configmap-icons.yaml
D	k8s-aws/charts/infra/grafana/templates/deployment.yaml
D	k8s-aws/charts/infra/grafana/templates/ingress.yaml
D	k8s-aws/charts/infra/grafana/templates/pvc.yaml
D	k8s-aws/charts/infra/grafana/templates/service.yaml
D	k8s-aws/charts/infra/grafana/values.yaml
D	k8s-aws/charts/infra/kafka/Chart.yaml
D	k8s-aws/charts/infra/kafka/templates/deployment.yaml
D	k8s-aws/charts/infra/kafka/templates/service.yaml
D	k8s-aws/charts/infra/kafka/values.yaml
D	k8s-aws/charts/infra/keycloak/Chart.yaml
D	k8s-aws/charts/infra/keycloak/templates/secret.yaml
D	k8s-aws/charts/infra/keycloak/templates/service.yaml
D	k8s-aws/charts/infra/keycloak/templates/statefulset.yaml
D	k8s-aws/charts/infra/keycloak/values.yaml
D	k8s-aws/charts/infra/loki/Chart.yaml
D	k8s-aws/charts/infra/loki/templates/configmap.yaml
D	k8s-aws/charts/infra/loki/templates/deployment.yaml
D	k8s-aws/charts/infra/loki/templates/pvc.yaml
D	k8s-aws/charts/infra/loki/templates/service.yaml
D	k8s-aws/charts/infra/loki/values.yaml
D	k8s-aws/charts/infra/otel-collector/Chart.yaml
D	k8s-aws/charts/infra/otel-collector/templates/configmap.yaml
D	k8s-aws/charts/infra/otel-collector/templates/deployment.yaml
D	k8s-aws/charts/infra/otel-collector/templates/service.yaml
D	k8s-aws/charts/infra/otel-collector/values.yaml
D	k8s-aws/charts/infra/postgres-exporter/Chart.yaml
D	k8s-aws/charts/infra/postgres-exporter/templates/deployment.yaml
D	k8s-aws/charts/infra/postgres-exporter/templates/service.yaml
D	k8s-aws/charts/infra/postgres-exporter/values.yaml
D	k8s-aws/charts/infra/postgres/Chart.yaml
D	k8s-aws/charts/infra/postgres/templates/secret.yaml
D	k8s-aws/charts/infra/postgres/templates/service.yaml
D	k8s-aws/charts/infra/postgres/templates/statefulset.yaml
D	k8s-aws/charts/infra/postgres/values.yaml
D	k8s-aws/charts/infra/prometheus/Chart.yaml
D	k8s-aws/charts/infra/prometheus/rules.yml
D	k8s-aws/charts/infra/prometheus/templates/configmap.yaml
D	k8s-aws/charts/infra/prometheus/templates/deployment.yaml
D	k8s-aws/charts/infra/prometheus/templates/pvc.yaml
D	k8s-aws/charts/infra/prometheus/templates/rbac.yaml
D	k8s-aws/charts/infra/prometheus/templates/service.yaml
D	k8s-aws/charts/infra/prometheus/values.yaml
D	k8s-aws/charts/infra/redis/Chart.yaml
D	k8s-aws/charts/infra/redis/templates/deployment.yaml
D	k8s-aws/charts/infra/redis/templates/service.yaml
D	k8s-aws/charts/infra/redis/values.yaml
D	k8s-aws/charts/infra/tempo/Chart.yaml
D	k8s-aws/charts/infra/tempo/templates/configmap.yaml
D	k8s-aws/charts/infra/tempo/templates/deployment.yaml
D	k8s-aws/charts/infra/tempo/templates/pvc.yaml
D	k8s-aws/charts/infra/tempo/templates/service.yaml
D	k8s-aws/charts/infra/tempo/values.yaml
D	k8s-aws/cluster-issuer.yaml
D	k8s-aws/cluster.yaml
D	k8s-aws/cognito/pre-token.py
D	k8s-aws/cognito/probe-ids.txt
D	k8s-aws/cognito/trust-policy.json
D	k8s-aws/cognito/user-pool.json
D	k8s-aws/coredns-mir0n-pro.md
D	k8s-aws/db-seed-job.yaml
D	k8s-aws/esquire-bus-policy.json
D	k8s-aws/esquire-cw-policy.json
D	k8s-aws/esquire-topology.yml
D	k8s-aws/ingress.yaml
D	k8s-aws/mq-probe/MqSendProbe.java
D	k8s-aws/msk-cluster.json
D	k8s-aws/msk-probe/MskTopicProbe.java
D	k8s-aws/show.them.all.bat
D	k8s-aws/storageclass-gp3.yaml
D	k8s-aws/values/activemq.yaml
D	k8s-aws/values/aukeep.yaml
D	k8s-aws/values/backend.yaml
D	k8s-aws/values/biztree.yaml
D	k8s-aws/values/cw-fluent-bit.yaml
D	k8s-aws/values/cw-otel.yaml
D	k8s-aws/values/enyman.yaml
D	k8s-aws/values/gateway.yaml
D	k8s-aws/values/grafana.yaml
D	k8s-aws/values/kcmaster.yaml
D	k8s-aws/values/keycloak.yaml
D	k8s-aws/values/keysmith.yaml
D	k8s-aws/values/pacman.yaml
D	k8s-aws/values/postgres-exporter.yaml
D	k8s-aws/values/postgres.yaml
M	k8s-compact/charts/esquire-aukeep/values.yaml
D	k8s-compact/charts/esquire-blinky-postern/Chart.yaml
D	k8s-compact/charts/esquire-blinky-postern/templates/configmap.yaml
D	k8s-compact/charts/esquire-blinky-postern/templates/deployment.yaml
D	k8s-compact/charts/esquire-blinky-postern/templates/ingress.yaml
D	k8s-compact/charts/esquire-blinky-postern/templates/service.yaml
D	k8s-compact/charts/esquire-blinky-postern/values.yaml
M	k8s-compact/charts/esquire-gateward/templates/configmap.yaml
M	k8s-compact/charts/esquire-gateward/values.yaml
M	k8s-compact/charts/esquire-mesnie/values.yaml
D	k8s-compact/charts/esquire-paacman/Chart.yaml
D	k8s-compact/charts/esquire-paacman/templates/configmap.yaml
D	k8s-compact/charts/esquire-paacman/templates/deployment.yaml
D	k8s-compact/charts/esquire-paacman/templates/secret.yaml
D	k8s-compact/charts/esquire-paacman/templates/service.yaml
D	k8s-compact/charts/esquire-paacman/values.yaml
D	k8s-compact/charts/esquire-pacman/Chart.yaml
D	k8s-compact/charts/esquire-pacman/templates/configmap.yaml
D	k8s-compact/charts/esquire-pacman/templates/deployment.yaml
D	k8s-compact/charts/esquire-pacman/templates/secret.yaml
D	k8s-compact/charts/esquire-pacman/templates/service.yaml
D	k8s-compact/charts/esquire-pacman/values.yaml
M	k8s-compact/charts/esquire-topology/esquire-topology.yml
M	k8s-compact/charts/infra/grafana/dashboards/esquire-logging.json
M	k8s-compact/charts/infra/grafana/dashboards/esquire-services.json
M	k8s-compact/charts/infra/grafana/dashboards/esquire-topology.json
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
D	k8s-compact/values/blinky-postern.yaml
M	k8s-compact/values/gateward.yaml
M	k8s-compact/values/mesnie.yaml
D	k8s-compact/values/paacman.yaml
D	k8s-compact/values/pacman.yaml
M	k8s-compact/values/postgres.yaml
D	k8s-oci-compact/cluster/ingress.yaml
D	k8s-oci-compact/esquire-topology.yml
D	k8s-oci-compact/ghcr-push.bat
D	k8s-oci-compact/grafana/esquire-logging.json
D	k8s-oci-compact/grafana/esquire-services.json
D	k8s-oci-compact/grafana/esquire-topology.json
D	k8s-oci-compact/oke-config-parity.bat
D	k8s-oci-compact/oke-down.bat
D	k8s-oci-compact/oke-grafana-forward.bat
D	k8s-oci-compact/oke-login.bat
D	k8s-oci-compact/oke-o11y-off.bat
D	k8s-oci-compact/oke-o11y-on.bat
D	k8s-oci-compact/oke-o11y-test.bat
D	k8s-oci-compact/oke-o11y-verify.bat
D	k8s-oci-compact/oke-pg-forward.bat
D	k8s-oci-compact/oke-rebuild.bat
D	k8s-oci-compact/oke-up.bat
D	k8s-oci-compact/values/activemq.yaml
D	k8s-oci-compact/values/backend.yaml
D	k8s-oci-compact/values/blinky-postern.yaml
D	k8s-oci-compact/values/gateward.yaml
D	k8s-oci-compact/values/keycloak.yaml
D	k8s-oci-compact/values/mesnie.yaml
D	k8s-oci-compact/values/paacman.yaml
D	k8s-oci-compact/values/pacman.yaml
D	k8s-oci-compact/values/postgres.yaml
D	k8s-oci-compact/values/redis.yaml
D	k8s-oci/README.md
D	k8s-oci/add-oke-security-rules.bat
D	k8s-oci/cluster/create-nodepool-placement.json
D	k8s-oci/cluster/create-nodepool-source.json
D	k8s-oci/cluster/ingress.yaml
D	k8s-oci/cluster/letsencrypt-prod.yaml
D	k8s-oci/cluster/node-labels.bat
D	k8s-oci/cluster/oke-egress-rules.json
D	k8s-oci/cluster/oke-ingress-rules.json
D	k8s-oci/cluster/pod-network-options.json
D	k8s-oci/cluster/service-lb-subnets.json
D	k8s-oci/create-basic-cluster.bat
D	k8s-oci/create-nodepool.bat
D	k8s-oci/esquire-topology.yml
D	k8s-oci/fix.bat
D	k8s-oci/ghcr-push.bat
D	k8s-oci/grafana/esquire-logging.json
D	k8s-oci/grafana/esquire-services.json
D	k8s-oci/grafana/esquire-topology.json
D	k8s-oci/oke-bootstrap.bat
D	k8s-oci/oke-config-parity.bat
D	k8s-oci/oke-down.bat
D	k8s-oci/oke-grafana-forward.bat
D	k8s-oci/oke-login.bat
D	k8s-oci/oke-o11y-off.bat
D	k8s-oci/oke-o11y-on.bat
D	k8s-oci/oke-o11y-test.bat
D	k8s-oci/oke-o11y-verify.bat
D	k8s-oci/oke-pg-forward.bat
D	k8s-oci/oke-rebuild.bat
D	k8s-oci/oke-up.bat
D	k8s-oci/policy-statements.json
D	k8s-oci/publish.bat
D	k8s-oci/show.them.all.bat
D	k8s-oci/values/activemq.yaml
D	k8s-oci/values/backend.yaml
D	k8s-oci/values/biztree.yaml
D	k8s-oci/values/blinky-postern.yaml
D	k8s-oci/values/enyman.yaml
D	k8s-oci/values/gateway.yaml
D	k8s-oci/values/kcmaster.yaml
D	k8s-oci/values/keycloak.yaml
D	k8s-oci/values/keysmith.yaml
D	k8s-oci/values/paacman.yaml
D	k8s-oci/values/pacman.yaml
D	k8s-oci/values/postgres.yaml
D	k8s-oci/values/redis.yaml
M	k8s/charts/esquire-aukeep/values.yaml
M	k8s/charts/esquire-biztree/values.yaml
D	k8s/charts/esquire-blinky-postern/Chart.yaml
D	k8s/charts/esquire-blinky-postern/templates/configmap.yaml
D	k8s/charts/esquire-blinky-postern/templates/deployment.yaml
D	k8s/charts/esquire-blinky-postern/templates/ingress.yaml
D	k8s/charts/esquire-blinky-postern/templates/service.yaml
D	k8s/charts/esquire-blinky-postern/values.yaml
M	k8s/charts/esquire-enyman/values.yaml
M	k8s/charts/esquire-gateway/templates/configmap.yaml
M	k8s/charts/esquire-gateway/values.yaml
M	k8s/charts/esquire-kcmaster/values.yaml
M	k8s/charts/esquire-keysmith/values.yaml
D	k8s/charts/esquire-paacman/Chart.yaml
D	k8s/charts/esquire-paacman/templates/configmap.yaml
D	k8s/charts/esquire-paacman/templates/deployment.yaml
D	k8s/charts/esquire-paacman/templates/secret.yaml
D	k8s/charts/esquire-paacman/templates/service.yaml
D	k8s/charts/esquire-paacman/values.yaml
D	k8s/charts/esquire-pacman/Chart.yaml
D	k8s/charts/esquire-pacman/templates/configmap.yaml
D	k8s/charts/esquire-pacman/templates/deployment.yaml
D	k8s/charts/esquire-pacman/templates/secret.yaml
D	k8s/charts/esquire-pacman/templates/service.yaml
D	k8s/charts/esquire-pacman/values.yaml
M	k8s/charts/esquire-topology/esquire-topology.yml
M	k8s/charts/infra/grafana/dashboards/esquire-logging.json
M	k8s/charts/infra/grafana/dashboards/esquire-services.json
M	k8s/charts/infra/grafana/dashboards/esquire-topology.json
M	k8s/charts/infra/prometheus/templates/configmap.yaml
M	k8s/k8s-down.bat
M	k8s/k8s-rebuild.bat
M	k8s/k8s-up.bat
M	k8s/o11y-full-on.bat
M	k8s/o11y-log-off.bat
M	k8s/o11y-log-on.bat
M	k8s/o11y-off.bat
M	k8s/o11y-on.bat
M	k8s/o11y-test.bat
M	k8s/o11y-verify.bat
M	k8s/values/activemq.yaml
M	k8s/values/aukeep.yaml
M	k8s/values/backend.yaml
M	k8s/values/biztree.yaml
D	k8s/values/blinky-postern.yaml
M	k8s/values/enyman.yaml
M	k8s/values/gateway.yaml
M	k8s/values/kcmaster.yaml
M	k8s/values/keycloak.yaml
M	k8s/values/keysmith.yaml
D	k8s/values/paacman.yaml
D	k8s/values/pacman.yaml
M	k8s/values/postgres.yaml
M	kcMaster/Dockerfile.lx
M	kcMaster/compose.yaml
M	kcMaster/src/main/resources/application.yml
M	keySmith/Dockerfile.lx
M	keySmith/compose.yaml
M	keySmith/src/main/resources/application.yml
M	mesnie/compose.yaml
M	mesnie/pom.xml
M	mesnie/src/main/resources/application.yml
D	paacMan/Dockerfile
D	paacMan/Dockerfile.lx
D	paacMan/Dockerfile.win
D	paacMan/compose.yaml
D	paacMan/docker-compose-build.bat
D	paacMan/pom.xml
D	paacMan/src/main/java/pro/mir0n/esquire/paacMan/PaacManApplication.java
D	paacMan/src/main/java/pro/mir0n/esquire/paacMan/changes.txt
D	paacMan/src/main/java/pro/mir0n/esquire/paacMan/messaging/BizRequestHandler.java
D	paacMan/src/main/resources/application.yml
D	paacMan/src/main/resources/logback-spring.xml
D	paacMan/src/test/java/pro/mir0n/esquire/paacMan/messaging/BizRequestHandlerTest.java
D	paacMan/src/test/resources/logback-test.xml
D	pacMan/Dockerfile
D	pacMan/Dockerfile.lx
D	pacMan/Dockerfile.win
D	pacMan/compose.yaml
D	pacMan/docker-compose-build.bat
D	pacMan/pom.xml
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/PacManApplication.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/AcctOperation.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/IAcctTransactionProcessor.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/dto/AcctTransactionSingle.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/jpa/EsqAcctTransactionJpa.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/jpa/EsqAcctTransactionRepository.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionProcessorSingle.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionProcessorTransfer.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionService.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/audit/AuditConfig.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/changes.txt
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/controller/PacManController.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/jpa/EsqAcctRepository.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/messaging/EntityBusAdapter.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/service/BizValidatorFactory.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/service/IPacManService.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/service/PacManCommands.java
D	pacMan/src/main/java/pro/mir0n/esquire/pacMan/service/impl/PacManService.java
D	pacMan/src/main/resources/META-INF/oracle-acct-transaction.xml
D	pacMan/src/main/resources/META-INF/oracle-acct.xml
D	pacMan/src/main/resources/META-INF/postgres-acct-transaction.xml
D	pacMan/src/main/resources/META-INF/postgres-acct.xml
D	pacMan/src/main/resources/application.yml
D	pacMan/src/main/resources/logback-spring.xml
D	pacMan/src/test/java/pro/mir0n/esquire/pacMan/MappingXmlWellFormedTest.java
D	pacMan/src/test/java/pro/mir0n/esquire/pacMan/acct/jpa/AcctTransactionSqlTest.java
D	pacMan/src/test/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionProcessorTransferTest.java
D	pacMan/src/test/java/pro/mir0n/esquire/pacMan/acct/service/AcctTransactionServiceTest.java
D	pacMan/src/test/java/pro/mir0n/esquire/pacMan/controller/PacManControllerTest.java
D	pacMan/src/test/java/pro/mir0n/esquire/pacMan/service/PacManServiceTest.java
D	pacMan/src/test/resources/logback-test.xml
M	pom.xml
M	postgres/Dockerfile
M	test/JaCoCo/framed.html
M	test/audit-smoke/README.md
M	test/audit-smoke/run.sh
D	test/aws/aws-spec.py
D	test/config-parity/config-parity.py
M	test/health-smoke/README.md
M	test/health-smoke/run.sh
M	test/o11y/fleet-compact-k8s.bat
M	test/o11y/fleet-compact.bat
D	test/o11y/fleet-supercompact-k8s.bat
M	test/o11y/o11y-aspects.py
M	test/o11y/o11y-drive.py
M	test/o11y/o11y-inventory.py
M	test/o11y/o11y-verify.py
 783 files changed, 12701 insertions(+), 98948 deletions(-)
```

---

*From `v2.0.5` till `HEAD`*
