<table style="width: 100%; table-layout: fixed;">
  <tr>
    <td style="width: 12%"><img src="../favicon.ico" alt="Esquire logo" align="right" valign="middle" width="64"></td>
    <td style="width: 88%;">
       <h1>Esquire Application Frameworks(tm) 2.0</h1>
    </td>
  </tr>
</table>

# Esquire domain customization: the biz logic layer

**Draft.** This page describes the biz logic layer and what a domain has to implement. The full walk from an empty
domain to a running one is not written yet. The list at the end says what is missing.

Esquire knows two things on its own: organizations and users. Everything else belongs to a domain. The domain that
ships is a demonstration called **pacMan**, and its entity is the account. This page uses it as the example.

## Contents

- [What the biz logic layer is](#what-the-biz-logic-layer-is)
- [A domain starts in the kinds file](#a-domain-starts-in-the-kinds-file)
- [A folder is for a kind](#a-folder-is-for-a-kind)
- [One class answers for the domain](#one-class-answers-for-the-domain)
- [Who asks the module, and for what](#who-asks-the-module-and-for-what)
- [How the module starts and stops](#how-the-module-starts-and-stops)
- [The queries a domain brings](#the-queries-a-domain-brings)
- [What lives outside the module](#what-lives-outside-the-module)
- [pacMan, piece by piece](#pacman-piece-by-piece)
- [What the layer does not do](#what-the-layer-does-not-do)
- [To be written](#to-be-written)

---

## What the biz logic layer is

The framework services create entities, show them in a tree, and keep an audit of every change. They do this for
organizations, for users, and for the domain's entities too. But they must not know what those entities are. If
enyMan knew about accounts, a project about contracts would have to change enyMan.

The biz logic layer is the line between the two. On one side, a framework service asks a question: "make me an
empty entity of kind 50". On the other side, one class of the domain answers it. The service never names the
domain in its code. It names the class in its configuration.

The layer is a small package in the common library, `pro.mir0n.esquire.backend.biz`:

| class | what it is |
|---|---|
| `IEsqBiz` | the interface a domain implements: the biz module |
| `IEsqBizNode` | one entity of the domain, as the tree loads it |
| `BizLogic` | holds the service's one module, starts it, and stops it |
| `BizLogicLifecycleRegistrar` | ties `BizLogic` to the start and the shutdown of the service |
| `EsqBizMock` | the module of a service with no domain: it owns nothing |

## A domain starts in the kinds file

The kinds file (`esq-object-kinds.xml`, in the common library) says which biz families exist, and which kinds are
in them. pacMan declares one family:

```xml
<bizFamilies>
  <family>acct</family>
</bizFamilies>
```

A kind joins the family with an element of the same name:

```xml
<kind>
  <id>50</id>
  <name>cacct</name>
  <title>Client Account</title>
  <acct>true</acct>
  <pathParentOnly>true</pathParentOnly>
  ...
</kind>
```

The names `org`, `usr`, and `biz` are reserved, and the load refuses them as a biz family. Families and kinds are
described in [EntityDictionary.md](EntityDictionary.md).

## A folder is for a kind

Every organization has folders in the tree. An account sits under its user, and it also has a shortcut in the
organization's folder "All accounts". The kinds file says which folder that is. A folder is a kind too, and its
`childKinds` name the shortcut kinds it lists:

```xml
<kind>
  <id>6</id>
  <title>All accounts</title>
  <desc>Accounts folder</desc>
  <childKinds>
    <kind>51</kind>
    <kind>53</kind>
    <kind>55</kind>
  </childKinds>
  ...
</kind>
```

The kind of a shortcut is the entity's kind plus one: 50 is a client account, 51 is the shortcut to it.

A folder does not belong to a family or to a module. A new kind can join a folder that exists, or get a folder of its
own. Both are a change in the kinds file, with no Java:

- **An existing folder:** add the shortcut kind to its `childKinds`.
- **A new folder:** add a kind with a number below 20 that no other kind has, and list the shortcut kind in it.
- **No folder:** list the shortcut kind nowhere. The entity is in the tree under its user only.

One entity has one shortcut. If two folders list the same shortcut kind, the folder with the lower number gets it.

## One class answers for the domain

A domain implements `IEsqBiz` in its own library. For pacMan the library is `pacMan.lib` and the class is `PacBiz`.
The library has its own repository, [esquire.pacman](https://github.com/mir0n-pro/esquire.pacman).
It needs a public constructor without parameters.

| method | what it answers | in `PacBiz` |
|---|---|---|
| `ownsFamily(family)` | does this module serve the family | true for `acct` |
| `createEntity(kind)` | an empty entity, the object that travels to the client | `EsqAcct` |
| `createEntityJpa(kind)` | an empty row object | `EsqAcctJpa` |
| `insert(entity, ...)` | writes the entity's own row | a row in `esq_account` |
| `children(parentId, rootPath)` | the entities right under a parent | the accounts of a user |
| `treeNodes()` | every entity of the domain, for the tree | all accounts |
| `auditKey(family)` | the audit statement for the family, or null | `account` |
| `queries()` | the folder of its query files | `biz` |
| `attach(em)`, `stop()` | takes and releases the database access | keeps the `EntityManager` |

Three rules go with it:

- **A kind that is not the module's gets null.** The service then answers "not found". It does not guess.
- **`insert` writes one row and nothing else.** The service makes the id, checks the parent, fills the defaults,
  writes the path row, and posts the audit event. All of it is in the service's transaction.
- **`children` has to respect `rootPath`.** It is the position of the caller in the tree, and the caller must not see
  anything outside of it. The framework passes the value. The domain's query has to use it, and the compiler does
  not check that.

The row object also implements `IEsqBizNode`, so the tree reads the id, the name, the parent, the path, and the
status from it without a copy.

## Who asks the module, and for what

| service | what it asks |
|---|---|
| enyMan, mesnie | create an entity, list the children of a user |
| bizTree, gateWard | every entity for the tree, the families it serves |
| pacMan, paacMan | the empty entity for a kind; these are the domain's own services |
| auKeep | the audit statement |

Three services have no module, because they have nothing to ask:

- **The gateway** needs to know only that a kind is in some biz family. The kinds file answers that. A request for such
  a kind goes to the service named in `esq.gateway.biz`.
- **keySmith and kcMaster** work with logins. They never touch a domain's entity.

## How the module starts and stops

The domain names the class, in its domain file `META-INF/domain/<service>.yml`, which the service imports:

```yaml
esquire:
  biz:
    module: pro.mir0n.esquire.pacMan.PacBiz
    queries: biz
```

The service's `main` adds the listener:

```java
app.addListeners(new BizLogicLifecycleRegistrar());
```

After that, the order is fixed:

1. The kinds file is loaded.
2. `BizLogic` creates the module and checks it against the kinds file.
3. The service starts, and the module gets the database access.
4. At shutdown the module stops after the running requests have finished.

The check in step 2 stops the service in three cases:

- a family is declared, and no module is named;
- the named module does not serve a declared family;
- the setting `queries` names another folder than the module does.

Without the first two checks, the entities of the domain would disappear from the tree, and no error would say why.
Without the third, the module would run with the queries of the mock.

A service can also run with no domain, with its organizations and users only. Name the mock:
`pro.mir0n.esquire.backend.biz.EsqBizMock`, with `queries: biz/mock`. The service starts, and the log has a warning.
This is for the Esquire services. The domain's own services, pacMan and paacMan, have nothing to do without the domain:
leave them out of such a setup. With the mock they start too, but they do not refuse an account command.

There is one gap. The web server opens a moment before the module gets its database access. A request for a domain
entity in that moment fails.

## The queries a domain brings

The Java of the module is checked by the compiler. Its queries are not. A service calls each one by a fixed name, with
fixed parameters, and reads fixed columns. This section is the full list.

The query files are in the domain's library, in `META-INF/biz`. There is one file for each service and each database:
`postgres-enyman.xml`, `oracle-enyman.xml`, `postgres-biztree.xml`, `oracle-biztree.xml`. mesnie loads the files of
enyMan, and gateWard loads the files of bizTree. The service picks the folder with the setting `esquire.biz.queries`, and
lists the file in `application.yml` under `mapping-resources`:

```yaml
- META-INF/${esquire.biz.queries}/postgres-enyman.xml
```

The same file declares the row class to JPA, with `<entity class="..."/>`. So the service does not scan the domain's
packages.

### How a domain takes the place of the mock queries

A native service is built with the mock: the setting `queries: biz/mock` in its `application.yml`, and the mock's files
in its own jar. A domain with its own tables replaces those files with its own. No native service is built again.

1. **Write the files in a folder of the domain's library.** pacMan uses `META-INF/biz`. The four file names stay as they
   are. The seven queries keep their names, parameters, and columns, and get the domain's SQL.
2. **Name the folder twice.** The module returns it from `queries()`. The domain file of each service sets it:

   ```yaml
   esquire:
     biz:
       module: pro.mir0n.esquire.pacMan.PacBiz
       queries: biz
   ```

   Each native service imports its own domain file when the library has one: bizTree reads `biztree.yml`, enyMan
   `enyman.yml`, mesnie `mesnie.yml`, and gateWard `gateward.yml`. The value there wins over `application.yml`.
3. **Add the library to the service's image.** The service's jar starts with the launcher that also loads the jars in
   its library folder, `/app/lib`. pacMan builds each native image this way: `pacMan.lib/Dockerfile.domain`, on the
   services2 image `esquire.<svc>-mock`, copies the library jar into that folder.

At start the service maps `META-INF/biz/postgres-enyman.xml` from the library, not the mock's file. If the module and the
setting name different folders, the service does not start. If the library is not in the folder, the service runs the
mock.

The price: nothing shows which file a service mapped. The log line `BIZ | started` names the module, and the folder
follows from it.

### Seven queries enyMan calls by name

enyMan runs these itself. They read organizations, users, and the domain's entities together, so the domain has to write
them whole. The names are fixed, and they say nothing of the domain. If one is missing, enyMan does not start. The error
gives the name of the method, for example `No property 'subtreeFromBiz' found`, and does not say that a query is missing.

| query | parameters | what it returns |
|---|---|---|
| `EsqOrgJpa.listMovedPaths` | `newPath` | after an organization has moved: every row whose path starts with `newPath` |
| `EsqUsrJpa.listMovedPaths` | `newPath` | after a user has moved: every row whose path is equal to `newPath` |
| `EsqUsrJpa.listAdminMovedPath` | `id` | after an administrator has moved: the one row with this id |
| `EsqOrgJpa.entityChangeNoFor` | `id` | one number: the change number of the entity, from whichever table has it |
| `EsqSubtreeRow.subtreeFromOrg` | `seedId`, `rootPath` | the organization and everything under it |
| `EsqSubtreeRow.subtreeFromUsr` | `seedId`, `rootPath` | the user and the entities under it |
| `EsqSubtreeRow.subtreeFromBiz` | `seedId`, `rootPath` | one entity of the domain |

The first three use the result mapping `EsqEntityPathRaw`, and the last three use `EsqSubtreeRowMapping`. Both mappings
are in enyMan's own files. A query has to return the columns under these names:

| mapping | columns |
|---|---|
| `EsqEntityPathRaw` | `ep_pk`, `ep_et_pk`, `ep_path`, `ep_change_no`, `entity_change_no` |
| `EsqSubtreeRowMapping` | `id`, `entity_id`, `kind`, `name`, `desc`, `parent_id`, `lvl`, `entity_path` |

Three rules go with them:

- **A moved list is parents first.** The tree places an entity under its parent, so the parent has to arrive before it.
- **A subtree is leaves first.** A caller deletes the rows in the order it gets them.
- **A subtree has to respect `rootPath`.** It is the same rule as for `children`, and nothing checks it.

### Three queries the module calls itself

The service does not know these names. They are constants in `PacBiz`, and another domain can choose its own. If one is
missing, the service starts, and the first call fails.

| query | file | parameters | the method behind it |
|---|---|---|---|
| `EsqAcctJpa.insertAcct` | `*-enyman.xml` | `id`, `kind`, `name`, `desc`, `ccy`, `status`, `negativeAllowed`, `parentId`, `uid`, `correlationId`, `requestId` | `insert` |
| `EsqAcctJpa.userChildren` | `*-enyman.xml` | `id`, `rootPath` | `children` |
| `EsqAcctJpa.findAllForTree` | `*-biztree.xml` | none | `treeNodes` |

### One audit statement

The audit does not go through JPA. Its statements are in `META-INF/audit/postgres.xml` and `META-INF/audit/oracle.xml`, and
the domain's library has files with the same names. The service reads all of them as one set. The key of the statement is
what `auditKey` returns: `account` for pacMan. If a key is in two files, the service that writes the audit does not start,
and the error names both files.

If the statement is missing, the service starts, and every audit write for that entity fails with
`no keep SQL for key 'account'`. The audit of the other entities is still written.

The statement gets the parameters `action`, `entityId`, `kind`, `subId`, `changeNo`, `crl`, `req`, `uid`, and `actionTs`.
It also gets the fields of the entity, under their own names.

### The mock has the same seven

A service with no domain still moves users and lists subtrees. So enyMan has the seven queries in `META-INF/biz/mock` too,
with organizations and users only. `subtreeFromBiz` returns nothing there. They are a good start for a new domain: copy
the file and add the domain's tables.

### What this costs

The domain's SQL knows Esquire's tables for organizations and users. If one of them changes, the domain's files have to
change as well. Only a test can tell.

## What lives outside the module

The module covers only what the framework services need. The domain's real work is in its own services. For pacMan
that is reading and saving an account, closing it, deleting it, and moving money. The framework has no interface for
this part.

A domain brings these pieces besides the module:

- its tables, with a log table for the audit, for each database;
- its kinds and its entity dictionaries;
- its service, which answers the read, save, and delete commands for its kinds;
- its permission flag in the roles, if it has commands of its own.

## pacMan, piece by piece

| piece | where |
|---|---|
| the module | `pacMan.lib`: `PacBiz` |
| the entity and the row | `pacMan.lib`: `EsqAcct`, `EsqAcctJpa` |
| the family name and the kind numbers | `pacMan.lib`: `PacKinds` |
| the audit the two services write themselves | `pacMan.lib`: `PacKeepDirector` |
| the permission for money commands | `pacMan.lib`: `PacPermissions` |
| the names of the operations | `pacMan.lib`: `PacManConstants` |
| the rules, the commands, the transactions | the services `pacMan` (HTTP) and `paacMan` (over the bus) |
| the queries for the Esquire services | `pacMan.lib`: `META-INF/biz`, and `META-INF/audit` for the audit |
| the tables | `esq_account`, `esq_account_log`, `esq_acct_transaction` |

The framework services do not depend on `pacMan.lib`. The library is added to their image, so their Java cannot use its
classes: the compiler never sees them.

## What the layer does not do

- **One module for each service.** A module can serve several families, but two modules cannot run side by side.
- **An audit that is not there gives no error.** If `auditKey` returns null, the family is not audited, and the start does
  not stop.
- **The library goes into the service's image.** A new domain means a new image of each service that carries the module,
  on the same native image. The service itself is not built again.

## To be written

- A new domain, step by step, with a small example that is not an account.
- The database part: the tables, the log table, and the seed.
- The entity dictionaries of a domain, and what the browser shows from them.
- The domain's own service: the commands it has to answer.
- The roles and the permission flag.
- How to test a module.
