# Oracle SQL + PL/SQL — Day 03

**Status:** 🟡 In Progress  
**Session date:** 2026-11-20  
**Phase:** P1 — SQL Interview Sharpness  
**Main goals:** GROUP BY, HAVING, scalar and correlated subqueries, query decomposition.

---

## 1. Aggregate functions and result grain

GROUP BY collapses qualifying detail rows into one result row per distinct group.

~~~sql
SELECT department_id,
       COUNT(*) AS employee_count,
       SUM(salary) AS total_payroll,
       AVG(salary) AS avg_salary,
       MIN(salary) AS min_salary,
       MAX(salary) AS max_salary
FROM employee
GROUP BY department_id;
~~~

- COUNT(*) counts rows; COUNT(column) counts non-null values.
- SUM, AVG, MIN and MAX ignore null inputs; they return NULL when no non-null input exists.
- COUNT returns zero for an empty ungrouped input.
- GROUP BY does not guarantee ordering.

Ask what one output row represents before choosing the grouping columns.

## 2. ORA-00979: not a GROUP BY expression

Deliberately broken query from Exercise 6:

~~~sql
SELECT department_id,
       name,
       AVG(salary)
FROM employee
GROUP BY department_id;
~~~

The intended output is one row per department, but there can be several employee names in each group. Oracle cannot choose a name arbitrarily.

Correct version for department averages:

~~~sql
SELECT department_id,
       AVG(salary) AS avg_salary
FROM employee
GROUP BY department_id;
~~~

Nonaggregate selected expressions must be valid for the grouping (e.g. grouping columns, expressions derived from them, or constants).

Adding name to GROUP BY may make the statement valid, but changes its grain to department + name. Never add grouping columns merely to silence an error.

## 3. WHERE versus HAVING

WHERE filters individual rows before grouping. HAVING filters groups after aggregation.

~~~sql
SELECT department_id,
       COUNT(*) AS employee_count,
       AVG(salary) AS avg_salary
FROM employee
WHERE status = 'ACTIVE'
GROUP BY department_id
HAVING COUNT(*) >= 2;
~~~

Interpretation: select active employees, form department groups, calculate aggregates and retain groups with at least two active employees.

Logical reasoning order:

~~~text
FROM / JOIN
-> WHERE
-> GROUP BY and aggregation
-> HAVING
-> SELECT
-> ORDER BY
~~~

This is a logical model, not a promise about the physical execution plan.

## 4. Scalar subqueries

A scalar subquery produces one column and at most one row. Zero rows yield NULL; multiple rows cause ORA-01427 when evaluated as a scalar expression.

~~~sql
SELECT e.name, e.salary
FROM employee e
WHERE e.salary > (
    SELECT AVG(salary)
    FROM employee
);
~~~

The inner query calculates the company-wide average. It is independent of the outer query, so this is a non-correlated scalar subquery.

Contrast with:

~~~sql
-- Multiple department groups can return multiple rows.
SELECT e.name, e.salary
FROM employee e
WHERE e.salary > (
    SELECT AVG(salary)
    FROM employee
    GROUP BY department_id
);
~~~

An ungrouped aggregate returns one result row even if no input rows qualify. A grouped aggregate may return multiple rows or none.

## 5. Correlated subqueries

Requirement: find employees earning more than the average salary of their own department.

Learner's correct solution:

~~~sql
SELECT e1.name,
       e1.salary,
       e1.department_id
FROM employee e1
WHERE e1.salary > (
    SELECT AVG(e2.salary)
    FROM employee e2
    WHERE e2.department_id = e1.department_id
);
~~~

The correlation is e2.department_id = e1.department_id. The inner query references the outer row's department.

~~~text
Non-correlated -> inner query independent of outer query
Correlated     -> inner query references outer query
~~~

Think of the correlated query as logically evaluating the department-specific average for each employee. Oracle can transform or unnest eligible subqueries, so repeated physical execution is not guaranteed. Evaluate execution plans and data distribution before declaring one query shape faster.

## 6. Query decomposition

Break the requirement into smaller questions:
1. How do I calculate an average salary?
2. How do I calculate it for a specific department?
3. Where does the department value come from?
4. From the employee being evaluated in the outer query.

This leads naturally to a correlated subquery. An alternative is to calculate department averages as an intermediate result, then join that result back to the employees.

## 7. JOIN + GROUP BY: correction from the session

Initial Exercise 5 submission:

~~~sql
SELECT d.name, SUM(e.salary)
FROM employee e, department d
GROUP BY d.name
HAVING SUM(e.salary) > 3000;
~~~

Two problems:
- Missing join condition creates a Cartesian product, associating every employee with every department.
- The threshold should be 30000, not 3000.

Corrected learner solution (with a descriptive aggregate alias):

~~~sql
SELECT d.name,
       SUM(e.salary) AS total_payroll
FROM employee e
JOIN department d
    ON d.department_id = e.department_id
GROUP BY d.name
HAVING SUM(e.salary) > 30000;
~~~

The department name is unique in our lab. For general schemas, grouping by department_id and name prevents accidentally merging different departments sharing a name.

Senior rule: validate the cardinality and join predicates before trusting an aggregate.

## 8. Lab exercises

Use ORACLE_LAB. Save lab work under src/04_day03_aggregation_subqueries.sql.

### Exercise 1 — Department salary summary

Return the department name, employee count, total payroll, average, minimum and maximum salary for each department with employees. Use JOIN, GROUP BY and aggregate functions.

Reference solution (learner submission not recorded):

~~~sql
SELECT d.name AS department_name,
       COUNT(*) AS employee_count,
       SUM(e.salary) AS total_payroll,
       AVG(e.salary) AS avg_salary,
       MIN(e.salary) AS min_salary,
       MAX(e.salary) AS max_salary
FROM employee e
JOIN department d ON d.department_id = e.department_id
GROUP BY d.department_id, d.name;
~~~

### Exercise 2 — WHERE versus HAVING

Return departments with at least two active employees, including their active employee count and average salary.

Reference solution (learner submission not recorded):

~~~sql
SELECT d.name AS department_name,
       COUNT(*) AS active_employees,
       AVG(e.salary) AS avg_salary
FROM employee e
JOIN department d ON d.department_id = e.department_id
WHERE e.status = 'ACTIVE'
GROUP BY d.department_id, d.name
HAVING COUNT(*) >= 2;
~~~

### Exercise 3 — Above the company average

Return employee name and salary for employees earning more than the company average. Use a scalar subquery (section 4). Learner submission not recorded.

### Exercise 4 — Above the department average

Use a correlated subquery (section 5). Submitted and reviewed: correct.

### Exercise 5 — Department threshold

Return department name and total payroll for departments above 30000. Submitted, corrected and reviewed: correct (section 7).

### Exercise 6 — Break / inspect

Run the intentionally invalid GROUP BY query from section 2. Explain ORA-00979 and correct the result grain. Broken query submitted and explanation reviewed; actual execution output was not recorded.

### Exercise 7 — Rewrite using JOIN + aggregated inline view

**Pending — resume here.**

Rewrite Exercise 4 without a correlated subquery, WITH or analytic functions.

Expected columns:

~~~text
employee_name
department_id
salary
department_avg_salary
~~~

Start with an independent query that returns department_id and AVG(salary) per department. Use that result as an inline view in FROM/JOIN, join it to EMPLOYEE by department_id and compare salary to the department average.

Verify the result matches Exercise 4. Explain readability, aggregation grain and why physical performance must be measured rather than assumed.

## 9. Book reading

Alice Rischert, *Oracle SQL by Example*, 4th edition (printed page numbers):

| Section | Pages | Focus |
|---|---|---|
| Chapter 6, Lab 6.1 — Aggregate Functions | 264–270 (optional refresher) | COUNT, SUM, AVG, MIN, MAX, NULL |
| Chapter 6, Lab 6.2 — The GROUP BY and HAVING Clauses | 271–282 | GROUP BY, HAVING, WHERE, ORA-00979 |
| Chapter 8, Lab 8.1 — Simple Subqueries | 324–331 | Scalar versus multi-row subqueries |
| Chapter 8, Lab 8.2 — Correlated Subqueries | 339–346 | Correlation, subquery reasoning and optimization |

Lab 8.3 (Inline Views and Scalar Subquery Expressions, starting at p. 355) bridges Exercise 7 and Day 04. Advanced inline views and CTEs belong to Day 04.

## 10. Interview memory

~~~text
GROUP BY          -> one row per group
WHERE             -> row filter
HAVING            -> group filter
Scalar subquery   -> one column, at most one row
Non-correlated    -> independent of the outer query
Correlated        -> references the outer query
ORA-00979         -> invalid expression for the grouping grain
ORA-01427         -> scalar subquery returns multiple rows
JOIN + aggregate  -> check cardinality first
~~~

Potential interview questions:
- When should a condition go into WHERE rather than HAVING?
- Why does the invalid GROUP BY query fail?
- What distinguishes correlated and non-correlated subqueries?
- How do you detect accidental row multiplication?
- Is a join always faster than a correlated subquery?

## 11. Session checkpoint

- [x] Theory and examples reviewed.
- [x] Exercise 4 — correlated subquery reviewed.
- [x] Exercise 5 — Cartesian product and threshold corrected.
- [x] Exercise 6 — invalid grouping explained.
- [x] Joplin notes generated.
- [ ] Confirm Exercises 1–3 and lab execution if needed.
- [ ] Exercise 7 — rewrite and validate equivalent results.
- [ ] Oral interview knowledge check.
- [ ] Record weak points and finalize the session.

**Resume:** Exercise 7. **Next session:** Day 04 — WITH / CTE, Inline Views & EXISTS.

[Previous: Day 02](./Oracle_SQL_PLSQL_Day_02.md) | [Master roadmap](./Oracle_SQL_PLSQL_90_Day_Master_Roadmap.md)
