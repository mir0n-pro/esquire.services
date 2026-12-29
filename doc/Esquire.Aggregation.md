<table style="width: 100%; table-layout: fixed;">
  <tr>
    <td style="width: 12%"><img src="../favicon.ico" alt="Esquire logo" align="right" valign="middle" width="64"></td>
    <td style="width: 88%;">
       <h1>Esquire Application Frameworks(tm) 2.0</h1>
    </td>
  </tr>
</table>

# Esquire aggregation: several services in one process

A service is a logical boundary. How many processes carry the services is a deployment decision. The classic shape runs one
process for each service. The compact shape runs enyMan, keySmith, and kcMaster in one process, named Mesnie.

Mesnie names no service in its code. It reads a list from its settings. One more service is a jar and a line in that list.

The reasons for more than one shape are in [Esquire.Vision.md](Esquire.Vision.md), section 8. The settings are in
[services.configuring.md](services.configuring.md). This page is about the decision and the steps.

## Contents

- [What belongs together](#what-belongs-together)
- [Two kinds of aggregation](#two-kinds-of-aggregation)
- [How a service joins Mesnie](#how-a-service-joins-mesnie)
- [What changes and what does not](#what-changes-and-what-does-not)
- [Generic or custom](#generic-or-custom)
- [The limits](#the-limits)

---

## What belongs together

| Question | Together | Apart |
|---|---|---|
| Load | both are quiet, or their peaks are at different times | one is much busier than the other |
| Scaling | the same number of replicas is right for both | one needs more replicas |
| Failure | losing both at the same moment is acceptable | one must work when the other is down |
| Release | they change together | one changes much more often |
| Data | they use the same database | each has its own |

One answer in the right column is a reason to stop and think. Services in one process restart together, scale together, and
fail together. The gain is memory, connections, and pods. The price is independence.

## Two kinds of aggregation

**Separate modules.** The services do not talk to each other. Each one keeps its REST addresses and its bus listeners. The
process carries them side by side. enyMan is such a module: it has nothing to say to its neighbors.

**Modules with a bus between them.** One service is the client of the other. keySmith sends the identity requests, and
kcMaster serves them and answers. In the classic shape they talk through the broker. In one process the broker is not needed.

The bus does not disappear from the code. keySmith is still a client and kcMaster is still a server, each with its own end of
an x-rod. Only the setting `rod-class` is different: `XRodRRInProcess` puts a queue in memory in place of the broker. Neither
service knows which one it has.

The queue has a price. It lives in the memory of the process, so the requests that wait in it are lost when the process stops.

## How a service joins Mesnie

**1. The module class.** It implements `IMicromodule` from the common library. It says what the process has to know:

| Method | What it gives |
|---|---|
| `name()` | the name of the service, which is also the tag `service` on its meters |
| `configuration()` | the Spring configuration of the service |
| `busKeys()` | the buses it speaks on |
| `ownBusKeys()` | the buses whose meters belong to this service alone |
| `meterPrefixes()`, `routes()` | the meters and the REST addresses that are its own |
| `validators()` | its validators, by entity kind |

The first three are required. `KcMasterModule` is the shortest example in the repository.

**2. The Spring configuration.** It names the packages of the service and leaves out its application class. It also leaves out
what a process has once: the roles, the audit bridge, and the start and the stop of the buses. Mesnie has these.

**3. The jar.** It holds the classes of the service, without its `application.yml`. There are two ways to deliver it:

- as a dependency in the `pom.xml` of Mesnie, the way enyMan, keySmith, and kcMaster come;
- as a library in the folder that `LOADER_PATH` names, on top of the ready image. The image is not built again from its code.
  A library that the service needs and Mesnie does not have goes into the same folder.

**4. The settings.** The service has no settings file of its own here. Its settings go into the settings of Mesnie, or into
`META-INF/domain/mesnie.yml` in the added jar. The list is there too:

```yaml
esquire:
  modules:
    - pro.mir0n.esquire.enyMan.EnyManModule
    - pro.mir0n.esquire.keySmith.KeySmithModule
    - pro.mir0n.esquire.kcMaster.KcMasterModule
    - com.example.orders.OrdersModule
```

The file in the jar replaces the whole list, so it names all the services, not only the new one. Each bus key of the new
service needs its reference under `herald`.

**5. The bus between two modules, if there is one.** The process declares one bus for the pair, with the in-process rod:

```yaml
mesnie:
  messaging-bus:
    - bus-id: kc-in
      slots:
        - slot-id: kc
          x-rod:
            rod-class: XRodRRInProcess
            receiver-pool:
              size: 1
            feed-await-ms: 0
herald:
  kc-bus:
    messaging-bus:
      bus-id: kc-in
      slot-id: kc
      role: SERVER
```

One worker keeps the order of the requests. `feed-await-ms: 0` holds the caller when the queue is full, and nothing is dropped.
In their code, the client asks for its end with `getXRod(busKey, Role.CLIENT)`, and the server with `Role.SERVER`.

**6. The callers.** The address of the service is now the address of Mesnie. The gateway needs the new address in its settings.

A wrong class name, a service named twice, or an empty list stops the start, and the message names the reason.

## What changes and what does not

| | |
|---|---|
| REST addresses | the paths are the same; the host and the port are those of Mesnie |
| Buses to other processes | the same |
| A bus between two modules | a queue in memory; the broker has no destination for it |
| Meters | the tag `service` still names the service; the tag `application` names the process |
| Logs | one stream for the process; the logger names the service |
| Database connections | one pool for all the services, instead of one pool each |
| Replicas | one number for all of them |
| Restart and failure | all of them together |

## Generic or custom

Mesnie is the generic way. A new group takes deployment settings and no code in Mesnie.

A custom solution is fine too. It takes extra code. gateWard is one: it is the gateway with a cache of the entity tree added
to it. It is not a merge of services, so nothing on this page applies to it.

## The limits

- **Two servers of one bus** cannot share a process. A process has one rod for each bus key.
- **Two services with the same URL path**, for example `/esq-cmd`, need a choice between them inside the process, and Mesnie
  does not make it yet. Without it Spring finds two handlers for one path and stops the start. Services with different paths, as
  enyMan (`/esq-cmd`) and keySmith (`/esq-key`), share the host and the port with no extra work.
- **Two services with a validator for the same entity kind** cannot share a process. The start stops with a message.
- **An in-process bus has no other participants.** A client in another process cannot reach its server.
