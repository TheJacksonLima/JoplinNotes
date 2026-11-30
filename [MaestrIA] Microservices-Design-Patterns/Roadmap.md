# Microservices, Design Patterns & Distributed Systems — 65-Session Master Roadmap

> **Status: PLANNED / NOT STARTED.** Begin only after completing the existing Java + Spring Boot and Oracle SQL + PL/SQL mastery tracks. This roadmap does not change their progress or schedules.

**Goal:** senior backend / software architecture competence in distributed systems, with Java, Spring Boot, Oracle, cloud infrastructure and security.  
**Cadence:** ~80–90 minutes per session, 5 sessions/week; 65 study sessions across **13 study weeks** (~91 calendar days at 5/week).  
**Prerequisites:** Java, Spring Boot, SQL, transactions and concurrency fundamentals; do not repeat completed Java/Oracle tracks.  
**Lab:** synthetic payment-processing platform; **no real payment data or credentials**.  
**Completion rule:** Explain → implement → simulate failure → measure/review trade-offs → answer interview follow-ups **in English**.  
**Deliverables:** detailed Joplin Markdown, concise handwritten notes, Anki TSV (`Front\tBack\tTags`) per session; weekly mock interview.  
**Start date:** TBD after the other mastery tracks finish; do not attach fixed dates in advance.

## Sources and recommended study order

- [roadmap.sh — System Design](https://roadmap.sh/system-design) — conceptual breadth.
- [roadmap.sh — Software Design & Architecture](https://roadmap.sh/software-design-architecture) — architectural fundamentals.
- [Microservices.io — Pattern Catalog](https://microservices.io/patterns/index.html) — canonical pattern taxonomy and references.
- [Microsoft Cloud Design Patterns](https://learn.microsoft.com/en-us/azure/architecture/patterns/) — platform-independent patterns and trade-offs.
- [AWS Prescriptive Guidance — Cloud Design Patterns](https://docs.aws.amazon.com/prescriptive-guidance/latest/cloud-design-patterns/introduction.html) — AWS-specific options.
- [AWS CloudFormation User Guide](https://docs.aws.amazon.com/AWSCloudFormation/latest/UserGuide/Welcome.html) — official IaC reference.
- [OWASP ASVS](https://owasp.org/www-project-application-security-verification-standard/) — application security verification.
- [System Design Primer](https://github.com/donnemartin/system-design-primer) — architecture interview practice.

**Primary books:** Chris Richardson, *Microservices Patterns*; Sam Newman, *Building Microservices* (2nd ed.); Martin Kleppmann, *Designing Data-Intensive Applications*; Michael Nygard, *Release It!* (2nd ed.); Laurentiu Spilca, *Spring Security in Action* (2nd ed.); Alex Xu, *System Design Interview* as supplementary practice. Read relevant chapters, not entire books within 65 sessions.

## Scope and guardrails

- **Hands-on:** Java 21+, Spring Boot, Spring Cloud Gateway, Spring Security, Resilience4j, Oracle, PostgreSQL if a pattern fits better, Docker, Testcontainers, Kafka or RabbitMQ, Redis, Kubernetes local, OpenTelemetry, k6, CloudFormation.
- **AWS cost rule:** provision no paid resource without checking expected cost and teardown steps; prefer local implementations and templates for dry-run.
- **Concepts and trade-offs:** gRPC, 2PC, CQRS, Event Sourcing, Terraform, EKS/ECS/Fargate, sharding, consensus. A full production deployment of every alternative is not required.
- **Financial correctness:** business invariants matter more than blanket fallback/retry; use idempotency keys, unique constraints, account ledgers and reconciliation in synthetic labs. Never treat a naive status UPDATE as a real payments implementation.
- **Pattern selection:** each pattern requires a problem statement, alternatives, failure mode, operational costs and evidence; do not use patterns just to collect technologies.

## Session method (~80–90 minutes)

1. 15 min — targeted reading and terminology.
2. 10 min — architecture decision and trade-off discussion.
3. 30–40 min — implement or diagram.
4. 10 min — tests, fault injection or performance measurement.
5. 10 min — technical interview in English and review.
6. 5 min — update Joplin/manual notes/Anki.

## Phase map

| Phase | Sessions | Focus |
|---|---|---|
| 1 | 01–10 | Architecture Foundations |
| 2 | 11–20 | Communication & Resilience |
| 3 | 21–35 | Distributed Data & Messaging |
| 4 | 36–40 | Security & Cryptography |
| 5 | 41–50 | Cloud & Infrastructure |
| 6 | 51–60 | Production Engineering |
| 7 | 61–65 | System Design & Evaluation |

## Master index — Day 01 to Day 65

| Day | Status | Phase | Focus | Practical outcome |
|---:|---|---|---|---|
| 01 | ⬜ Planned | P1 — Architecture Foundations | Monolith vs Modular Monolith vs Microservices | Design initial payment modular monolith; draft ADR |
| 02 | ⬜ Planned | P1 — Architecture Foundations | Coupling, cohesion and composition | Refactor payment use cases to ports/interfaces; dependency graph |
| 03 | ⬜ Planned | P1 — Architecture Foundations | DDD strategic design | Map payment/account/merchant contexts; glossary |
| 04 | ⬜ Planned | P1 — Architecture Foundations | Hexagonal, Clean Architecture and ports/adapters | Implement payment domain port and adapters |
| 05 | ⬜ Planned | P1 — Architecture Foundations | Trade-offs and architecture decisions | Write ADR-001: why not split too early |
| 06 | ⬜ Planned | P1 — Architecture Foundations | Decompose by business capability | Capability map for payment platform |
| 07 | ⬜ Planned | P1 — Architecture Foundations | Decompose by subdomain | Candidate service map and ownership table |
| 08 | ⬜ Planned | P1 — Architecture Foundations | Strangler Fig | Extract merchant read endpoint behind gateway |
| 09 | ⬜ Planned | P1 — Architecture Foundations | Anti-Corruption Layer and branch by abstraction | Implement legacy payment adapter; contract test |
| 10 | ⬜ Planned | P1 — Architecture Foundations | Service sizing and deployment autonomy | Document service boundary ADRs and architecture review |
| 11 | ⬜ Planned | P2 — Communication & Resilience | HTTP contracts and synchronous communication | Implement Payment-to-Merchant REST with RestClient |
| 12 | ⬜ Planned | P2 — Communication & Resilience | gRPC and Protocol Buffers | Implement one gRPC lookup and benchmark locally |
| 13 | ⬜ Planned | P2 — Communication & Resilience | API Gateway and BFF | Configure Spring Cloud Gateway and request IDs |
| 14 | ⬜ Planned | P2 — Communication & Resilience | API Composition and aggregation | Build payment overview aggregator; test timeout |
| 15 | ⬜ Planned | P2 — Communication & Resilience | Service discovery and load balancing | Use container service DNS; simulate two replicas |
| 16 | ⬜ Planned | P2 — Communication & Resilience | Timeouts and partial failures | Inject latency into merchant lookup; measure tail |
| 17 | ⬜ Planned | P2 — Communication & Resilience | Retries, exponential backoff and jitter | Retry transient failures with jitter and assertions |
| 18 | ⬜ Planned | P2 — Communication & Resilience | Circuit Breaker | Resilience4j circuit breaker with fault tests |
| 19 | ⬜ Planned | P2 — Communication & Resilience | Bulkhead, rate limiting and load shedding | Limit concurrent requests; load test failure domain |
| 20 | ⬜ Planned | P2 — Communication & Resilience | Graceful degradation and health checks | Run chaos scenario; document SLIs and review |
| 21 | ⬜ Planned | P3 — Distributed Data & Messaging | Distributed computing fallacies | Create fault-injection matrix and distributed sequence diagram |
| 22 | ⬜ Planned | P3 — Distributed Data & Messaging | CAP and PACELC | Document payment availability and read consistency needs |
| 23 | ⬜ Planned | P3 — Distributed Data & Messaging | Consistency models | Implement eventual read projection; measure staleness |
| 24 | ⬜ Planned | P3 — Distributed Data & Messaging | Replication and sharding | Simulate merchant hotspots and design shard keys |
| 25 | ⬜ Planned | P3 — Distributed Data & Messaging | Distributed locks and coordination | Compare optimistic database version to lease design |
| 26 | ⬜ Planned | P3 — Distributed Data & Messaging | Database per service | Split accounts/merchants data access by service ownership |
| 27 | ⬜ Planned | P3 — Distributed Data & Messaging | 2PC and saga choreography | Draw and implement payment/reservation saga with failures |
| 28 | ⬜ Planned | P3 — Distributed Data & Messaging | Saga orchestration | Build orchestrator with persisted saga states |
| 29 | ⬜ Planned | P3 — Distributed Data & Messaging | Transactional Outbox and CDC | Implement outbox table and publisher; crash-test |
| 30 | ⬜ Planned | P3 — Distributed Data & Messaging | CQRS and Event Sourcing | Build payment read projection; optional ES proof-of-concept |
| 31 | ⬜ Planned | P3 — Distributed Data & Messaging | Queues vs pub/sub and events | Publish PaymentAuthorized event to local broker |
| 32 | ⬜ Planned | P3 — Distributed Data & Messaging | Kafka fundamentals | Kafka producer/consumer; preserve ordering per payment id |
| 33 | ⬜ Planned | P3 — Distributed Data & Messaging | Competing consumers and routing | Run competing payment workers; inspect throughput |
| 34 | ⬜ Planned | P3 — Distributed Data & Messaging | AWS SQS/SNS/EventBridge | Map local messaging to AWS services and IAM |
| 35 | ⬜ Planned | P3 — Distributed Data & Messaging | Idempotent Consumer and delivery semantics | Duplicate events intentionally; unique keys; replay after fail |
| 36 | ⬜ Planned | P4 — Security & Cryptography | Hashing vs encryption vs encoding | Write password-storage and signed-event tests |
| 37 | ⬜ Planned | P4 — Security & Cryptography | Symmetric/asymmetric crypto and signatures | Use JCA AES-GCM test; document key rotation threat model |
| 38 | ⬜ Planned | P4 — Security & Cryptography | TLS, certificates and mTLS | Enable HTTPS locally; examine certificate validation |
| 39 | ⬜ Planned | P4 — Security & Cryptography | OAuth2/OIDC, JWT and Spring Security | Secure endpoints with resource-server JWT validation |
| 40 | ⬜ Planned | P4 — Security & Cryptography | OWASP and secrets management | Threat model platform; secure config and audit sensitive flows |
| 41 | ⬜ Planned | P5 — Cloud & Infrastructure | Docker and container supply chain | Containerize services with health probes and limits |
| 42 | ⬜ Planned | P5 — Cloud & Infrastructure | Kubernetes core architecture | Deploy services to kind/minikube |
| 43 | ⬜ Planned | P5 — Cloud & Infrastructure | Kubernetes workloads and networking | Define Deployments and Services; local ingress |
| 44 | ⬜ Planned | P5 — Cloud & Infrastructure | Kubernetes operations | Scale workloads; induce OOM/failed readiness safely |
| 45 | ⬜ Planned | P5 — Cloud & Infrastructure | AWS compute and orchestration choices | Architecture ADR choosing ECS vs EKS |
| 46 | ⬜ Planned | P5 — Cloud & Infrastructure | AWS networking and IAM basics | Draw secure deployment boundary with public/private paths |
| 47 | ⬜ Planned | P5 — Cloud & Infrastructure | CloudFormation fundamentals | Create validated template for VPC + security group |
| 48 | ⬜ Planned | P5 — Cloud & Infrastructure | CloudFormation operations | Execute change set in sandbox if budget permits; review drift |
| 49 | ⬜ Planned | P5 — Cloud & Infrastructure | Terraform and IaC comparison | Build equivalent nonproduction Terraform configuration |
| 50 | ⬜ Planned | P5 — Cloud & Infrastructure | CI/CD and progressive delivery | Pipeline with integration tests and staged promotion |
| 51 | ⬜ Planned | P6 — Production Engineering | Centralized structured logging | JSON logs with trace and request IDs |
| 52 | ⬜ Planned | P6 — Production Engineering | Metrics and SRE | Micrometer dashboards for latency/errors/saturation |
| 53 | ⬜ Planned | P6 — Production Engineering | Distributed tracing | Trace end-to-end payment flow with collector |
| 54 | ⬜ Planned | P6 — Production Engineering | Testing distributed services | Contract tests + database/broker integration suite |
| 55 | ⬜ Planned | P6 — Production Engineering | Chaos and incident response | Simulate dependency outage; produce incident report |
| 56 | ⬜ Planned | P6 — Production Engineering | Caching patterns | Redis merchant read cache with invalidation tests |
| 57 | ⬜ Planned | P6 — Production Engineering | Pools and Java concurrency | Tune HikariCP/thread pools under load |
| 58 | ⬜ Planned | P6 — Production Engineering | Large file streaming | Stream 20GB-equivalent synthetic CSV with chunking, resume and metrics |
| 59 | ⬜ Planned | P6 — Production Engineering | Load testing and queue backpressure | Run k6 scenarios; record throughput, p95, bottlenecks |
| 60 | ⬜ Planned | P6 — Production Engineering | Scalability, HA and DR | Failure review; capacity plan and restore drill |
| 61 | ⬜ Planned | P7 — System Design & Evaluation | System Design requirements and estimates | Write architecture requirements and capacity estimates |
| 62 | ⬜ Planned | P7 — System Design & Evaluation | Payment system design | Present final payment architecture and tradeoffs |
| 63 | ⬜ Planned | P7 — System Design & Evaluation | Large file processing design | Present resumable ingestion design and run failure drill |
| 64 | ⬜ Planned | P7 — System Design & Evaluation | E-commerce distributed design | Whiteboard e-commerce design; challenge consistency |
| 65 | ⬜ Planned | P7 — System Design & Evaluation | Final evaluation | 90-min mock, retrospective, README, gaps backlog |

---

## Detailed daily curriculum

### Phase 1 — Architecture Foundations

#### Day 01 — Monolith vs Modular Monolith vs Microservices

- **Theory:** Map modular boundaries; compare latency, deployment and team ownership.
- **Lab / design:** Design initial payment modular monolith; draft ADR.
- **Interview prompt:** *When is a modular monolith preferable?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 02 — Coupling, cohesion and composition

- **Theory:** Analyze dependency direction, composition vs inheritance, runtime boundaries.
- **Lab / design:** Refactor payment use cases to ports/interfaces; dependency graph.
- **Interview prompt:** *How does composition limit coupling?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 03 — DDD strategic design

- **Theory:** Identify domains, subdomains and ubiquitous language.
- **Lab / design:** Map payment/account/merchant contexts; glossary.
- **Interview prompt:** *How would you discover bounded contexts?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 04 — Hexagonal, Clean Architecture and ports/adapters

- **Theory:** Separate domain logic from persistence/transport.
- **Lab / design:** Implement payment domain port and adapters.
- **Interview prompt:** *How does hexagonal differ from layered?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 05 — Trade-offs and architecture decisions

- **Theory:** Compare distributed monolith risks; ADR format.
- **Lab / design:** Write ADR-001: why not split too early.
- **Interview prompt:** *What costs come with microservices?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 06 — Decompose by business capability

- **Theory:** Define service ownership, autonomy, data boundaries.
- **Lab / design:** Capability map for payment platform.
- **Interview prompt:** *How do you identify service boundaries?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 07 — Decompose by subdomain

- **Theory:** Separate core/supporting/generic subdomains; bounded contexts.
- **Lab / design:** Candidate service map and ownership table.
- **Interview prompt:** *What is the risk of splitting by technical layer?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 08 — Strangler Fig

- **Theory:** Plan incremental routing and coexistence.
- **Lab / design:** Extract merchant read endpoint behind gateway.
- **Interview prompt:** *How do you modernize a monolith safely?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 09 — Anti-Corruption Layer and branch by abstraction

- **Theory:** Isolate legacy contracts during migration.
- **Lab / design:** Implement legacy payment adapter; contract test.
- **Interview prompt:** *How do you prevent legacy semantics leaking?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 10 — Service sizing and deployment autonomy

- **Theory:** Discuss shared libraries, team topology and independent deploy.
- **Lab / design:** Document service boundary ADRs and architecture review.
- **Interview prompt:** *What indicates a distributed monolith?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

**Phase checkpoint:** 30–45-minute English architecture mock + demonstrable code/ADR/test evidence for this phase.

### Phase 2 — Communication & Resilience

#### Day 11 — HTTP contracts and synchronous communication

- **Theory:** HTTP semantics, timeouts, versioning, REST error contracts.
- **Lab / design:** Implement Payment-to-Merchant REST with RestClient.
- **Interview prompt:** *How do you make service calls safe?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 12 — gRPC and Protocol Buffers

- **Theory:** Compare RPC to REST; compatibility and deadlines.
- **Lab / design:** Implement one gRPC lookup and benchmark locally.
- **Interview prompt:** *When is gRPC a good choice?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 13 — API Gateway and BFF

- **Theory:** Routing, auth at edge and per-client API needs.
- **Lab / design:** Configure Spring Cloud Gateway and request IDs.
- **Interview prompt:** *What should an API Gateway NOT contain?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 14 — API Composition and aggregation

- **Theory:** Avoid chatty calls and partial response pitfalls.
- **Lab / design:** Build payment overview aggregator; test timeout.
- **Interview prompt:** *How do you handle partially unavailable dependencies?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 15 — Service discovery and load balancing

- **Theory:** DNS, discovery, Kubernetes services and API evolution.
- **Lab / design:** Use container service DNS; simulate two replicas.
- **Interview prompt:** *Why might you not need Eureka?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 16 — Timeouts and partial failures

- **Theory:** Set end-to-end budgets; timeouts vs cancellation.
- **Lab / design:** Inject latency into merchant lookup; measure tail.
- **Interview prompt:** *How can a timeout cause cascading failures?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 17 — Retries, exponential backoff and jitter

- **Theory:** Retry safety/idempotency; bounded retries.
- **Lab / design:** Retry transient failures with jitter and assertions.
- **Interview prompt:** *When can retries make outage worse?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 18 — Circuit Breaker

- **Theory:** Open/half-open/closed, thresholds, fallback.
- **Lab / design:** Resilience4j circuit breaker with fault tests.
- **Interview prompt:** *When should a circuit breaker open?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 19 — Bulkhead, rate limiting and load shedding

- **Theory:** Isolate pools and cap saturation.
- **Lab / design:** Limit concurrent requests; load test failure domain.
- **Interview prompt:** *How do bulkheads differ from rate limits?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 20 — Graceful degradation and health checks

- **Theory:** Readiness vs liveness, fallback risk and failure recovery.
- **Lab / design:** Run chaos scenario; document SLIs and review.
- **Interview prompt:** *What is a meaningful fallback for a payment?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

**Phase checkpoint:** 30–45-minute English architecture mock + demonstrable code/ADR/test evidence for this phase.

### Phase 3 — Distributed Data & Messaging

#### Day 21 — Distributed computing fallacies

- **Theory:** Latency, failure, network partition, clocks.
- **Lab / design:** Create fault-injection matrix and distributed sequence diagram.
- **Interview prompt:** *What new failures exist across services?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 22 — CAP and PACELC

- **Theory:** Distinguish partitions from latency and consistency choices.
- **Lab / design:** Document payment availability and read consistency needs.
- **Interview prompt:** *Does CAP mean choosing any two forever?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 23 — Consistency models

- **Theory:** Read-your-writes, monotonic, eventual consistency.
- **Lab / design:** Implement eventual read projection; measure staleness.
- **Interview prompt:** *When is eventual consistency unacceptable?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 24 — Replication and sharding

- **Theory:** Replication lag, partition keys, hotspots and skew.
- **Lab / design:** Simulate merchant hotspots and design shard keys.
- **Interview prompt:** *Why can sharding complicate transactions?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 25 — Distributed locks and coordination

- **Theory:** Fencing tokens, leases and clock caveats.
- **Lab / design:** Compare optimistic database version to lease design.
- **Interview prompt:** *Why is Redis lock alone insufficient for correctness?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 26 — Database per service

- **Theory:** Own tables/schemas; avoid cross-service joins.
- **Lab / design:** Split accounts/merchants data access by service ownership.
- **Interview prompt:** *Why is shared DB often problematic?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 27 — 2PC and saga choreography

- **Theory:** Explain 2PC tradeoffs; event-driven saga steps.
- **Lab / design:** Draw and implement payment/reservation saga with failures.
- **Interview prompt:** *What happens when an intermediate step fails?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 28 — Saga orchestration

- **Theory:** Orchestrator state, deadlines and compensation.
- **Lab / design:** Build orchestrator with persisted saga states.
- **Interview prompt:** *Choreography or orchestration: which and why?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 29 — Transactional Outbox and CDC

- **Theory:** Atomic DB write + outbox; at-least-once delivery.
- **Lab / design:** Implement outbox table and publisher; crash-test.
- **Interview prompt:** *How avoid DB commit succeeded but event missing?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 30 — CQRS and Event Sourcing

- **Theory:** Command/read separation; projection replays; ES tradeoffs.
- **Lab / design:** Build payment read projection; optional ES proof-of-concept.
- **Interview prompt:** *Do CQRS and Event Sourcing require each other?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 31 — Queues vs pub/sub and events

- **Theory:** Compare command, event, queue and fanout.
- **Lab / design:** Publish PaymentAuthorized event to local broker.
- **Interview prompt:** *Event versus command: what changes?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 32 — Kafka fundamentals

- **Theory:** Partitions, keys, ordering and consumer groups.
- **Lab / design:** Kafka producer/consumer; preserve ordering per payment id.
- **Interview prompt:** *What ordering guarantees does Kafka provide?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 33 — Competing consumers and routing

- **Theory:** RabbitMQ exchange models; concurrent workers.
- **Lab / design:** Run competing payment workers; inspect throughput.
- **Interview prompt:** *How do you avoid out-of-order business effects?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 34 — AWS SQS/SNS/EventBridge

- **Theory:** Fanout, queues, visibility timeout, DLQs.
- **Lab / design:** Map local messaging to AWS services and IAM.
- **Interview prompt:** *When do you choose SNS+SQS vs EventBridge?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 35 — Idempotent Consumer and delivery semantics

- **Theory:** At-least-once, deduplication, DLQ, poison message.
- **Lab / design:** Duplicate events intentionally; unique keys; replay after fail.
- **Interview prompt:** *How do you implement idempotency across retries?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

**Phase checkpoint:** 30–45-minute English architecture mock + demonstrable code/ADR/test evidence for this phase.

### Phase 4 — Security & Cryptography

#### Day 36 — Hashing vs encryption vs encoding

- **Theory:** Passwords: Argon2id/bcrypt; salts; HMAC and safe comparisons.
- **Lab / design:** Write password-storage and signed-event tests.
- **Interview prompt:** *Why is SHA-256 alone not suitable for passwords?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 37 — Symmetric/asymmetric crypto and signatures

- **Theory:** AES-GCM, RSA/ECC, nonce, KMS and rotation.
- **Lab / design:** Use JCA AES-GCM test; document key rotation threat model.
- **Interview prompt:** *How do encryption and digital signatures differ?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 38 — TLS, certificates and mTLS

- **Theory:** PKI, trust store, cert chains, service auth.
- **Lab / design:** Enable HTTPS locally; examine certificate validation.
- **Interview prompt:** *What does mTLS authenticate?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 39 — OAuth2/OIDC, JWT and Spring Security

- **Theory:** Scopes, issuer/audience verification, token lifecycle.
- **Lab / design:** Secure endpoints with resource-server JWT validation.
- **Interview prompt:** *How do you validate an incoming JWT safely?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 40 — OWASP and secrets management

- **Theory:** Threat modeling, least privilege, injection, SSRF, logs and secrets.
- **Lab / design:** Threat model platform; secure config and audit sensitive flows.
- **Interview prompt:** *How would you secure a Spring Boot microservice?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

**Phase checkpoint:** 30–45-minute English architecture mock + demonstrable code/ADR/test evidence for this phase.

### Phase 5 — Cloud & Infrastructure

#### Day 41 — Docker and container supply chain

- **Theory:** Multi-stage builds, base image pinning, scanning, nonroot.
- **Lab / design:** Containerize services with health probes and limits.
- **Interview prompt:** *Why run containers as nonroot?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 42 — Kubernetes core architecture

- **Theory:** Control plane, scheduling, reconciliation and networking.
- **Lab / design:** Deploy services to kind/minikube.
- **Interview prompt:** *How does a Deployment maintain desired state?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 43 — Kubernetes workloads and networking

- **Theory:** Services, Ingress/Gateway API, config, secrets.
- **Lab / design:** Define Deployments and Services; local ingress.
- **Interview prompt:** *Ingress vs Service: responsibilities?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 44 — Kubernetes operations

- **Theory:** Readiness/liveness, HPA, resource requests/limits.
- **Lab / design:** Scale workloads; induce OOM/failed readiness safely.
- **Interview prompt:** *How can wrong health probes cause an outage?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 45 — AWS compute and orchestration choices

- **Theory:** ECS/Fargate/EKS; cost, operations and workloads.
- **Lab / design:** Architecture ADR choosing ECS vs EKS.
- **Interview prompt:** *When is ECS simpler than EKS?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 46 — AWS networking and IAM basics

- **Theory:** VPC, subnets, security groups, least privilege.
- **Lab / design:** Draw secure deployment boundary with public/private paths.
- **Interview prompt:** *How do security groups and IAM differ?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 47 — CloudFormation fundamentals

- **Theory:** Templates, resources, parameters, outputs, intrinsic functions.
- **Lab / design:** Create validated template for VPC + security group.
- **Interview prompt:** *How does CloudFormation manage state?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 48 — CloudFormation operations

- **Theory:** Change sets, stacks, drift, nested stacks, rollback.
- **Lab / design:** Execute change set in sandbox if budget permits; review drift.
- **Interview prompt:** *What happens on stack update failure?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 49 — Terraform and IaC comparison

- **Theory:** State, providers, modules, drift, plan, secrets.
- **Lab / design:** Build equivalent nonproduction Terraform configuration.
- **Interview prompt:** *CloudFormation vs Terraform: when and why?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 50 — CI/CD and progressive delivery

- **Theory:** Build/test/security gates, canary, blue-green and rollback.
- **Lab / design:** Pipeline with integration tests and staged promotion.
- **Interview prompt:** *How deliver schema changes without downtime?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

**Phase checkpoint:** 30–45-minute English architecture mock + demonstrable code/ADR/test evidence for this phase.

### Phase 6 — Production Engineering

#### Day 51 — Centralized structured logging

- **Theory:** Correlation IDs, PII redaction and log aggregation.
- **Lab / design:** JSON logs with trace and request IDs.
- **Interview prompt:** *How trace requests without logging secrets?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 52 — Metrics and SRE

- **Theory:** RED/USE, SLIs/SLOs, error budget and alerts.
- **Lab / design:** Micrometer dashboards for latency/errors/saturation.
- **Interview prompt:** *How do you define a useful SLO?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 53 — Distributed tracing

- **Theory:** OpenTelemetry context propagation, spans and sampling.
- **Lab / design:** Trace end-to-end payment flow with collector.
- **Interview prompt:** *Why are logs alone insufficient?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 54 — Testing distributed services

- **Theory:** Consumer-driven contracts, component tests, Testcontainers.
- **Lab / design:** Contract tests + database/broker integration suite.
- **Interview prompt:** *How do you test without one enormous E2E suite?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 55 — Chaos and incident response

- **Theory:** Fault injection, runbooks, root cause and rollback.
- **Lab / design:** Simulate dependency outage; produce incident report.
- **Interview prompt:** *How would you triage high p99 latency?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 56 — Caching patterns

- **Theory:** Cache-aside, TTL, invalidation and consistency.
- **Lab / design:** Redis merchant read cache with invalidation tests.
- **Interview prompt:** *When can cache harm correctness?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 57 — Pools and Java concurrency

- **Theory:** JDBC pools, executors, virtual threads and backpressure.
- **Lab / design:** Tune HikariCP/thread pools under load.
- **Interview prompt:** *Why doesn't increasing threads always help?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 58 — Large file streaming

- **Theory:** NIO, buffered IO, charset, backpressure, batch and memory bounds.
- **Lab / design:** Stream 20GB-equivalent synthetic CSV with chunking, resume and metrics.
- **Interview prompt:** *How read and process a 20GB file in Java?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 59 — Load testing and queue backpressure

- **Theory:** k6, saturation, rate control, capacity and Little's Law.
- **Lab / design:** Run k6 scenarios; record throughput, p95, bottlenecks.
- **Interview prompt:** *How find a performance bottleneck?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 60 — Scalability, HA and DR

- **Theory:** Horizontal scaling, RPO/RTO, backups and disaster recovery.
- **Lab / design:** Failure review; capacity plan and restore drill.
- **Interview prompt:** *What are RPO and RTO?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

**Phase checkpoint:** 30–45-minute English architecture mock + demonstrable code/ADR/test evidence for this phase.

### Phase 7 — System Design & Evaluation

#### Day 61 — System Design requirements and estimates

- **Theory:** Clarify functional/nonfunctional requirements; QPS/storage/latency.
- **Lab / design:** Write architecture requirements and capacity estimates.
- **Interview prompt:** *How start an ambiguous design question?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 62 — Payment system design

- **Theory:** Idempotency, ledger invariants, auth/capture/refund, reconciliation.
- **Lab / design:** Present final payment architecture and tradeoffs.
- **Interview prompt:** *How avoid charging twice?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 63 — Large file processing design

- **Theory:** Streaming, chunking, checkpointing, ordering and failure recovery.
- **Lab / design:** Present resumable ingestion design and run failure drill.
- **Interview prompt:** *How process billions of CSV rows safely?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 64 — E-commerce distributed design

- **Theory:** Orders, stock reservation, saga, caching and async events.
- **Lab / design:** Whiteboard e-commerce design; challenge consistency.
- **Interview prompt:** *How prevent overselling inventory?*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

#### Day 65 — Final evaluation

- **Theory:** Explain/implement/test/recover/system-design in English.
- **Lab / design:** 90-min mock, retrospective, README, gaps backlog.
- **Interview prompt:** *Defend decisions, alternatives and failure modes*
- **Definition of done:** explain decisions, show a reproducible artifact, demonstrate at least one negative/failure scenario or explicit limitation, record test evidence and update notes.

**Phase checkpoint:** 30–45-minute English architecture mock + demonstrable code/ADR/test evidence for this phase.

## Pattern coverage catalog (recognize; implement priority patterns)

| Category | Patterns |
|---|---|
| Decomposition | Business Capability, Subdomain, Strangler Fig, Anti-Corruption Layer, Branch by Abstraction |
| Communication | API Gateway, BFF, API Composition, Aggregator, Scatter-Gather, Service Discovery |
| Data and transactions | Database per Service, Saga, Transactional Outbox, CDC, CQRS, Event Sourcing, Materialized View |
| Messaging | Pub/Sub, Competing Consumers, Idempotent Consumer, DLQ, Claim Check |
| Resilience | Timeout, Retry + Jitter, Circuit Breaker, Bulkhead, Rate Limiting, Fallback, Load Shedding |
| Performance | Cache-Aside, Write-Through, Write-Behind, Sharding, Queue-Based Load Leveling |
| Deployment | Sidecar, Externalized Configuration, Blue-Green, Canary, Rolling |
| Observability and testing | Distributed Tracing, Log Aggregation, Health Check API, Consumer-Driven Contract Testing |

## Project — Payment Processing Platform

**Progressive architecture:** modular monolith → bounded contexts → first extracted service → gateway and resilient service calls → database ownership → event broker + outbox + idempotent consumers → saga → OAuth2/TLS/least-privilege → local container platform → CloudFormation templates → telemetry + load and failure testing.

**Initial service candidates:** Payment, Account, Merchant, Reporting and Notification. Split only after documenting a business boundary, deployment and data-ownership rationale. Keep independently owned schemas/data stores; no production dependencies on cross-service database joins.

**Core domain invariants:** unique idempotency key per operation and scope; durable state transitions; exactly one effect on a ledger per logical transaction; auditability and compensation/reconciliation for incomplete distributed workflows. External messages are at-least-once in typical configurations; design consumers accordingly.

**Repository structure (create once when starting):**

```text
[MaestrIA] Microservices-Design-Patterns/
  Roadmap.md
  notes/                     # per-session detailed notes
  manual-notes/              # condensed recall sheets
  anki/                      # TSV files, Front Back Tags
  src/payment-platform/      # modular monolith -> services
  infra/cloudformation/      # templates, cost notes and teardown
  labs/                      # load tests, fault injection and results
  docs/adr/                  # architecture decision records
```

## Assessment rubric

Each weekly mock scores **0–5** on: technical accuracy, pattern selection, trade-offs, implementation and testing, operational safety, and English explanation. Record concrete improvements and repeat weak topics. Final completion requires reproducible demo, at least one fault-injection report, an architecture decision log, security review, load-test report, and a 90-minute English mock.

## Portfolio acceptance checklist

- [ ] Modular monolith with explicit bounded contexts and documented decomposition decisions
- [ ] REST/gRPC contract and Gateway, with latency/error budgets
- [ ] Circuit Breaker, retries, timeouts, load shedding tested under failure
- [ ] Separated ownership of transactional data; no shared-table coupling
- [ ] Saga and transactional outbox with failure recovery
- [ ] Idempotent consumer and DLQ replay plan
- [ ] OAuth2/OIDC, JWT validation, TLS and secret hygiene
- [ ] Containerization and local orchestration
- [ ] CloudFormation templates validated, minimal IAM and cleanup instructions
- [ ] Correlated logs, traces, metrics and actionable dashboards
- [ ] Streaming large-file ingestion with bounded memory and restartability
- [ ] Load-test benchmarks and documented architecture trade-offs
- [ ] Final English system-design mock completed

## Source-of-truth policy

This file is the canonical roadmap for this **future** track. Do not mark a session complete or assign a start date until Java and Oracle are finished. Keep existing roadmaps intact. When starting, create Day 01 note + code module; new days extend a single codebase rather than throwaway examples.
