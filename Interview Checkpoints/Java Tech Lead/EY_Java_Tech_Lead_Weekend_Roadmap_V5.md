# EY / Raymond James — Java Tech Lead Weekend Interview Preparation

**December 5–6, 2026 | 6 sessions | 9 hours | English**

Target: EY (Ernst & Young), Manager-level hands-on Java Tech Lead, Nearshore LATAM delivery for a US bank. End client: Raymond James (identified by the candidate; not independently verified). Financial-services context: wealth management, brokerage and capital markets; the exact team and product are unknown. This is a role-based preparation plan, not a list of verified EY interview questions.

## Objectives and priorities

Revision 3: expanded microservices patterns and incremental Circuit Breaker/CQRS exercises; existing six-session schedule retained.

Previous Java/Oracle interview feedback praised senior-level database architecture and operations but identified gaps in Java Core, design patterns, communication protocols and application security architecture. Prioritize these gaps while proving architecture ownership, financial-system reliability, distributed-team leadership and stakeholder communication. Nine hours is a targeted rehearsal, not a substitute for long-term mastery.

| Day | Time (Brasília) | Session | Priority |
|---|---|---|---|
| Sat 05 Dec | 09:00–10:30 | 1. Java Core and JVM | Critical |
| Sat 05 Dec | 11:00–12:30 | 2. Concurrency, SOLID and patterns | Critical |
| Sat 05 Dec | 15:00–16:30 | 3. Protocols, APIs and messaging | Critical |
| Sun 06 Dec | 09:00–10:30 | 4. Security architecture and Spring | Critical |
| Sun 06 Dec | 11:00–12:30 | 5. Microservices patterns, banking system design and AWS | Critical |
| Sun 06 Dec | 15:00–16:30 | 6. Leadership and mock interview | Critical |

Times are proposed, not fixed commitments. Use Java 21 as the practice baseline; the employer's Java version is unknown.

## Revision 5 — progress checkpoint (December 5, 2026, morning)

Original Revision 3 schedule, content, exercises and targets are retained below. Revision 5 corrects the progress record to include the Spring transaction interview and separates reviewed material from unverified implementation. This update records the interview review completed so far; it does not certify mastery or completed coding. The planned time slots remain proposed, not a record of actual elapsed time.

| Session | Status | Evidence / next step |
|---|---|---|
| 1. Java Core and JVM | In progress | OOP, collections, HashMap, generics and JVM reviewed; retest PECS; coding and exit evaluation unconfirmed. |
| 2. Concurrency, SOLID and patterns | In progress | SOLID and Strategy/Factory oral review done; Spring injection and registry reference solution discussed. Concurrency, additional patterns and candidate coding pending. |
| 3. Protocols, APIs and messaging | Pending | Original plan unchanged. |
| 4. Security architecture and Spring | Pending | Original plan unchanged; DI, transactional proxies, rollback rules and propagation reviewed early; security and Spring async pending. |
| 5. Microservices patterns, banking design and AWS | Pending | Original plan unchanged. |
| 6. Leadership and mock interview | Pending | Original plan unchanged. |

### Detailed completed-topic checklist

A checked item means we discussed it and/or practiced an oral answer, not that independent mastery or working code has been verified.

**Java Core — reviewed**
- [x] HashMap collisions, constant hashCode, linked lists, red-black trees (threshold 8, minimum capacity 64; identical non-comparable keys may still require linear lookup).
- [x] equals/hashCode contract; consequences of overriding equals alone; mutable keys and immutable transaction identifiers.
- [x] Generics invariance, bounded wildcards, PECS and type erasure; why new T() is not allowed.
- [x] JVM stack vs heap, Metaspace, GC reachability, memory leaks, heap dumps vs thread dumps; production diagnosis using jcmd/MAT.
- [x] Checked vs unchecked exceptions; both occur at runtime, but checked exceptions require handling or declaration.
- [x] Overloading, overriding, static method hiding, final methods; reference type vs runtime object type.
- [x] Interface vs abstract class, diamond/default-method conflict, class-wins rule, composition vs inheritance.

**SOLID and patterns — reviewed**
- [x] SRP: one reason to change, not one method.
- [x] OCP: open for extension, closed for modification. Anime: Goku adds forms without rewriting the old ones.
- [x] LSP: replace the warrior without breaking the mission; cash cannot fulfill a digital-payment contract.
- [x] ISP: give each warrior only the abilities they need; clients should not depend on unused methods.
- [x] DIP: depend on the power, not the warrior; PaymentService depends on PaymentRepository/PaymentProcessor abstraction.
- [x] DIP vs DI vs IoC; manual constructor injection works without Spring.
- [x] Strategy vs Factory: factory selects the warrior, strategy determines how they fight.
- [x] Spring bean ambiguity, @Primary, @Qualifier, collection injection; map-based strategy registry with duplicate detection (reference example shown, candidate implementation pending).

**Spring transactions — reviewed ahead of Session 4**
- [x] Default rollback for RuntimeException and Error; checked exceptions and rollbackFor/noRollbackFor.
- [x] Catching exceptions before vs after proxy interception; rollback-only and UnexpectedRollbackException.
- [x] Self-invocation bypasses default proxy-based interception; separate bean refactoring.
- [x] REQUIRED, REQUIRES_NEW, NESTED; independent transactions vs savepoints; caught inner exceptions.
- [ ] Independently explain and test all propagation scenarios; NESTED requires supported savepoints and is not generally supported for JPA entity operations.

**Priority review before next session**
| Topic | Evidence / action |
|---|---|
| HashMap / equality | Revised answers 4–4.5/5; retest tree-bin complexity and thresholds. |
| Generics / PECS | Improved from 2.5 to 4.5/5 after explanation; retest without hints. |
| Type erasure | Initially unknown; explain erasure, casts and new T() restriction. |
| JVM diagnostics | Needed help with heap/thread dumps; practice incident diagnosis. |
| Exceptions | 3/5 initially; distinguish compile-time enforcement from runtime occurrence. |
| Transactions | Mixed performance; priority retest: REQUIRED rollback-only, REQUIRES_NEW independent commits, NESTED partial rollback. |
| Static hiding / default methods | Needed correction; predict output from code independently. |
| SOLID | Generally 4–4.5/5 after coaching; retest exact OCP, ISP and DIP definitions. |
| Strategy / Factory | Strong answers (4.5–5/5); implement registry independently. |

### Resume here

1. Briefly retest DIP vs DI, OCP direction, PECS, static hiding, heap vs thread dump, and REQUIRED/REQUIRES_NEW/NESTED without notes.
2. Next oral question: GoF Singleton vs Spring singleton scope; is a singleton bean automatically thread-safe?
3. Continue Session 2 concurrency and remaining patterns; prioritize race-condition exercise, executor/future behavior, and tests before marking complete.
4. Finish any unverified Session 1 coding/exit criteria, then continue Session 3 and the Sunday plan. If the schedule slips, use the original rule: defer stretch material, not core coding.

Companion notes: [2026-12-05-Session-Notes.md](2026-12-05-Session-Notes.md). Scores are coaching estimates from the actual oral answers, not formal employer assessments.

## Working method

For sessions 1–5: 10 min closed-book diagnostic, 20 min targeted refresher, 30 min hands-on coding, 25 min interview drill, 5 min scoring and notes. Session 6 has its own timing. The candidate types the code; the interviewer asks one question at a time, waits for the answer, challenges it with follow-ups, and reviews the code only after the attempt. Start each session by retesting a previous mistake. Use small runnable increments rather than attempting a production implementation in nine hours. Answer aloud in English before reviewing explanations. For each answer: definition → mechanism → example → trade-off → production/team decision. Aim for 60–90 seconds initially, then handle follow-ups. Do not memorize scripts or invent experience.

Score each question 1–5: 1 = cannot explain; 2 = definition only; 3 = correct practical explanation; 4 = mechanism and trade-offs; 5 = sound architecture/leadership decision including failure modes. Target 4+ in every critical area. Record missed questions and retest them at the start of the next session. If behind schedule, skip stretch topics, not practical drills.

## Incremental lab: Payment Processing Platform

Use a single Git repository, `payment-platform-lab`, throughout the weekend. Java 21, Maven, JUnit 5, then Spring Boot 3.x (practice baseline, not a confirmed client stack). Start with plain Java and add Spring Boot in Session 3. Use an in-memory repository first; optionally add PostgreSQL/Testcontainers later. No real payment provider, credentials or customer data. The lab is a fictional financial application, not Raymond James' actual architecture.

| Session | Increment | Observable result |
|---|---|---|
| 1 | Domain model and synchronous service | Valid payment and unit tests |
| 2 | Java threads, executors, futures and strategies | Concurrent simulated payments and race-condition tests |
| 3 | Spring REST API and asynchronous worker | POST returns 202; GET exposes status |
| 4 | Spring async internals, transactions and security | Protected endpoint; explicit executor and failure handling |
| 5 | Durable idempotency, outbox and recovery | Duplicate/replay test and architecture diagram |
| 6 | Live coding, code review and mock interview | Working fix, explanation and scored interview |

Suggested domain: `Payment(id, accountId, amount, currency, status)`, `PaymentService`, `PaymentRepository`, `PaymentProcessor`, `PaymentRequest`, `PaymentStatus`. Use `BigDecimal` with explicit currency and rounding policy; never `double` for money. State transitions: RECEIVED → PROCESSING → SUCCEEDED / FAILED / UNKNOWN; UNKNOWN means the external outcome must be reconciled before a potentially duplicate submission. Use simulated payment rails with deterministic tests.

Commit at the end of each session (`s01-core` through `s06-mock`). Keep tests passing with `mvn test`. If time runs short, keep core exercises and defer optional infrastructure. No solution is provided before the candidate attempts the code.

## Saturday — Session 1: Java Core and JVM

**Outcome:** Explain Java behavior precisely rather than relying on framework experience.

- [x] OOP: abstraction, polymorphism, composition vs inheritance, interfaces vs abstract classes (oral review).
- [ ] Explicit encapsulation/access-control coding exercise.
- [x] Overloading vs overriding vs static method hiding; compile-time vs runtime dispatch; final, static (oral review; retest).
- [ ] Access modifiers and independent dispatch exercise.
- [x] equals/hashCode contract, immutable keys, HashMap collisions, tree bins and complexity (oral review).
- [ ] Object identity vs equality and full HashMap resizing/put walkthrough independently.
- [ ] Collections: ArrayList, LinkedList, HashSet, TreeMap, ConcurrentHashMap; choose by access pattern.
- [x] Generics: invariance, type erasure, bounded wildcards, PECS (oral review).
- [ ] List<?> vs List<Object>; independent generic coding exercise.
- [x] JVM: stack, heap, metaspace, references, garbage collection, memory leaks, heap/thread dumps (oral review).
- [ ] Class loading, GC tuning and independent diagnostics retest; Java Memory Model in Session 2.
- [x] Exceptions: checked/unchecked; immutable keys and record example (oral review).
- [ ] Try-with-resources, broader immutability/records and exception coding exercise.

**Hands-on increment (30 min):** Create `Payment` and `PaymentStatus`, validate positive amounts, implement synchronous `PaymentService.submit` and an in-memory repository. Write JUnit tests for valid and invalid payments. Create an immutable `PaymentKey`; demonstrate constant hashCode collisions and mutable-key lookup failure. Predict parent/child static and instance method dispatch. **Deliverable:** runnable Java domain and tests. Stretch: use a generic repository interface and streams to summarize payments.

**Interview questions:**
1. What happens if hashCode always returns 1? Is it still correct? What changes in performance?
2. Can a static method be overridden? What determines which method is called?
3. How does HashMap.put work, including collision handling?
4. Why is List<Integer> not a subtype of List<Number>? Explain PECS.
5. How can a Java service leak memory despite garbage collection?
6. How would you choose between composition and inheritance in a banking service?
7. How would you investigate an increase in GC pauses and p99 latency?

**Exit criteria:** Answer questions 1–4 without notes; explain one JVM diagnostic path (heap dump, GC logs, JFR or thread dump as appropriate). Stretch: class loaders, streams and functional interfaces.

## Saturday — Session 2: Concurrency, SOLID and design patterns

**Outcome:** Make thread-safety and design decisions under real production constraints.

- [ ] Java Memory Model, happens-before, visibility, atomicity, race conditions.
- [ ] synchronized vs volatile vs AtomicInteger vs ReentrantLock; deadlocks and lock ordering.
- [ ] ConcurrentHashMap and atomic compute/merge; compound operations; immutable/stateless Spring singletons.
- [ ] ExecutorService, bounded queues, rejection/backpressure, CompletableFuture, virtual threads for blocking I/O; downstream pool limits.
- [x] SOLID with concrete examples; dependency inversion vs dependency injection (oral review; retest exact definitions).
- [x] Strategy and simple Factory/registry (oral review; switch/OCP trade-off; Spring-injected collection reference solution).
- [ ] Builder, Adapter, Facade, Proxy, Decorator, Observer, Template Method; focus on intent and trade-offs, not memorizing all GoF patterns.
- [x] Spring constructor injection, @Primary, @Qualifier, NoUniqueBeanDefinitionException and List-based injection discussed (retest exception name and implement registry independently).
- [ ] Spring examples: AOP proxy, BeanFactory, JdbcTemplate; distinguish GoF Singleton from Spring singleton scope.

**Hands-on increment (30 min):** Extend Session 1. Implement `PaymentProcessor` using Strategy (two simulated payment rails) and an Adapter for a legacy provider. Run concurrent submissions with `ExecutorService` and `CompletableFuture`; demonstrate a race on a shared counter and fix it using `AtomicInteger` or `ConcurrentHashMap.merge`. Use `CountDownLatch` or futures with timeouts for deterministic tests. Compare results with `Executors.newVirtualThreadPerTaskExecutor()` if time permits; close executors and bound downstream concurrency. **Deliverable:** concurrent processor and test. In-memory coordination is not durable or distributed deduplication.

**Classic Java async checklist:** `Thread`, `Runnable`, `Callable`, `Future.get`, `ExecutorService.submit/execute`, shutdown/interruption, `ThreadPoolExecutor` queue and rejection policies, `CompletableFuture.supplyAsync`, `thenApply` vs `thenCompose`, `allOf`, `handle` / `exceptionally`, `join` vs `get`, explicit executor vs common ForkJoinPool, virtual threads vs platform threads, CPU-bound vs I/O-bound work. Distinguish asynchronous execution, parallelism and concurrency; cancellation/timeouts do not guarantee remote work stops.

**Interview questions:**
1. Why is volatile insufficient for count++?
2. A Spring singleton contains a shared mutable HashMap. What can go wrong and how do you redesign it?
3. How do virtual threads differ from platform threads, and when do they not help?
4. Strategy vs Factory vs Adapter: which solves which problem?
5. What is the difference between Proxy and Decorator? How does Spring use proxies?
6. How would you prevent a team from overengineering a simple application?
7. How would you detect and resolve a deadlock?
8. Compare Thread, Runnable, Callable, Future and CompletableFuture.
9. What is the difference between thenApply and thenCompose? Where do async continuations execute?
10. How do you size a thread pool and prevent queue exhaustion?
11. How do interruption, cancellation and exceptions propagate across threads?

**Exit criteria:** Explain atomicity vs visibility, implement a strategy without a giant conditional, defend one pattern and one simpler alternative. Stretch: CompletableFuture exception handling and cancellation.

## Saturday — Session 3: Communication protocols, APIs and messaging

**Outcome:** Explain the network and delivery semantics behind service integration.

- [ ] TCP vs UDP; connection, reliability, ordering; DNS, TLS, connection pooling and timeouts.
- [ ] HTTP/1.1 vs HTTP/2 vs HTTP/3 (QUIC over UDP); multiplexing and head-of-line blocking distinctions.
- [ ] HTTP semantics: safe vs idempotent methods, PUT/PATCH/POST, status codes 201/202/409/429/503; REST constraints, versioning, pagination.
- [ ] REST vs SOAP (WSDL, XML, WS-Security) vs gRPC (protobuf, HTTP/2, streaming); WebSocket overview.
- [ ] Synchronous vs asynchronous interactions; SQS, SNS and Kafka concepts; at-least-once delivery, ordering scope, DLQ and replay.
- [ ] Timeout budgets, bounded retries with jitter, circuit breakers, bulkheads; avoid retry storms; idempotency keys.

**Hands-on increment (30 min):** Add Spring Boot Web and expose `POST /payments` and `GET /payments/{id}` using the existing domain. Return 202 only after accepting a payment into the demo repository; dispatch work to the explicit Java executor from Session 2 and update status. Add an `Idempotency-Key` contract and payload fingerprint; for the in-memory demo test same-key/same-payload replay and conflicting payload (409). Use MockMvc or curl to verify the API. Explain why this demo loses accepted work on restart; durable acceptance and distributed uniqueness come in Session 5. **Deliverable:** runnable REST API and asynchronous status polling.

**Interview questions:**
1. TCP vs UDP: why is reliability not the same as application-level success?
2. What changes between HTTP/1.1, HTTP/2 and HTTP/3?
3. When would you choose REST, SOAP or gRPC?
4. What makes an operation idempotent? Can POST be made idempotent?
5. What happens if a consumer commits its DB update but crashes before acknowledging a message?
6. What is the difference between timeout, retry and circuit breaker?
7. How would you evolve an API without breaking clients?

**Exit criteria:** Draw the request lifecycle from client to service and back; explain an ambiguous timeout and reliable retry. Stretch: API gateway vs load balancer, schema evolution.

## Sunday — Session 4: Application security architecture and Spring Boot

**Outcome:** Design a secure banking API and explain how Spring enforces its controls.

- [ ] Authentication vs authorization; OAuth 2.0 authorization framework vs OpenID Connect authentication; access vs ID vs refresh tokens.
- [ ] Authorization Code with PKCE for user-facing clients; Client Credentials for machine identities; least privilege.
- [ ] JWT structure, signed vs encrypted tokens, issuer/audience/expiry/signature validation, JWKS and key rotation; never trust decoded claims without validation.
- [ ] Spring Security SecurityFilterChain, resource server, method security, 401 vs 403, RBAC/ABAC and object-level authorization.
- [ ] TLS vs mTLS, encryption at rest, AWS IAM roles, secrets rotation and KMS.
- [ ] CORS vs CSRF, XSS, SQL injection, broken object-level authorization, rate limiting; parameterized SQL.
- [x] Spring DI, @Transactional proxy/self-invocation, rollback rules and REQUIRED/REQUIRES_NEW/NESTED (oral review; retest needed).
- [ ] Broader AOP, transaction-boundary design, remote calls and integration tests.
- [ ] Financial controls: audit trails, masking sensitive data, segregation of duties, threat modeling; PCI DSS relevance depends on card-data scope.

**Hands-on increment (30 min):** Refactor the executor-based worker into a separate Spring bean using `@EnableAsync`, `@Async("paymentExecutor")`, `ThreadPoolTaskExecutor` and `CompletableFuture<PaymentStatus>`. Configure a bounded pool and rejection handling; test asynchronous execution and exception propagation. Add a Spring Security resource-server configuration with read/write scopes and a server-side ownership check; use mocked JWTs in security tests (no real identity provider needed). Core coding target: async bean plus one security test; stretch: additional authorization cases and transactional integration tests. **Deliverable:** protected API and explicit Spring-managed async execution.

**Spring async checklist:** proxy interception and self-invocation; `@Async` vs `CompletableFuture` vs `@Scheduled`; executor selection, queue capacity, rejection, lifecycle; `void` exception handler vs future exception handling; MDC/security context propagation via explicit mechanisms; transaction context is thread-bound, not automatically inherited by worker threads. Put worker transaction boundaries in a separate proxied service. Do not dispatch before the originating transaction commits; after-commit events alone are not durable messaging. Compare `@Async` with durable SQS/Kafka processing and reactive WebFlux (not interchangeable).

**Interview questions:**
1. Explain OAuth 2.0 vs OIDC and JWT. Which of these are protocols and which is a token format?
2. How does a Spring Boot API validate an access token?
3. How would two microservices authenticate each other?
4. What is the difference between 401 and 403?
5. Why is CORS not an authorization control? When is CSRF relevant?
6. How do you prevent one customer from accessing another customer's payment?
7. Why might @Transactional fail on a self-invoked method?
8. How would you handle leaked credentials and prevent secrets from reaching logs?
9. Why does calling an @Async method from the same class usually execute synchronously?
10. Does @Transactional propagate to an @Async thread? How would you design the boundary?
11. What happens when the Spring executor queue is full?
12. How would you propagate correlation IDs and handle asynchronous exceptions?
13. When would you choose @Async over a queue, and when would you avoid it for payments?

**Exit criteria:** Explain end-to-end authentication and authorization without conflating OAuth and JWT; identify at least three threats and mitigations. Stretch: token introspection, refresh token rotation.

## Sunday — Session 5: Microservices patterns, banking system design, AWS and operational ownership

**Timing:** 10 min requirements; 20 min architecture/refresher; 30 min coding; 25 min interview and failure scenarios; 5 min feedback.

**Hands-on increment:** Implement or sketch executable repository/outbox interfaces with a uniqueness constraint on scoped idempotency keys and a payload fingerprint. Prefer a database integration test if setup is ready; otherwise write a deterministic fake-repository replay test and SQL migration for durable uniqueness/outbox, explicitly noting that the fake does not prove database atomicity. Store payment and outbox in one local transaction; simulate relay retry and consumer redelivery. Test duplicate submission and unknown downstream outcome. **Deliverable:** replay test, schema/transaction sketch and architecture diagram; full AWS deployment is out of scope.

**Design exercise:** Design a payment transfer platform. Hypothetical assumptions for the drill: 1,000 requests/s peak, p99 acceptance latency target 300 ms, 99.95% availability target; clarify whether completion is synchronous or asynchronous. These are practice assumptions, not client requirements.

```mermaid
flowchart LR
    C[Client] --> G[API Gateway / WAF]
    G --> P[Payment API]
    P --> D[(Payment / Ledger DB)]
    D --> O[Outbox relay]
    O --> Q[Message queue]
    Q --> W[Payment worker]
    W --> E[External payment rail]
    W --> D
    Q -. failures .-> L[DLQ]
    R[Reconciliation] --> D
    R --> E
```

This is a conceptual starting point, not a complete architecture. The ledger and payment state can have distinct ownership in a real design; decide boundaries based on consistency requirements.

- [ ] Clarify scope, throughput, latency, availability, consistency, RTO/RPO and compliance.
- [ ] Financial invariants: money representation (BigDecimal or minor units), currency/rounding, balanced ledger entries, no duplicate debits, durable state machine and reconciliation.
- [ ] Local ACID for invariant-preserving writes, optimistic/pessimistic locking, uniqueness constraints; use Saga only for cross-service workflows, with business-appropriate compensations.
- [ ] Transactional outbox, idempotent consumers, retries, DLQ, uncertain external outcomes; no blanket exactly-once claim across independent systems.
- [ ] CAP: explain behavior during partitions; choose strong consistency for monetary invariants and eventual consistency where acceptable (e.g. notifications).
- [ ] AWS: API Gateway or ALB, ECS/EKS, RDS Multi-AZ, SQS/SNS, IAM/KMS/Secrets Manager, CloudWatch; justify choices, not a service catalog.
- [ ] Observability: correlation IDs, traces, structured redacted logs, error rates, latency, queue lag, business reconciliation alerts.
- [ ] Delivery governance: tests (unit, integration, contract, load), code reviews, SAST/SCA, deployment gates, canary/blue-green, rollback, backward-compatible DB migrations.

### Microservices patterns — dedicated interview checklist

| Pattern | Payment-platform application | Trade-off / failure mode |
|---|---|---|
| Circuit Breaker | Stop calls to an unhealthy external payment rail; closed, open, half-open states | A fallback must not falsely mark a payment successful |
| Retry + Timeout | Retry transient failures with bounded exponential backoff and jitter | Unknown payment outcome requires reconciliation or provider-supported idempotency |
| Bulkhead | Isolate payment-provider concurrency and connection pools | Resource isolation costs capacity; avoid unbounded queues |
| Rate Limiting | Protect API and downstream provider capacity | Return 429 where appropriate; distinguish admission from processing |
| CQRS (Command Query Responsibility Segregation) | Separate SubmitPayment commands from payment-status queries | Separate read/write models need not use separate databases; projections may lag |
| Event Sourcing | Reconstruct state from persisted domain events | Replay, versioning, snapshots and privacy complexity; not required for CQRS |
| Saga (orchestration vs choreography) | Coordinate multi-service payment workflows | Compensation is a business action, not a distributed ACID rollback |
| Transactional Outbox + Inbox | Persist events atomically with state; deduplicate received event IDs | Relay can publish twice; consumers must tolerate replay |
| API Gateway / Service Discovery | Route and protect service endpoints; locate healthy instances | Gateway bottlenecks and distributed configuration risks |
| Database per Service | Define data ownership and independent deployment | Cross-service queries and consistency require explicit design |
| Strangler Fig / Anti-Corruption Layer | Incrementally migrate legacy SOAP payment integrations | Temporary complexity and contract translation |

**Incremental coding plan (within existing 30-minute blocks):** Session 3: implement a simulated provider with a timeout and deterministic failures; add a circuit breaker using Resilience4j if dependencies are ready, otherwise use a small testable state-machine exercise. Session 4: configure an isolated executor (bulkhead) and discuss bounded retries. Session 5: retain the existing idempotency/outbox exercise and separate `SubmitPaymentCommand`/`PaymentCommandService` from `PaymentStatusQueryService` as a minimal CQRS refactor. Use the same repository initially. If time permits, add an event-driven read projection and replay test; otherwise explain projection lag at the whiteboard. Event sourcing, Saga implementation and full service decomposition are design drills, not mandatory code deliverables.

**Additional interview questions (English; prioritize the first four):**
1. How does a circuit breaker transition between closed, open and half-open states? How does it differ from a retry and timeout?
2. How would you combine circuit breaker, retry and bulkhead without causing a retry storm or double debit?
3. What is CQRS? When would you introduce separate read and write models, and when would you avoid it?
4. Is CQRS the same as event sourcing? How would you handle stale payment-status projections?
5. Compare Saga orchestration and choreography. How would you compensate a payment that cannot be reversed immediately?
6. How do outbox and inbox patterns handle duplicate delivery and replay?
7. When would you use a strangler migration instead of rewriting a legacy payment platform?
8. How would you choose service boundaries and avoid a distributed monolith?

**Acceptance criteria:** Demonstrate that repeated provider failures stop further calls while the breaker is open; explain safe recovery without assuming a timeout means payment failure; show distinct command/query responsibilities; explain CQRS without requiring event sourcing. Retest these topics in Session 6. Keep the original nine-hour schedule: prioritize circuit breaker, CQRS, Saga and outbox over stretch topics.

**Failure drills:** duplicate payment, DB commit followed by relay failure, queue redelivery, downstream timeout with unknown outcome, AZ failure, latency spike, failed deployment. For each: detect, contain, recover, reconcile and prevent recurrence.

**Interview questions:**
1. How do you avoid double charging when an external provider times out?
2. How does the transactional outbox solve dual writes and what remains unsolved?
3. When is eventual consistency acceptable in banking?
4. How would you scale this design by 10x without overwhelming the database?
5. How would you deploy it on AWS and prove it can recover from failures?
6. How do you balance security, delivery speed and regulatory requirements?

**Exit criteria:** Present the design in 8–10 minutes; defend data consistency, security and two trade-offs; demonstrate a safe recovery path for an ambiguous external payment outcome.

## Sunday — Session 6: Manager-level leadership and mock interview

**Timing:** 20 min behavioral story preparation; 60 min mock including live coding; 10 min scoring and final notes.

**Hands-on increment:** During the mock, modify the existing lab without assistance: diagnose a duplicate submission or async failure, implement a fix, write a regression test and explain the design to a reviewer. The interviewer should introduce one changed requirement or failure case after the initial solution.

Prepare truthful STAR stories (Situation, Task, Action, Result). Distinguish personal contribution, team contribution and formal managerial authority. Do not invent direct reports, metrics or decision ownership.

| Story candidate | Competency to demonstrate |
|---|---|
| Goldman Sachs SinaCore startup incident | Financial risk, root-cause analysis, controlled recovery, communication |
| Emerson OSB/BPEL to Spring Boot modernization | Architecture, integration contracts, migration decisions |
| Wiley large-scale article processing | Performance, data correctness, AWS and delivery |
| Makro promotional pricing incident | Business impact and resilience |
| HSBC insurance auto-renewal | Financial domain and stakeholder collaboration |
| A real mentoring or technical disagreement example | Leadership and influence; identify and validate your own example |

For each story, prepare your role, the alternatives considered, the result, and what you would improve. Use only metrics you can substantiate.

### Mock interview (60 minutes)

| Minutes | Section |
|---|---|
| 0–5 | Introduction and motivation for EY/Tech Lead |
| 5–15 | Java Core, classic threads and Spring async follow-ups |
| 15–30 | Live coding and regression test in the payment lab |
| 30–40 | Design patterns, protocols and security architecture |
| 40–50 | Banking system design, microservices patterns (Circuit Breaker/CQRS), AWS and failure scenario |
| 50–57 | Leadership, stakeholders and incident management |
| 57–60 | Questions for the interviewer |

Leadership prompts: How do you lead distributed engineers? Handle disagreement? Coach an underperforming developer? Establish standards without blocking delivery? Communicate a missed deadline to a banking stakeholder? Manage a P1 incident? Balance technical debt and deadlines? Explain an architecture decision using an ADR and measurable outcomes.

For incidents: protect customers and data first, establish an incident lead and communication cadence, contain the impact, restore safely, reconcile affected transactions, conduct a blameless review and assign corrective actions.

### Introduction framework (60–90 seconds)

Start with your enterprise IT experience and Java/Spring focus. Mention financial-services work at Goldman Sachs and HSBC, modernization at Emerson, production ownership and distributed-team collaboration. Close with why hands-on technical leadership for a regulated US bank is the next step. State formal management experience accurately.

### Questions to ask EY

- What is the balance between hands-on development, architecture and people management?
- What banking domain and systems will the team own?
- What are the current architecture, Java version and cloud platform?
- What are the biggest engineering risks or modernization goals for the next six months?
- How are architectural decisions and production responsibilities shared between EY and the client?

## Final readiness tracker

| Area | Target | Actual (1–5) | Retest notes |
|---|---|---|---|
| Java Core | 4 | Not finalized | Oral review reported; PECS and coding retest pending. |
| Classic Java threads and async | 4 | | |
| Spring @Async and executor management | 4 | | |
| Live coding and tests | 4 | | |
| Design patterns | 4 | 4.5 (partial) | Strategy 4.5; factory/OCP follow-up 5; remaining patterns pending. |
| Protocols and API semantics | 4 | | |
| Security architecture | 4 | | |
| Spring and transactions | 4 | Not finalized | Bean ambiguity 4.5; transaction answers mixed (2–4.5); propagation retest pending. |
| Microservices patterns (Circuit Breaker, CQRS, Saga, Outbox) | 4 | | |
| Banking system design | 4 | | |
| AWS and delivery | 4 | | |
| Leadership and stakeholder communication | 4 | | |
| English clarity | 4 | | |

- [ ] Six sessions completed and six incremental coding attempts recorded.
- [ ] Explain classic threads, futures, virtual threads and Spring @Async without notes.
- [ ] Demonstrate race-condition fix, async failure handling and duplicate-payment replay test.
- [ ] Four previous feedback gaps retested without notes.
- [ ] One system design presented end-to-end.
- [ ] Five truthful STAR stories ready.
- [ ] Full mock completed and top three weaknesses identified.

## Reference shelf (consult selectively, not cover-to-cover)

- Java: https://dev.java/learn/
- Java 21 API: https://docs.oracle.com/en/java/javase/21/docs/api/
- Spring Framework: https://docs.spring.io/spring-framework/reference/
- Spring Security: https://docs.spring.io/spring-security/reference/
- HTTP semantics: https://www.rfc-editor.org/rfc/rfc9110
- OAuth 2.0 security best current practice: https://www.rfc-editor.org/rfc/rfc9700
- OpenID Connect: https://openid.net/specs/openid-connect-core-1_0.html
- OWASP API Security: https://owasp.org/www-project-api-security/
- AWS Well-Architected: https://docs.aws.amazon.com/wellarchitected/latest/framework/welcome.html
- Design patterns: https://refactoring.guru/design-patterns

## How to resume in ChatGPT

Say: “Start EY Tech Lead Session 1. Follow the weekend roadmap. Ask diagnostic questions one at a time in English, challenge my answers, score me from 1 to 5, and let me type the incremental payment-platform code before showing any solution. Review my code and tests, then provide corrected explanations. Carry the same project forward to the next session.” Repeat with the next session number. Maintain a running list of errors and retest before the mock.


**Current resume prompt:** “Resume EY Tech Lead Session 2 from the December 5 checkpoint. Retest my mistakes briefly, then ask about GoF Singleton versus Spring singleton scope and continue concurrency. Ask one question at a time in English and let me implement and test the payment lab before revealing solutions.”