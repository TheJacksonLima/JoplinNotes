# Master Learning Roadmap — Coordination Plan

**Start:** 2026-12-07  
**Review horizon:** 2027-02-28 (12 weeks)  
**Purpose:** coordinate existing learning tracks, not replace their curricula or projects.

## Active tracks and source of truth

| Track | Status | Source | Objective |
|---|---|---|---|
| Java + Spring Boot | Active | [Java roadmap](%5BMaestrIA%5D%20Java_Spring%20boot/Roadmap.md) | Finish the existing Payment-domain project and prepare for Java OCP |
| Oracle SQL + PL/SQL | Active | [Oracle roadmap](%5BMaestrIA%5D%20Oracle/Oracle_SQL_PLSQL_90_Day_Master_Roadmap.md) | Senior database development, tuning and interviews; later PL/SQL certification |
| AI Engineering | Primary focus | [AI Engineering roadmap](%5BMaestrIA%5D%20AI/AI_Engineering_Mastery_Roadmap.md) + [Anthropic Partner Academy](https://anthropic-partners.skilljar.com/) | Claude Certified Developer – Foundations, Spring AI and applied AI engineering proficiency |
| Tech Lead / Microservices | Paused | [Microservices notes](%5BMaestrIA%5D%20Microservices-Design-Patterns/) | Resume later; preserve existing work |

The AI track is exclusively focused on AI engineering and Claude certification, with a standalone, domain-neutral AI Engineering Lab. The prior WMS integration lab is retained as an independent historical resource, not an active track. Keep Java's Payment domain and Oracle's existing practice schema unchanged. Use synthetic or public test data and independently developed code.

## Weekly schedule

Default: 90 minutes per block; AI Monday–Saturday, Java and Oracle alternating. Sunday off.

| Day | Block 1 | Block 2 | Total |
|---|---|---|---:|
| Monday | AI Engineering (90m) | Java (90m) | 3h |
| Tuesday | AI Engineering (90m) | Oracle (90m) | 3h |
| Wednesday | AI Engineering (90m) | Java (90m) | 3h |
| Thursday | AI Engineering (90m) | Oracle (90m) | 3h |
| Friday | AI Engineering (90m) | Java (90m) | 3h |
| Saturday | AI Engineering (90m) | Oracle (90m) | 3h |
| Sunday | Rest | Rest | 0h |
| **Weekly total** | **9h AI** | **4.5h Java + 4.5h Oracle** | **18h** |

Over 12 weeks: AI 108h, Java 54h (36 sessions), Oracle 54h (36 sessions), total 216h. Academy time is included in AI hours.

## Starting checkpoints and completion forecasts

Repository snapshot on 2026-12-06: Java Day 31 is recorded complete; Oracle Day 01 is recorded complete and Day 02 current. Verify any uncommitted progress before starting.

| Track | Remaining work | Forecast at scheduled cadence |
|---|---|---|
| Java | Days 32–90: 59 sessions | 2027-04-21 (20 study weeks) |
| Oracle | Days 02–65: 64 sessions | 2027-05-06 (22 study weeks) |
| AI Engineering | 12-week program, 108h planned | 2027-02-28 target; 108h budget |
| Claude Developer Foundations | Exam preparation and official exam | February 2027, contingent on readiness and registration |

Java/Oracle forecasts assume three sessions every week, no missed sessions, and one roadmap session per block. The Oracle file name says 90 days but the actual revised syllabus contains 65 sessions. Existing source-roadmap dates remain historical; this document governs the new cadence. Completion is not the same as certification readiness.

## 12-week coordination calendar

Java and Oracle ranges are planning targets, not completed work. AI themes are aligned with the Developer Foundations guide v1.1 effective December 7, 2026; see the [detailed AI Engineering roadmap](%5BMaestrIA%5D%20AI/AI_Engineering_Mastery_Roadmap.md) for the authoritative daily schedule and exam domains.

| Week | Dates | Java days | Oracle days | AI Engineering focus |
|---:|---|---|---|---|
| 1 | Dec 7–13 | 32–34 | 02–04 | FDE, official Developer guide, LLM fundamentals, AI application architecture |
| 2 | Dec 14–20 | 35–37 | 05–07 | Claude API, Spring AI ChatClient, application integration |
| 3 | Dec 21–27 | 38–40 | 08–10 | Prompt engineering, structured output, validation |
| 4 | Dec 28–Jan 3 | 41–43 | 11–13 | Claude Code, extensions, AI-assisted development, FDE progress |
| 5 | Jan 4–10 | 44–46 | 14–16 | Tool calling, validation, safe execution |
| 6 | Jan 11–17 | 47–49 | 17–19 | MCP integration, diagnostic assessment |
| 7 | Jan 18–24 | 50–52 | 20–22 | Agent SDK and workflow orchestration |
| 8 | Jan 25–31 | 53–55 | 23–25 | RAG, context engineering, grounded document Q&A |
| 9 | Feb 1–7 | 56–58 | 26–28 | Evaluation, reliability, failure simulation |
| 10 | Feb 8–14 | 59–61 | 29–31 | Production AI, security, testing, exam gaps |
| 11 | Feb 15–21 | 62–64 | 32–34 | Official Developer prep and timed practice |
| 12 | Feb 22–28 | 65–67 | 35–37 | Final mocks, targeted review and exam if ready |

## Execution rules

- AI sessions: use Academy lessons as the official learning source, deepen understanding, implement small Spring AI and native Claude exercises, and practice certification scenarios. Use native Claude API/SDK labs where the exam requires them.
- Java: resume at the next unfinished day. Follow the existing explain/implement/interview rubric and preserve the Payment codebase continuity.
- Oracle: resume at the next unfinished session. Write SQL or PL/SQL, inspect/tune results, and follow the existing interview-focused rubric.
- Keep English technical explanations and short interview practice inside the scheduled blocks.
- For all current and future technical interview sessions, read and apply the [Technical Interview PREP Rule](Technical_Interview_PREP_Rule.md) before starting the mock interview; use its weighted scoring, feedback protocol, and end-of-session review.
- If a session is missed, resume the sequence on the next assigned day; no double sessions or Sunday catch-up obligation.
- On busy weeks use 60-minute blocks (12h total) and shrink optional project features before sacrificing official exam preparation.
- Review every Saturday inside the last AI block. Reforecast remaining sessions rather than inventing progress.
- Only one certification exam is the primary target at a time. No additional active roadmap before a track finishes.

## Milestones and redistribution

- Week 1: obtain Developer Foundations exam blueprint and establish baseline; confirm Academy access and exam eligibility.
- Week 4: aim to complete FDE learning path; assess retention and adjust workload.
- Week 6: timed diagnostic using Developer-specific material.
- Week 10: confirm exam scope, voucher, booking and readiness.
- Weeks 11–12: prioritize mocks and corrections; target at least 85% consistently on representative practice questions (personal benchmark, not official passing score).
- Once AI certification and the initial AI roadmap are complete, keep 3h/week AI maintenance and redistribute the released 6h equally to Java and Oracle (7.5h/week each, five 90-minute sessions). With no slippage, Java's remaining 23 sessions take five weeks and Oracle's remaining 28 sessions take six weeks from March 1. Indicative completion: Java early April, Oracle mid-April 2027. Replan based on actual progress.
- Once Java finishes, use available time for Oracle or dedicated Java OCP preparation, not automatically for another new track.

## Certification backlog (not active study commitments)

1. Claude Certified Developer – Foundations (current primary target).
2. Oracle Java SE 21 OCP.
3. Oracle Advanced PL/SQL Professional.
4. Claude Certified Architect – Foundations.
5. Kubernetes CKAD / CKA.
6. AWS Solutions Architect – Associate.
7. Advanced Claude, Oracle Database performance tuning and AWS Professional, subject to eligibility and availability.

AI certification specialization is Claude only. Kubernetes and AWS remain future tracks. Exact exam names, requirements, costs and dates should be verified before enrollment.

## Weekly review template

| Week | AI hours / lessons / lab | Java completed days | Oracle completed days | Mock score / gaps | Next action |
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

**Success:** consistent progress across three independent tracks, a completed Claude Developer certification when ready, demonstrable Spring AI and AI engineering skills, and completion of the existing Java and Oracle curricula without restarting them.
