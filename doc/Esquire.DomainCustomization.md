<table style="width: 100%; table-layout: fixed;">
  <tr>
    <td style="width: 12%"><img src="../favicon.ico" alt="Esquire logo" align="right" valign="middle" width="64"></td>
    <td style="width: 88%;">
       <h1>Esquire Application Frameworks(tm) 2.0</h1>
    </td>
  </tr>
</table>

# Esquire domain customization

This page says how to put a domain on Esquire: the ideas first, then the steps, with one section for each.

Esquire knows two things on its own: organizations and users. Everything else belongs to a domain: the business part,
with its own entities, rules, and services. In the tree, the root "System" stands for the domain itself, and everything
else is under it. The domain that ships is a demonstration called **pacMan**, the Primitive Accounting Manager. Its
entity is the account. This page uses it as the example.

These are the services of Esquire. A domain adds its library to them, and its own services next to them:

| service | what it does |
|---|---|
| gateway | the entry for all requests: checks the token, and sends each request to its service |
| enyMan | the entity manager: creates all entities; saves, moves, and deletes organizations and users |
| bizTree | keeps the tree in memory, and answers what is in it |
| keySmith | the login and the roles of a user |
| kcMaster | keeps Keycloak in step with the users |
| auKeep | writes the audit into the log tables |
| the explorer | the administrative tool in the browser |

The page describes the classic setup, where each service is a program of its own. For the compact one, see
[the configuration reference](services.configuring.md#the-compact-shape-reads-the-same-configuration).

## Contents

- [The fundamentals](#the-fundamentals)
- [The native structure is not a dogma](#the-native-structure-is-not-a-dogma)
- [The steps](#the-steps)
- [Step 1. Design the entity structure](#step-1-design-the-entity-structure)
- [Step 2. Define the actions](#step-2-define-the-actions)
- [Step 3. Define the roles](#step-3-define-the-roles)
- [Step 4. Create the tables](#step-4-create-the-tables)
- [Step 5. Describe the kinds](#step-5-describe-the-kinds)
- [Step 6. Fill the permission tables](#step-6-fill-the-permission-tables)
- [Step 7. Describe the fields](#step-7-describe-the-fields)
- [Step 8. Write the biz module](#step-8-write-the-biz-module)
- [Step 9. Write the domain queries](#step-9-write-the-domain-queries)
- [Step 10. Replace the native queries](#step-10-replace-the-native-queries)
- [Step 11. Connect the domain service](#step-11-connect-the-domain-service)
- [Step 12. Add the observability](#step-12-add-the-observability)
- [Step 13. Customize the administrative tool](#step-13-customize-the-administrative-tool)
- [Step 14. Build and deploy](#step-14-build-and-deploy)
- [Step 15. Test](#step-15-test)
- [pacMan, piece by piece](#pacman-piece-by-piece)
- [Limitations](#limitations)

---

## The fundamentals

Esquire is built to say who may see an entity, and who may do what with it. A few rules carry that. They hold for the
native entities and for every domain's entities.

The picture shows a small tree of pacMan, with the kinds, the paths, and a shortcut:

![A small tree: System, an office, the tree folders All clients and All accounts, a client with an account under it, and the shortcut to that account](img/domain-tree.svg)

### One entity ID across the whole system

An entity's ID is unique across all entities, not only inside its table. An organization, a user, and a domain's entity
never share a number. So the ID alone is enough to find the entity's place in the tree, and nobody has to know the
table first.

enyMan asks for an ID in one place, for every new entity. It asks the biz module first, so a domain can have its own
rule: see [A domain can make the IDs](#a-domain-can-make-the-ids).

### Everything that can be listed has a kind

A **kind** is an integer code. It says what a thing is, and the services and the browser look everything else up by it:
the title, the icon, the commands, the fields.

The numbers come in groups:

| kinds | group | an entity |
|---|---|---|
| 0, 20 | the system root and the organizations | yes |
| 2 to 10 | the tree folders; 6 is pacMan's | no |
| 30 to 37 | the users and their shortcuts | yes |
| 50 to 55 | the accounts of pacMan and their shortcuts | yes |
| 970, 972 | the custom parameters of a user and of an organization | no |
| 980 to 986 | the groups of roles and permissions: admin, tools, applications, reports | no |
| 988 to 996 | the subentities: addresses and contacts | no |
| 998 | the access profile | no |
| 1000 to 1004 | the actions of pacMan: deposit, withdrawal, transfer | no |

The numbers between the groups are free. A domain takes its kinds from there. Three limits:

- A folder has a number below 20.
- A domain's entity has a higher number than its parent. After a move, the entities are listed by the number of the kind,
  and the parent has to come first.
- A domain's entity does not get 100 or 110. A permission has the number of its kind, and these two are the permissions of
  `TREE` and `BLINKY`.

### The first bit of a kind says if it is a shortcut

The first (lowest) bit of a kind number is a flag: 1 means a shortcut, 0 means the actual kind.

| kind | in bits | first bit | what it is |
|---|---|---|---|
| 34 | `100010` | 0 | Client, the actual kind |
| 35 | `100011` | 1 | the shortcut to a client |

Therefore all actual kinds have even numbers, and the shortcut to an entity is always the next odd number. To get from a
shortcut to its entity, clear the first bit: the browser does exactly that.

The entity is stored once and has one home in the tree. A shortcut shows it in a second place and holds no data of its
own.

So a domain gives its kinds even numbers, and uses an odd number only for a shortcut. Keep the odd number free, also
when the entity has no shortcut yet.

### A family says where an entity is stored

Kinds that share a table are a **family**. The clients and the administrators are different kinds, and both are in the
family `usr`. The native families are `org` and `usr`. A domain declares its own, as pacMan declares `acct`. A kind is
in one family at most.

A kind in a family is an entity. It has an ID, a row in the table of its family, and a place in the tree.

### A subentity belongs to its entity

A subentity is a part of an entity that has its own fields: a contact person or an address of a user. It has a kind and
a dictionary, so the browser can draw it. It has no place in the tree, and nobody gets access to it apart from its
entity. It is reached with the ID of the entity and its own kind.

### Some kinds are only reference points

The folders, the groups of roles, the parameters, and the actions are not entities. They have a kind so that other
things can refer to them. A folder is a node to open in the tree. The kind of an action leads to the dictionary of its
dialog. None of them has an entity ID.

The full list of the codes is in [EntityDictionary.md](EntityDictionary.md#appendix----the-kind-enumeration).

### The path decides what a user sees, the roles what the user may do

Two things decide what a user can do. The **path** decides what the user sees: only the entities under the user's own
place in the tree. The **roles** decide what the user may do there. Esquire has three types of role in use:

| type | kind | what it gives | example |
|---|---|---|---|
| application | 984 | the use of an application | `BLINKY`: the socket application of pacMan |
| tool | 982 | the use of a tool inside an application: a permission to do something without an admin role | `TREE`: to read the tree |
| admin | 980 | the commands, for each kind of entity | `MANAGER`: create, update, and delete a client |

The explorer is the default application, so it needs no application role. Esquire has one role of its own: `TREE`. All
the other roles belong to the domain, and the seed has the ones of pacMan.

**Administrators and users.** The path makes two groups of the people in an organization:

| who | the path | what they see |
|---|---|---|
| an administrator | the path of the organization | everything in that organization, and in the organizations under it |
| a user, like a client or a merchant | a path of their own, under the organization | only what belongs to them |

So an administrator of an office sees all its clients and their accounts, and a client sees only the client's own
accounts. The kinds file says which group a kind is in: `pathParentOnly` is true for the administrators.

**The mask.** An admin role has a list of Y and N flags for each kind. The first four are Esquire's: create, update,
delete, and auth. Auth is the right to change the login and the roles of a user. A domain adds its own flags after them.
Each kind has a mask of its own, but give one command the same position in all of them: the explorer knows one position
for a command. One flag can cover several actions: accounting has one for all three. Only admin roles have such a mask.
A user has one admin role at most.

**Where Esquire checks the roles:**

- **`TREE`: once, at the gateway.** Esquire's gateway checks it for every `/esq*` request, except the list of kinds
  (`/esq-kinds`), which is open. enyMan and keySmith do not check it again.
- **The admin role: in the service that runs the command.** The service reads the flag of the command for that kind.

**Where a domain checks them.** Esquire has one tool role, so one check at the gateway is enough. For an application of
the domain, a stricter way is better:

- **The application role: at the access point,** the gateway of the application. Without the role, no request gets in.
- **The tool role: in the domain service,** as a permission, at the place where the work is done.
- **The admin role: in the domain service,** the same as in Esquire.

![A request of a user: the gateway checks the application role, the domain service checks the admin role, the tool role, and the path, and each failed check has its own answer](img/domain-access.svg)

Other combinations are possible. For example, a tool role can tell the gateway how to treat the request of the user.

**Details:** [families](EntityDictionary.md#families-what-puts-an-entity-on-the-tree),
[how an entity and a subentity are identified](EntityDictionary.md#how-a-subentity-is-identified),
[the path](Esquire.Auth.md#4-dimension-1--hierarchical-visibility-ep_path),
[the roles](Esquire.Auth.md#5-dimension-2--positional-authority-roles).

## The native structure is not a dogma

Esquire comes with an entity structure of its own: organizations inside organizations, and users of four kinds inside
them. It is a proposal. It fits many systems, and it lets Esquire run before a domain exists. A domain can have other
levels, other kinds of users, and other names.

### What has to stay

Esquire defines access and permissions. What it needs for that has to stay. The names of the tables are not important.
What they hold is:

| what stays | native tables | why |
|---|---|---|
| the organization | `esq_org` | the tree starts there: the table has at least two rows, the system root and one tenant |
| the user | `esq_user`, `esq_auth` | access is given to somebody: the login leads to the user |
| the path | `esq_entity_path` | the place in the tree: it decides what a user sees |
| the permissions | `esq_role`, `esq_permission`, `esq_permission_type`, `esq_role_prm`, `esq_role_et`, `esq_usr_role`, `esq_entity_type` | the roles decide what a user may do, for each kind |

The table of the organizations needs at least two rows:

- **The system root.** It stands for the domain itself. It is the row of kind 0, and the seed creates it with the ID 1
  and the path `1.`. It is the one organization that has no parent, and every other path starts with it. The only users
  right under it are the system administrators, and they see all tenants.
- **A tenant.** It is an organization right under System, of kind 20. There can be many of them, and each one has its
  own part of the tree: its users see nothing of the other tenants. The seed has two: "Company" and "Test House". The
  users of a tenant and the domain's entities need it, because only an organization has the folders for them.

A domain with no use for organizations keeps System and one tenant.

The table `esq_entity_type` is in the list because the permissions refer to the kinds. Every kind that has a permission
needs a row there.

### What is better to keep

A user has a contact person, and the person can have a postal and a business address (`esq_person`, `esq_address`).
Esquire expects this structure. enyMan creates and saves these subentities together with the user, and it does that in
Java, not only in its queries. A domain can change the structure, but then the code of enyMan has to change too. It is
better to keep it.

For more fields on a user or an organization, use the custom parameters. They are rows in `esq_parameter`, and they need
no code.

### The structure has to be a tree

Whatever the entities are, together they have to form one tree. In the database that means a foreign key from the child
to its parent:

| child | foreign key | parent |
|---|---|---|
| organization | `org_org_pk` | organization |
| user | `usr_org_pk` | organization |
| account (pacMan) | `acc_usr_pk` | user |

Three rules follow:

- **Every entity has one parent.** Only the root has none.
- **Every entity has a row in `esq_entity_path`, with the same ID.** The path is made from the parents. A user sees the
  entities whose path starts with the user's own path.
- **A second relation is not a second parent.** If an entity has to appear in another place, that is a shortcut.
  Esquire supports it in one place: a folder of the user's organization.

The cost: a structure where an entity has two equal parents does not fit. One of them has to be chosen as the home,
because the home decides who sees the entity.

### What it costs to leave the native structure

- **Other levels or other users** are new kinds in the families `org` and `usr`. They use the native tables. The change
  is in the kinds file, the dictionaries, and the permissions. For a new kind of user, decide first if it is
  an administrator or a user: see
  [administrators and users](#the-path-decides-what-a-user-sees-the-roles-what-the-user-may-do). It also needs a tree folder that
  lists it, one that exists or a new one: see [the tree folders](#the-tree-folders).
- **Other entities** are a family of the domain, with tables of its own. This is what pacMan does, and the rest of this
  page describes it. The native services are not built again.
- **Other tables for the organizations or the users** mean other queries. The Java of the native services names no
  table. The names are in the query files, so a domain replaces those files with its own: see
  [step 10](#step-10-replace-the-native-queries).

**Details:** [the diagram of all tables](DatabaseDictionary.md#entity-relationship-diagram),
[the entity tables](DatabaseDictionary.md#2-entity-structure),
[the role tables](DatabaseDictionary.md#6-roles-and-permissions).

## The steps

Steps 1 to 3 are decisions, on paper. Steps 4 to 15 are the work.

![The 15 steps in four groups: decide, describe, write, run](img/domain-steps.svg)

| step | what goes in |
|---|---|
| [1. Design the entity structure](#step-1-design-the-entity-structure) | the entities, their kinds and families, the parent of each, the tree folders |
| [2. Define the actions](#step-2-define-the-actions) | what a user can do besides create, update, delete, and move |
| [3. Define the roles](#step-3-define-the-roles) | the admin roles with their masks, and the application and tool roles if there are any |
| [4. Create the tables](#step-4-create-the-tables) | the entity table, the log table, the foreign keys |
| [5. Describe the kinds](#step-5-describe-the-kinds) | the kinds file |
| [6. Fill the permission tables](#step-6-fill-the-permission-tables) | the kinds of step 5, the permissions, and the roles of step 3 |
| [7. Describe the fields](#step-7-describe-the-fields) | the dictionaries of the entities and of the actions |
| [8. Write the biz module](#step-8-write-the-biz-module) | the one class that answers for the domain, and the rule for the IDs |
| [9. Write the domain queries](#step-9-write-the-domain-queries) | the queries of the domain's tables, and the audit statement |
| [10. Replace the native queries](#step-10-replace-the-native-queries) | only if the domain has its own tables in place of Esquire's |
| [11. Connect the domain service](#step-11-connect-the-domain-service) | your business code, with the Esquire primitives added: the caller, the checks, the audit, the event for the tree |
| [12. Add the observability](#step-12-add-the-observability) | the meters, the logs, the traces, and the boards of the domain |
| [13. Customize the administrative tool](#step-13-customize-the-administrative-tool) | the dialogs of the actions, if there are any |
| [14. Build and deploy](#step-14-build-and-deploy) | the images, the settings of each service, and the first check |
| [15. Test](#step-15-test) | the domain, and what it has to refuse |

### The library of the domain

From step 5 on, the files of the domain go into one jar, the library of the domain. pacMan's is `pacMan.lib`, and it is
built on `esquire-common`, the common library of Esquire:

```
pacMan.lib/src/main/
  java/.../pacMan/PacBiz.java                     the module
  java/.../pacMan/dto/entity/EsqAcct.java         the entity
  java/.../pacMan/jpa/entity/EsqAcctJpa.java      the row
  resources/META-INF/domain/                      the kinds, the dictionaries, one yml for each service
  resources/META-INF/biz/                         the queries
  resources/META-INF/audit/                       the audit statement
```

`esquire-common` is on GitHub Packages, in the repository `esquire.services`. GitHub asks for a token there: see
[the installation of pacMan](https://github.com/mir0n-pro/esquire.pacman#installation). Create the library before step 5.
Step 14 adds it to the images of the Esquire services.

## Step 1. Design the entity structure

Write down the entities, the family they are in, and the parent of each. The rules are in
[the fundamentals](#the-fundamentals). pacMan has one family, `acct`, and three kinds:

| kind | shortcut | entity | parent |
|---|---|---|---|
| 50 | 51 | Client Account | 34, a client |
| 52 | 53 | Merchant Account | 36, a merchant |
| 54 | 55 | Paper Client Account | 34, a client |

**The parent is a user with a path of their own,** like a client or a merchant. An account belongs to one of them, and it
is in the tree under that user. The parent cannot be an administrator, an organization, or another entity of the domain,
and the entity moves only together with its user. See [Limitations](#limitations).

**Decide if the entity has a shortcut.** With a shortcut, it is also in a tree folder of the organization. The shortcuts
to the accounts are in the folder "All accounts", kind 6. The shortcut is optional.

Know two more things about a domain's entity:

- **The path.** It has no path of its own: it gets the path of its parent. Who sees the parent sees the entity too.
- **The name.** enyMan makes it at creation: the first letter of the kind's name and the ID. A name in the request is
  replaced.

**Details:** [the kinds](EntityDictionary.md#appendix----the-kind-enumeration),
[the path of each entity](Esquire.Auth.md#41-what-ep_path-holds-per-entity-type),
[the nodes of the tree](Esquire.BizTree.md#the-tree-table).

## Step 2. Define the actions

Esquire has the commands create, update, delete, and move. Move is only for organizations and users, see
[step 1](#step-1-design-the-entity-structure). If the domain has nothing else, go to the next step.

Everything else is an action of the domain. pacMan has accounting, with three actions: deposit, withdrawal, and
transfer. An action has a part in several places, and they have to agree:

| place | what accounting has there | step |
|---|---|---|
| the permission mask | the fifth flag, after the four of Esquire | 3, 6 |
| the kinds file | the command `acct` on the kinds 50 to 55 | 5 |
| the dictionaries | one kind for each dialog: 1000 deposit, 1002 withdrawal, 1004 transfer | 7 |
| the domain service | the request `/esq-acct`, which checks the flag | 11 |
| the administrative tool | the menu and the dialogs | 13 |

If one part is missing, no error says so. For example, the browser offers a command, and the server refuses it. So make
this table for each action before the work starts.

**Details:** [the commands of a kind](EntityDictionary.md#available-commands).

## Step 3. Define the roles

Keep the role `TREE`, and give it to every user who works with the explorer. Then define the roles of the domain:

- **The admin roles.** For each role, write the flags for each kind. This is the line of the role MANAGER of pacMan for a
  client account: `Y,Y,Y,N,Y,`. It says create, update, delete, no auth, and accounting.
- **The application roles.** Only if the domain has an application of its own, besides the explorer. pacMan has `BLINKY`.
- **The tool roles.** Only if a user has to do something in an application without an admin role. For each one, decide
  also where it is checked: in the domain service, or at the gateway, if it changes how the gateway treats the request.

A flag is found by its position. A domain never moves a flag that is in use, because the roles in the database would
then allow something else.

**Details:** [the types of role](Esquire.Auth.md#52-role-types--expandable-with-the-domain),
[one administrative role per user](Esquire.Auth.md#52a-one-administrative-role-per-user).

## Step 4. Create the tables

One table holds a family. For pacMan it is `esq_account`. It needs these columns, whatever else the entity has:

| column | in `esq_account` | note |
|---|---|---|
| the ID | `acc_pk` | primary key, and a foreign key to `esq_entity_path` |
| the kind | `acc_et_pk` | |
| the name | `acc_id` | enyMan makes it |
| the description | `acc_desc` | the tree shows it |
| the status | `acc_status` | the tree shows it |
| the parent | `acc_usr_pk` | a foreign key to `esq_user` |
| the change number | `acc_change_no` | starts at 1, one more on each write |
| who changed it, and in which request | `acc_uid`, `acc_crl_id`, `acc_req_id` | |

In Postgres, with only these columns and one of the domain's own:

```sql
CREATE TABLE esq_account (
  acc_pk         BIGINT        NOT NULL PRIMARY KEY REFERENCES esq_entity_path (ep_pk),
  acc_et_pk      INT           NOT NULL,
  acc_usr_pk     BIGINT        NOT NULL REFERENCES esq_user (usr_pk),
  acc_id         VARCHAR(50)   UNIQUE,                 -- the name that enyMan makes
  acc_desc       VARCHAR(1024),
  acc_status     VARCHAR(1)    NOT NULL DEFAULT 'O',
  acc_balance    NUMERIC(16,3) NOT NULL DEFAULT 0,     -- the domain's own
  acc_change_no  BIGINT        NOT NULL DEFAULT 1,
  acc_uid        VARCHAR(16),
  acc_crl_id     VARCHAR(64),
  acc_req_id     VARCHAR(64)
);
CREATE INDEX esq_account_usr_i ON esq_account (acc_usr_pk);
```

A field with a fixed list of values, like the status, gets a CHECK constraint. `esq_account` has one:
`CHECK (ACC_STATUS IN ('O','L','C'))`.

The audit needs a log table with the same columns, and with the action and its time: `esq_account_log`. The fields of the
entity, the parent and the status too, have to allow NULL there: the audit of a delete has the ID, the kind, and the
change number, but not the fields.

A table that holds no entity needs none of this. pacMan has `esq_acct_transaction`: a transaction is a record, so it has
no place in the tree.

The seed scripts are a part of this step too. For each database, Postgres and Oracle, there are four folders:

- **`create`** makes the tables, the keys, and the indexes.
- **`create.log`** makes the log tables of the audit.
- **`triggers`** is for an audit that the database writes itself. It is one of the ways, see
  [step 11](#step-11-connect-the-domain-service).
- **`fill`** puts in the first data: the kinds, the permissions, the roles, and the first organizations and users.
  [Step 6](#step-6-fill-the-permission-tables) says what a domain needs in the permission tables. A new kind of user
  needs its lines in `fill/esq_role.sql` too: which roles it can have, `TREE` among them, and its flags in the masks.

The example is [esquire.db.seed](https://github.com/mir0n-pro/esquire.db.seed/tree/develop2). It has Esquire and pacMan
together. For another domain, take out what is pacMan's, and put your own in its place:

| what | where it is |
|---|---|
| the tables `esq_account`, `esq_acct_transaction`, and `esq_activity_type` | `create` |
| the log table `esq_account_log`, and its trigger | `create.log`, `triggers/esq_account_briud.sql` |
| the kinds 6 and 50 to 55, and the permissions 50, 52, and 54 | `fill/esq_entity_type.sql`, `fill/esq_permission.sql` |
| the lines for these permissions in the masks, and the role `BLINKY` with its permission 110 | `fill/esq_role.sql`, `fill/esq_permission.sql` |
| the types of a transaction, like deposit and transfer | `fill/esq_activity_type.sql`, and its line in `fill/all.sql` |
| three accounts of the demonstration users, and the users who have the role `BLINKY` | `fill/initial-entities.sql` |
| the lines that name these tables | `fill/delete.sql`, `create.log/delete.sql`, `create.log/recommended.pfi`, `triggers/all.sql`, and the optional `dedup/all.sql` |

The scripts run once, on an empty database. In docker and Kubernetes they are inside the Postgres image, so build that
image from your own seed, and start with an empty volume.

A user in the seed needs a login with the same name in Keycloak too. Create it by hand, or put it in the realm import,
as Esquire does for the demonstration users. For a user made later in the explorer, Esquire does it itself, when an
administrator allows the user to connect.

**Details:** [the tables of pacMan](DatabaseDictionary.md#9-domain-tables),
[the change number](DatabaseDictionary.md#the-change-number), [the log tables](DatabaseDictionary.md#8-audit-logs).

## Step 5. Describe the kinds

Copy the native file `esq-object-kinds.xml` from the common library to `META-INF/domain` in the domain's library, and
add the domain to it. The domain's file replaces the native one completely. The price: when a new Esquire version
changes the native file, the same change has to be made in the copy.

### The family and the kinds

The kinds file says which biz families exist, and which kinds are in them. pacMan declares one family:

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

Three more elements need care:

- **`pathParentOnly`** has to be true for a kind in a family of the domain: enyMan gives the domain's entity the path of
  its parent. For a new kind of user it is a choice: true for an administrator, who sees the whole organization, and
  false for a user who sees only what belongs to them. See
  [administrators and users](#the-path-decides-what-a-user-sees-the-roles-what-the-user-may-do).
- **`childKinds`** is also the "New" menu of the explorer: what a kind lists is what the explorer offers to create there.
  pacMan adds 50 and 54 to a client, and 52 to a merchant. Without that, the explorer offers no new account.
- **`commands`.** The menu of the entity: `delete` from Esquire, and `acct` for the accounting of pacMan.

### The tree folders

Every organization under System has folders in the tree. An account sits under its user, and it also has a shortcut in
the organization's folder "All accounts". The kinds file says which folder that is. A tree folder is a kind too, and its
`childKinds` name the kinds it lists, here the shortcuts:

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
own. Both are a change in the kinds file, with no Java. This is the same for the kinds of users: "All clients" is a
folder that lists kind 34. The tree takes the name and the description of a folder from its `title` and `desc`.

- **An existing folder:** add the kind to its `childKinds`.
- **A new folder:** add a kind with a number below 20 that no other kind has, and list the kind in it.
- **No folder:** list the shortcut kind in no folder. The entity is in the tree under its user only. Its actual kind stays
  in the `childKinds` of the user, because "New" needs it there.

Which kind to list depends on what the folder shows:

| the folder shows | it lists | example |
|---|---|---|
| the shortcuts to a domain's entity | the shortcut kind | 51 |
| the users | the actual kind | 34 |

Two folders are fixed: 2, for the system administrators under System, and 4, for the administrators. A user of a kind that
no folder lists goes to folder 4.

A folder with shortcuts is not the place to create an entity. The explorer has "New" there too, because the folder lists
kinds, but the parent would be the organization, and an account needs a user. Create it under its user.

One entity has one shortcut. If two folders list the same shortcut kind, the folder with the lower number gets it.

**Details:** [what a kind definition has](EntityDictionary.md#what-a-kind-definition-carries),
[the tree flags](EntityDictionary.md#tree-flags).

## Step 6. Fill the permission tables

Put the kinds of step 5 and the roles of step 3 in the database:

| table | what goes in | pacMan, for the client account |
|---|---|---|
| `esq_entity_type` | every kind of the domain, the shortcuts and the tree folders too | 50 and 51, and folder 6 |
| `esq_permission` | one permission for each entity kind, of type 980 | permission 50 for kind 50 |
| `esq_role` | the roles | `MANAGER` |
| `esq_role_et` | which kinds of user can have the role | 32, an administrator |
| `esq_role_prm` | the mask: the role, the permission, the flags | `Y,Y,Y,N,Y,` |

The kinds of the actions do not go here, and not into the kinds file. They are only in the dictionaries, see
[step 7](#step-7-describe-the-fields).

Give the permission the same number as the kind. The services look the mask up by the kind. A role that has no row for a
kind can do nothing with it.

An application role and a tool role have one permission each, with the single flag `Y,`: `BLINKY` has the permission
110.

**Details:** [the tables of kinds and permissions](DatabaseDictionary.md#1-reference-data),
[the role tables](DatabaseDictionary.md#6-roles-and-permissions).

## Step 7. Describe the fields

Copy the native file `esq-entity-dictionaries.xml` to `META-INF/domain` too, and add one dictionary for each entity
kind. pacMan adds 50, 52, and 54. A shortcut needs none. This file also replaces the native one completely.

A dictionary says for each field what it is called, on which tab it is, which values are allowed, and who can change it.
The browser builds the dialog from it, and the server checks the values with the same rules. So a new field needs no
change in the browser.

An action with a dialog has a dictionary of its own. It describes the input: for a deposit (1000) that is the amount,
the payment method, the reference, and the memo.

**Details:** [what a field can say](EntityDictionary.md#what-a-field-can-say),
[default values](EntityDictionary.md#defaults----filling-a-value-that-was-not-given),
[what the browser does with it](EntityDictionary.md#what-the-browser-does-with-it).

## Step 8. Write the biz module

### What the biz logic layer is

The framework services create entities, show them in a tree, and keep an audit of every change. They do this for
organizations, for users, and for the domain's entities too. But they must not know what those entities are. If enyMan
knew about accounts, a project about contracts would have to change enyMan.

The biz logic layer is the line between the two. On one side, a framework service asks a question: "make me an
empty entity of kind 50". On the other side, one class of the domain answers it. The service never names the
domain in its code. It names the class in its configuration.

![The Esquire services ask through IEsqBiz, and PacBiz answers; without a domain EsqBizMock answers](img/domain-biz-layer.svg)

The layer is a small package in the common library, `pro.mir0n.esquire.backend.biz`:

| class | what it is |
|---|---|
| `IEsqBiz` | the interface a domain implements: the biz module |
| `IEsqBizNode` | one domain's entity, as the tree loads it |
| `BizLogic` | holds the service's one module, starts it, and stops it |
| `BizLogicLifecycleRegistrar` | connects `BizLogic` to the start and the shutdown of the service |
| `EsqBizMock` | the module of a service with no domain: it owns nothing |

### One class answers for the domain

A domain implements `IEsqBiz` in its own library. For pacMan the library is `pacMan.lib` and the class is `PacBiz`.
The class needs a public constructor without parameters. The library has its own repository,
[esquire.pacman](https://github.com/mir0n-pro/esquire.pacman).

| method | what it answers | in `PacBiz` |
|---|---|---|
| `ownsFamily(family)` | does this module serve the family | true for `acct` |
| `newEntityId()` | the ID of a new entity, of any kind, or null | null: enyMan makes it |
| `createEntity(kind)` | an empty entity, the object that is sent to the client | `EsqAcct` |
| `createEntityJpa(kind)` | an empty row object, with its kind set | `EsqAcctJpa` |
| `insert(entity, ...)` | writes the entity's own row | a row in `esq_account` |
| `children(parentId, rootPath)` | the domain's entities of a user | the accounts of a user |
| `treeNodes()` | all the domain's entities, for the tree | all accounts |
| `auditKey(family)` | the audit statement for the family, or null | `account` |
| `queries()` | the folder of its query files | `biz` |
| `attach(em)`, `stop()` | takes and releases the database access | keeps the `EntityManager` |

Four rules go with it:

- **A kind that is not the module's gets null.** The service then answers "not found".
- **`insert` writes one row and nothing else.** enyMan gets the ID, checks the parent, fills the defaults, writes the
  path row, and posts the audit event. All of it is in the service's transaction.
- **`insert` is the only place for a rule of the domain at creation,** for example "one account for each currency". It is a
  check before the row is written: if it fails, `insert` throws an exception, and nothing is created. enyMan itself checks
  only the fields against the dictionary.
- **`children` has to respect `rootPath`.** It is the position of the caller in the tree, and the caller must not see
  anything outside of it. The framework passes the value. The domain's query has to use it, and the compiler does not
  check that.

The row object also has the method `fillMap()`: it gives the fields to the audit. The common class gives only the name,
the description, and the parent, so the domain adds its own fields there, as `EsqAcctJpa` does.

The row object also implements `IEsqBizNode`. The tree reads everything it needs from it, without a copy: the ID, the
kind, the name, the description, the parent, the path, the status, and the two change numbers.

### Who asks the module, and for what

| service | what it asks |
|---|---|
| enyMan | the ID of every new entity, create an entity, list the children of a user |
| bizTree | every entity for the tree, the families it serves |
| pacMan, paacMan | the empty entity for a kind; these are the domain's own services |
| auKeep | the audit statement |

Three services have no module, because they have nothing to ask:

- **The gateway** needs to know only that a kind is in some biz family. The kinds file answers that. A request for such
  a kind goes to the service named in `esq.gateway.biz.service`.
- **keySmith and kcMaster** work with logins. They never use a domain's entity.

### A domain can make the IDs

enyMan creates every entity, the domain's entities too: a new account is created by enyMan, not by the pacMan service.
So enyMan is the only one that asks for an ID. It asks the module that is loaded in it, with `newEntityId()`, for the
organizations and the users as well.

The method is optional. Without it the answer is null, and enyMan makes the ID itself, from the time, the number of the
service instance, and a counter. The mock and pacMan work this way. A domain that needs another rule, for example the
numbers of a system it replaces, writes the method in its module.

The rule has to keep four promises, and nothing checks them:

- **The ID is unique across all entities.** It is not enough to be unique in one table or for one kind.
- **It is unique across all instances of the service.** Two instances can ask at the same moment, and so can two threads.
- **It is a whole number from 20, with 16 digits at most.** A lower one can be the same as the number of a tree folder.
  Then the tree does not load. So give the domain's entities in the seed an ID of 20 or more too. The ID columns on
  Oracle hold no more than 16 digits.
- **It is never used again.** The audit log still has the ID of a deleted entity.

If an ID is already taken, the insert into `esq_entity_path` fails, and the entity is not created.

### How the module starts and stops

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

The check against the kinds file stops the service in three cases:

- a family is declared, and no module is named;
- the named module does not serve a declared family;
- the setting `queries` names another folder than the module does.

Without the first two checks, the domain's entities would disappear from the tree, and no error would say why.
Without the third, the module would run with the queries of the mock.

A service can also run with no domain, with its organizations and users only. Name the mock:
`pro.mir0n.esquire.backend.biz.EsqBizMock`, with `queries: biz/mock`. The service starts, and the log has a warning.
This is for the Esquire services. The domain's own services, pacMan and paacMan, have nothing to do without the domain:
leave them out of such a setup. With the mock they start too, but they do not refuse an account command.

There is one gap. The web server opens a moment before the module gets its database access. A request for a domain
entity in that moment fails.

**Details:** [the settings of the module](services.configuring.md#the-biz-module-the-domain-of-a-service),
[how enyMan makes an ID](DatabaseDictionary.md#entity-keys-are-minted-by-the-application).

## Step 9. Write the domain queries

The Java of the module is checked by the compiler. Its queries are not. A service calls each one by a fixed name, with
fixed parameters, and reads fixed columns. This step has the full list.

The query files are in the domain's library, in `META-INF/biz`. There is one file for each service and each database:
`postgres-enyman.xml`, `oracle-enyman.xml`, `postgres-biztree.xml`, `oracle-biztree.xml`. The service picks the folder
with the setting `esquire.biz.queries`, and lists the file in `application.yml` under `mapping-resources`:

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
2. **Name the folder twice.** The module returns it from `queries()`, and the domain file of each service sets it: see
   [how the module starts and stops](#how-the-module-starts-and-stops). enyMan reads `enyman.yml`, and bizTree
   `biztree.yml`. The value there wins over `application.yml`.
3. **Add the library to the service's image.** See [the images](#the-images) in step 14.

At start the service maps `META-INF/biz/postgres-enyman.xml` from the library, not the mock's file. If the module and
the setting name different folders, the service does not start. If the library is not in the image, in `/app/lib`, the
service runs the mock.

The price: nothing shows which file a service mapped. The log line `BIZ | started` names the module, and the folder
follows from it.

### Seven queries enyMan calls by name

enyMan runs these itself. They read organizations, users, and the domain's entities together, so the domain has to write
them whole. The names are fixed, and they say nothing of the domain. If one is missing, enyMan does not start. The error
gives the name of the method, for example `No property 'subtreeFromBiz' found`, and does not say that a query is
missing.

| query | parameters | what it returns |
|---|---|---|
| `EsqOrgJpa.listMovedPaths` | `newPath` | after an organization has moved: every row whose path starts with `newPath` |
| `EsqUsrJpa.listMovedPaths` | `newPath` | after a user has moved: every row whose path is equal to `newPath` |
| `EsqUsrJpa.listAdminMovedPath` | `id` | after an administrator has moved: the one row with this ID |
| `EsqOrgJpa.entityChangeNoFor` | `id` | one number: the change number of the entity, from whichever table has it |
| `EsqSubtreeRow.subtreeFromOrg` | `seedId`, `rootPath` | the organization and everything under it |
| `EsqSubtreeRow.subtreeFromUsr` | `seedId`, `rootPath` | the user and the entities under it |
| `EsqSubtreeRow.subtreeFromBiz` | `seedId`, `rootPath` | one domain's entity |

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

The query for the tree returns everything that `IEsqBizNode` asks for. Two change numbers are in it: the one of the
entity, and the one of its path (`ep_change_no`). The tree needs both, because a change of the entity and a change of the
path come as different messages.

### The mock has the same seven

A service with no domain still moves users and lists subtrees. So enyMan has the seven queries in `META-INF/biz/mock`
too, with organizations and users only. `subtreeFromBiz` returns nothing there. They are a good start for a new domain:
copy the file and add the domain's tables. In the two `listMovedPaths` queries, take out the filter that lets only
organizations and users through. Otherwise the domain's entities do not move in the tree with their user.

### What this costs

The domain's SQL knows Esquire's tables for organizations and users. If one of them changes, the domain's files have to
change as well. Only a test can tell.

### The audit statement

The audit does not go through JPA. Its statements are in `META-INF/audit/postgres.xml` and `META-INF/audit/oracle.xml`,
and the domain's library has files with the same names. The service reads all of them as one set. The key of the
statement is what `auditKey` returns: `account` for pacMan. If a key is in two files, the service that writes the audit
does not start, and the error names both files.

If the statement is missing, the service starts, and every audit write for that entity fails with
`no keep SQL for key 'account'`. The audit of the other entities is still written.

The statement gets the parameters `action`, `entityId`, `kind`, `subId`, `changeNo`, `crl`, `req`, `uid`, and
`actionTs`. It also gets the fields that the row object gives in `fillMap()`, under the names it uses there. If a field
is missing in `fillMap()`, its column in the log is NULL, and no error says so.

**Details:** [the path after a move](Esquire.BizTree.md#appendix----path-consistency-under-a-move),
[the audit statements](Esquire.AuditLoggingStack.md#48-sql-externalization--the-meta-infaudit-spec-folder).

## Step 10. Replace the native queries

This step is only for a domain that has its own tables in place of `esq_org`, `esq_user`, and the other native ones.
pacMan keeps the native tables, so it has nothing here.

A replaced file keeps the names of the queries, their parameters, and the columns they return. Only the SQL inside
follows the new structure. The files are, for each database:

| file | service | what it reads and writes |
|---|---|---|
| `*-entity.xml` | enyMan | organizations, users, contacts, addresses, paths |
| `*-entity.xml` | bizTree | the organizations and the users, for the tree |
| `*-dictionary.xml`, `*-custom-field.xml` | enyMan | the custom parameters |
| `*-access-profile.xml` | keySmith | the login and the roles of a user |
| `*-claims.xml`, `*-roles.xml` | the common library | who the caller is, and what the roles allow |

How a domain puts its files in place depends on where the native file is:

- **A service's own files** (`*-entity.xml`, `*-dictionary.xml`, `*-custom-field.xml`, `*-access-profile.xml`) come from
  the folder in the setting `esquire.native.queries`. The default is `META-INF`. The domain sets its own folder in the
  domain file of the service, here `META-INF/domain/enyman.yml`:

  ```yaml
  esquire:
    native:
      queries: META-INF/mydomain/enyman
  ```

  The value is the full path, with `META-INF`. The setting `esquire.biz.queries` is different: it is a folder under
  `META-INF`. The new folder has to hold all the files of that service, also the ones that did not change. Give enyMan
  and bizTree different folders, because both have a file named `postgres-entity.xml`.
- **The files of the common library** (`*-claims.xml`, `*-roles.xml`) have no setting. A file with the same name in
  `META-INF` of the domain's library is used in place of the native one. In the domain's own service, put the domain's
  library before `esquire-common` in the `pom.xml`. Otherwise the native file is used there.

Two parts of the audit cannot be replaced, so their tables stay as they are:

- **The native log tables,** like `esq_org_log` and `esq_user_log`. A second statement for the same key stops the start,
  see [the audit statement](#the-audit-statement).
- **The tables of the custom parameters,** `esq_org_par` and `esq_usr_par`. enyMan reads them for the audit with its own
  files, `META-INF/audit/*-par.xml`, and these have no setting.

The price is in the number of queries. Nothing checks their SQL before the service runs it, and a new Esquire version
can change a file that the domain has replaced.

**Details:** [the native tables](DatabaseDictionary.md#2-entity-structure),
[the settings](services.configuring.md#the-biz-module-the-domain-of-a-service).

## Step 11. Connect the domain service

You do not write this service from scratch. The business code is yours, and it can be there already. What you add are
the Esquire primitives around it: who the caller is, what the caller can see and do, the audit, and the event that keeps
the tree up to date. They are in the common library, ready to call. One is not: `EntityBusAdapter` is a small class of
pacMan, to copy. It sends what the service gives it: `publishEntityEvent` in `PacManService` puts in the name, the
description, and the status of the entity, with its change number.

enyMan creates an account, moves it with its user, and lists it. The domain service does the rest: it reads an account,
saves it, deletes it, and runs the actions.

The delete has two parts: the row of the entity, then its row in `esq_entity_path`. Put both in one transaction. If the
second one is forgotten, no error says so.

A user who still has entities cannot be deleted: the foreign key protects them. The caller deletes the entities first,
then the user.

### The primitives

| what you need | what to call | in pacMan |
|---|---|---|
| who the caller is | `RequestContextUtils`: `getUid()`, `getRootPath()`, `getRoles()`, `getRequestId()` | every method of `PacManService` |
| what the caller can see | the root path as a parameter of every query | `detailAcct(id, rootPath)` |
| what the caller can do | `EsqRolesStorage`: `findAdminPermissions`, `isAdminCmdPermitted`, `isFlagPermitted` | save, delete, and accounting |
| to say no | `ResourceNotFoundException`, `PermissionDeniedException`: the answer gets the right status and form | all commands |
| to apply and check the fields | `EntityFieldUtils.applyFields`, `ValidatorFactory` | save and delete |
| the change number | `bumpChangeNo()` on the row, once for each write | save, delete, and accounting |
| the audit | `audit.post(...)`, called inside the transaction; it goes to the audit bus after the commit | save, delete, and accounting |
| the event for the tree | an entity event on the entity bus, after the commit | `EntityBusAdapter.publish` |

This is a save with the primitives around it, shortened from `PacManService`:

```java
String rootPath = RequestContextUtils.getRootPath();

// may the caller do it: the flag in the mask of the admin role, for this kind
Map<Integer, EsqPermission> permissions =
        EsqRolesStorage.getInstance().findAdminPermissions(RequestContextUtils.getRoles());
if (permissions == null || !EsqRolesStorage.isAdminCmdPermitted(permissions.get(kind), AdminCmd.UPDATE)) {
    throw new PermissionDeniedException(title, "modify");
}

transactionTemplate.execute(status -> {
    // can the caller see it: the query takes the root path
    EsqAcctJpa acct = repository.detailAcctForUpdate(id, kind, rootPath);
    if (acct == null) {
        throw new ResourceNotFoundException("saveAcct", "id", id);
    }

    // ... your business code: change the account and write it, with acct.bumpChangeNo() ...

    audit.post(RodEvent.Op.UPDATE, kind, id, null, acct);
    return null;
});
// after the commit: publish the entity event, so that the tree shows the change
```

### The access checks

The example has the checks in the order of pacMan:

1. **By admin role, for a command.** The flag of the command has to be Y in the mask, for that kind. For its own flag the
   domain has a method like `PacPermissions.isAcctPermitted`. Without the flag, the answer is "no permission".
2. **By tool role, if the domain has one.** The caller has the role, or the answer is "no permission". A tool role has no
   mask, so to have the role is enough. pacMan has no tool role of its own.
3. **By path.** The query returns only what is under the caller's place in the tree: `ep_path LIKE :rootPath || '%'`. An
   entity outside of it is "not found".

A read needs only the check by path. The service does not check `TREE`: Esquire's gateway has done it.

Nothing checks that a domain service does all this. A request that forgets one of the checks still works, and it shows
or changes too much. Only a test can tell.

### The start of the service

The service also has to start in the Esquire way: load the kinds, the dictionaries, and the roles, and take the filters
that read the caller from the request. `PacManApplication` is the example to copy.

### The audit bus and the entity bus

Both work also when the service answers over HTTP:

- **The entity bus: always.** Without it the tree shows a change of the domain only after its next sweep, the
  regular comparison with the database.
- **The audit bus: recommended, when the changes have to be tracked.** A deployment decides if the audit is on. A fresh one
  audits nothing.

The service names the buses it uses at its start, and gets the audit from the bus with one bean:

```java
protected String[] busKeys() {
    return new String[]{EsqConstants.BUS_KEY_ENTITY, EsqConstants.BUS_KEY_AUDIT};
}

@Bean
public ICommitBridge audit() {
    return new CommitBridge(MessagingBus.getInstance().getXRod(EsqConstants.BUS_KEY_AUDIT),
            BusConstants.MSG_TYPE_AUDIT, new EsqEventContext());
}
```

After that, every write of the business code calls `audit.post(...)` with the row it wrote. The bridge waits for the
commit, so a write that is rolled back leaves no audit. It adds who made the change and in which request.

Where the audit goes is not in the code. It is one setting, `AUDIT_BUS_ID`, with the same value for all services:

| value | where the audit goes |
|---|---|
| `audit-c` | over ActiveMQ to auKeep, which writes the log tables; docker and local Kubernetes use it |
| `audit-ck` | the same over Kafka |
| `audit-b` | the service writes the log tables itself, with no broker |
| `audit-off` | nowhere over the bus, for example when database triggers write the log |

With `audit-b` the domain service also defines that bus in its own `application.yml`, with the database of the log tables
and a class like `PacKeepDirector`. See [the rules for a bus and its slot](services.configuring.md#messaging-bus-the-x-rod--topology-import).

When the audit is needed, `audit-c` is recommended: one service writes the log for the whole system. For that, auKeep needs
the library of the domain too, with the audit statement of [step 9](#step-9-write-the-domain-queries).

Put `audit.post(...)` in the code from the start, also if the audit is off today. Then a deployment can turn it on with
the setting only. Nothing checks that every write has it: a write without it works, and the log has no
row for it.

### The requests

These are the requests that reach the domain service:

| request | what it does |
|---|---|
| `GET /esq-cmd` | reads one account |
| `POST /esq-cmd-save` | saves the changed fields |
| `POST /esq-cmd-del` | deletes the account |
| `POST /esq-acct` | runs an action: deposit, withdrawal, or transfer |

![The gateway sends the create request for an account to enyMan, and the read, save, delete, and action requests to pacMan or paacMan](img/domain-requests.svg)

The first three are the same requests that Esquire has for its own entities. The gateway sees that the kind is in a
family of the domain, and sends them to the domain service. The fourth is pacMan's own, so its route is in the domain's
`gateway.yml`.

### HTTP or the Messaging Bus

pacMan has both ways, with the same business code inside: `pacMan` answers over HTTP, and `paacMan` over the
Messaging Bus. A domain needs one of them.

- **You have a service with a REST API already:** keep HTTP, and add the primitives.
- **You start a new Java service:** the Messaging Bus is recommended.

The reason is the topology. A deployment has all its buses in one place, the file `esquire-topology.yml`: which bus
there is, which broker carries it, and under which address. All services import the same file, and each one names only
the bus and its own role in it. The gateway does not know the address of the domain service: it knows the bus. So to
move to another broker, or to add a second instance of the service, you change the topology or the deployment, not the
code.

`paacMan` shows how little is needed. It takes the business code of `pacMan` as it is, and adds the request bus and one
handler:

```java
@Bean(initMethod = "start")
public BusServerAdapter bizBus(BizRequestHandler handler) {
    return new BusServerAdapter(EsqConstants.BUS_KEY_BIZ, handler);
}
```

Only a service that takes its requests from the bus needs this. It adds the key of the bus, `BUS_KEY_BIZ`, to its
`busKeys()`, and defines the bus and its slot in its `application.yml`, by
[the rules of the configuration](services.configuring.md#messaging-bus-the-x-rod--topology-import).

The handler does what the HTTP filters do in the other case. It takes the caller from the message, checks that the
claims are complete, puts them in the request context, and calls the business code. From there on, all the primitives
work the same.

The price: the broker is now on the way of every request. And the handler has its own mapping of errors and claims, so
it has to be kept in step with the HTTP side, if there are both.

### The access point of the domain

A domain does not have to go through Esquire's gateway. It can have an access point of its own, and pacMan has one:
**blinkyPostern**, for the application `blinky`.

1. It checks the token of the user. The user gets the token from Keycloak, and the application needs a client there for
   that: `esq-socket` for blinky.
2. It asks keySmith for the claims of the user: the ID, the root path, and the roles.
3. It lets the user in only with the application role `BLINKY`.
4. It sends the command with the claims to `paacMan`, over the same bus that the gateway uses.

`paacMan` does the same checks, whoever sent the command.

pacMan is connected to Esquire's gateway too, for one reason: the explorer has the accounting dialogs of pacMan, and
the explorer works only through that gateway. A domain that adds nothing to the explorer needs no route for its own
actions there. The routes to read, save, and delete its entities are still needed, if administrators work with them in
the explorer.

### Two services for the same kinds

A domain can have more than one service for the same kinds, each for its own commands. For example, one service reads
and saves an account, and another one moves the money. The gateway picks the service by the request and the kind
together, and each request has its own route in `gateway.yml`. So the routes of `/esq-cmd` and `/esq-acct` can go to two
services.

pacMan does not do this. All its routes go to one service, the one named in `esq.gateway.biz.service`.

**Details:** [the Messaging Bus](https://github.com/mir0n-pro/herald/blob/main/doc/Herald.MessagingBus.md),
[where the roles are checked](Esquire.Auth.md#51-the-enforcement-points),
[pacMan over HTTP or paacMan over the bus](services.configuring.md#the-account-service-pacman-over-http-or-paacman-over-the-request-response-bus),
[the routes](services.configuring.md#gateway-routes), [the buses of Esquire](Esquire.Messaging.md), [the audit](Esquire.AuditLoggingStack.md),
[the socket of blinky](Esquire.WebSocket.md).

## Step 12. Add the observability

The Esquire services are already watched, and they stay so with a domain. The domain service has to join them. It gets
most of it from the common library: the main class has `@Import(ObservabilityConfig.class)`, and one switch,
`ESQ_OBSERVABILITY_ENABLED`, turns metrics and traces on. It is off by default, and off costs almost nothing.

What the domain adds itself:

| part | what to do | in pacMan |
|---|---|---|
| meters | count what the business does, with `BizMeters` | `esq.biz.acct.tx.total`: every deposit, withdrawal, and transfer, with its result |
| traces | mark the methods worth a line of their own in the trace | `@EsqTraced`, `TraceMark` |
| logs | use the same three loggers as Esquire | the console, `develop`, and `msg` |
| the scrape list | name the domain services, so that Prometheus reads them | `pacman`, `paacman`, `blinky-postern` in `prometheus.yml` |
| the boards | add the panels for the meters, and the boxes for the services | "Business: money" on the services board, and the topology board |

**Use the patterns of Esquire.** They are in the stack already, and the boards and the logs fit together only if every
service follows them:

- **One switch.** The meters and traces of the domain are on and off with `ESQ_OBSERVABILITY_ENABLED`, not with a switch
  of their own.
- **Names.** A business meter starts with `esq.biz.`, then the family: `esq.biz.acct.tx.total`. A new row of panels has
  its place next to the other business rows.
- **One request, one ID.** The request ID and the correlation ID go through the domain service too, into its logs and its
  audit. So one request can be followed from the gateway to the database.
- **Errors.** An error is answered in the same form as in Esquire, the problem detail with the request ID.
- **Work at the source.** Count and filter in the service, not later in the collector.

The full list, with the traps, is in
[Patterns and traps](Esquire.ObservabilityStack.md#patterns-and-traps----read-before-extending-the-o11y-layer).

Three rules for a meter:

- **The tags have few values.** The type of the action and its result are good tags. An account ID is not: each ID would
  make a new series.
- **A counter is cheap, a histogram is not.** Use counters freely.
- **A meter never changes the result.** It must not throw, whatever the request was.

Every check of a flag is counted already: it goes to `esq.biz.perm.check.total` with allow or deny, for the domain's own
flag too.

The price: the boards and the scrape list are files of the deployment, not of the library. pacMan has its own copy of
them for each deployment. If a service is missing in the scrape list, no error says so: its panels are only empty.

**Details:** [the observability stack](Esquire.ObservabilityStack.md),
[what a meter costs](Esquire.ObservabilityStack.md#metrics-cost----read-before-adding-a-meter),
[the logging](Esquire.ObservabilityStack.Logging.md),
[the money panels](Esquire.GrafanaGuide.md#business----money-what-pacman-did),
[the switches](services.configuring.md#observability-metrics--tracing).

## Step 13. Customize the administrative tool

The administrative tool is the explorer. For the entities it needs no change: the tree, the menu, and the dialogs come
from the kinds file and the dictionaries.

An action needs a decision: does it get a dialog of its own? For accounting the answer was yes. The explorer has the
menu with deposit, withdrawal, and transfer, a dialog for one account, and a dialog for a transfer between two.

The names have to be the same as in step 2: the command `acct` of the kinds file, and the kinds 1000, 1002, and 1004 of
the dictionaries. The explorer has them as constants.

The explorer also has to know the position of the action's flag in the mask. pacMan registers it at the start of the
explorer:

```ts
EsqAccessProfile.addFlagIndex('acct', 4);   // the fifth flag, counted from 0
```

The position is the same as in the domain service (`PacPermissions`). A command has one position for all kinds. If it is
not registered, the menu never offers the action, and no error says so.

An icon is a part of the explorer too. A new kind uses one that is there, or you add the file.

The price: these dialogs are in the code of the explorer, in the folder `flatTree/acct`, not in the domain's library. A
domain with dialogs of its own changes the explorer.

**Details:** [what the browser does with the dictionaries](EntityDictionary.md#what-the-browser-does-with-it).

## Step 14. Build and deploy

### The settings of each service

Each service reads its own file in `META-INF/domain`:

| file | what pacMan sets there |
|---|---|
| `enyman.yml`, `biztree.yml` | the module and the folder of its queries |
| `aukeep.yml` | the module: auKeep needs only its audit key |
| `gateway.yml` | where the requests for the domain's kinds go, and the full list of routes |

The list of routes in `gateway.yml` takes the place of Esquire's own list. So it has the routes to enyMan, bizTree, and
keySmith too, not only the ones of the domain. The price: a new Esquire version can have a new route, and it has to be
added to the domain's list.

### The images

The native services are not built again. The library is added to their images as one more layer. The jar of the service
starts with a launcher that also loads the jars in the folder `/app/lib`:

![The native image plus the library of the domain gives the image of the domain, with one extra layer](img/domain-image.svg)

```dockerfile
ARG BASE_IMAGE
FROM ${BASE_IMAGE}
COPY target/esquire-pacman-lib-*.jar /app/lib/
ENV LOADER_PATH=/app/lib
```

This is `pacMan.lib/Dockerfile.domain`. `BASE_IMAGE` is the native image, for example `esquire.enyman-mock`. The
native images are on the GitHub registry, `ghcr.io/mir0n-pro`, or you build them from `esquire.services`. pacMan does
this for every native service, and builds its own services as usual. Its deployments for docker and Kubernetes are in
the repository [esquire.pacman](https://github.com/mir0n-pro/esquire.pacman).

### The first check

1. The log of enyMan and of bizTree has the line `BIZ | started` with the name of the module. If it names `EsqBizMock`,
   the library is not in the image. If only the domain file of that service is missing, the service does not start.
2. The log of bizTree has a line for each tree folder, like `folder 8 lists the kinds [34]`. A new folder has to be in
   that list. If there is a line `gets no shortcut`, no tree folder lists the shortcut kind. For an entity that you gave
   no shortcut on purpose, this warning is normal.
3. Create an entity in the browser. It has to appear under its user and, if it has a shortcut, in the tree folder.
4. If the audit is on, look in the log table: there is a row for the new entity.

**Details:** [the setup from zero](Esquire.DevSetup.md), [all settings](services.configuring.md),
[high availability](Esquire.HighAvailability.md).

## Step 15. Test

Esquire with the mock has its own tests, and they do not know the domain. The domain adds its tests on top:

- **Unit tests of the module.** `PacBizTest` starts the module with the real kinds file. It fails if the file and the
  module do not fit.
- **Tests through the browser.** The e2e tests of the explorer have specs for the accounts: deposit, withdrawal, and
  transfer. They run on pacMan, and they fail on the mock.
- **Tests under load.** pacMan has its own copy of hauberk, with simulations for the accounts.

Test also what the domain has to refuse. These are the mistakes that nothing else shows:

1. A user asks for an entity outside of the user's own path. The answer is "not found".
2. A user runs a command without the flag in the mask. The answer is "no permission".
3. A user without the application role signs in to the application. The sign-in is refused.
4. A user without the tool role asks for what the role allows. The answer is "no permission".
5. A user is moved, and a tree is loaded again. The domain's entities are still in their place.

If the audit is on, test that everything is tracked: after a create, a save, a delete, and each action there is a new
row in the log table, with the user and the request ID.

**Details:** [the testing stack](Esquire.TestingStack.md), [the load tests](Esquire.Haubergeon.md).

## pacMan, piece by piece

| piece | where |
|---|---|
| the module | `pacMan.lib`: `PacBiz` |
| the entity and the row | `pacMan.lib`: `EsqAcct`, `EsqAcctJpa` |
| the family name and the kind numbers | `pacMan.lib`: `PacKinds` |
| the audit the two services write themselves | `pacMan.lib`: `PacKeepDirector` |
| the permission for accounting | `pacMan.lib`: `PacPermissions` |
| the names of the requests | `pacMan.lib`: `PacManConstants` |
| the rules, the commands, the transactions | the services `pacMan` (HTTP) and `paacMan` (over the bus) |
| the queries for the Esquire services | `pacMan.lib`: `META-INF/biz`, and `META-INF/audit` for the audit |
| the tables | `esq_account`, `esq_account_log`, `esq_acct_transaction`, `esq_activity_type` |

The framework services do not depend on `pacMan.lib`. The library is added to their image, so their Java cannot use its
classes: the compiler never sees them.

## Limitations

1. **The library goes into the service's image.** You cannot run two domains at once.
2. **An audit that is not there gives no error.** If `auditKey` returns null, the family is not audited, and the start does
   not stop.
3. **A domain's entity has one parent, a user with a path of their own, and stays there.** It moves only together with its
   user. It cannot be under an administrator, right under an organization, or under another entity of the domain, and it
   cannot belong to several users.
4. **Creation belongs to enyMan.** The domain can give the ID, and `insert` is the only place for a rule of its own.
5. **Changing a database that is in use is outside of Esquire.** The seed scripts make a new database. If the structure
   changes later, the script for that, or a tool, is up to you and your DBA.
