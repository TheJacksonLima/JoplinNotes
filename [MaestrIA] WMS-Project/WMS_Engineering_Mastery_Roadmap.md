# [MaestrIA] WMS — Java & Oracle Engineering Mastery (60-Session Roadmap)

> **Independent practical learning track.** This is the successor to the 30-session Catalyst Integration Lab. Build one original, educational Warehouse Management System (WMS) incrementally, with Java and Oracle Database. It is not a proprietary Aptean Catalyst implementation or an official Catalyst/Symbotic specification.

**Primary objective:** gain functional and technical fluency across warehouse operations by implementing an executable REST API and realistic integration simulator, with Oracle-backed persistence, strong stock consistency, and recoverable failures.

**Study scope:** 60 study sessions × 90 minutes = **90 hours**. Six sessions per week would take approximately ten weeks, but this is a workload estimate, not an assigned calendar. **Start date:** _TBD_. Planned and actual completion dates are intentionally blank until a schedule is agreed.

**Continuity:** each session evolves the same standalone codebase. Keep the existing AI, Java, and Oracle Mastery projects separate; this is a new practical environment for applying those skills. This file is the WMS curriculum, not the master study-calendar commitment.

**Inputs and boundaries:** use public concepts, synthetic data and independently written contracts, rules and source code. No employer/customer data, internal specifications, credentials, proprietary code or production integrations. Catalyst and automation concepts provide learning context; specific names, statuses, rules and protocols here are lab assumptions. The simulator does not control real machinery. Verify any employer-specific behavior with authorized sources separately.

## Target technology stack

| Component | Selection and rationale |
|---|---|
| Language | Java 21; records, enums, streams, concurrency, immutable request/response models |
| Backend | Spring Boot 4.x; select a mutually compatible set of starters, Hibernate and JDBC driver versions at bootstrap |
| Database | Oracle Database, targeting Oracle 19c-compatible SQL and PL/SQL; use a supported local Oracle Database Free or authorized dedicated Oracle instance. A newer Free instance is not proof of 19c compatibility. Validate against actual 19c when available; document version/edition differences and avoid newer-only syntax in the baseline |
| Persistence | Jakarta Persistence / Spring Data JPA and Hibernate for aggregates; Spring JDBC for explicitly SQL/PLSQL-centric reporting or batch examples |
| Schema | Liquibase Oracle migrations from Day 01; Hibernate `ddl-auto=validate`; controlled lab seed data; no schema changes via production ORM auto-update |
| SQL/PLSQL | Keys, constraints, joins, execution plans, indexes, analytical SQL, reconciliation packages, set-based/bulk processing, locking; application workflow ownership is explicit |
| Integration | REST/OpenAPI; Kafka for async synthetic integration; separate automation simulator; transactional outbox and inbox deduplication |
| Testing | JUnit, Mockito, Spring Boot Test, Testcontainers with compatible Oracle/Kafka containers where feasible; if container constraints prevent this, use a dedicated local test Oracle/Kafka. Test Oracle behavior on Oracle, not H2 |
| Runtime | Docker Compose locally; reproducible configuration, health checks, logs, Actuator and Micrometer |
| Documentation | Git, Markdown/Joplin notes, API examples, ERD, ADRs, sequence diagrams, support runbooks |

Select actual dependency versions at Day 01 using compatible official documentation. Local installation resources and database privileges matter: document prerequisites and substitute dedicated lab infrastructure where needed. Do not use a shared production Oracle database.

## Architecture and codebase continuity

Start with a **modular monolith** (one transactional WMS service, one Oracle database); build a separate mock automation service in the integration phase. This deliberately avoids distributed stock consistency across unnecessary microservices. Internal modules own their APIs and data behavior; cross-module mutations go through explicit services, not ad hoc repository writes. Revisit service decomposition only after the capstone, if there is a demonstrated boundary.

```text
ERP / synthetic API client                   Operator / authorized API client
             | REST commands, queries                      |
             +---------------------+-----------------------+
                                   |
                           WMS Spring Boot API
                                   |
      +---------+----------+----------+----------+---------------+
      | Master  | Inbound  | Inventory| Putaway  | Replenishment |
      | Data    |          | Control  | Tasks    | Cycle Count   |
      +---------+----------+----------+----------+---------------+
      | Sales Orders       | Allocation / Waves | Fulfillment    |
      | Integration Ports  | Reporting / Audit  |                |
      +--------------------+--------------------+----------------+
                   |                                |
             Oracle Database                 Outbox / Inbox
              ledger + balances                     |
           Liquibase / SQL / PL/SQL                Kafka
                                                    |
                                       Automation simulator (mock)
```

Suggested project directory (create application code as sessions are completed, not all at once):

```text
wms-integration-lab/
├── README.md
├── pom.xml
├── compose.yaml
├── docs/
│   ├── architecture/
│   ├── adr/
│   ├── assumptions.md
│   ├── glossary.md
│   ├── api/
│   ├── sql/
│   ├── runbooks/
│   └── days/
├── wms-api/
│   ├── src/main/java/.../wms/
│   │   ├── shared/
│   │   ├── masterdata/
│   │   ├── inbound/
│   │   ├── inventory/
│   │   ├── putaway/
│   │   ├── replenishment/
│   │   ├── inventorycontrol/
│   │   ├── order/
│   │   ├── allocation/
│   │   ├── fulfillment/
│   │   ├── integration/
│   │   ├── reporting/
│   │   └── security/
│   ├── src/main/resources/db/changelog/
│   └── src/test/java/.../wms/
└── automation-simulator/        # introduced only in Phase 8
```

One Maven project/module for the WMS is enough initially; use the root structure when the simulator is added. Use one commit per completed study session (e.g. `day-24-putaway-checkpoint`); no disconnected throwaway daily projects. Write business terms and lab assumptions before implementing rules. A session advances only after its runnable deliverable and verification, not merely after reading.

## Functional scope and data model

Develop a deliberately bounded but genuinely functional WMS: inbound receiving, directed putaway, inventory movements and control, replenishment, outbound allocation/picking/packing/staging/shipping, and mock asynchronous automation. The following conceptual model is a starting point, refined as each phase implements its schema.

| Module | Core tables / aggregates | Key responsibility |
|---|---|---|
| Master data | warehouse, zone, location, sku, sku_uom, lpn | Validate site, physical location, product and handling-unit identities |
| Inbound | purchase_order, purchase_order_line, asn, asn_line, receipt, receipt_line, discrepancy | Expected versus actual stock, receipt disposition and atomic posting |
| Inventory | inventory_balance, inventory_movement, lot, serial, reservation | Current stock snapshot, immutable traceable movements, eligibility and reservations |
| Putaway | putaway_task, capacity reservation | Plan, assign and confirm eligible relocations |
| Replenishment | replenishment_policy, replenishment_task | Controlled reserve-to-pick relocation |
| Inventory control | cycle_count, count_entry, adjustment | Count, variance, explicit approval and audited correction |
| Outbound | sales_order, sales_order_line, reservation, wave, wave_order, pick_task | Reserve, group and physically pick order demand |
| Fulfillment | package, package_line, shipment, shipment_package | Traceable packaging, staging and shipment posting |
| Integration | outbox_event, inbox_event, external command/result metadata | Durable delivery, correlation, deduplication and recovery |
| Reporting and audit | read-only reports/views, audit_event | Explain operations and reconcile stock without silent mutation |

### Core consistency rules (mandatory throughout)

- Use exact base-unit quantities (`BigDecimal` / Oracle `NUMBER(p,s)`); unit conversions and tracking rules are explicit. Define precision/rounding and reject incompatible input; no binary floating-point quantities.
- Stock is scoped to the warehouse/site, location, SKU and applicable LPN/lot/serial/status. Enforce uniqueness even when tracking identifiers are absent; account for Oracle's null semantics (e.g. use a deliberately normalized non-null identity key with a reviewed uniqueness rule).
- No negative on-hand, reserved or eligible quantities. Available stock is the eligible on-hand quantity less active reservations; held, expired or otherwise restricted stock is not eligible for new allocation.
- Each stock-changing operation posts immutable movement(s) and updates the balance in the **same Oracle transaction**. Receipt/approved gain increases site total, shipment/approved loss decreases site total; internal transfers/putaway/replenishment/picking net to zero across the site. Any opening balance must be represented by a documented opening movement.
- Picking moves allocated stock to an order-bound physical location/LPN; it does not remove the stock from the warehouse. Stock leaves on shipping confirmation. Picked stock remains unavailable to other orders. Model reservation reallocation/consumption explicitly and reconcile reservation totals.
- Inventory status, task status and physical execution are distinct. Do not mark a physical action complete merely because a command was accepted. Task confirmation must verify valid current state, actor, physical source/destination and quantity.
- Capacity reservations and inventory reservations must be created/released atomically. Recheck eligibility and capacity at final execution. Start with a well-defined capacity unit (e.g. LPN slots), rather than mixing weight, volume and unit counts.
- Use Oracle database constraints for enforceable invariants, domain services for workflow policies, and stable lock ordering for contested updates. Prevent duplicate business commands with scoped idempotency keys backed by unique constraints, not only in-memory locks.
- Java owns the application workflows and transactional boundary. SQL/PLSQL implements deliberately selected data-intensive read/report/batch work. Avoid duplicating inventory mutation rules in multiple layers; never add hidden commits or ad hoc inventory edits to reporting packages.
- Kafka delivery and HTTP retries can duplicate messages or produce ambiguous results. Outbox/inbox design plus business idempotency ensures **one business effect**, not a claim of end-to-end exactly-once delivery.
- Apply site-scoped access, least privilege, auditing and approval from the beginning in design; implement full security hardening in Phase 10. Keep secrets outside source control; keep all integration synthetic.

### MVP limits and extension backlog

For the first 90 hours, choose explicit simplifications: flat handling units, same-site stock transfers, a defined small set of units and location types, deterministic allocation/putaway policies, whole-task putaway confirmation, and one order per shipment unless a partial-shipment policy is explicitly implemented. Preserve location and tracking consistency; do not silently simplify away accounting. Multi-site transfers, nested LPNs, multi-order shipments, wave optimization, labor management, kitting, yard management, real WCS hardware, and advanced operations are later extensions.

## Execution and daily study format

| Minutes | Activity |
|---:|---|
| 0–20 | WMS functional tutorial: terms, actors, decisions, process invariants |
| 20–35 | Java/Spring and Oracle technical tutorial; read relevant docs and inspect prior implementation |
| 35–75 | Incremental implementation: schema/SQL, domain logic, API and automated tests |
| 75–85 | Verification and deliberate failure/troubleshooting drill |
| 85–90 | Explain in English, write concise notes, update checklist and commit |

The daily bullets are **learning outcomes and mini-lab requirements**, not a claim that every complex task can be implemented from scratch in 40 minutes. Prepare small fixtures, reuse earlier services, keep the MVP bounded, and carry an unfinished task to the next available study block rather than marking it done. Adjust duration at each six-session checkpoint if necessary.

For every session, produce a detailed Joplin/Markdown note and concise recap. Include learning objectives, domain tutorial, Java/Oracle concept, assumptions, runnable lab, API/SQL evidence, automated test results, failure diagnosis, interview answers and references. Optional Anki TSV (`Front`, `Back`, `Tags`). Use the repository's [Technical Interview PREP Rule](../Technical_Interview_PREP_Rule.md) when running formal mock interviews.

**Completion rule:** explain the process, implement the agreed MVP slice, prove it using tests and Oracle evidence, diagnose one failure, document and commit. Don't copy code between sessions; extend the same system. Update status both in master index and the individual day section only after completion. Planned and actual dates are filled when scheduled and completed, respectively.

## Master index — Day 01 to Day 60

| Day | Status | Planned date | Functional / technical focus | Phase |
|---:|:---:|---|---|---:|
| 01 | ⬜ Upcoming | TBD | WMS architecture and bootstrap | 1 |
| 02 | ⬜ Upcoming | TBD | Warehouses, zones and locations | 1 |
| 03 | ⬜ Upcoming | TBD | SKU and units of measure | 1 |
| 04 | ⬜ Upcoming | TBD | LPNs and handling-unit master | 1 |
| 05 | ⬜ Upcoming | TBD | Database migrations and reference-data queries | 1 |
| 06 | ⬜ Upcoming | TBD | Checkpoint — master data and Oracle foundation | 1 |
| 07 | ⬜ Upcoming | TBD | Purchase orders and expected receipts | 2 |
| 08 | ⬜ Upcoming | TBD | Advanced shipping notices (ASN) | 2 |
| 09 | ⬜ Upcoming | TBD | Receiving document and validation | 2 |
| 10 | ⬜ Upcoming | TBD | Receiving LPN and stock identity | 2 |
| 11 | ⬜ Upcoming | TBD | Receiving discrepancies and disposition | 2 |
| 12 | ⬜ Upcoming | TBD | Checkpoint — post inbound stock atomically | 2 |
| 13 | ⬜ Upcoming | TBD | Inventory balances and stock status | 3 |
| 14 | ⬜ Upcoming | TBD | Inventory movement ledger and reconciliation | 3 |
| 15 | ⬜ Upcoming | TBD | Inventory transfers and ownership | 3 |
| 16 | ⬜ Upcoming | TBD | Lot, batch, expiry and serial tracking | 3 |
| 17 | ⬜ Upcoming | TBD | Holds, reservations and inventory eligibility | 3 |
| 18 | ⬜ Upcoming | TBD | Checkpoint — concurrent inventory consistency | 3 |
| 19 | ⬜ Upcoming | TBD | Putaway task creation and state machine | 4 |
| 20 | ⬜ Upcoming | TBD | Directed putaway selection strategies | 4 |
| 21 | ⬜ Upcoming | TBD | Capacity, restrictions and destination reservation | 4 |
| 22 | ⬜ Upcoming | TBD | Assignment and putaway execution | 4 |
| 23 | ⬜ Upcoming | TBD | Confirmation and inventory transfer | 4 |
| 24 | ⬜ Upcoming | TBD | Checkpoint — complete putaway and failure lab | 4 |
| 25 | ⬜ Upcoming | TBD | Replenishment policy and triggers | 5 |
| 26 | ⬜ Upcoming | TBD | Replenishment task generation and execution | 5 |
| 27 | ⬜ Upcoming | TBD | Cycle count planning and snapshots | 5 |
| 28 | ⬜ Upcoming | TBD | Count entries, recount and variance | 5 |
| 29 | ⬜ Upcoming | TBD | Controlled inventory adjustments | 5 |
| 30 | ⬜ Upcoming | TBD | Checkpoint — reconciliation and inventory control | 5 |
| 31 | ⬜ Upcoming | TBD | Sales orders and fulfillment demand | 6 |
| 32 | ⬜ Upcoming | TBD | Inventory reservations and atomic allocation | 6 |
| 33 | ⬜ Upcoming | TBD | Allocation strategy and stock rotation | 6 |
| 34 | ⬜ Upcoming | TBD | Deallocation, order changes and cancellation | 6 |
| 35 | ⬜ Upcoming | TBD | Wave planning and task eligibility | 6 |
| 36 | ⬜ Upcoming | TBD | Checkpoint — concurrent outbound planning | 6 |
| 37 | ⬜ Upcoming | TBD | Pick task generation and assignment | 7 |
| 38 | ⬜ Upcoming | TBD | Pick confirmation, short pick and exceptions | 7 |
| 39 | ⬜ Upcoming | TBD | Packing and handling units for shipment | 7 |
| 40 | ⬜ Upcoming | TBD | Shipment staging and readiness | 7 |
| 41 | ⬜ Upcoming | TBD | Shipping confirmation and order closure | 7 |
| 42 | ⬜ Upcoming | TBD | Checkpoint — full outbound and warehouse lifecycle | 7 |
| 43 | ⬜ Upcoming | TBD | Integration boundaries and contracts | 8 |
| 44 | ⬜ Upcoming | TBD | Local automation simulator and synchronous adapter | 8 |
| 45 | ⬜ Upcoming | TBD | Kafka producer and consumer integration | 8 |
| 46 | ⬜ Upcoming | TBD | Transactional outbox and publish reliability | 8 |
| 47 | ⬜ Upcoming | TBD | Inbox deduplication and safe completion | 8 |
| 48 | ⬜ Upcoming | TBD | Checkpoint — automation failures and recovery | 8 |
| 49 | ⬜ Upcoming | TBD | Oracle workload and SQL baseline | 9 |
| 50 | ⬜ Upcoming | TBD | Indexes, predicates and execution plans | 9 |
| 51 | ⬜ Upcoming | TBD | Oracle analytical SQL and operational reporting | 9 |
| 52 | ⬜ Upcoming | TBD | PL/SQL packages and reconciliation | 9 |
| 53 | ⬜ Upcoming | TBD | Bulk processing and data lifecycle | 9 |
| 54 | ⬜ Upcoming | TBD | Checkpoint — concurrency, performance and recovery | 9 |
| 55 | ⬜ Upcoming | TBD | API security, roles and audit controls | 10 |
| 56 | ⬜ Upcoming | TBD | Observability and operational diagnosis | 10 |
| 57 | ⬜ Upcoming | TBD | Expanded automated regression and contract testing | 10 |
| 58 | ⬜ Upcoming | TBD | Container deployment and environment configuration | 10 |
| 59 | ⬜ Upcoming | TBD | API documentation, architecture and support runbook | 10 |
| 60 | ⬜ Upcoming | TBD | Capstone — full WMS demonstration and review | 10 |

## Phase map and checkpoints

| Phase | Sessions | Theme | Acceptance target |
|---:|---|---|---|
| 1 | 01–06 | Architecture, Master Data and Oracle | Establish a runnable, Oracle-backed modular WMS, with reliable identities and validated master data. |
| 2 | 07–12 | Inbound and Receiving | Implement expected stock, arrival, discrepancy handling and atomic receiving into a controlled staging location. |
| 3 | 13–18 | Inventory Management | Establish authoritative stock balance and movement semantics, transfers and concurrency-safe inventory control. |
| 4 | 19–24 | Directed Putaway | Implement task lifecycle, destination rules, capacity and safe completion of physical relocations. |
| 5 | 25–30 | Replenishment and Inventory Control | Add replenishment, cycle counts and controlled adjustment/reconciliation workflows without compromising inventory integrity. |
| 6 | 31–36 | Sales Orders, Allocation and Wave Planning | Reserve eligible stock for outbound demand without changing physical on-hand or double allocating quantities. |
| 7 | 37–42 | Picking, Packing, Staging and Shipping | Complete the outbound physical workflow with traceable tasks, shipment confirmation and stock conservation. |
| 8 | 43–48 | Integration, Kafka and Automation Simulator | Simulate external ERP/WCS interactions with durable asynchronous delivery, explicit contracts and recoverable failures. |
| 9 | 49–54 | Oracle Performance, PL/SQL and Concurrency | Use realistic Oracle workloads to diagnose slow queries, contention and reconciliation while keeping mutation ownership clear. |
| 10 | 55–60 | Production Readiness and Capstone | Make the educational warehouse system explainable, secured, observable, repeatably deployable and testable. |

## Detailed study plan

## Phase 1 — Architecture, Master Data and Oracle (Days 01–06)

**Goal:** Establish a runnable, Oracle-backed modular WMS, with reliable identities and validated master data.

### Day 01 — WMS architecture and bootstrap ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Trace purchase-to-ship lifecycle and ownership boundaries among ERP, WMS, WCS/WES and operators. Decide what this lab simulates and what stays external.

#### Java / Spring / Oracle technical tutorial

Java 21, compatible Spring Boot 4.x starters, Maven, dependency injection, profiles, Actuator, Oracle JDBC and Docker Compose. Record architecture decisions.

#### Runnable mini-lab

Bootstrap the `wms-integration-lab` application and local Oracle; create the first Liquibase changelog and `/actuator/health`. Draw context and module diagrams; add a database integration smoke test.

#### Verification and acceptance evidence

Start from a clean database, apply the migration and confirm health plus a real Oracle connection. Document startup and version information.

#### Troubleshooting drill

Break the database connection or credentials; inspect health and logs, then restore connectivity without logging secrets.

#### English technical interview / review questions

What owns inventory versus physical execution? Why use a modular monolith initially?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 02 — Warehouses, zones and locations ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Define warehouse/site boundaries, zones, location types, status, location codes, capacity and site-specific uniqueness.

#### Java / Spring / Oracle technical tutorial

Map aggregates and references with JPA; use Oracle `NUMBER` identities/sequences, foreign keys, `NOT NULL`, unique constraints, DTO records and Liquibase.

#### Runnable mini-lab

Create `warehouse`, `zone`, `location` tables and APIs `POST /warehouses`, `POST /warehouses/{id}/zones`, `POST /zones/{id}/locations`, `GET /locations`; constrain location codes within a warehouse.

#### Verification and acceptance evidence

Demonstrate two warehouses with the same location code, reject duplicates within one warehouse, and inspect generated SQL and Oracle constraints.

#### Troubleshooting drill

Attempt to create a location for a nonexistent zone or with a duplicate key; return a domain error and retain database integrity.

#### English technical interview / review questions

Why scope location codes by warehouse? Which invariants belong in database constraints?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 03 — SKU and units of measure ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Define SKU master data, base unit, pack conversions, status and product handling requirements. Distinguish item identity from physical containers.

#### Java / Spring / Oracle technical tutorial

Validation, Java records, `BigDecimal`, exact `NUMBER(p,s)` quantities, mapping, repository queries and REST ProblemDetail. Model units as explicit values.

#### Runnable mini-lab

Create `sku` and `sku_uom`; expose `POST /skus`, `GET /skus/{id}`, `POST /skus/{id}/uoms`. Implement exact conversion to base UOM and inactive-item checks.

#### Verification and acceptance evidence

Prove conversion of cases to units, reject invalid or nonpositive conversion factors and duplicate SKU code; test fractional quantities deliberately.

#### Troubleshooting drill

Submit unsupported UOM and a conversion that exceeds precision; reject rather than round silently.

#### English technical interview / review questions

How do you prevent quantity precision bugs? Why should SKU be separate from inventory?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 04 — LPNs and handling-unit master ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Explain LPN, pallet, carton, tote, nested containers and physical identity. For the MVP support flat LPNs and reserve nesting for extension.

#### Java / Spring / Oracle technical tutorial

Entity lifecycle, enum persistence as strings, aggregate boundaries, uniqueness and associations. Use explicit status transitions and constraint-backed identifiers.

#### Runnable mini-lab

Create `lpn`, `lpn_type` or an equivalent type enum; expose `POST /lpns`, `GET /lpns/{code}`. Keep LPN creation separate from stock posting; document uniqueness scope.

#### Verification and acceptance evidence

Create and read an empty LPN; reject duplicate codes and invalid transitions. Verify no stock is produced by LPN creation.

#### Troubleshooting drill

Try to close a non-empty LPN or reuse an existing code; design explicit errors and test the rule.

#### English technical interview / review questions

When is an LPN an aggregate? What makes LPN status different from inventory availability?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 05 — Database migrations and reference-data queries ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Map relationships and operational queries for active locations, SKUs and eligible handling units; design controlled seed data.

#### Java / Spring / Oracle technical tutorial

Liquibase Oracle changelogs, indexes, explicit constraints, `ddl-auto=validate`, JPA projections, pagination, Oracle schema privileges; note Oracle DDL commit behavior.

#### Runnable mini-lab

Add deterministic reference-data seed changesets for a dedicated lab profile; implement paginated `GET /locations` and `GET /skus` with site and status filters; create an ERD.

#### Verification and acceptance evidence

Rebuild Oracle from scratch, rerun migrations safely, verify entity/schema alignment and deterministic paging.

#### Troubleshooting drill

Introduce a mapping/schema mismatch or failed migration in a throwaway schema; diagnose and restore cleanly, never modify deployed changesets.

#### English technical interview / review questions

Why not depend on Hibernate auto-update? What is the difference between a migration and a seed fixture?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 06 — Checkpoint — master data and Oracle foundation ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Explain the full master-data model and future inventory boundaries to a warehouse engineer.

#### Java / Spring / Oracle technical tutorial

Oracle integration tests with a compatible disposable Oracle instance/container; Spring Boot test slices, Testcontainers where supported, MockMvc and structured API errors.

#### Runnable mini-lab

Create fixture-backed integration tests for warehouse/location, SKU/UOM, LPN and invalid requests; publish ERD, README and setup/run instructions.

#### Verification and acceptance evidence

Execute tests against actual Oracle, not H2; verify duplicate, FK and validation errors; demonstrate fresh startup from documented steps.

#### Troubleshooting drill

Simulate a migration or uniqueness failure and document how to identify Oracle-level versus application-level causes.

#### English technical interview / review questions

What should be tested on Oracle rather than a mock? How do you keep tests isolated?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

## Phase 2 — Inbound and Receiving (Days 07–12)

**Goal:** Implement expected stock, arrival, discrepancy handling and atomic receiving into a controlled staging location.

### Day 07 — Purchase orders and expected receipts ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Understand inbound order ownership, expected SKU/quantity, supplier reference, lines and partial fulfillment; purchase order is an expectation, not stock.

#### Java / Spring / Oracle technical tutorial

Model `purchase_order` and `purchase_order_line` aggregates, business IDs, statuses, amount/quantity precision and DTO validation.

#### Runnable mini-lab

Implement `POST /purchase-orders`, `GET /purchase-orders/{id}` with synthetic suppliers and line data; unique external reference per site.

#### Verification and acceptance evidence

Create a multi-line PO and reject duplicate line identifiers, unknown SKUs and nonpositive quantities. Verify no stock was posted.

#### Troubleshooting drill

Send the same external PO twice; define conflict/idempotency behavior and test it.

#### English technical interview / review questions

How does an inbound order differ from physical receiving? Where should uniqueness be enforced?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 08 — Advanced shipping notices (ASN) ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Explain ASN/PO relationship, shipment reference, expected LPNs, arrival window and discrepancies between expected and actual goods.

#### Java / Spring / Oracle technical tutorial

Create a separate ASN aggregate with line references and state transitions. Use transactional validation and unique external shipment keys.

#### Runnable mini-lab

Implement `POST /asns`, `GET /asns/{id}`, `POST /asns/{id}/arrive` with PO and SKU checks; design a simple valid state progression.

#### Verification and acceptance evidence

Accept a partial ASN referencing a valid PO and reject invalid references; distinguish arrived from received status.

#### Troubleshooting drill

Submit an ASN that references a SKU absent from its PO; reject with an actionable error.

#### English technical interview / review questions

Why might one PO have multiple ASNs? What does arrival mean in a WMS?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 09 — Receiving document and validation ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Receiving validates physical arrival against ASN, quantity and staging location; define over/under receipt policy explicitly.

#### Java / Spring / Oracle technical tutorial

Introduce `receipt`, `receipt_line`, request records, domain service, locking/versioning for expected quantities, date/time and transactional validation.

#### Runnable mini-lab

Implement `POST /receipts` to create a draft against an arrived ASN and `POST /receipts/{id}/lines` with actual SKU, UOM, expected/actual quantity and staging location.

#### Verification and acceptance evidence

Draft a partial receipt and validate references, base UOM and receiving zone. Confirm draft creation does not affect inventory.

#### Troubleshooting drill

Attempt receipt at an inactive or wrong-warehouse location; ensure no partial writes.

#### English technical interview / review questions

What should be validated when drafting vs posting? How do you handle partial receiving?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 10 — Receiving LPN and stock identity ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Capture actual handling-unit identity, lot/expiry where relevant, receiving status and physical staging location.

#### Java / Spring / Oracle technical tutorial

Model receipt-line/LPN links, stock identity keys, required tracking attributes and FK checks; avoid exposing JPA entities in JSON.

#### Runnable mini-lab

Extend draft receipt lines with LPN assignment, tracking attributes and location; create or reuse an eligible empty LPN; document immutable business identifiers.

#### Verification and acceptance evidence

Receive two draft lines into different LPNs; reject inconsistent site, location or tracking information. Ensure draft remains unposted.

#### Troubleshooting drill

Try to associate a closed or already occupied incompatible LPN; reject safely.

#### English technical interview / review questions

What must be included in a stock identity? Why not infer lot or location from SKU alone?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 11 — Receiving discrepancies and disposition ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Handle shortage, overage, unexpected SKU, damage and inspection/hold decisions. Define configurable lab policies rather than claiming Catalyst behavior.

#### Java / Spring / Oracle technical tutorial

Exception records, validation result objects, explicit resolution states, audit fields and domain exceptions with ProblemDetail.

#### Runnable mini-lab

Implement discrepancy recording `GET /receipts/{id}/discrepancies`, resolution endpoint `POST /receipts/{id}/discrepancies/{d}/resolve`; require explicit disposition before posting invalid stock.

#### Verification and acceptance evidence

Show shortage and damage cases; verify accepted versus held quantities and audit decisions.

#### Troubleshooting drill

Attempt to post a receipt with an unresolved blocking discrepancy; verify no stock or status change.

#### English technical interview / review questions

Which exceptions block receipt posting? Why should adjustments require explicit justification?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 12 — Checkpoint — post inbound stock atomically ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Complete physical receiving: accepted units become staged stock, damaged/held units remain unavailable, PO/ASN progress reflects posted actuals.

#### Java / Spring / Oracle technical tutorial

Use Oracle transactions, `inventory_balance` and immutable `inventory_movement` initial tables, `@Transactional`, unique posting keys and deterministic state transitions.

#### Runnable mini-lab

Implement `POST /receipts/{id}/post`: create movement and balance rows/update balance, adjust receipt/ASN progress, and commit atomically; add inbound end-to-end integration test.

#### Verification and acceptance evidence

Trace PO → ASN → arrive → receipt → post; reconcile accepted plus held quantities with actuals and ledger; replay posting without duplicate stock.

#### Troubleshooting drill

Inject an exception between ledger insert and balance update; verify entire transaction rolls back and can be retried.

#### English technical interview / review questions

Where is the receipt transaction boundary? Why keep a movement ledger alongside balances?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

## Phase 3 — Inventory Management (Days 13–18)

**Goal:** Establish authoritative stock balance and movement semantics, transfers and concurrency-safe inventory control.

### Day 13 — Inventory balances and stock status ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Represent on-hand, allocated/reserved and available quantities; stock in hold/inspection is not allocatable. Define inventory identity by site, location, SKU, LPN and tracking attributes.

#### Java / Spring / Oracle technical tutorial

Use a canonical non-null stock key or constrained normalized identity; address Oracle null/unique semantics explicitly; use exact `NUMBER` and database check constraints.

#### Runnable mini-lab

Refine `inventory_balance`, add status and reservation amount, expose `GET /inventory?warehouseId=&sku=&location=&status=` and `GET /inventory/{id}` projections.

#### Verification and acceptance evidence

Seed available and held quantities, verify allocation cannot exceed on-hand and no stock identity duplicates occur (including absent lot/serial).

#### Troubleshooting drill

Insert a duplicate identity with nullable fields in an isolated schema; fix key design and test it.

#### English technical interview / review questions

Why is available stock not always equal to on-hand? What can nullable uniqueness fail to prevent?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 14 — Inventory movement ledger and reconciliation ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Understand immutable movement history, receipt, transfer, adjustment and shipment events; balances are current snapshots.

#### Java / Spring / Oracle technical tutorial

Model append-only `inventory_movement` with operation ID, source/destination, quantity, reason and timestamp. Store correlation/idempotency key; use service-level atomic updates.

#### Runnable mini-lab

Implement `GET /inventory/{id}/movements`; extend posting logic with movement types and SQL reconciliation query for opening plus deltas versus current balance.

#### Verification and acceptance evidence

Rebuild expected balances from posted movements and compare to snapshot; reject edit/delete through application endpoints.

#### Troubleshooting drill

Simulate a corrupted snapshot in a disposable fixture; detect mismatch and document controlled correction, not silent overwrite.

#### English technical interview / review questions

Why is a ledger useful in production support? How do you correct mistakes without rewriting history?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 15 — Inventory transfers and ownership ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Move stock between locations while preserving physical identity and quantities; distinguish relocation from stock adjustment.

#### Java / Spring / Oracle technical tutorial

Implement transactional transfer service, debit+credit within one commit, deterministic ordered row locks, and exact quantity validation.

#### Runnable mini-lab

Expose `POST /inventory/transfers` and `GET /inventory/transfers/{id}` for eligible same-site stock; create both movement legs with one operation ID. For MVP, reject cross-site transfers.

#### Verification and acceptance evidence

Move part of an LPN-free balance or whole tracked LPN per defined rules; reconcile source plus destination quantities and verify no negative source balance.

#### Troubleshooting drill

Request more units than available or fail halfway; verify no destination-only credit.

#### English technical interview / review questions

Why lock both endpoints? How does a transfer differ from an adjustment?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 16 — Lot, batch, expiry and serial tracking ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Handle traceability, lot-based stock, expiry eligibility and serial uniqueness. Choose whole-unit serialized movements; treat expiry dates as business dates.

#### Java / Spring / Oracle technical tutorial

Model lot and serial identity with constraints; `LocalDate` for expiry, `Instant` or timezone-aware event auditing; build FIFO/FEFO sort keys.

#### Runnable mini-lab

Add lot and serial master/stock links; extend receipt validation and inventory search for lot, expiration and serial; prevent reusing a serial in two active balances.

#### Verification and acceptance evidence

Receive two lots and trace one serial; verify expired stock is excluded from eligible queries and serial quantity rules hold.

#### Troubleshooting drill

Receive a duplicate serial or incompatible expiry date for an existing lot; reject without posting.

#### English technical interview / review questions

Why are FIFO and FEFO different? How do you preserve serial traceability during transfer?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 17 — Holds, reservations and inventory eligibility ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Differentiate quality hold, operational hold, reservation and physical stock. Define allowed status changes; hold must not silently invalidate a reservation.

#### Java / Spring / Oracle technical tutorial

Explicit state transitions, guard predicates, `@Version` or row locks, audit and transaction boundaries; model reservation references in preparation for allocation.

#### Runnable mini-lab

Implement `POST /inventory/{id}/hold`, `/release-hold` with reason and actor; expose eligible-stock query. If outstanding reservations exist, reject hold or require explicit release workflow.

#### Verification and acceptance evidence

Verify held stock remains on-hand but unavailable; ensure releasing a hold restores only entitled quantity.

#### Troubleshooting drill

Attempt conflicting hold and reservation changes; enforce deterministic rule without losing reserved quantity.

#### English technical interview / review questions

How does a hold affect available stock? Where should eligibility rules live?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 18 — Checkpoint — concurrent inventory consistency ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Explain the stock lifecycle including receipts, movement, holds and traceability; validate ledger invariants under concurrency.

#### Java / Spring / Oracle technical tutorial

Compare JPA optimistic `@Version` vs Oracle pessimistic row locking; real concurrent transactions using `ExecutorService`, bounded retry and stable lock ordering.

#### Runnable mini-lab

Test simultaneous transfers/holds or simulated competing debits using separate transactions and barriers. Record SQL and lock strategy ADR.

#### Verification and acceptance evidence

No negative stock, no duplicate movements; reconcile total site quantity and per-identity balances after concurrent tests.

#### Troubleshooting drill

Trigger optimistic conflict or lock timeout; document diagnosis, bounded retry and test outcomes.

#### English technical interview / review questions

When prefer pessimistic locking over optimistic locking? Why is a Java synchronized block insufficient across instances?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

## Phase 4 — Directed Putaway (Days 19–24)

**Goal:** Implement task lifecycle, destination rules, capacity and safe completion of physical relocations.

### Day 19 — Putaway task creation and state machine ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Create putaway work from staged eligible stock; define task statuses, priority, source, quantity, destination and ownership.

#### Java / Spring / Oracle technical tutorial

State machine with explicit commands and legal transitions, DTOs, task version, idempotent creation reference and FK validation.

#### Runnable mini-lab

Create `putaway_task`; implement `POST /putaway-tasks`, `GET /putaway-tasks/{id}`, `POST /putaway-tasks/{id}/cancel` with staged-stock validation.

#### Verification and acceptance evidence

Create one task from posted receipt stock, reject duplicate active task for same scope and reject invalid transitions.

#### Troubleshooting drill

Cancel already confirmed task; return explicit conflict and do not reverse posted stock implicitly.

#### English technical interview / review questions

What is the difference between planned and physical stock location? Why model tasks separately?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 20 — Directed putaway selection strategies ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Compare fixed SKU, nearest eligible location, consolidation and capacity-based selection. Define deterministic priority and tie-breaker rules.

#### Java / Spring / Oracle technical tutorial

Strategy pattern, dependency injection, pure decision functions, ordered candidates and explainable selection reasons. Use SQL prefilters and unit tests.

#### Runnable mini-lab

Implement `PutawayStrategy` with at least fixed-SKU and capacity/priority strategies; expose `POST /putaway-tasks/{id}/plan` returning ranked candidates and reasons.

#### Verification and acceptance evidence

Use synthetic candidate locations and assert repeatable chosen location; prove fallback when preferred location unavailable.

#### Troubleshooting drill

Provide no eligible destination; leave task unresolved with explicit reason, not guessed placement.

#### English technical interview / review questions

When is a rule engine unnecessary? How do you make destination recommendations explainable?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 21 — Capacity, restrictions and destination reservation ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Define capacity units appropriate to lab (e.g. LPN slots or base-unit capacity), blocked locations, zone/product restrictions and concurrent capacity contention.

#### Java / Spring / Oracle technical tutorial

Predicate validation, policy tables, transaction-safe `location_capacity` reservation or locked location rows; database guard constraints where possible.

#### Runnable mini-lab

Add eligibility checks and capacity reservations when assigning destination; expose `GET /locations/{id}/capacity`, and release on cancel/replan. Choose one consistent capacity unit.

#### Verification and acceptance evidence

Two tasks compete for one remaining slot; exactly one reserves capacity; test incompatible SKU and inactive zone rejection.

#### Troubleshooting drill

Fail after reserving a slot but before saving task assignment; verify rollback/reconciliation.

#### English technical interview / review questions

Why check capacity again at confirmation? How do you avoid oversubscription?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 22 — Assignment and putaway execution ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Assign task to operator, transition from created/planned to assigned/in progress; retain scan confirmation and planned-vs-actual destination.

#### Java / Spring / Oracle technical tutorial

Command handlers, actor identity placeholder, state machine guards, optimistic task version and audit entries.

#### Runnable mini-lab

Implement `POST /putaway-tasks/{id}/assign`, `/start`, and explicit `/replan` before completion. Require active assigned task and valid destination.

#### Verification and acceptance evidence

Assign/start once; reject unassigned actor and stale version; verify cancellation releases capacity if no movement happened.

#### Troubleshooting drill

Concurrent operator attempts to claim the same task; only one valid claim persists.

#### English technical interview / review questions

How do task ownership and safety differ from stock ownership? Why reject stale task transitions?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 23 — Confirmation and inventory transfer ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Confirm actual location and quantity; physically staged stock transitions to storage. For MVP require exact task quantity; partial confirmation is documented extension.

#### Java / Spring / Oracle technical tutorial

Reuse inventory transfer service inside task transaction; lock target/source in stable order, release capacity reservation or convert it to occupancy, deduplicate confirmations.

#### Runnable mini-lab

Implement `POST /putaway-tasks/{id}/confirm` requiring actor, actual source/destination and quantity; record ledger operation and final status atomically.

#### Verification and acceptance evidence

Correct confirmation moves stock once, reconciles capacity and ledger, and returns the same result for duplicate idempotency key.

#### Troubleshooting drill

Inject a crash after movement creation before task completion; verify rollback of all effects.

#### English technical interview / review questions

Why is confirmation not just a status update? How do you handle the same scan twice?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 24 — Checkpoint — complete putaway and failure lab ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Demonstrate expected stock arriving, being received into staging and stored through a directed putaway task.

#### Java / Spring / Oracle technical tutorial

Integration tests on Oracle for state transitions, lock conflicts, rollback and destination policy; produce a sequence diagram and operational runbook.

#### Runnable mini-lab

Test full PO/ASN → receipt → putaway plan → assigned → confirmed flow; test at least five failures: no location, capacity race, stale state, mismatched destination, duplicate confirmation.

#### Verification and acceptance evidence

Verify staging decreases, storage increases, ledger nets to zero for transfer, capacity reconciles, and final task status is completed.

#### Troubleshooting drill

Simulate task planned but destination becomes blocked; require replan rather than bypass validation.

#### English technical interview / review questions

When should a new destination be calculated? How would support diagnose a physically moved but unconfirmed LPN?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

## Phase 5 — Replenishment and Inventory Control (Days 25–30)

**Goal:** Add replenishment, cycle counts and controlled adjustment/reconciliation workflows without compromising inventory integrity.

### Day 25 — Replenishment policy and triggers ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Understand forward-pick versus reserve storage, min/max thresholds, available quantity, demand-driven vs threshold replenishment.

#### Java / Spring / Oracle technical tutorial

Define `replenishment_policy`, exact numeric thresholds, SQL aggregate queries and deterministic strategy conditions.

#### Runnable mini-lab

Implement `POST /replenishment-policies` and `GET /replenishment/candidates` for eligible pick locations below minimum, using available quantity and max target.

#### Verification and acceptance evidence

Test threshold at boundary, no replenishment above minimum, and held stock exclusion.

#### Troubleshooting drill

Configure min greater than max or incompatible zone; reject policy and leave existing state intact.

#### English technical interview / review questions

What drives replenishment? Why consider reservations when evaluating stock need?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 26 — Replenishment task generation and execution ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Create reserve-to-pick tasks, source selection, capacity checks and avoid duplicate open work.

#### Java / Spring / Oracle technical tutorial

Reuse task state machine and transfer service; define active task uniqueness/business key; use locking and idempotent generation.

#### Runnable mini-lab

Add `replenishment_task`; implement `POST /replenishment/tasks/generate`, `/assign`, `/confirm`, reusing relocation logic.

#### Verification and acceptance evidence

Generate one task per eligible policy/site, confirm it and verify pick-loc stock increases while reserve decreases.

#### Troubleshooting drill

Run generation twice concurrently; deduplicate or return existing task. Reject unavailable source stock.

#### English technical interview / review questions

Why reuse transfer logic but keep replenishment task semantics distinct?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 27 — Cycle count planning and snapshots ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Explain ongoing counts, location/SKU scope, expected quantities, blind counts and operational freeze policy. Choose version/snapshot-based conflict handling.

#### Java / Spring / Oracle technical tutorial

Create count plan, task and snapshot identity/version; use transactional reads and audit; define controlled state transitions.

#### Runnable mini-lab

Implement `POST /cycle-counts`, `POST /cycle-counts/{id}/start`, `GET /cycle-counts/{id}`; store snapshot privately, return scope without expected quantity for blind count.

#### Verification and acceptance evidence

Start count with correct site/location scope; validate count eligibility and snapshot version.

#### Troubleshooting drill

Move stock after count snapshot; flag stale snapshot instead of treating delta as a shortage.

#### English technical interview / review questions

What is blind counting? How do you distinguish a real discrepancy from a concurrent movement?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 28 — Count entries, recount and variance ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Record physical counts, compare against the correct snapshot, handle mismatch and recount thresholds.

#### Java / Spring / Oracle technical tutorial

Validation, count line records, exact variance calculation, repeat submission idempotency and authorization boundary.

#### Runnable mini-lab

Implement `POST /cycle-counts/{id}/entries`, `POST /cycle-counts/{id}/submit`, `POST /cycle-counts/{id}/request-recount`. Produce variance summary without posting adjustments automatically.

#### Verification and acceptance evidence

Show exact match and discrepancy; ensure serial/lot identities are validated and stale snapshots require review.

#### Troubleshooting drill

Submit duplicate count entry or inconsistent tracking; reject and preserve original submitted count.

#### English technical interview / review questions

Why should count submission not immediately mutate inventory?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 29 — Controlled inventory adjustments ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Explain adjustment reasons, approvals, loss/gain and audit; explicit adjustment changes total on-hand unlike transfer.

#### Java / Spring / Oracle technical tutorial

Application roles or simulated approval policy, immutable adjustment requests, atomic ledger+balance updates, negative-stock checks and idempotency.

#### Runnable mini-lab

Implement `POST /adjustments`, `/approve`, `/post`, `/reject`. Require reason, creator/approver separation for selected cases and record linked count ID.

#### Verification and acceptance evidence

Post approved gain/loss and verify variance, ledger delta and current balance; prohibit posting an unapproved request.

#### Troubleshooting drill

Try adjustment below reserved quantity or duplicate approval/post; reject or return prior result with no extra movement.

#### English technical interview / review questions

Why use separate approval and posting commands? How is an adjustment different from a transfer?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 30 — Checkpoint — reconciliation and inventory control ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Demonstrate replenishment, blind count, variance, approved adjustment and complete audit trail.

#### Java / Spring / Oracle technical tutorial

Oracle SQL reconciliation reports using CTEs/grouping, transaction integration tests and read-model projections; reconcile balances and task/capacity effects.

#### Runnable mini-lab

Expose `GET /reports/inventory-reconciliation` and a count variance report; seed one known discrepancy in an isolated test fixture. Publish count/replenishment diagrams.

#### Verification and acceptance evidence

Reconcile actual, expected and posted adjustment, confirm no unauthorized adjustments, and verify replenishment never changes site total.

#### Troubleshooting drill

Diagnose mismatched count snapshot or ledger balance; document investigation steps and correction policy.

#### English technical interview / review questions

Which records are authoritative during an inventory discrepancy? Why should reconciliation be read-only by default?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

## Phase 6 — Sales Orders, Allocation and Wave Planning (Days 31–36)

**Goal:** Reserve eligible stock for outbound demand without changing physical on-hand or double allocating quantities.

### Day 31 — Sales orders and fulfillment demand ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Understand external customer sales orders, lines, due dates, priorities, partial fulfillment and warehouse ownership boundaries.

#### Java / Spring / Oracle technical tutorial

Model `sales_order` and `sales_order_line`, order/line lifecycle, business identifiers and exact quantity; use record DTOs and validated site references.

#### Runnable mini-lab

Implement `POST /orders`, `GET /orders/{id}`, `GET /orders?status=&priority=`; support order acceptance and cancellation before allocation.

#### Verification and acceptance evidence

Create multiple lines and reject duplicate external order, invalid SKU, invalid site and nonpositive quantities; verify creation does not change inventory.

#### Troubleshooting drill

Submit the same external order twice or cancel after allocation; reject unsafe transition and preserve state.

#### English technical interview / review questions

When does a sales order become warehouse work? How is committed demand different from actual shipment?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 32 — Inventory reservations and atomic allocation ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Distinguish full/partial allocation, eligible balance, reserved amount, and available-to-promise within WMS scope.

#### Java / Spring / Oracle technical tutorial

Introduce `reservation` with order line, stock identity and quantity; lock balance and update reserved amount atomically; enforce application/database invariants.

#### Runnable mini-lab

Implement `POST /orders/{id}/allocate`, `GET /orders/{id}/reservations`, allocate available quantities against eligible stock and record shortages explicitly.

#### Verification and acceptance evidence

Allocate orders against shared stock and validate sum(reservation) equals reserved stock, on-hand unchanged, no negative eligibility.

#### Troubleshooting drill

Competing orders try to claim the final units, or one request retries after timeout; ensure no over-allocation.

#### English technical interview / review questions

Why should reservation and balance updates happen in one transaction? How do you prevent double allocation?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 33 — Allocation strategy and stock rotation ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Implement FIFO by receipt/stock age and FEFO by expiry; apply held/expired stock exclusion, site, lot and serial rules.

#### Java / Spring / Oracle technical tutorial

Define `AllocationStrategy` with deterministic SQL sort and tie-breakers, exact quantity split across stock identities, query indexes and strategy tests.

#### Runnable mini-lab

Add FIFO and FEFO allocation strategies (selectable per SKU/policy); expose allocation plan preview without mutations and authoritative execution endpoint.

#### Verification and acceptance evidence

Allocate across multiple lots and validate expiry and ordering, including equal sort keys. Preview may differ from execution and must be revalidated.

#### Troubleshooting drill

Make the preferred lot held or exhausted after preview; rerun eligibility during locked execution.

#### English technical interview / review questions

Why does a preview never guarantee allocation? When should FEFO be preferred?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 34 — Deallocation, order changes and cancellation ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Release reservations when accepted cancellation or reduced quantities; define restrictions when picking has started.

#### Java / Spring / Oracle technical tutorial

Explicit order states and reservation lifecycle; transactional release with idempotency and audit, consistent locking order.

#### Runnable mini-lab

Implement `POST /orders/{id}/release-allocation`, `/cancel`, with validation of active picking and already shipped amounts; retain reservation history instead of deleting records.

#### Verification and acceptance evidence

Release reservation and verify availability restored, on-hand unchanged, no duplicated release; deny cancellation after irreversible steps.

#### Troubleshooting drill

Replay cancellation or attempt release after pick task execution; respond safely and preserve stock.

#### English technical interview / review questions

How do reservations differ from physical inventory movements? Why retain reservation history?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 35 — Wave planning and task eligibility ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Group allocated orders into waves by site, shipping window, priority and sensible batching limits; distinguish planning from execution.

#### Java / Spring / Oracle technical tutorial

Model `wave`, `wave_order`, status and many-to-many membership with unique active assignment; SQL grouping, sorting, pagination and pure rule predicates.

#### Runnable mini-lab

Implement `POST /waves`, `POST /waves/{id}/orders`, `POST /waves/{id}/release` with deterministic eligibility and maximum order/line limit.

#### Verification and acceptance evidence

Create a wave from eligible orders, reject unallocated or duplicate order, and confirm wave release does not ship or adjust stock.

#### Troubleshooting drill

Two waves attempt to include the same order; enforce uniqueness and return conflict.

#### English technical interview / review questions

What makes a wave useful? How do you separate wave grouping from picking execution?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 36 — Checkpoint — concurrent outbound planning ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Show order acceptance, FIFO/FEFO allocation, shortage state, release and wave readiness; reconcile reservations against on-hand.

#### Java / Spring / Oracle technical tutorial

Oracle integration tests with parallel allocations and cancellation, explicit lock/transaction diagnostics, reservation reconciliation SQL.

#### Runnable mini-lab

Build full order → allocation → wave scenario using seeded inbound/putaway stock; implement `GET /reports/reservation-reconciliation`. Publish allocation ADR.

#### Verification and acceptance evidence

Demonstrate full/partial allocation, concurrent competition, valid release and wave membership; no over-reservation or stock decrement before pick.

#### Troubleshooting drill

Force allocation contention or stale order state; explain retry/replan behavior and verify no partial committed reservation set.

#### English technical interview / review questions

What are the key reservation invariants? How would you diagnose orders stuck in partial allocation?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

## Phase 7 — Picking, Packing, Staging and Shipping (Days 37–42)

**Goal:** Complete the outbound physical workflow with traceable tasks, shipment confirmation and stock conservation.

### Day 37 — Pick task generation and assignment ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Generate individual pick tasks from released waves/reservations; define source stock, pick quantity, destination tote/staging identity and operator assignment.

#### Java / Spring / Oracle technical tutorial

Model `pick_task` linked to reservation with unique task creation key and explicit states; reuse task transitions without merging distinct business rules.

#### Runnable mini-lab

Implement `POST /waves/{id}/generate-picks`, `GET /pick-tasks?waveId=...`, `POST /pick-tasks/{id}/assign` with idempotent generation.

#### Verification and acceptance evidence

Generate one pick per reservation or defined grouping, preserve order/site/lot/serial link, verify repeat call doesn't duplicate work.

#### Troubleshooting drill

Request generation for an unreleased wave or concurrently generate the same picks; reject/reuse consistently.

#### English technical interview / review questions

Why is a pick task not the inventory reservation itself? How do you prevent duplicate tasks?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 38 — Pick confirmation, short pick and exceptions ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Confirm actual picked quantity and scan source; handle shortage via short-pick, reallocation or supervisor review. Picked goods remain on-hand until shipment.

#### Java / Spring / Oracle technical tutorial

Reuse movement ledger and task transaction; model picked/staged as reserved stock with order association or an equivalent explicit picked-state identity; ensure reservation moves/consumes consistently.

#### Runnable mini-lab

Implement `POST /pick-tasks/{id}/confirm`, `/short-pick`; transfer actual units to order-bound pick/staging LPN, reconcile reservation and task; release or retain shortage according to policy.

#### Verification and acceptance evidence

Confirm full pick once, simulate short pick, check total on-hand unchanged, picked stock unavailable to other orders and remaining reservation correct.

#### Troubleshooting drill

Confirm wrong lot/LPN or replay same pick; reject mismatch and prevent duplicate stock transfer.

#### English technical interview / review questions

Why retain order ownership of picked stock? What should happen when physical stock is less than expected?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 39 — Packing and handling units for shipment ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Consolidate picked merchandise into shipment cartons, capture quantity and package identifier; enforce order/lot traceability and package sealing.

#### Java / Spring / Oracle technical tutorial

Model `package` and `package_line`, immutable sealed status, aggregate validations, unique container code and idempotent pack commands.

#### Runnable mini-lab

Implement `POST /packages`, `POST /packages/{id}/lines`, `POST /packages/{id}/seal`; require actual-picked quantity and prevent double packing.

#### Verification and acceptance evidence

Pack multiple picked lines, reject excess or unrelated items, verify sealed packages cannot be changed implicitly.

#### Troubleshooting drill

Attempt to pack same picked units into two packages concurrently; protect available-to-pack quantity.

#### English technical interview / review questions

How should package content relate to LPN and pick ledger? Why is pack validation separate from shipment posting?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 40 — Shipment staging and readiness ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Group packages into shipment, validate destination order, shipping readiness and dispatch lane/staging location; handle partial shipment explicitly or reject for MVP.

#### Java / Spring / Oracle technical tutorial

Create `shipment` and `shipment_package` with state gates, references and transaction-safe membership. Use readiness service and query projections.

#### Runnable mini-lab

Implement `POST /shipments`, `POST /shipments/{id}/packages`, `POST /shipments/{id}/stage` and `GET /shipments/{id}/readiness`; for MVP define one order per shipment.

#### Verification and acceptance evidence

Stage a sealed, complete package to valid staging location; verify every package is included once and unresolved pick shortage blocks readiness unless allowed policy is explicit.

#### Troubleshooting drill

Attempt staging unsealed package or shipment with incomplete required quantities; return detailed readiness failures.

#### English technical interview / review questions

What is the difference between staged, ready and shipped? How do you handle partial fulfillment?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 41 — Shipping confirmation and order closure ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Confirm physical dispatch, deduct shipped stock and fulfill sales order quantities; avoid decrementing stock twice during pick and ship.

#### Java / Spring / Oracle technical tutorial

Atomic `SHIP` ledger delta, balance decrement, reservation finalization, shipment state and order progress; unique dispatch/idempotency key and stable lock ordering.

#### Runnable mini-lab

Implement `POST /shipments/{id}/confirm` to post inventory outflow and finalize fulfilled quantities; add `GET /orders/{id}/fulfillment`.

#### Verification and acceptance evidence

Ship complete order and trace receipts through all movements; picked stock is deducted exactly once at shipment, reservations cleared and shipment closed.

#### Troubleshooting drill

Inject failure between inventory decrement and shipment state update, then retry; verify rollback and exactly-once business effect.

#### English technical interview / review questions

At which point does stock leave the warehouse system? How do you distinguish picked from shipped quantity?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 42 — Checkpoint — full outbound and warehouse lifecycle ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Demonstrate received stock → putaway → reservation → wave → pick → pack → stage → ship with traceability and operational errors.

#### Java / Spring / Oracle technical tutorial

Real Oracle end-to-end integration tests and test fixtures, API documentation, SQL reconciliation across inbound and outbound.

#### Runnable mini-lab

Build executable scenario in integration tests and a repeatable API demo; cover full fulfillment, shortage exception, duplicate confirmation and invalid cancellation.

#### Verification and acceptance evidence

Starting on-hand + receipts + adjustments − shipped = ending on-hand at site; transfers net to zero; package/order quantities and ledger agree.

#### Troubleshooting drill

Investigate a shipment ready but not posted scenario; distinguish physical dispatch, API timeout and failed transaction without inventing completion.

#### English technical interview / review questions

How would support reconcile a shipment mismatch? What are the most important lifecycle invariants?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

## Phase 8 — Integration, Kafka and Automation Simulator (Days 43–48)

**Goal:** Simulate external ERP/WCS interactions with durable asynchronous delivery, explicit contracts and recoverable failures.

### Day 43 — Integration boundaries and contracts ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Define ERP command and WMS ownership, WCS/WES physical work responsibilities, acknowledgements and business vs transport events. Use independent synthetic contracts only.

#### Java / Spring / Oracle technical tutorial

Ports/adapters, event envelope, event version, command/ack IDs, correlation/causation IDs, compatibility policy and contract tests.

#### Runnable mini-lab

Document an assumed `PutawayRequested` command and `PutawayCompleted`/`PutawayRejected` result with JSON schemas/OpenAPI or AsyncAPI; implement command adapter interface.

#### Verification and acceptance evidence

Validate synthetic examples and schema, optional vs required fields and correlation. Define which system owns task state and accepts result.

#### Troubleshooting drill

Feed unknown schema version or missing correlation ID; quarantine/reject rather than infer missing fields.

#### English technical interview / review questions

When is a command different from an event? Which side is source of truth for inventory?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 44 — Local automation simulator and synchronous adapter ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Simulate external physical executor without real machinery; define accepted, rejected, pending and result states independently from WMS task state.

#### Java / Spring / Oracle technical tutorial

Separate simulator app/module, Spring HTTP client, connection/read timeout, bounded retry, idempotent command endpoint and correlation logging.

#### Runnable mini-lab

Build local `automation-simulator` (separate process) with `POST /automation/commands`, `GET /automation/commands/{id}`; WMS adapter sends a synthetic putaway command and stores external ID.

#### Verification and acceptance evidence

Simulate success/timeout/rejection; acceptance alone must not confirm physical movement; duplicate command ID returns prior acceptance.

#### Troubleshooting drill

Simulator commits command but client times out; retry same ID and verify one simulated action.

#### English technical interview / review questions

What does an HTTP 200 establish? How do you prevent reissuing a command after ambiguous timeout?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 45 — Kafka producer and consumer integration ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Understand asynchronous command/event flow and at-least-once assumptions; choose topic/key by task for ordering within a partition, not global ordering.

#### Java / Spring / Oracle technical tutorial

Kafka Docker Compose profile, producer/consumer configuration, event serialization, consumer groups, partitions and offset/error handling. Keep domain independent of Kafka.

#### Runnable mini-lab

Publish synthetic `putaway.requested` events and consume `putaway.completed` in a local simulator flow. Start with explicit test fixture, not unsafe direct dual writes on actual posting.

#### Verification and acceptance evidence

Demonstrate event travel, key/correlation, simulator result and no automatic mutation until validated handler is attached.

#### Troubleshooting drill

Stop a consumer, publish and restart; verify pending event is processed. Test malformed message handling without infinite poison retries.

#### English technical interview / review questions

What does at-least-once delivery imply? How does partition key choice affect ordering?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 46 — Transactional outbox and publish reliability ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Ensure task creation/state change and pending command record commit together even if broker is unavailable.

#### Java / Spring / Oracle technical tutorial

Create Oracle `outbox_event` table, stable event ID, status, timestamps, lease/retry fields and publisher; transaction-bound persistence; publish then mark sent; acknowledge duplicate risk.

#### Runnable mini-lab

Integrate task request with outbox insert in the same Oracle transaction; build bounded polling publisher, retry/backoff and failed-event monitoring. Use safe claim logic for multiple workers or one worker for MVP.

#### Verification and acceptance evidence

Stop Kafka during task creation, inspect pending outbox, restart and publish; demonstrate no event for rolled-back task and duplicate publication is tolerated.

#### Troubleshooting drill

Crash after publish before marking sent; replay same event ID and verify downstream handles duplicate.

#### English technical interview / review questions

Why does an outbox solve database/broker dual write? Why is it not exactly-once delivery?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 47 — Inbox deduplication and safe completion ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Process simulator result once at business level, validate task state, correlation and actual destination/quantity, keep unexpected results visible.

#### Java / Spring / Oracle technical tutorial

Oracle `inbox_event` unique source+event ID; transactional consumption and state mutation; acknowledge after commit; duplicate is no-op; use explicit retry/DLQ strategy.

#### Runnable mini-lab

Wire completed event to existing putaway confirmation service with validated payload; record inbox and movement/task updates atomically; add rejection path and DLQ/query for bad data.

#### Verification and acceptance evidence

Replay completion event twice and confirm movement once; reject wrong task, invalid destination and mismatched correlation. Verify failed handler rolls back inbox state.

#### Troubleshooting drill

Crash after commit before Kafka offset acknowledgement; redelivery is safely deduplicated.

#### English technical interview / review questions

Where should inbox record and side effect be committed? Why does message ID alone not replace business idempotency?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 48 — Checkpoint — automation failures and recovery ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Operate simulated WMS/automation integration under delays, duplicates, rejections and physically completed-but-logically-pending conditions.

#### Java / Spring / Oracle technical tutorial

Integration tests with Kafka and Oracle (containers or dedicated local profile), outbox/inbox reconciliation, structured logs and retry controls; define manual recovery with approval.

#### Runnable mini-lab

Implement read-only `GET /integration/events?status=`, `GET /integration/tasks/{id}/status`, and controlled replay of eligible failed event; produce sequence diagram and runbook.

#### Verification and acceptance evidence

Repeat four scenarios: broker down, duplicate completion, malformed event/DLQ, delayed confirmation. Inspect event IDs, task state and ledger; no duplicate stock effect.

#### Troubleshooting drill

Simulate result received after task cancellation or conflict; route to review rather than blindly applying or issuing physical action.

#### English technical interview / review questions

How would you reconcile a physical execution result with WMS state? When should automatic retry stop?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

## Phase 9 — Oracle Performance, PL/SQL and Concurrency (Days 49–54)

**Goal:** Use realistic Oracle workloads to diagnose slow queries, contention and reconciliation while keeping mutation ownership clear.

### Day 49 — Oracle workload and SQL baseline ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Identify high-value warehouse queries: eligible inventory, many open tasks, aging shipments, reservation lookups, and movement history.

#### Java / Spring / Oracle technical tutorial

Oracle SQL profiling with SQL Developer or SQLcl, controlled seed volumes, elapsed time, bind variables and query result correctness; distinguish app and DB latency.

#### Runnable mini-lab

Create synthetic workload generator with configurable row counts (e.g. 10k → 100k where local resources permit); baseline five representative queries and API response times.

#### Verification and acceptance evidence

Save SQL, execution times, dataset sizes and expected results; compare repeat runs without claiming production benchmarks.

#### Troubleshooting drill

Introduce an unbounded listing or N+1 association query; detect SQL count/latency and fix with projections/pagination.

#### English technical interview / review questions

Why measure with realistic distributions and bind variables? What makes a benchmark reproducible?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 50 — Indexes, predicates and execution plans ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Understand common WMS filters by site, SKU, location, status and creation time; weigh indexes against write cost.

#### Java / Spring / Oracle technical tutorial

Oracle B-tree/composite indexes, selectivity, predicate order, execution plans with `EXPLAIN PLAN` and `DBMS_XPLAN` as privileges allow; inspect actual cursor statistics if feasible.

#### Runnable mini-lab

Tune two slow inventory/task queries, design indexes with Liquibase, compare full scan vs index access under representative data; keep correctness identical.

#### Verification and acceptance evidence

Record before/after plans, timings and index definition; compare selective and nonselective filters, avoid forcing indexes without evidence.

#### Troubleshooting drill

Add an index that fails to help because the predicate is nonsargable or selectivity poor; analyze and improve.

#### English technical interview / review questions

Why is an index scan not always better than a full scan? Which columns belong first in a composite index?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 51 — Oracle analytical SQL and operational reporting ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Report inventory aging, task backlog, fulfillment trends, shortages and source-level discrepancies; define metrics and units explicitly.

#### Java / Spring / Oracle technical tutorial

Use Oracle CTEs, `ROW_NUMBER`, `RANK`, `DENSE_RANK`, `LAG`, analytic `SUM`, grouping and Oracle date/time operations.

#### Runnable mini-lab

Create read-only SQL views/queries for oldest stock per SKU, top pending tasks per warehouse and daily received/shipped units; expose paginated reports where useful.

#### Verification and acceptance evidence

Compare analytics against hand-calculated synthetic examples; validate ties and stable ordering; avoid aggregating incompatible units/SKUs without a defined metric.

#### Troubleshooting drill

Introduce a join that multiplies rows and inflates totals; diagnose cardinality and correct the grouping.

#### English technical interview / review questions

How do analytical functions differ from GROUP BY? Why does a fan-out join distort inventory totals?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 52 — PL/SQL packages and reconciliation ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Design database-side reconciliation as a read-only/reporting process, not a second hidden inventory mutation path.

#### Java / Spring / Oracle technical tutorial

Create PL/SQL package spec/body, typed parameters, cursors, exception handling and JDBC invocation. Define caller-managed transaction policy; no hidden COMMIT in reusable procedures.

#### Runnable mini-lab

Build `pkg_wms_reconciliation` to compare ledger-derived balances against snapshots for a site/date range and return report rows/counters; call via JDBC or Spring JDBC, not ORM for the report.

#### Verification and acceptance evidence

Use known mismatches in disposable fixtures; assert package output matches SQL baseline and no balance changes occur.

#### Troubleshooting drill

Pass invalid site or malformed range; emit clear application error; verify no swallowed exceptions or partial state updates.

#### English technical interview / review questions

When is PL/SQL a good fit compared with Java? Who should own commit/rollback in a reusable database routine?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 53 — Bulk processing and data lifecycle ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Import large synthetic master-data sets safely, keep error rows visible, and distinguish operational data retention from movement audit requirements.

#### Java / Spring / Oracle technical tutorial

Staging tables, set-based `MERGE` with deduplicated source, `BULK COLLECT`/`FORALL` where useful, batch sizes and caller-controlled transactions; optional partitioning theory only after version/edition support review.

#### Runnable mini-lab

Implement a controlled synthetic master-data import using staging + validation report + set-based merge; add PL/SQL bulk exercise and compare a set-based operation with row-by-row processing.

#### Verification and acceptance evidence

Import repeated batch without duplicate item identities; document rejected rows, elapsed time and commit boundaries.

#### Troubleshooting drill

Feed duplicate source keys that make a MERGE ambiguous; deduplicate/validate before merging and verify deterministic result.

#### English technical interview / review questions

Why can MERGE fail with duplicate source matches? When is set-based SQL preferable to PL/SQL loops?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 54 — Checkpoint — concurrency, performance and recovery ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Test competing allocators, putaway capacity and shipment confirmation under workload; diagnose lock contention, deadlock risk and slow queries.

#### Java / Spring / Oracle technical tutorial

Oracle lock waits and transaction isolation, ordered locks, optimistic retries, bounded timeouts, connection pool measurements; use permitted diagnostics and no privileged/shared-environment changes.

#### Runnable mini-lab

Run repeatable concurrent test across real transactions, capture throughput/latency/error rates and reconciliation results. Publish ADR for locking and performance evidence.

#### Verification and acceptance evidence

Verify balances/reservations and capacity invariants after load runs; show before/after query plan for at least one tuned query and clean retry behavior.

#### Troubleshooting drill

Demonstrate inconsistent lock acquisition in a disposable test then fix ordering; identify transient retryable errors and nonretryable business conflicts.

#### English technical interview / review questions

How do you distinguish contention from inefficient SQL? When should the caller retry a failed transaction?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

## Phase 10 — Production Readiness and Capstone (Days 55–60)

**Goal:** Make the educational warehouse system explainable, secured, observable, repeatably deployable and testable.

### Day 55 — API security, roles and audit controls ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Define warehouse operator, supervisor, integration service and read-only roles; enforce site-scoped authorization and approval for sensitive adjustments.

#### Java / Spring / Oracle technical tutorial

Spring Security, authenticated local lab identities, role/permission checks at service boundary, audit actor from security context, DTO validation and secrets via environment configuration.

#### Runnable mini-lab

Protect mutating endpoints and read scope, add integration credential for simulator, enforce adjustment approval separation, and record audit events without secrets.

#### Verification and acceptance evidence

Test unauthorized/forbidden access, cross-site attempts, approved command and audit log; verify credentials are not checked into Git.

#### Troubleshooting drill

Attempt cross-site task confirmation or self-approved restricted adjustment; reject without effects.

#### English technical interview / review questions

Why are URL authentication and object-level authorization both required? What audit fields matter?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 56 — Observability and operational diagnosis ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Define operational signals for pending tasks, stock mismatches, integration lag, outbox backlog and failures; distinguish business alerts from infrastructure health.

#### Java / Spring / Oracle technical tutorial

Actuator, Micrometer, structured logs and correlation IDs across API/Oracle/Kafka; safe redaction; basic dashboards/log queries, health/readiness distinction.

#### Runnable mini-lab

Instrument API latency/error counts, task completion duration and outbox backlog age/size; add metrics and example diagnostic queries; document alerts as thresholds for lab only.

#### Verification and acceptance evidence

Inject broker timeout or failed transaction and identify it using correlation and metrics; verify normal metrics do not expose sensitive data or high-cardinality raw IDs.

#### Troubleshooting drill

Disable broker and observe health versus readiness behavior; document when to stop accepting work versus buffer commands.

#### English technical interview / review questions

Why do correlation IDs matter across async boundaries? Which metrics reveal stuck work?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 57 — Expanded automated regression and contract testing ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Verify end-to-end business invariants with normal and exceptional flows, not only happy-path API codes.

#### Java / Spring / Oracle technical tutorial

JUnit, Mockito for pure service/policy tests; Spring Boot/Oracle integration tests; Kafka contract/recovery tests; parameterized test matrix and deterministic fixture creation.

#### Runnable mini-lab

Add regression suite for receipt/putaway/replenish/count/allocate/pick/pack/ship; test transaction rollback, idempotency, authorization, invalid states and duplicate event handling.

#### Verification and acceptance evidence

Run suite from clean Oracle/Kafka setup; capture pass/fail and test coverage of required scenarios (not a numeric coverage target alone).

#### Troubleshooting drill

Break one business rule intentionally in an isolated branch or test double, confirm regression catches it and restore.

#### English technical interview / review questions

Which tests require actual Oracle or Kafka? How do you prevent flaky concurrency tests?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 58 — Container deployment and environment configuration ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Package WMS and simulator locally as distinct processes; establish startup order, database migration process, secrets and failure/restart behavior.

#### Java / Spring / Oracle technical tutorial

Dockerfiles and Compose profiles, environment variables, health checks, non-root app container where feasible, resource limits, Liquibase single-writer migration approach and CI build/test.

#### Runnable mini-lab

Create reproducible compose setup for app, Oracle, Kafka and simulator; document supported prerequisites and container credentials; add CI workflow or local equivalent.

#### Verification and acceptance evidence

Start clean environment from instructions, restart app/broker, observe pending work recovery and durable database state. Confirm no hardcoded secrets.

#### Troubleshooting drill

Start with invalid schema or missing Kafka configuration; fail predictably and surface actionable diagnostics.

#### English technical interview / review questions

Why separate migration from runtime startup in multi-instance deployment? How do profiles isolate environments?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 59 — API documentation, architecture and support runbook ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Document every critical workflow, stock/ledger semantics, assumptions, state transitions and known limitations. Explain how operations staff can investigate without directly rewriting balances.

#### Java / Spring / Oracle technical tutorial

OpenAPI schema/examples, architecture and sequence diagrams, ADRs, ERD, structured exception documentation, SQL inspection scripts and runbooks.

#### Runnable mini-lab

Publish README, API contract, ERD, diagrams, synthetic fixture instructions, event contract and incident runbook; review README with fresh setup and English technical explanation.

#### Verification and acceptance evidence

Trace an order from PO to shipment using documented API examples, SQL and logs; verify all commands and examples match implemented endpoints.

#### Troubleshooting drill

Have a reader follow the runbook for duplicate automation event or stuck putaway; correct missing prerequisites or ambiguous recovery steps.

#### English technical interview / review questions

Which assumptions are lab-only? How do you document supported recovery operations without encouraging ad hoc database fixes?

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

### Day 60 — Capstone — full WMS demonstration and review ⬜

**Planned date:** _TBD_  
**Actual completion:** _TBD_

#### Learning objectives and functional tutorial

Demonstrate two complete flows: inbound through putaway/replenishment and outbound through shipment, plus controlled adjustment and automation recovery. Explain limitations relative to actual warehouse systems.

#### Java / Spring / Oracle technical tutorial

Run final real-Oracle and Kafka tests, performance report, architecture review, failure recovery, secure operation and interview-style walkthrough.

#### Runnable mini-lab

Produce a repeatable demo script using synthetic data, tagged Git checkpoint, final notes and backlog. Show one injected failure recovered without duplicate side effects.

#### Verification and acceptance evidence

All acceptance criteria pass: quantities reconcile, tasks and reservations are consistent, traceability, duplicate events safe, unauthorized operations denied, clean startup and reproducible demo.

#### Troubleshooting drill

Simulate reported physical movement with pending WMS confirmation and reconcile via supported workflow; explain why not manually mark task completed without evidence.

#### English technical interview / review questions

Explain transaction and integration boundaries, Oracle tuning decisions, and how you would evolve modular monolith into services if justified.

#### Done when

- [ ] Explain today's WMS process, rules, assumptions and technical mechanism in English.
- [ ] Implement the runnable mini-lab in the evolving codebase, including applicable Liquibase migrations or SQL/PLSQL and tests.
- [ ] Demonstrate the verification evidence on the target local setup; use actual Oracle for database-dependent behaviors.
- [ ] Reproduce and diagnose the failure, record the fix or recovery policy, update the study note and commit.

## API conventions and progression

Use base namespace `/api/v1` (daily endpoint names above omit the common prefix). Treat endpoints as proposed lab APIs, not Catalyst APIs. Keep transport DTOs separate from JPA entity graphs; use validation, consistent status codes, ProblemDetail responses and explicit commands for actions rather than unsafe generic status updates. Use request correlation IDs; for repeatable mutating operations define an idempotency key scope, request hash and stored/recoverable outcome. Reusing a key with conflicting payload is a conflict. Verify authorization, state and ownership inside the application service.

| Phase | Representative interfaces |
|---:|---|
| 1 | `/warehouses`, `/zones/{id}/locations`, `/skus`, `/lpns`, `/actuator/health` (Actuator is outside API namespace) |
| 2 | `/purchase-orders`, `/asns/{id}/arrive`, `/receipts/{id}/lines`, `/receipts/{id}/post` |
| 3 | `/inventory`, `/inventory/{id}/movements`, `/inventory/transfers`, `/inventory/{id}/hold` |
| 4 | `/putaway-tasks/{id}/plan`, `/assign`, `/start`, `/confirm`, `/cancel` |
| 5 | `/replenishment/tasks/generate`, `/cycle-counts/{id}/submit`, `/adjustments/{id}/approve`, `/post` |
| 6 | `/orders/{id}/allocate`, `/reservations` (order-scoped), `/release-allocation`, `/waves/{id}/release` |
| 7 | `/waves/{id}/generate-picks`, `/pick-tasks/{id}/confirm`, `/packages/{id}/seal`, `/shipments/{id}/confirm` |
| 8 | `/integration/events`, `/integration/tasks/{id}/status`, synthetic simulator commands and Kafka events |
| 9 | `/reports/inventory-reconciliation`, reservation and operational reports; Oracle package and SQL scripts |
| 10 | Security-scoped existing operations, health/metrics, complete documented demo |

Write an API contract when each module is introduced; document JSON bodies, response states and failure codes. Do not implement endpoints in advance solely to match this table.

## Oracle lab requirements

- Record database version, edition, Oracle JDBC driver, schema user, application connection defaults and test setup. Use a separate lab schema/user; avoid privileged/system users for application runtime.
- Use Liquibase migrations with reviewed Oracle-compatible types, precision, sequences/identities (choose one approach for core keys), named constraints and explicit indexes. Keep setup scripts reproducible from a blank schema. Validate rollback/recovery planning for migrations; Oracle DDL can implicitly commit, so do not assume a failed migration is fully transactional.
- Keep business mutations and decisions in explicit Java services with documented Oracle transaction boundaries. Use Oracle SQL and PL/SQL where it provides genuine reporting, reconciliation or batch-processing value; compare with the equivalent Java approach.
- SQL evidence should include sample data, reproducible queries, expected result, actual result and environment. Use real Oracle tests for locking, precision, null semantics, constraints and query correctness. Use explain plans and actual cursor statistics only with appropriate privileges, with `DBMS_XPLAN` as available.
- Do not require Oracle Enterprise-only options merely to finish the lab. Partitioning, advanced monitoring options and similar features are optional concepts subject to the local edition, version and licensing.

## Capstone acceptance criteria — Day 60

- [ ] Clean Oracle migration and reproducible local environment; compatible Java/Spring dependency and database versions recorded.
- [ ] A synthetic purchase order and ASN can become a posted receipt; accepted/held stock distinctly represented and no double posting.
- [ ] A directed putaway task reserves eligible capacity, confirms the correct movement and handles cancellation/replan.
- [ ] Inventory balances agree with immutable movements; transfers, picking and replenishment conserve warehouse total; adjustments are explicitly approved and auditable.
- [ ] Lot/serial tracking, holds and stock eligibility work according to documented lab assumptions.
- [ ] Cycle-count variance and controlled reconciliation are demonstrated without silently rewriting inventory history.
- [ ] An accepted sales order reserves eligible stock using FIFO/FEFO as appropriate; concurrent allocations cannot over-reserve; wave and pick work are generated once.
- [ ] Full outbound path completes through pick, pack, stage and shipment; picked units remain on-hand until shipment confirms them out of the warehouse; shipping duplicate does not decrement again.
- [ ] Synthetic automation command and result move through Kafka/outbox/inbox; demonstrate broker unavailable, duplicate result, rejected result, and delayed completion without double business side effects.
- [ ] Oracle-backed automated tests cover domain rules, transaction rollback, concurrency, duplicate commands/messages and authorization. Use a dedicated lab setup if a container is unavailable.
- [ ] At least two Oracle query tuning examples and a PL/SQL reconciliation package are demonstrated with correct results, measurable evidence and documented tradeoffs.
- [ ] Observability and secure configuration support diagnosis using correlation, task state, integration state and read-only SQL evidence.
- [ ] README, API docs, ERD, sequence diagrams, lab assumptions, ADRs and runbook are complete; deliver a repeatable synthetic demo and final English architecture walkthrough.

## Recommended reference sources

Review the official docs for the exact versions selected at Day 01; the list is for study, not evidence of compatibility.

- Oracle Database: https://docs.oracle.com/en/database/oracle/oracle-database/
- Oracle Database 19c documentation: https://docs.oracle.com/en/database/oracle/oracle-database/19/
- Java documentation: https://docs.oracle.com/en/java/
- Spring Boot: https://docs.spring.io/spring-boot/
- Spring Data JPA: https://docs.spring.io/spring-data/jpa/reference/
- Spring Security: https://docs.spring.io/spring-security/reference/
- Liquibase: https://docs.liquibase.com/
- Apache Kafka: https://kafka.apache.org/documentation/
- Testcontainers: https://java.testcontainers.org/
- OpenAPI: https://spec.openapis.org/
- WMS functional concepts: public introductory material on warehouse receiving, putaway, inventory, replenishment, order fulfillment and cycle counting. Use authorized product training for Catalyst-specific workflows only; clearly separate verified implementation details from the lab.

## After Day 60

Review real progress and remaining gaps before starting another phase. Possible extensions include multi-site transfers, multi-order shipments, complex location capacity, nested LPNs, advanced allocation and labor optimization, resilience at larger workloads, or splitting a proven integration boundary into a service. Keep changes evidence-driven rather than adopting microservices or complex technology automatically.

**Definition of done:** a standalone educational WMS demonstrable end-to-end, with an Oracle database and Java API, documented independent assumptions, tested inventory and workflow consistency, realistic synthetic asynchronous integration, and evidence of functional and technical learning. It is a portfolio-quality learning target, not a production-ready warehouse platform or an exact commercial product.
