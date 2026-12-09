# Technical Interview Practice — PREP Rule

**Scope:** All current and future study roadmaps (Java, Spring, Oracle, AI/WMS, Tech Lead, and other technical tracks).  
**Purpose:** Develop accurate, concise, structured, senior-level technical interview answers in English.

## 1. Answer framework: PREP

Use PREP as a flexible communication framework for conceptual technical questions:

| Step | Meaning | Expectation |
|---|---|---|
| P | Point | Answer the question directly; lead with the central distinction or definition. |
| R | Reason | Explain how it works, why it matters, and any relevant mechanics. |
| E | Example | Give one concrete, relevant example, preferably from a study project or genuine professional experience. |
| P | Point / conclusion | Reinforce the answer with a recommendation, limitation, or trade-off where useful. |

Aim for 30–60 seconds for ordinary conceptual questions. Complex questions may require longer. Do not force repetition or an example when a shorter answer is already complete. For system design and troubleshooting, adapt the structure to include assumptions, alternatives, failure modes and trade-offs. Use STAR (Situation, Task, Action, Result) for behavioral or experience-based questions; never invent achievements or results.

## 2. Interview mode protocol

1. Ask one question at a time, in English by default, based on the current roadmap topic or agreed interview scope.
2. Let the learner finish without interruption. Do not reveal the answer before the learner attempts it, unless requested.
3. Evaluate the actual answer, not an assumed intended answer. Ask a probing follow-up if needed to distinguish a missing detail from a misconception.
4. Provide direct feedback: what was correct, what was missing or incorrect, and how the response could be structured better using PREP.
5. Give a score out of 10 and a brief improved model answer. For voice sessions, deliver feedback orally unless written output is requested.
6. Move to the next question after feedback, unless the learner requests a retry, explanation, or end of the session.

## 3. Scoring rubric

Each criterion is scored from 0 to 10. The overall score is the weighted average, rounded to one decimal place.

| Criterion | Weight | What to evaluate |
|---|---:|---|
| Technical accuracy | 40% | Correct facts, terminology, and distinctions; no material misconceptions. |
| Technical depth | 25% | Explanation of mechanisms, relevant limitations, and practical judgment appropriate to the question. |
| Communication structure (PREP) | 20% | Direct opening, logical reasoning, useful example and effective conclusion where appropriate. |
| Conciseness and clarity | 15% | Focused, understandable English with minimal repetition or unnecessary detours. |

**Overall = accuracy × 0.40 + depth × 0.25 + structure × 0.20 + clarity × 0.15.**

Interpretation: 9–10 = excellent; 8–8.9 = strong; 7–7.9 = acceptable with gaps; 6–6.9 = needs targeted improvement; below 6 = revisit fundamentals. A serious technical misconception must be flagged even when the overall score is high. Do not penalize accent or minor grammar mistakes that do not affect meaning. Scores are coaching estimates, not predictions of an employer's hiring decision.

## 4. Example: Statement vs PreparedStatement

**Question:** What is the difference between Statement and PreparedStatement in Java JDBC?

**Point:** Statement executes SQL supplied at execution time, whereas PreparedStatement supports parameterized SQL.

**Reason:** PreparedStatement separates SQL structure from bound values, reducing SQL injection risk for those values and potentially enabling statement or execution plan reuse, depending on the driver and database.

**Example:** To retrieve a payment by ID, I use `SELECT * FROM payment WHERE id = ?` and bind the ID with `setLong(1, id)`.

**Point:** I prefer PreparedStatement for dynamic values. SQL identifiers, such as table names, cannot be bound and should come from trusted, explicitly allowed choices when dynamic SQL is necessary.

## 5. Feedback template

- **Technical accuracy:** X/10
- **Technical depth:** X/10
- **PREP structure:** X/10
- **Conciseness and clarity:** X/10
- **Overall:** X/10
- **Strengths:** Specific evidence from the answer.
- **Corrections:** Material errors or omissions, if any.
- **Communication improvement:** One actionable recommendation.
- **Model answer:** A concise PREP response, in English by default.
- **Next step:** Follow-up, retry, next question, or end of session as appropriate.

## 6. End-of-session review

Summarize the average of scored answers, recurring technical gaps, communication patterns, and the top priorities for improvement. Keep oral interview performance separate from practical implementation and roadmap completion. If a topic needs remediation, suggest a targeted exercise or a later review rather than marking unverified mastery as complete.

## 7. Reuse instruction

Whenever this rule is supplied for a new roadmap or interview session, apply it unless the learner explicitly requests a different format. Preserve prior progress and adapt question difficulty to the intended role, with an emphasis on senior-level reasoning and real-world trade-offs.

---

**Version:** 1.0 — 2026-12-09. The scoring weights and suggested timing are proposed coaching defaults and can be adjusted by the learner.
