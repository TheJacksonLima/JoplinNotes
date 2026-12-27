# AI Engineering Mastery — Claude Developer Foundations Roadmap

**Start:** Monday, 2026-12-28  
**Final review / certification target:** 2027-03-21  
**Cadence:** 90 minutes Monday–Saturday; Sunday rest; 9h/week × 12 weeks = 108h (72 blocks).  
**Primary objective:** pass Claude Certified Developer – Foundations (CCDV-F).  
**Secondary objectives:** applied AI engineering fluency, Spring AI proficiency and production-ready LLM application design.

[Master coordination roadmap](../Master_Learning_Roadmap.md)

This replaces the earlier Architect-focused AI plan, not the Java Payment or Oracle roadmaps. Tech Lead is paused. Integrate the Forward Deployed Engineer path into study hours, not as a separate workload. This track is exclusively focused on AI engineering, with a domain-neutral, standalone AI Engineering Lab. Use only synthetic or public test data; never publish employer/client code, credentials or internal specifications.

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

Spring AI is a complementary implementation framework, not a required exam technology. The following labs and thresholds are our proposed preparation plan.

## Standard weekly rhythm

| Day | 90-minute block |
|---|---|
| Monday | Academy (60m), theory (30m) |
| Tuesday | Academy (60m), exam questions (30m) |
| Wednesday | AI engineering drills (60m), AI theory (30m) |
| Thursday | Native Claude API/SDK or Spring AI coding (90m) |
| Friday | Coding (60m), certification questions (30m) |
| Saturday | AI scenario / evaluation (30m), coding (30m), English interview and weekly review (30m) |

Totals: Academy 2h, theory 1h, AI drills and evaluation 1.5h, coding 3h, questions/review 1.5h. In mock weeks, replace scheduled activities with exam blocks rather than adding hours. A 120-minute mock can use 30 minutes from an adjacent study block, with the remaining weekly total unchanged. In weeks 11–12 allocate 4h to two mocks, 3h to corrections and targeted study, 1h to interview/demo, 1h to readiness/admin (exam week: replace one mock with official exam if needed; Sunday remains rest unless exam availability requires otherwise).

## Weekly milestones
| Week | Dates (inclusive) | Target | Cumulative hours |
|---:|---|---|---:|
| 1 | 2026-12-28 – 2027-01-03 | LLM foundations and AI application architecture | 9 |
| 2 | 2027-01-04 – 2027-01-10 | Claude API and application integration | 18 |
| 3 | 2027-01-11 – 2027-01-17 | Prompt engineering and structured outputs | 27 |
| 4 | 2027-01-18 – 2027-01-24 | Claude Code and AI-assisted development | 36 |
| 5 | 2027-01-25 – 2027-01-31 | Tool design and safe execution | 45 |
| 6 | 2027-02-01 – 2027-02-07 | MCP and AI system integrations | 54 |
| 7 | 2027-02-08 – 2027-02-14 | Agents and workflow orchestration | 63 |
| 8 | 2027-02-15 – 2027-02-21 | Context engineering and RAG | 72 |
| 9 | 2027-02-22 – 2027-02-28 | Evaluation, testing and debugging | 81 |
| 10 | 2027-03-01 – 2027-03-07 | Optimization, security and production | 90 |
| 11 | 2027-03-08 – 2027-03-14 | Certification intensive review | 99 |
| 12 | 2027-03-15 – 2027-03-21 | Final assessment and certification | 108 |

## Detailed weekly plan and dated sessions

### Week 1 — LLM foundations and AI application architecture (2026-12-28 to 2027-01-03)
**Domains:** D5, D1

- [ ] AI / exam: LLM mechanics, tokens, sampling, context, adaptive thinking, effort; Claude API vs Code vs Agent SDK vs Managed Agents; workflow vs agent.
- [ ] AI engineering: distinguish inference, training and fine-tuning; map model, application, retrieval, tools and runtime boundaries.
- [ ] Practical lab: Create Spring Boot + Spring AI project; native Messages API request; compare model output and usage; basic technical knowledge assistant.
- [ ] English interview: Explain the distinction between an LLM, an agent, and a deterministic workflow.
- [ ] Milestone: Baseline and FDE enrollment; review official guide.

| Date | Planned session |
|---|---|
| 2026-12-28 | Academy + theory |
| 2026-12-29 | Academy + exam questions |
| 2026-12-30 | AI engineering drills + theory |
| 2026-12-31 | Native Claude / Spring AI lab |
| 2027-01-01 | Continue lab + exam questions |
| 2027-01-02 | AI scenario / evaluation + coding + interview/review |
| 2027-01-03 | Rest / weekly milestone deadline |

### Week 2 — Claude API and application integration (2027-01-04 to 2027-01-10)
**Domains:** D2, D5

- [ ] AI / exam: Message/content blocks, tool-use stop reasons, streaming terminal events, vision, Files API, error classes, timeouts, rate limits and retry/fallback.
- [ ] AI engineering: design a reliable provider integration; account for streaming, rate limits, API failures and token usage.
- [ ] Practical lab: Synthetic technical support fixture and ChatClient integration; native streaming lab; reproduce truncated response and fix event handling.
- [ ] English interview: How do you handle retries, partial streams and transient versus invalid API requests?
- [ ] Milestone: FDE lessons; integration tests.

| Date | Planned session |
|---|---|
| 2027-01-04 | Academy + theory |
| 2027-01-05 | Academy + exam questions |
| 2027-01-06 | AI engineering drills + theory |
| 2027-01-07 | Native Claude / Spring AI lab |
| 2027-01-08 | Continue lab + exam questions |
| 2027-01-09 | AI scenario / evaluation + coding + interview/review |
| 2027-01-10 | Rest / weekly milestone deadline |

### Week 3 — Prompt engineering and structured outputs (2027-01-11 to 2027-01-17)
**Domains:** D6, D2

- [ ] AI / exam: System/user boundaries, examples, input sanitization, strict schemas, defensive parsing, targeted retries, structured output.
- [ ] AI engineering: design reusable prompt templates, compare zero-shot and few-shot approaches, and validate outputs against an explicit contract.
- [ ] Practical lab: Extract structured fields from synthetic technical incident reports; validate Java records, reject malformed output, and separate deterministic validation from AI-generated explanation.
- [ ] English interview: How do you distinguish schema validity from business correctness?
- [ ] Milestone: FDE lessons; compare prompt versions.

| Date | Planned session |
|---|---|
| 2027-01-11 | Academy + theory |
| 2027-01-12 | Academy + exam questions |
| 2027-01-13 | AI engineering drills + theory |
| 2027-01-14 | Native Claude / Spring AI lab |
| 2027-01-15 | Continue lab + exam questions |
| 2027-01-16 | AI scenario / evaluation + coding + interview/review |
| 2027-01-17 | Rest / weekly milestone deadline |

### Week 4 — Claude Code and AI-assisted development (2027-01-18 to 2027-01-24)
**Domains:** D3, D2

- [ ] AI / exam: CLAUDE.md precedence, settings.json, permissions, sessions, headless/streaming modes, skills, plugins, rules, hooks, subagents, commands; model/prompt pinning and CI configuration.
- [ ] AI engineering: use Claude Code to review, refactor and test code; constrain permissions and verify generated changes before accepting them.
- [ ] Practical lab: Configure the AI Engineering Lab repo; write a reusable review skill; use Spring AI advisors and memory; inspect configuration differences.
- [ ] English interview: When is a hook better than a prompt or skill?
- [ ] Milestone: Aim to complete FDE path.

| Date | Planned session |
|---|---|
| 2027-01-18 | Academy + theory |
| 2027-01-19 | Academy + exam questions |
| 2027-01-20 | AI engineering drills + theory |
| 2027-01-21 | Native Claude / Spring AI lab |
| 2027-01-22 | Continue lab + exam questions |
| 2027-01-23 | AI scenario / evaluation + coding + interview/review |
| 2027-01-24 | Rest / weekly milestone deadline |

### Week 5 — Tool design and safe execution (2027-01-25 to 2027-01-31)
**Domains:** D8, D1, D7

- [ ] AI / exam: Schemas, specific descriptions, minimal results, errors, execution location, approval, least privilege, agent loops and deterministic hooks.
- [ ] AI engineering: design deterministic authorization, input validation, bounded execution and idempotency for model-invoked tools.
- [ ] Practical lab: Implement read-only @Tool methods to look up synthetic incidents, service status and runbooks; exercise the native tool loop and deny unauthorized mutation.
- [ ] English interview: How should a tool respond to malformed inputs or repeated requests?
- [ ] Milestone: Official Developer preparation; tool tests.

| Date | Planned session |
|---|---|
| 2027-01-25 | Academy + theory |
| 2027-01-26 | Academy + exam questions |
| 2027-01-27 | AI engineering drills + theory |
| 2027-01-28 | Native Claude / Spring AI lab |
| 2027-01-29 | Continue lab + exam questions |
| 2027-01-30 | AI scenario / evaluation + coding + interview/review |
| 2027-01-31 | Rest / weekly milestone deadline |

### Week 6 — MCP and AI system integrations (2027-02-01 to 2027-02-07)
**Domains:** D8, D2, D7

- [ ] AI / exam: MCP tools/resources/prompts, stdio vs HTTP, authentication, configuration and discovery; built-in vs custom tools vs skills vs MCP.
- [ ] AI engineering: design interoperability contracts for tools, resources and prompts; exercise discovery, transport and authentication.
- [ ] Practical lab: Spring AI MCP server/client; connect native Claude client; simulate structured tool errors and permission checks.
- [ ] English interview: When is MCP preferable to a direct function call?
- [ ] Milestone: Timed diagnostic: 70 items / 120 min; target 70%.

| Date | Planned session |
|---|---|
| 2027-02-01 | Academy and theory |
| 2027-02-02 | Academy and questions |
| 2027-02-03 | AI engineering drills and theory |
| 2027-02-04 | Practical coding (60m) |
| 2027-02-05 | Timed diagnostic (120m; includes 30m from Thursday) |
| 2027-02-06 | Lab, interview, review |
| 2027-02-07 | Rest / weekly milestone deadline |

### Week 7 — Agents and workflow orchestration (2027-02-08 to 2027-02-14)
**Domains:** D1, D8

- [ ] AI / exam: Agent SDK definitions, custom harnesses, managed runtime tradeoffs, routing, parallelism, coordinator/subagents, explicit context, isolation, termination, hooks and trace diagnosis.
- [ ] AI engineering: compare routing, chaining, parallelization and agent loops; define stopping criteria and human approval boundaries.
- [ ] Practical lab: Python or TypeScript native Agent SDK investigation of a synthetic application incident; compare deterministic Spring AI workflow; enforce bounded loops.
- [ ] English interview: When should a workflow replace an autonomous agent?
- [ ] Milestone: Assess agent traces and review incorrect answers.

| Date | Planned session |
|---|---|
| 2027-02-08 | Academy + theory |
| 2027-02-09 | Academy + exam questions |
| 2027-02-10 | AI engineering drills + theory |
| 2027-02-11 | Native Claude / Spring AI lab |
| 2027-02-12 | Continue lab + exam questions |
| 2027-02-13 | AI scenario / evaluation + coding + interview/review |
| 2027-02-14 | Rest / weekly milestone deadline |

### Week 8 — Context engineering and RAG (2027-02-15 to 2027-02-21)
**Domains:** D6, D5

- [ ] AI / exam: Compaction, pruning, fresh sessions, grounding with citations and not-found behavior, full context vs retrieval, context budgets.
- [ ] AI engineering: embeddings, vector similarity, chunking, metadata and retrieval tradeoffs; distinguish retrieval quality from generation quality.
- [ ] Practical lab: Spring AI RAG with pgvector, synthetic technical documentation and runbooks, metadata filters, evidence citations; test absent and conflicting evidence.
- [ ] English interview: How do you ground an answer in the correct source and prevent unsupported claims?
- [ ] Milestone: Review long-session behavior and retrieval quality.

| Date | Planned session |
|---|---|
| 2027-02-15 | Academy + theory |
| 2027-02-16 | Academy + exam questions |
| 2027-02-17 | AI engineering drills + theory |
| 2027-02-18 | Native Claude / Spring AI lab |
| 2027-02-19 | Continue lab + exam questions |
| 2027-02-20 | AI scenario / evaluation + coding + interview/review |
| 2027-02-21 | Rest / weekly milestone deadline |

### Week 9 — Evaluation, testing and debugging (2027-02-22 to 2027-02-28)
**Domains:** D4, D1, D7

- [ ] AI / exam: Golden sets, regression and behavioral tests, human-calibrated LLM judge, metrics; trace diagnosis of refusal, hallucination, under-action, format drift and context loss.
- [ ] AI engineering: construct reproducible test datasets and failure taxonomies; compare prompt, retrieval, tool and model regressions.
- [ ] Practical lab: Synthetic tool and provider failure simulator; read-only incident investigator; evaluate at least 30 synthetic cases, including injection and partial failures.
- [ ] English interview: How do you diagnose tool failure, retrieval failure and unreliable model output separately?
- [ ] Milestone: Timed mock: 70 items / 120 min; target 80%.

| Date | Planned session |
|---|---|
| 2027-02-22 | Academy and theory |
| 2027-02-23 | Academy and questions |
| 2027-02-24 | AI engineering drills and theory |
| 2027-02-25 | Practical coding (60m) |
| 2027-02-26 | Timed diagnostic (120m; includes 30m from Thursday) |
| 2027-02-27 | Lab, interview, review |
| 2027-02-28 | Rest / weekly milestone deadline |

### Week 10 — Optimization, security and production (2027-03-01 to 2027-03-07)
**Domains:** D5, D7, D2, D3

- [ ] AI / exam: Model tier tradeoffs, model release regression, cache breakpoints, token budgets, batch/custom_id, cost measurement; key scopes, rotation, server proxy, environment isolation, layered guardrails; CI review.
- [ ] AI engineering: establish quality, latency, token cost and reliability metrics; assess improvements against a representative evaluation set.
- [ ] Practical lab: Measure cache and batch costs; implement secure key handling, rate limits and observability; run local Docker deployment; CI structured review.
- [ ] English interview: How do you lower cost without regressing quality or leaking sensitive data?
- [ ] Milestone: Close blueprint gaps and confirm exam eligibility/booking options.

| Date | Planned session |
|---|---|
| 2027-03-01 | Academy + theory |
| 2027-03-02 | Academy + exam questions |
| 2027-03-03 | AI engineering drills + theory |
| 2027-03-04 | Native Claude / Spring AI lab |
| 2027-03-05 | Continue lab + exam questions |
| 2027-03-06 | AI scenario / evaluation + coding + interview/review |
| 2027-03-07 | Rest / weekly milestone deadline |

### Week 11 — Certification intensive review (2027-03-08 to 2027-03-14)
**Domains:** All

- [ ] AI / exam: Review every official objective, native API/SDK and MCP labs, wrong-answer journal, official samples and scenario-based multi-response questions.
- [ ] AI engineering: review end-to-end application architecture, tradeoffs and failure handling.
- [ ] Practical lab: Fix only defects affecting certification learning; freeze optional features.
- [ ] English interview: Explain model, runtime, tool and security tradeoffs in English.
- [ ] Milestone: Two timed mocks; target 85% overall, 75% per domain.

| Date | Planned session |
|---|---|
| 2027-03-08 | Official guide and gap review |
| 2027-03-09 | Timed mock (120m; borrow 30m from Wednesday) |
| 2027-03-10 | Review mock errors (60m) |
| 2027-03-11 | Native lab / targeted corrections |
| 2027-03-12 | Second mock or official exam (120m; borrow 30m from Saturday) |
| 2027-03-13 | Final review / readiness (60m) |
| 2027-03-14 | Rest / weekly milestone deadline |

### Week 12 — Final assessment and certification (2027-03-15 to 2027-03-21)
**Domains:** All

- [ ] AI / exam: Two timed mocks, targeted gap review, final practical demonstration; verify current guide, ID and Pearson requirements.
- [ ] AI engineering: demonstrate grounded Q&A, structured extraction, safe tool calls, MCP, bounded agent workflow and evaluation results.
- [ ] Practical lab: Run tests; publish synthetic demo and evidence; no additional scope.
- [ ] English interview: Final English technical interview.
- [ ] Milestone: Target 85% overall and 80% per domain consistently; sit exam if ready.

| Date | Planned session |
|---|---|
| 2027-03-15 | Official guide and gap review |
| 2027-03-16 | Timed mock (120m; borrow 30m from Wednesday) |
| 2027-03-17 | Review mock errors (60m) |
| 2027-03-18 | Native lab / targeted corrections |
| 2027-03-19 | Second mock or official exam (120m; borrow 30m from Saturday) |
| 2027-03-20 | Final review / readiness (60m) |
| 2027-03-21 | Rest / weekly milestone deadline |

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

## Practical project: AI Engineering Lab

Java 21+, compatible Spring Boot/Spring AI releases, Claude API, PostgreSQL/pgvector, JUnit/Testcontainers and Docker. Use Python or TypeScript for native Agent SDK labs. Build one evolving, standalone AI application using synthetic technical documentation, incident reports and mock services. Keep business-domain complexity minimal and focus on reusable AI capabilities.

1. Claude API and Spring AI assistant with validated structured output and streaming.
2. Safe read-only tools and an MCP client/server integration.
3. Bounded agent and deterministic workflow for synthetic incident investigation.
4. Document Q&A with embeddings, pgvector, retrieval and source citations.
5. Evaluation harness with at least 30 synthetic cases, failure injection, security, observability and cost/latency measurement.

Authorization, input validation and execution limits are enforced by deterministic application rules. Tools are read-only by default; any simulated side effect requires explicit approval and validation. Use mock APIs if credentials or budget are unavailable, but validate native Claude behavior when access permits.

## Day 1 — Monday, December 28

- [ ] 15m: open and review CCDV-F guide and exam blueprint.
- [ ] 45m: continue FDE course, starting with AI capabilities and limitations.
- [ ] 20m: study LLM vs agent vs workflow, context and tokens.
- [ ] 10m: map model, application, context, tools and agent-runtime boundaries; record notes.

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

Use original questions and official sample questions, never leaked live items. Target six timed mocks (weeks 6, 9, 11 twice, 12 twice; replace final mock with exam if necessary). Personal readiness gate: consistently ≥85% overall and ≥80% per domain; these are not official scoring equivalents. Verify the real exam appointment and eligibility separately. Exam target is the week ending March 21, 2027, not a booked appointment. If behind, reduce optional project scope first, protect certification preparation, and move the exam if readiness is insufficient. No catch-up on Sunday by default.

## Resources

- [Claude platform documentation](https://platform.claude.com/docs)
- [Claude Code](https://code.claude.com/docs)
- [MCP specification](https://modelcontextprotocol.io/)
- [Spring AI reference](https://docs.spring.io/spring-ai/reference/)
- [pgvector](https://github.com/pgvector/pgvector)
- [Supplementary Developer study guide](https://ccafguide.com/certifications/developer-foundations) — unofficial; validate against the current official guide.

**Definition of done:** FDE learning path completed; all eight Developer domains demonstrated; readiness gate met; official CCDV-F passed; AI Engineering Lab demo and notes available. Keep learning independent of Java and Oracle curricula.
