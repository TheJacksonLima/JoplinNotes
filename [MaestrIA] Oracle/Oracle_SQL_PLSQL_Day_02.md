# Oracle SQL + PL/SQL — Day 02

**Status:** ✅ Complete (learner-confirmed)  
**Session date:** 2026-11-16  
**Phase:** P1 — SQL Interview Sharpness  
**Main goals:** INNER/OUTER/self joins, NULL semantics, anti-joins, set operators, and join cardinality.

---

## 1. INNER JOIN

An INNER JOIN returns only rows that satisfy the join condition.

~~~sql
SELECT e.name,
       e.job_title,
       d.name AS department_name,
       d.location
FROM employee e
JOIN department d
    ON d.department_id = e.department_id;
~~~

Before writing a join, identify the relationship, its cardinality (1:1, 1:N, N:N), which rows must survive, and whether the join can multiply rows.

## 2. LEFT JOIN and row preservation

A LEFT JOIN preserves every row from the left-hand table. When there is no matching right-hand row, the right-hand columns are NULL.

Requirement: list all departments, including Legal, which has no employees in the lab seed data.

~~~sql
SELECT d.name AS department_name,
       e.name AS employee_name
FROM department d
LEFT JOIN employee e
    ON e.department_id = d.department_id
ORDER BY d.department_id, e.employee_id;
~~~

Expected important row: Legal | NULL.

### Mistake corrected during the session

The original exercise started from EMPLOYEE and left-joined DEPARTMENT. That preserves employees, not departments. An empty department cannot appear from an employee row that does not exist.

~~~text
employee LEFT JOIN department -> preserve employees
department LEFT JOIN employee -> preserve departments
~~~

A RIGHT JOIN preserves the right side; a FULL OUTER JOIN preserves unmatched rows from both sides.

## 3. NULL and three-valued logic

SQL predicates can evaluate to TRUE, FALSE, or UNKNOWN. NULL represents a missing or unknown value. Comparisons with NULL, including NULL = NULL and 10 <> NULL, yield UNKNOWN. WHERE retains only TRUE predicates.

~~~sql
SELECT employee_id, name, manager_id
FROM employee
WHERE manager_id IS NULL;
~~~

Use IS NULL / IS NOT NULL, not = NULL or <> NULL.

## 4. Self JOIN

The EMPLOYEE table contains a self-referencing foreign key: manager_id references employee_id. Aliases let one table represent two logical roles.

~~~sql
SELECT e.name AS employee_name,
       m.name AS manager_name
FROM employee e
LEFT JOIN employee m
    ON m.employee_id = e.manager_id
ORDER BY e.employee_id;
~~~

LEFT JOIN keeps top-level managers with no manager of their own.

## 5. NOT IN and the NULL trap

Requirement: employees who do not manage anyone.

~~~sql
-- Deliberately problematic: manager_id contains NULL.
SELECT employee_id, name
FROM employee
WHERE employee_id NOT IN (
    SELECT manager_id
    FROM employee
);
~~~

NOT IN behaves like a conjunction of inequality comparisons. If the subquery includes NULL, a nonmatching employee's comparison with NULL is UNKNOWN, and the predicate cannot be TRUE. In this lab, this can result in no returned rows.

Correct alternatives:

~~~sql
SELECT e.employee_id, e.name
FROM employee e
WHERE NOT EXISTS (
    SELECT 1
    FROM employee subordinate
    WHERE subordinate.manager_id = e.employee_id
);

SELECT employee_id, name
FROM employee
WHERE employee_id NOT IN (
    SELECT manager_id
    FROM employee
    WHERE manager_id IS NOT NULL
);
~~~

NOT EXISTS tests whether a matching row exists. SELECT 1 is conventional; its projected value is irrelevant to EXISTS. Here both corrected forms are equivalent because employee_id is a non-null primary key.

## 6. Set operators

~~~sql
SELECT location FROM department
UNION
SELECT city FROM customer;

SELECT location FROM department
UNION ALL
SELECT city FROM customer;
~~~

UNION removes duplicates across the combined result; UNION ALL preserves them and normally avoids duplicate-elimination work. Neither guarantees result order without ORDER BY.

Set operators require the same number of projected columns and compatible corresponding types.

### MINUS

~~~sql
SELECT customer_id FROM customer
MINUS
SELECT customer_id FROM orders;
~~~

MINUS returns distinct rows in the first result that do not appear in the second. Direction matters: A MINUS B is not B MINUS A.

## 7. Customers without orders: anti-join patterns

~~~sql
SELECT c.customer_id, c.name
FROM customer c
LEFT JOIN orders o
    ON o.customer_id = c.customer_id
WHERE o.order_id IS NULL;
~~~

Testing the non-null order primary key identifies unmatched rows. The submitted version using o.customer_id IS NULL also works because orders.customer_id is NOT NULL in our lab.

An equivalent existence-based pattern is:

~~~sql
SELECT c.customer_id, c.name
FROM customer c
WHERE NOT EXISTS (
    SELECT 1
    FROM orders o
    WHERE o.customer_id = c.customer_id
);
~~~

MINUS (above) returns customer IDs; use a join back to CUSTOMER if additional customer attributes are required. Prefer clear anti-join expressions over an unnecessarily correlated NOT IN.

## 8. Accidental row multiplication

~~~sql
SELECT c.customer_id,
       c.name,
       a.account_id,
       o.order_id
FROM customer c
JOIN account a
    ON a.customer_id = c.customer_id
JOIN orders o
    ON o.customer_id = c.customer_id
WHERE c.customer_id = 1;
~~~

Two independent 1:N relationships through the same parent can multiply rows. For example, a customer with two accounts and three orders produces six account/order combinations, not five. This is illustrative, not a recorded count from the live lab.

Consequences:
- SUM and COUNT can overcount.
- AVG can become biased when duplication differs across the values being averaged.
- DISTINCT is not a general fix for incorrect aggregation.

Senior habit: identify the intended result grain before joining; aggregate each child to the required grain before combining independent child aggregates when appropriate.

## 9. ON versus WHERE with LEFT JOIN

Supplementary code-review example from the final notes:

~~~sql
-- Removes departments with no matching active employee.
SELECT d.name, e.name
FROM department d
LEFT JOIN employee e
    ON e.department_id = d.department_id
WHERE e.status = 'ACTIVE';

-- Preserves every department, matching only active employees.
SELECT d.name, e.name
FROM department d
LEFT JOIN employee e
    ON e.department_id = d.department_id
   AND e.status = 'ACTIVE';
~~~

ON controls matches; WHERE filters the resulting rows. A null-rejecting WHERE predicate on the right side can undo the intended row preservation.

## 10. Lab review

| Exercise | Outcome |
|---|---|
| 1 — Employee/department INNER JOIN | Correct |
| 2 — Preserve all departments | Join direction corrected in review |
| 3 — Employee/manager self JOIN | Correct |
| 4 — Customers without orders | MINUS and LEFT JOIN solutions correct |
| 5 — NOT IN versus NOT EXISTS | Correct anti-join solution |
| 6 — UNION versus UNION ALL | Correct |
| 7 — Row multiplication | Query correct; cardinality explained in review |

## 11. Reading

Alice Rischert, *Oracle SQL by Example*, 4th edition:
- Chapter 7 — Equijoins, Lab 7.1.
- Chapter 8 — Subqueries, Lab 8.2 (NOT EXISTS versus NOT IN).
- Chapter 9 — Set Operators (UNION, UNION ALL, MINUS).
- Chapter 10 — Complex Joins (outer joins and self joins).

## 12. Interview memory

- INNER JOIN: matching rows only.
- LEFT JOIN: preserve the left table.
- Self JOIN: same table, different roles.
- NULL comparisons: UNKNOWN.
- NOT IN + NULL: can eliminate all rows.
- NOT EXISTS: no matching row.
- UNION: deduplicate; UNION ALL: preserve duplicates.
- MINUS: first set minus second.
- ON: match conditions; WHERE: result filtering.
- Check cardinality before aggregating.

## 13. Completion

The learner confirmed Day 02 complete in the conversation. The corrected LEFT JOIN was reviewed, but its rerun and the separate oral knowledge check were not recorded. Retain join direction and anti-join NULL semantics as review topics.

**Next:** [Day 03 — Aggregation, HAVING & Subqueries](./Oracle_SQL_PLSQL_Day_03.md).
