<table style="width: 100%; table-layout: fixed;">
  <tr>
    <td style="width: 12%"><img src="../favicon.ico" alt="Esquire logo" align="right" valign="middle" width="64"></td>
    <td style="width: 88%;">
       <h1>Esquire Application Frameworks(tm) 2.0</h1>
    </td>
  </tr>
</table>

# Esquire entity status: from a letter in the database to an icon in the tree

An account can be open, locked, or closed. The tree shows it: a small icon is drawn over the icon of the account. That
is the status of an entity.

The statuses belong to the domain. An account is locked, a loan is overdue, a car is taken. The framework carries the
status from the database to the screen, and it does not know what the status means. This page explains the way, and what a
domain writes to have statuses of its own.

A status is written in code, not in a configuration. The state machine belongs to the business logic: what a locked
account must not do, and when an account can be closed. A new state needs that code in any case. A configuration could
hold only the look of the status, the name and the icon. It would be one more thing to maintain, and it would not save
the coding.

## Contents

- [What a status is](#what-a-status-is)
- [From the letter to the icon](#from-the-letter-to-the-icon)
- [The biz module gives the number](#the-biz-module-gives-the-number)
- [The numbers](#the-numbers)
- [The icons are in the explorer](#the-icons-are-in-the-explorer)
- [Where a domain declares its statuses](#where-a-domain-declares-its-statuses)
- [An example: a domain with accounts and assets](#an-example-a-domain-with-accounts-and-assets)
- [What happens when something does not match](#what-happens-when-something-does-not-match)
- [What it costs](#what-it-costs)

---

## What a status is

The status is the state of the entity in its state machine. This is the state machine of an account:

![The state machine of an account: a new account is open; open and locked change both ways; an open or a locked account can be closed if its balance is 0; a closed account can be opened or locked again; a closed account can be deleted if it was never funded](img/status-account.svg)

The states and the arrows belong to the domain, and they are in its own code. The tree shows the state: a locked account
has a yellow warning sign, a closed one has a red cross. This page is about that sign.

> **Note: an entity has one status.** Several statuses would support several workflows, each with a state machine of its
> own. For example, a car is free or taken in the rental workflow, and at the same time ready or in repair in the
> maintenance workflow. This is not supported now.

## From the letter to the icon

![The way of a status: the letter in the database, bizTree asks the biz module of the domain for the number, the number is in the tree node, the explorer finds the icon by it](img/status-design.svg)

1. **The database has a letter.** For an account it is `ACC_STATUS`: `O` open, `L` locked, `C` closed. For a user it is
   `USR_DELETED_FLG`: `Y` or `N`. A CHECK constraint on each column allows these letters and no other. An organization has
   no status.
2. **The letter comes to bizTree in two ways.** At the start, bizTree reads the users with its own query, and the
   entities of the domain from the biz module (`IEsqBizNode.getStatus()`). Later, a change comes in the entity event: in
   the field `status` for an entity of the domain, in the field `deleted` for a user.
3. **The biz module encodes the letter.** bizTree gives it the kind and the letter, and gets a number. For a locked account
   it is 2.
4. **The tree node carries the number**, in the field `statusCode`. bizTree also keeps it in the tree cache
   (`TREE_STATUS`), and it is a part of the checksum that the two caches are compared by. The letter does not go further.
5. **The explorer finds the icon by the number**, and draws it over the icon of the kind: in the tree, in the list, and in
   the headings of two dialogs.

After a save, the explorer reads the tree again if a changed field has `affects3` in the entity dictionary. A status needs
it.

## The biz module gives the number

The biz module is the part of the domain that runs inside bizTree. When there is no domain, its place is taken by the
mock, `EsqBizMock`. So bizTree always has a module to ask, and it asks for the users too.

The method is in `IEsqBiz`:

```java
/** The number the tree shows for the status of an entity of kind; 0 when there is nothing to show. */
default int encodeStatus(int kind, String status) {
    int ret = STATUS_OK;
    if ("Y".equals(status) && EsqObjectKindStorage.getInstance().get(kind).isUsr()) {
        ret = STATUS_DELETED;
    }
    return ret;
}
```

- **Without a domain**, the mock uses this default: a deleted user has its icon.
- **With a domain**, the module has its own `encodeStatus`. It handles its own families and gives everything else to the
  default (`IEsqBiz.super.encodeStatus`). It can also change what the tree shows for a user.

**A status depends on the family.** The method gets the kind, so the same letter can have different meanings. The kinds of
one family share their statuses: in pacMan, `C` is "Closed" for every account, of a client, of a merchant, or on paper.

## The numbers

| number | meaning | whose |
|---|---|---|
| 0 | nothing to show | the framework |
| 1 | deleted | the framework: a user with `USR_DELETED_FLG = 'Y'` |
| 2 and up | free | the domain |

A number is unique in the whole domain, because the explorer finds the icon by the number only.

A domain can also return 1 for an entity of its own. pacMan does it: a closed account is shown as deleted.

| pacMan | letter | number |
|---|---|---|
| open | `O` | 0 |
| locked | `L` | 2 |
| closed | `C` | 1 |

## The icons are in the explorer

The explorer is the admin tool of the domain, so the icons are there. The list is `EsquireStatuses` in `app-shell.ts`:

| id | name | icon |
|---|---|---|
| 0 | Empty | nothing to see: `img/status/empty.ico` |
| 1 | Deleted | <img src="img/status/delete.png" alt="red cross" height="20" valign="middle"> `img/status/delete.ico` |
| 2 | Locked | <img src="img/status/warning.png" alt="yellow warning sign" height="20" valign="middle"> `img/status/warning.ico` |

Two more icons are there for a domain that needs them: <img src="img/status/ok.png" alt="green check mark" height="20" valign="middle"> `img/status/ok.ico` and <img src="img/status/question.png" alt="blue question mark" height="20" valign="middle"> `img/status/question.ico`.

`ui.lib` finds the entry whose `id` is the number (`EsqNodeStatusFactory`). The number is an id, not a position in the
list, so the order of the entries does not matter.

## Where a domain declares its statuses

A status is written in four places. Each one answers a question of its own, and all of them belong to the domain:

| where | what it says | for an account |
|---|---|---|
| the database, `tables.cc` | which letters are allowed | `CHECK (ACC_STATUS IN ('O','L','C'))` |
| the entity dictionary | the names of the letters, for the dialog, and the check of the input | `O~Open`, `L~Locked`, `C~Closed` |
| the biz module, `encodeStatus` | the number of a letter | `L` is 2, `C` is 1 |
| the explorer, `EsquireStatuses` | the icon of a number | 2 is `warning.ico` |

A new status is a change in these four places. The framework does not change.

## An example: a domain with accounts and assets

`C` is "Closed" for an account and "Confirmed" for an asset. The biz module says so:

```java
@Override
public int encodeStatus(int kind, String status) {
    int ret = 0;
    if (isAcct(kind)) {
        if ("L".equals(status)) {
            ret = 2;
        } else if ("C".equals(status)) {
            ret = 1;
        }
    } else if (isAsset(kind)) {
        if ("C".equals(status)) {
            ret = 3;
        }
    } else {
        ret = IEsqBiz.super.encodeStatus(kind, status);
    }
    return ret;
}
```

The explorer gets one more line:

| id | name | icon |
|---|---|---|
| 3 | Confirmed | <img src="img/status/ok.png" alt="green check mark" height="20" valign="middle"> `img/status/ok.ico` |

A closed account has `statusCode` 1 in its tree node, and a confirmed asset has 3. The explorer does not need to know the
family.

## What happens when something does not match

| the case | the result |
|---|---|
| a letter that the CHECK constraint does not allow | the database refuses it |
| a letter that the biz module does not know | the number is 0: no icon. It is not an error, because `O` is such a letter |
| a number that the explorer does not know | no icon |
| two statuses with one number | both get the same icon |
| a module that does not give the users to the default | a deleted user has no icon |

## What it costs

- **A new status is code at every level:** the database, the middleware, and the icon. Nothing checks that they match.
- **One entity has one status, so one workflow.** A domain with two workflows on one entity chooses which one the tree
  shows, and keeps the state of the other in a field of its own.
