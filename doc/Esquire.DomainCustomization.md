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
- [The queries stay with the services](#the-queries-stay-with-the-services)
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

The service names the class, in `application.yml`:

```yaml
esquire:
  biz:
    module: pro.mir0n.esquire.pacMan.PacBiz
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

The check in step 2 stops the service in two cases. A family is declared and no module is named. Or the named module
does not serve a declared family. Without the check, the entities of the domain would disappear from the tree, and
no error would say why.

A service can also run with no domain, with its organizations and users only. Name the mock:
`pro.mir0n.esquire.backend.biz.EsqBizMock`. The service starts, and the log has a warning.
This is for the Esquire services. The domain's own services, pacMan and paacMan, have nothing to do without the domain:
leave them out of such a setup. With the mock they start too, but they do not refuse an account command.

There is one gap. The web server opens a moment before the module gets its database access. A request for a domain
entity in that moment fails.

## The queries stay with the services

`PacBiz` has no SQL. It calls a query by name, for example `EsqAcctJpa.insertAcct`. The text is in a mapping file of the
service that runs it, one for each database: `META-INF/postgres-acct.xml` and `META-INF/oracle-acct.xml`.

| service | file | queries |
|---|---|---|
| enyMan | `*-acct.xml` | `insertAcct`, `userChildren` |
| bizTree | `*-acct.xml` | `findAllForTree` |
| pacMan | `*-acct.xml`, `*-acct-transaction.xml` | read, save, delete, and the transactions |
| auKeep | `META-INF/audit/*.xml`, in the `audit` library | the statement with the key `account` |

The same file declares the row class to JPA, with `<entity class="..."/>`. So the service does not scan the domain's
packages.

The cost is a second place that names the domain: each service lists its mapping files in `application.yml`, under
`mapping-resources`. If a query is missing there, the service starts, and the first call fails.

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
| the permission for money commands | `pacMan.lib`: `PacPermissions` |
| the names of the operations | `pacMan.lib`: `PacManConstants` |
| the rules, the commands, the transactions | the services `pacMan` (HTTP) and `paacMan` (over the bus) |
| the tables | `esq_account`, `esq_account_log`, `esq_acct_transaction` |

The framework services have `pacMan.lib` as a runtime dependency only. Their Java cannot use its classes, because the
compiler does not see them.

## What the layer does not do

- **One module for each service.** A module can serve several families, but two modules cannot run side by side.
- **An audit that is not there gives no error.** If `auditKey` returns null, the family is not audited, and the start does
  not stop.
- **The library is inside the service's jar.** A new domain means a new build of the services that carry the module.

## To be written

- A new domain, step by step, with a small example that is not an account.
- The database part: the tables, the log table, and the seed.
- The entity dictionaries of a domain, and what the browser shows from them.
- The domain's own service: the commands it has to answer.
- The roles and the permission flag.
- How to test a module.
