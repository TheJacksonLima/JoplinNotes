# AI & WMS Mastery — Claude Developer Foundations Roadmap

**Start:** Monday, 2026-12-07  
**Final review / certification target:** 2027-02-28  
**Cadence:** 90 minutes Monday–Saturday; Sunday rest; 9h/week × 12 weeks = 108h (72 blocks).  
**Primary objective:** pass Claude Certified Developer – Foundations (CCDV-F).  
**Secondary objectives:** AI engineering fluency, Spring AI mastery and WMS functional/technical proficiency.

[Master coordination roadmap](../Master_Learning_Roadmap.md) · [Existing WMS integration lab](../%5BMaestrIA%5D%20WMS-Project/WMS_Catalyst_Integration_Lab_30_Day_Roadmap.md)

This replaces the earlier Architect-focused AI plan, not the Java Payment or Oracle roadmaps. Tech Lead is paused. Integrate the Forward Deployed Engineer path into study hours, not as a separate workload. Select exercises from the existing 30-session WMS lab instead of requiring completion of both curricula separately. Use only synthetic data and independently developed rules; never publish employer/client code, credentials or internal specifications.

## Official certification reference

[CCDV-F guide v1.1, effective December 7, 2026](https://cc.sj-cdn.net/instructor/6nizmqk8tpzpfjvt6qmmav7rh/public/1794946771/Claude_Certified_Developer_-_Foundations_Exam_Guide_Updated_Dec_7.pdf) is the source of truth. [Partner Academy](https://anthropic-partners.skilljar.com/) · [FDE learning path](https://anthropic-partners.skilljar.com/path/claude-fde).

70 items (60 scored, 10 unscored), 120 minutes, scenario-based questions with selection count specified, scaled passing score 720/1000, standard fee USD 125, validity 12 months. Check current exam guide and partner discount before booking. Anthropic describes six months of Claude practice as typical experience; this accelerated 12-week plan is not a guarantee of passing.

| Domain | Weight |
|---|---:|
| D1 Agents and Workflows | 17% |
| D2 Applications and Integration | 20% |
| D3 Claude Code | 8% |
| D4 Eval, Testing, and Debugging | 10% |
| D5 Model Selection and Optimization | 12% |
| D6 Prompt and Context Engineering | 15% |
| D7 Security and Safety | 8% |
| D8 Tools and MCP | 10% |

Spring AI and WMS are complementary practical skills, not required exam technologies. The following labs and thresholds are our proposed preparation plan.

## Standard weekly rhythm

| Day | 90-minute block |
|---|---|
| Monday | Academy (60m), theory (30m) |
| Tuesday | Academy (60m), exam questions (30m) |
| Wednesday | WMS functional study (60m), AI theory (30m) |
| Thursday | Native Claude API/SDK or Spring AI coding (90m) |
| Friday | Coding (60m), certification questions (30m) |
| Saturday | WMS scenario (30m), coding (30m), English interview and weekly review (30m) |

Totals: Academy 2h, theory 1h, WMS 1.5h, coding 3h, questions/review 1.5h. In mock weeks, replace scheduled activities with exam blocks rather than adding hours. A 120-minute mock can use 30 minutes from an adjacent study block, with the remaining weekly total unchanged. In weeks 11–12 allocate 4h to two mocks, 3h to corrections and targeted study, 1h to interview/demo, 1h to readiness/admin (exam week: replace one mock with official exam if needed; Sunday remains rest unless exam availability requires otherwise).

## Weekly milestones
| Week | Dates (inclusive) | Target | Cumulative hours |
|---:|---|---|---:|
| 1 | 2026-12-07 – 2026-12-13 | AI foundations and warehouse architecture | 9 |
| 2 | 2026-12-14 – 2026-12-20 | Claude API and inbound | 18 |
| 3 | 2026-12-21 – 2026-12-27 | Prompting and directed putaway | 27 |
| 4 | 2026-12-28 – 2027-01-03 | Claude Code and inventory | 36 |
| 5 | 2027-01-04 – 2027-01-10 | Tool design and inventory control | 45 |
| 6 | 2027-01-11 – 2027-01-17 | MCP and warehouse integrations | 54 |
| 7 | 2027-01-18 – 2027-01-24 | Agents and outbound | 63 |
| 8 | 2027-01-25 – 2027-01-31 | Context and warehouse knowledge | 72 |
| 9 | 2027-02-01 – 2027-02-07 | Evaluation, debugging and automation | 81 |
| 10 | 2027-02-08 – 2027-02-14 | Optimization, security and production | 90 |
| 11 | 2027-02-15 – 2027-02-21 | Certification intensive review | 99 |
| 12 | 2027-02-22 – 2027-02-28 | Final assessment and certification | 108 |

## Detailed weekly plan and dated sessions

### Week 1 — AI foundations and warehouse architecture (2026-12-07 to 2026-12-13)
**Domains:** D5, D1

- [ ] AI / exam: LLM mechanics, tokens, sampling, context, adaptive thinking, effort; Claude API vs Code vs Agent SDK vs Managed Agents; workflow vs agent.
- [ ] WMS: Warehouse lifecycle, ERP/WMS/WCS/WES, SKU, LPN, zones, locations.
- [ ] Practical lab: Create Spring Boot + Spring AI project; native Messages API request; compare model output and usage; basic warehouse assistant.
- [ ] English interview: Explain why inventory balances must be deterministic.
- [ ] Milestone: Baseline and FDE enrollment; review official guide.

| Date | Planned session |
|---|---|
| 2026-12-07 | Academy + theory |
| 2026-12-08 | Academy + exam questions |
| 2026-12-09 | WMS functional study + theory |
| 2026-12-10 | Native Claude / Spring AI lab |
| 2026-12-11 | Continue lab + exam questions |
| 2026-12-12 | WMS scenario + coding + interview/review |
| 2026-12-13 | Rest / weekly milestone deadline |

### Week 2 — Claude API and inbound (2026-12-14 to 2026-12-20)
**Domains:** D2, D5

- [ ] AI / exam: Message/content blocks, tool-use stop reasons, streaming terminal events, vision, Files API, error classes, timeouts, rate limits and retry/fallback.
- [ ] WMS: PO, ASN, receiving, inspection, over/under receiving.
- [ ] Practical lab: Minimal receiving fixture and ChatClient integration; native streaming lab; reproduce truncated response and fix event handling.
- [ ] English interview: How do you prevent duplicate receipts and distinguish transient from invalid requests?
- [ ] Milestone: FDE lessons; integration tests.

| Date | Planned session |
|---|---|
| 2026-12-14 | Academy + theory |
| 2026-12-15 | Academy + exam questions |
| 2026-12-16 | WMS functional study + theory |
| 2026-12-17 | Native Claude / Spring AI lab |
| 2026-12-18 | Continue lab + exam questions |
| 2026-12-19 | WMS scenario + coding + interview/review |
| 2026-12-20 | Rest / weekly milestone deadline |

### Week 3 — Prompting and directed putaway (2026-12-21 to 2026-12-27)
**Domains:** D6, D2

- [ ] AI / exam: System/user boundaries, examples, input sanitization, strict schemas, defensive parsing, targeted retries, structured output.
- [ ] WMS: Directed putaway, capacity, zone eligibility, compatibility, exceptions.
- [ ] Practical lab: Extract synthetic ASN fields; validate Java records; deterministic location rules with AI explanation.
- [ ] English interview: How do you distinguish schema validity from business correctness?
- [ ] Milestone: FDE lessons; compare prompt versions.

| Date | Planned session |
|---|---|
| 2026-12-21 | Academy + theory |
| 2026-12-22 | Academy + exam questions |
| 2026-12-23 | WMS functional study + theory |
| 2026-12-24 | Native Claude / Spring AI lab |
| 2026-12-25 | Continue lab + exam questions |
| 2026-12-26 | WMS scenario + coding + interview/review |
| 2026-12-27 | Rest / weekly milestone deadline |

### Week 4 — Claude Code and inventory (2026-12-28 to 2027-01-03)
**Domains:** D3, D2

- [ ] AI / exam: CLAUDE.md precedence, settings.json, permissions, sessions, headless/streaming modes, skills, plugins, rules, hooks, subagents, commands; model/prompt pinning and CI configuration.
- [ ] WMS: Available/reserved stock, lot/serial tracking, expiry, FIFO/FEFO.
- [ ] Practical lab: Configure WMS repo; write a reusable review skill; use Spring AI advisors and memory; inspect configuration differences.
- [ ] English interview: When is a hook better than a prompt or skill?
- [ ] Milestone: Aim to complete FDE path.

| Date | Planned session |
|---|---|
| 2026-12-28 | Academy + theory |
| 2026-12-29 | Academy + exam questions |
| 2026-12-30 | WMS functional study + theory |
| 2026-12-31 | Native Claude / Spring AI lab |
| 2027-01-01 | Continue lab + exam questions |
| 2027-01-02 | WMS scenario + coding + interview/review |
| 2027-01-03 | Rest / weekly milestone deadline |

### Week 5 — Tool design and inventory control (2027-01-04 to 2027-01-10)
**Domains:** D8, D1, D7

- [ ] AI / exam: Schemas, specific descriptions, minimal results, errors, execution location, approval, least privilege, agent loops and deterministic hooks.
- [ ] WMS: Cycle count, holds, adjustments, reconciliation.
- [ ] Practical lab: Implement read-only @Tool methods for inventory, locations and putaway; exercise native tool loop and deny unauthorized mutation.
- [ ] English interview: How should a tool respond to a malformed SKU or repeated request?
- [ ] Milestone: Official Developer preparation; tool tests.

| Date | Planned session |
|---|---|
| 2027-01-04 | Academy + theory |
| 2027-01-05 | Academy + exam questions |
| 2027-01-06 | WMS functional study + theory |
| 2027-01-07 | Native Claude / Spring AI lab |
| 2027-01-08 | Continue lab + exam questions |
| 2027-01-09 | WMS scenario + coding + interview/review |
| 2027-01-10 | Rest / weekly milestone deadline |

### Week 6 — MCP and warehouse integrations (2027-01-11 to 2027-01-17)
**Domains:** D8, D2, D7

- [ ] AI / exam: MCP tools/resources/prompts, stdio vs HTTP, authentication, configuration and discovery; built-in vs custom tools vs skills vs MCP.
- [ ] WMS: ERP messages, receiving/shipping interfaces, external automation contracts.
- [ ] Practical lab: Spring AI MCP server/client; connect native Claude client; simulate structured tool errors and permission checks.
- [ ] English interview: When is MCP preferable to a direct function call?
- [ ] Milestone: Timed diagnostic: 70 items / 120 min; target 70%.

| Date | Planned session |
|---|---|
| 2027-01-11 | Academy and theory |
| 2027-01-12 | Academy and questions |
| 2027-01-13 | WMS and theory |
| 2027-01-14 | Practical coding (60m) |
| 2027-01-15 | Timed diagnostic (120m; includes 30m from Thursday) |
| 2027-01-16 | Lab, interview, review |
| 2027-01-17 | Rest / weekly milestone deadline |

### Week 7 — Agents and outbound (2027-01-18 to 2027-01-24)
**Domains:** D1, D8

- [ ] AI / exam: Agent SDK definitions, custom harnesses, managed runtime tradeoffs, routing, parallelism, coordinator/subagents, explicit context, isolation, termination, hooks and trace diagnosis.
- [ ] WMS: Order reservation/allocation, waves, picking, packing, shipping.
- [ ] Practical lab: Python or TypeScript native Agent SDK investigation of blocked order; compare deterministic Spring AI workflow; enforce bounded loops.
- [ ] English interview: When should a workflow replace an autonomous agent?
- [ ] Milestone: Assess agent traces and review incorrect answers.

| Date | Planned session |
|---|---|
| 2027-01-18 | Academy + theory |
| 2027-01-19 | Academy + exam questions |
| 2027-01-20 | WMS functional study + theory |
| 2027-01-21 | Native Claude / Spring AI lab |
| 2027-01-22 | Continue lab + exam questions |
| 2027-01-23 | WMS scenario + coding + interview/review |
| 2027-01-24 | Rest / weekly milestone deadline |

### Week 8 — Context and warehouse knowledge (2027-01-25 to 2027-01-31)
**Domains:** D6, D5

- [ ] AI / exam: Compaction, pruning, fresh sessions, grounding with citations and not-found behavior, full context vs retrieval, context budgets.
- [ ] WMS: Replenishment, forward-pick and reserve areas, SOPs.
- [ ] Practical lab: Spring AI RAG with pgvector, synthetic SOPs, metadata filters, evidence citations; test absent and conflicting evidence.
- [ ] English interview: How do you avoid applying a procedure from the wrong facility?
- [ ] Milestone: Review long-session behavior and retrieval quality.

| Date | Planned session |
|---|---|
| 2027-01-25 | Academy + theory |
| 2027-01-26 | Academy + exam questions |
| 2027-01-27 | WMS functional study + theory |
| 2027-01-28 | Native Claude / Spring AI lab |
| 2027-01-29 | Continue lab + exam questions |
| 2027-01-30 | WMS scenario + coding + interview/review |
| 2027-01-31 | Rest / weekly milestone deadline |

### Week 9 — Evaluation, debugging and automation (2027-02-01 to 2027-02-07)
**Domains:** D4, D1, D7

- [ ] AI / exam: Golden sets, regression and behavioral tests, human-calibrated LLM judge, metrics; trace diagnosis of refusal, hallucination, under-action, format drift and context loss.
- [ ] WMS: WCS/WES, dispatch, acknowledgements, synchronization, recovery.
- [ ] Practical lab: Generic automation simulator; read-only incident investigator; evaluate at least 30 synthetic cases, including injection and partial failures.
- [ ] English interview: How do you recover when the automation acknowledgement is missing?
- [ ] Milestone: Timed mock: 70 items / 120 min; target 80%.

| Date | Planned session |
|---|---|
| 2027-02-01 | Academy and theory |
| 2027-02-02 | Academy and questions |
| 2027-02-03 | WMS and theory |
| 2027-02-04 | Practical coding (60m) |
| 2027-02-05 | Timed diagnostic (120m; includes 30m from Thursday) |
| 2027-02-06 | Lab, interview, review |
| 2027-02-07 | Rest / weekly milestone deadline |

### Week 10 — Optimization, security and production (2027-02-08 to 2027-02-14)
**Domains:** D5, D7, D2, D3

- [ ] AI / exam: Model tier tradeoffs, model release regression, cache breakpoints, token budgets, batch/custom_id, cost measurement; key scopes, rotation, server proxy, environment isolation, layered guardrails; CI review.
- [ ] WMS: Throughput, dock-to-stock, stock accuracy, picking productivity.
- [ ] Practical lab: Measure cache and batch costs; implement secure key handling, rate limits and observability; run local Docker deployment; CI structured review.
- [ ] English interview: How do you lower cost without regressing quality or leaking warehouse data?
- [ ] Milestone: Close blueprint gaps and confirm exam eligibility/booking options.

| Date | Planned session |
|---|---|
| 2027-02-08 | Academy + theory |
| 2027-02-09 | Academy + exam questions |
| 2027-02-10 | WMS functional study + theory |
| 2027-02-11 | Native Claude / Spring AI lab |
| 2027-02-12 | Continue lab + exam questions |
| 2027-02-13 | WMS scenario + coding + interview/review |
| 2027-02-14 | Rest / weekly milestone deadline |

### Week 11 — Certification intensive review (2027-02-15 to 2027-02-21)
**Domains:** All

- [ ] AI / exam: Review every official objective, native API/SDK and MCP labs, wrong-answer journal, official samples and scenario-based multi-response questions.
- [ ] WMS: Review end-to-end warehouse flow and invariants.
- [ ] Practical lab: Fix only defects affecting certification learning; freeze optional features.
- [ ] English interview: Explain model, runtime, tool and security tradeoffs in English.
- [ ] Milestone: Two timed mocks; target 85% overall, 75% per domain.

| Date | Planned session |
|---|---|
| 2027-02-15 | Official guide and gap review |
| 2027-02-16 | Timed mock (120m; borrow 30m from Wednesday) |
| 2027-02-17 | Review mock errors (60m) |
| 2027-02-18 | Native lab / targeted corrections |
| 2027-02-19 | Second mock or official exam (120m; borrow 30m from Saturday) |
| 2027-02-20 | Final review / readiness (60m) |
| 2027-02-21 | Rest / weekly milestone deadline |

### Week 12 — Final assessment and certification (2027-02-22 to 2027-02-28)
**Domains:** All

- [ ] AI / exam: Two timed mocks, targeted gap review, final practical demonstration; verify current guide, ID and Pearson requirements.
- [ ] WMS: Demonstrate receiving, putaway, inventory and incident investigation.
- [ ] Practical lab: Run tests; publish synthetic demo and evidence; no additional scope.
- [ ] English interview: Final English technical interview.
- [ ] Milestone: Target 85% overall and 80% per domain consistently; sit exam if ready.

| Date | Planned session |
|---|---|
| 2027-02-22 | Official guide and gap review |
| 2027-02-23 | Timed mock (120m; borrow 30m from Wednesday) |
| 2027-02-24 | Review mock errors (60m) |
| 2027-02-25 | Native lab / targeted corrections |
| 2027-02-26 | Second mock or official exam (120m; borrow 30m from Saturday) |
| 2027-02-27 | Final review / readiness (60m) |
| 2027-02-28 | Rest / weekly milestone deadline |

## Exam competency checklist

Use the official guide for full wording. Mark a competency done only after explaining it, demonstrating it, and answering relevant practice scenarios.

- [ ] D1: choose architecture/runtime; construct SDK agents and hooks; diagnose trace failures.
- [ ] D2: Messages API mechanics; application boundaries; environment and SDLC configuration; resilient integration including streams and files.
- [ ] D3: Claude Code operation, permissions and configuration; select/package extensions.
- [ ] D4: design meaningful evaluations and calibrated judges; isolate integration vs model failures.
- [ ] D5: generation settings; model selection and release regression; measure and optimize costs.
- [ ] D6: long-session context; evidence-driven prompt revision; structured output and parsing; grounded citations.
- [ ] D7: injection defense; deterministic authorization/guardrails; safe credential lifecycle.
- [ ] D8: tool contracts and minimal results; MCP integration; choose appropriate capability mechanism.

## Practical project: WMS AI Copilot

Java 21+, compatible Spring Boot/Spring AI releases, Claude API, PostgreSQL/pgvector, JUnit/Testcontainers and Docker. Use Python or TypeScript for native Agent SDK labs. Build a small modular WMS core rather than an entire warehouse platform. Select existing WMS lab exercises as needed.

1. ASN extraction and receiving discrepancy assistant.
2. Inventory and location query tools; read-only MCP interface.
3. Directed putaway explanation and blocked order investigator.
4. Grounded SOP assistant with RAG.
5. Automation incident investigator with evaluation, security and monitoring.

Inventory changes, allocation, location eligibility and authorization are enforced by deterministic application rules. No model may execute inventory mutations or warehouse automation commands. Use mock APIs if credentials or budget are unavailable, but validate native Claude behavior when access permits.

## Day 1 — Monday, December 7

- [ ] 15m: open and review CCDV-F guide and exam blueprint.
- [ ] 45m: continue FDE course, starting with AI capabilities and limitations.
- [ ] 20m: study LLM vs agent vs workflow, context and tokens.
- [ ] 10m: map WMS/ERP/WCS/WES roles and record notes.

## Progress and readiness

| Week | Hours actual | Academy progress | Lab evidence | Mock / domain gaps | Completed date |
|---|---|---|---|---|---|
| 1 | | | | | |
| 2 | | | | | |
| 3 | | | | | |
| 4 | | | | | |
| 5 | | | | | |
| 6 | | | | | |
| 7 | | | | | |
| 8 | | | | | |
| 9 | | | | | |
| 10 | | | | | |
| 11 | | | | | |
| 12 | | | | | |

Use original questions and official sample questions, never leaked live items. Target six timed mocks (weeks 6, 9, 11 twice, 12 twice; replace final mock with exam if necessary). Personal readiness gate: consistently ≥85% overall and ≥80% per domain; these are not official scoring equivalents. Verify the real exam appointment and eligibility separately. Exam target is the week ending February 28, not a booked appointment. If behind, reduce optional WMS scope first, protect certification preparation, and move the exam if readiness is insufficient. No catch-up on Sunday by default.

## Resources

- [Claude platform documentation](https://platform.claude.com/docs)
- [Claude Code](https://code.claude.com/docs)
- [MCP specification](https://modelcontextprotocol.io/)
- [Spring AI reference](https://docs.spring.io/spring-ai/reference/)
- [pgvector](https://github.com/pgvector/pgvector)
- [Supplementary Developer study guide](https://ccafguide.com/certifications/developer-foundations) — unofficial; validate against the current official guide.

**Definition of done:** FDE learning path completed; all eight Developer domains demonstrated; readiness gate met; official CCDV-F passed; WMS Copilot demo and notes available. Keep learning independent of Java and Oracle curricula.
