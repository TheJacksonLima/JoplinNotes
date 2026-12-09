# Day 32 — Prepared Statements and Spring Data JDBC

**Study date:** 2026-12-09  
**Roadmap:** Java + Spring Boot — 90-Day Mastery  
**Java:** Java 21  
**Spring Boot baseline:** 3.5.6  
**Domain:** Payment  
**Previous session:** Day 31 — JDBC, DataSource and JdbcTemplate

## Objectives

- Understand `PreparedStatement`, parameter binding, SQL injection prevention and statement reuse.
- Manage local JDBC transaction boundaries using auto-commit, commit and rollback.
- Replace the manually implemented `PaymentRepository` with a Spring Data JDBC repository interface.
- Understand persistent identity, generated IDs, CRUD and basic derived queries.
- Extend the REST API with create and delete operations; inspect the H2 database.
- Practise technical interview answers using PREP.

## 1. Evolution of the Payment application

```text
Day 31: raw JDBC
    ↓
Day 31: JdbcTemplate + RowMapper
    ↓
Day 32: PreparedStatement + manual JDBC transactions (Part A)
    ↓
Day 32: Spring Data JDBC + repository interface (Part B)
    ↓
Day 33: JPA / Hibernate (next)
```

Spring Data JDBC does not replace JDBC. It adds repository and relational mapping abstractions on top of Spring's JDBC infrastructure.

Keep the existing Payment domain and earlier modules as snapshots. Suggested branch: `feature/day-32`; module: `src/spring/day32_prepared_statements_spring_data_jdbc`.

---

# Part A — PreparedStatement and JDBC transactions

## 2. Statement vs PreparedStatement

`Statement` executes SQL supplied at execution time. It is useful for fixed SQL, including DDL.

```java
try (Statement statement = connection.createStatement();
     ResultSet rs = statement.executeQuery("select * from payment")) {
    while (rs.next()) {
        System.out.println(rs.getBigDecimal("amount"));
    }
}
```

`PreparedStatement` extends `Statement` and supports positional parameters. The SQL structure is supplied at preparation time, and values are bound separately.

```java
String sql = "select amount, method from payment where id = ?";
try (PreparedStatement ps = connection.prepareStatement(sql)) {
    ps.setLong(1, 1L);
    try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
            System.out.println(rs.getBigDecimal("amount"));
        }
    }
}
```

| Aspect | Statement | PreparedStatement |
|---|---|---|
| SQL | Supplied when executing | Supplied when preparing |
| Parameter binding | No binding API | Typed setters |
| Dynamic values | Concatenation is risky | Bound separately from SQL |
| Reuse | Can execute different SQL strings | Can execute same SQL with different values |
| Plan reuse | Database-dependent | Can facilitate plan reuse; not guaranteed |

A `PreparedStatement` is not inherently faster in every scenario. Preparation and plan caching depend on the database, driver and configuration. Oracle bind variables are particularly relevant for reducing repeated parsing of equivalent SQL statements.

## 3. Parameter binding and SQL injection

```java
String sql = """
        insert into payment (id, amount, method)
        values (?, ?, ?)
        """;
try (PreparedStatement ps = connection.prepareStatement(sql)) {
    ps.setLong(1, 6L);
    ps.setBigDecimal(2, new BigDecimal("250.00"));
    ps.setString(3, PaymentMethod.PIX.name());
    int affectedRows = ps.executeUpdate();
}
```

Parameter positions start at **1**, not 0. Bind every placeholder before executing. Do not quote the placeholder itself.

| Value | JDBC setter |
|---|---|
| long / Long | `setLong()` |
| String | `setString()` |
| BigDecimal | `setBigDecimal()` |
| boolean | `setBoolean()` |
| SQL NULL | `setNull(index, sqlType)` |
| Other supported types | `setObject()` |

`BigDecimal` is preferred for money because binary floating-point types cannot represent many decimal fractions exactly. Define appropriate precision, scale and rounding rules in financial applications.

Bound parameters are interpreted as data rather than SQL syntax. This protects bound values from SQL injection. It does not protect SQL fragments that are concatenated into the statement itself.

**Identifiers are not values:** table names, column names and sort directions cannot generally be supplied through `?`. Choose them from a controlled allowlist if dynamic identifiers are necessary. The reason is SQL grammar, not merely DTO mapping or architectural complexity.

Standard JDBC uses `?`. Oracle tools often use named bind variables such as `:payment_id`.

## 4. Execution methods and reuse

- `executeQuery()` returns a `ResultSet` for a query.
- `executeUpdate()` returns the affected-row count for DML (or zero for statements that return no count).
- `execute()` reports whether the first result is a result set.
- `addBatch()` / `executeBatch()` support grouped statement execution; batching alone does not make the group atomic.

```java
try (PreparedStatement ps = connection.prepareStatement(sql)) {
    ps.setLong(1, 6L);
    ps.setBigDecimal(2, new BigDecimal("250.00"));
    ps.setString(3, "PIX");
    ps.executeUpdate();

    ps.setLong(1, 7L);
    ps.setBigDecimal(2, new BigDecimal("350.00"));
    ps.setString(3, "CREDIT_CARD");
    ps.executeUpdate();
}
```

Parameter values remain set until changed or cleared. Bind all relevant parameters for each execution to avoid accidentally reusing stale values. Do not share a mutable statement across concurrent threads.

## 5. Transactions and ACID

A transaction groups database operations into one logical unit of work.

- **Atomicity:** all transactional changes succeed together or are rolled back.
- **Consistency:** applicable database constraints and business invariants are preserved by correct operations.
- **Isolation:** controls interactions and visibility among concurrent transactions.
- **Durability:** committed changes survive failures under the database's durability guarantees. Our in-memory H2 lab does not persist across application shutdown.

### Auto-commit

A newly created JDBC connection defaults to auto-commit enabled. Each completed statement is committed automatically. For a query returning a result set, statement completion can depend on consuming or closing the result set.

```java
connection.getAutoCommit();
connection.setAutoCommit(false);
connection.commit();
connection.rollback();
```

| Scenario | First INSERT | Second INSERT fails | Final result |
|---|---|---|---|
| Auto-commit on | Committed | Failed statement | First row remains |
| Auto-commit off + explicit rollback | Uncommitted | SQLException | Both intended changes are absent |
| Auto-commit off + successful commit | Uncommitted | Successful | Both rows committed |

A failed SQL statement does not universally roll back the whole transaction. The application or transaction manager must decide to roll back; exact failure semantics depend on the database. In Oracle, for example, DDL can cause implicit commits even with JDBC auto-commit disabled. Create the lab table before the transaction starts.

**Connection scope:** ordinary local JDBC transactions belong to a connection. Rolling back one independent connection does not undo work committed or performed in another independent connection.

**Business scope:** a multi-step business operation (for example debit and credit) typically defines its transaction boundary in the service layer. In Spring, transaction management coordinates the connection and commit/rollback, often through AOP proxies. Detailed propagation and rollback rules are scheduled for Day 39; isolation and locks for Day 40.

## 6. Runnable raw JDBC mini-lab

File: `src/main/java/mini_lab/day32/PreparedStatementDemo.java`.

Uses the existing `Payment(BigDecimal, PaymentMethod)` constructor. It works independently of Spring, with a separate H2 in-memory database. The transaction helper deliberately owns a fresh auto-commit connection; on failure, the caller closes that connection. It rolls back before restoring auto-commit, because changing auto-commit from false to true can commit pending work.

```java
package mini_lab.day32;

import org.jfl.domain.Payment;
import org.jfl.domain.PaymentMethod;
import java.math.BigDecimal;
import java.sql.*;
import java.util.Optional;

public class PreparedStatementDemo {
    private static final String URL = "jdbc:h2:mem:day32";

    public static void main(String[] args) throws SQLException {
        try (Connection c = DriverManager.getConnection(URL, "sa", "")) {
            try (Statement s = c.createStatement()) {
                s.execute("""
                    create table payment (
                        id bigint primary key,
                        amount decimal(19,2) not null,
                        method varchar(30) not null
                    )
                    """);
            }

            insertPayment(c, 1L, payment("100.00", PaymentMethod.PIX));
            insertPayment(c, 2L, payment("500.00", PaymentMethod.CREDIT_CARD));
            System.out.println(findById(c, 1L));
            System.out.println(findById(c, 999L));

            // Successful transaction.
            insertPaymentsAtomically(c, 3L, payment("300.00", PaymentMethod.PIX),
                    4L, payment("400.00", PaymentMethod.CREDIT_CARD));
            System.out.println(findById(c, 3L));
            System.out.println(findById(c, 4L));

            // Failed transaction: ID 1 already exists.
            try {
                insertPaymentsAtomically(c, 5L, payment("250.00", PaymentMethod.PIX),
                        1L, payment("900.00", PaymentMethod.CREDIT_CARD));
            } catch (SQLException ex) {
                System.out.println("Transaction failed: " + ex.getMessage());
                if (!c.getAutoCommit()) throw ex; // do not reuse an unresolved connection
            }
            System.out.println(findById(c, 5L)); // Optional.empty
        }
    }

    private static Payment payment(String amount, PaymentMethod method) {
        return new Payment(new BigDecimal(amount), method);
    }

    private static void insertPayment(Connection c, long id, Payment payment)
            throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("""
                insert into payment (id, amount, method) values (?, ?, ?)
                """)) {
            ps.setLong(1, id);
            ps.setBigDecimal(2, payment.getAmount());
            ps.setString(3, payment.getMethod().name());
            ps.executeUpdate();
        }
    }

    private static Optional<Payment> findById(Connection c, long id)
            throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("""
                select amount, method from payment where id = ?
                """)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                return Optional.of(new Payment(rs.getBigDecimal("amount"),
                        PaymentMethod.valueOf(rs.getString("method"))));
            }
        }
    }

    private static void insertPaymentsAtomically(Connection c,
            long firstId, Payment first, long secondId, Payment second)
            throws SQLException {
        if (!c.getAutoCommit()) {
            throw new IllegalStateException("Expected a connection without an active transaction");
        }
        c.setAutoCommit(false);
        try {
            insertPayment(c, firstId, first);
            insertPayment(c, secondId, second);
            c.commit();
        } catch (SQLException | RuntimeException ex) {
            try {
                c.rollback();
            } catch (SQLException rollbackFailure) {
                ex.addSuppressed(rollbackFailure);
                throw ex; // do not restore auto-commit if rollback failed
            }
            try {
                c.setAutoCommit(true);
            } catch (SQLException restoreFailure) {
                ex.addSuppressed(restoreFailure);
            }
            throw ex;
        }
        c.setAutoCommit(true);
    }
}
```

Expected: IDs 1–4 remain; the failed transaction does not create ID 5. A missing ID returns `Optional.empty`. Run on H2 with the H2 runtime dependency already present in the Day 31 module. This is a local learning example, not a general-purpose transaction manager; a failed commit can have an uncertain outcome in real distributed systems.

### Break and debug

- Change a binding index from 1 to 0 and observe the exception.
- Omit a parameter on a newly prepared statement.
- Insert a duplicate primary key with auto-commit enabled; verify the earlier insert remains.
- Repeat inside a transaction and explicitly roll back; verify the earlier uncommitted insert disappears.

---

# Part B — Spring Data JDBC

## 7. From JdbcTemplate to repository interfaces

Day 31 implementation:

```java
return jdbcTemplate.query("""
        select amount, method from payment where id = ?
        """, paymentRowMapper, id).stream().findFirst();
```

Spring Data JDBC supplies CRUD implementations, automatic relational mapping and query derivation. Spring discovers the repository interface, creates a repository proxy and delegates operations to the persistence infrastructure.

```text
PaymentController
    ↓
PaymentService
    ↓
PaymentRepository (interface)
    ↓
Spring Data JDBC repository proxy / implementation
    ↓
Spring JDBC → DataSource / HikariCP → JDBC driver → H2
```

This connects to earlier lessons about generics, reflection and dynamic proxies. Spring Data JDBC does not require Hibernate or JPA.

## 8. Maven dependencies and configuration

Replace `spring-boot-starter-jdbc` with the following; the Data JDBC starter includes Spring JDBC transitively.

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jdbc</artifactId>
</dependency>
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>runtime</scope>
</dependency>
```

Keep the existing Spring Boot parent and Java 21 configuration.

```properties
server.port=8081
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.username=sa
spring.datasource.password=
```

## 9. Persistent identity and relational mapping

`Payment` originally had only `amount` and `method`. The repository supplied the ID externally. Spring Data JDBC needs persistent identity to distinguish new and existing aggregate instances.

```java
package org.jfl.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Table
public class Payment {
    @Id
    private Long id;
    private BigDecimal amount;
    private PaymentMethod method;

    public Payment(BigDecimal amount, PaymentMethod method) {
        this.amount = amount;
        this.method = method;
    }
}
```

Preserve the two-argument constructor for existing strategies, mappers and Part A labs. `@Table` maps the class to a table; the default convention maps Payment to payment. Enums are mapped to their names by default. The existing amount maps to DECIMAL.

**Important imports:** Spring Data JDBC uses `org.springframework.data.annotation.Id` and `org.springframework.data.relational.core.mapping.Table`, not `jakarta.persistence.Id`, `@Entity` or `@GeneratedValue`.

`Long` supports `null` to indicate a not-yet-assigned ID. Under default new-state detection in our model, `save()` inserts when the ID is null and updates when it is non-null. Other detection strategies (such as `@Version` and `Persistable`) can change this. `save()` is not a generic SQL upsert. Always use the object returned by `save()`.

Adding an ID also changes Lombok's default equality/hash-code behaviour. Avoid relying on mutable fields as hash keys; persisted identity is revisited on Day 36.

## 10. Database schema and seed data

`src/main/resources/schema.sql`:

```sql
create table payment (
    id bigint generated by default as identity (start with 6) primary key,
    amount decimal(19, 2) not null,
    method varchar(30) not null
);
```

Starting at 6 avoids collisions with the original five seeded IDs; `GENERATED BY DEFAULT` allows explicitly seeded IDs. Generated IDs are not guaranteed to be contiguous, especially after deletions or failed transactions.

`src/main/resources/data.sql` (existing fixtures):

```sql
insert into payment (id, amount, method) values (1, 100.00, 'PIX');
insert into payment (id, amount, method) values (2, 500.00, 'PIX');
insert into payment (id, amount, method) values (3, 200.00, 'CREDIT_CARD');
insert into payment (id, amount, method) values (4, 1500.00, 'CREDIT_CARD');
insert into payment (id, amount, method) values (5, -50.00, 'PIX');
```

The negative record is intentionally retained to exercise filtering. It does not mean that negative amounts should be accepted by the creation API. `PaymentStatus` and `reference` are not persisted by this model. H2 and initialization scripts are for local learning, not a production migration strategy.

## 11. CrudRepository and ListCrudRepository

```java
public interface PaymentRepository extends CrudRepository<Payment, Long> {
}
```

`T` = domain type; `ID` = identifier type. Common inherited methods:

| Method | Purpose |
|---|---|
| `save(entity)` | Insert or update according to new-state detection |
| `saveAll(entities)` | Save multiple entities |
| `findById(id)` | Optional result by primary key |
| `findAll()` | Retrieve all |
| `findAllById(ids)` | Retrieve multiple IDs |
| `count()` | Count records |
| `existsById(id)` | Check existence |
| `deleteById(id)` | Delete by primary key |
| `delete(entity)` | Delete given entity |

`CrudRepository.findAll()` returns `Iterable<T>`. `ListCrudRepository` extends it with `List<T>` results for applicable methods. Our existing `PaymentService` returns `List<Payment>`, so we choose `ListCrudRepository`.

## 12. Derived queries

Spring Data parses method names against persistent domain properties and builds SQL with bound values.

```text
findByAmountGreaterThan
  operation  property  predicate
```

| Method | Conceptual SQL |
|---|---|
| `findByMethod(method)` | `WHERE method = ?` |
| `findByAmountGreaterThan(amount)` | `WHERE amount > ?` |
| `findByAmountBetween(min, max)` | `WHERE amount BETWEEN ? AND ?` |
| `findByMethodAndAmountGreaterThan(method, amount)` | `WHERE method = ? AND amount > ?` |
| `findByMethodOrderByIdAsc(method)` | `WHERE method = ? ORDER BY id ASC` |

Method names refer to Java properties, not arbitrary column names. Query derivation in Spring Data JDBC is oriented toward simple properties of the aggregate root. Complex SQL may warrant explicit Spring Data JDBC `@Query`, JdbcTemplate or a custom repository implementation. More advanced query derivation is scheduled for Day 37.

## 13. Final repository and service changes

Replace the old repository class (do not keep a conflicting duplicate).

```java
package org.jfl.repository;

import org.jfl.domain.Payment;
import org.jfl.domain.PaymentMethod;
import org.springframework.data.repository.ListCrudRepository;
import java.math.BigDecimal;
import java.util.List;

public interface PaymentRepository extends ListCrudRepository<Payment, Long> {
    List<Payment> findAllByOrderByIdAsc();
    List<Payment> findByAmountGreaterThanOrderByIdAsc(BigDecimal amount);
    List<Payment> findByMethodOrderByIdAsc(PaymentMethod method);
}
```

Update the existing service methods; keep strategy logic and `processById()` unchanged.

```java
public List<Payment> findAll() {
    return paymentRepository.findAllByOrderByIdAsc();
}

public Payment findPaymentById(Long id) {
    return paymentRepository.findById(id)
            .orElseThrow(() -> new PaymentNotFoundException(id));
}

public List<Payment> findPositivePayments() {
    return paymentRepository.findByAmountGreaterThanOrderByIdAsc(BigDecimal.ZERO);
}

public List<Payment> findPaymentsByType(PaymentMethod method) {
    return paymentRepository.findByMethodOrderByIdAsc(method);
}
```

The explicit ordering preserves the Day 31 `ORDER BY id` contract. Inherited `findAll()` does not guarantee order. Existing GET endpoints, DTO mapping and strategy selection can remain unchanged.

## 14. CRUD mini-lab

Create a temporary `CommandLineRunner` under the application's `org.jfl` package so component scanning discovers it.

```java
package org.jfl.config;

import org.jfl.domain.Payment;
import org.jfl.domain.PaymentMethod;
import org.jfl.repository.PaymentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.math.BigDecimal;

@Configuration
public class Day32Config {
    @Bean
    CommandLineRunner repositoryDemo(PaymentRepository repository) {
        return args -> {
            System.out.println("Initial count: " + repository.count());
            Payment payment = new Payment(new BigDecimal("250.00"), PaymentMethod.PIX);
            System.out.println("Before: " + payment);
            Payment saved = repository.save(payment);
            System.out.println("Saved: " + saved);
            Payment found = repository.findById(saved.getId()).orElseThrow();
            found.setAmount(new BigDecimal("300.00"));
            repository.save(found);
            System.out.println("Updated: " + repository.findById(saved.getId()));
            repository.deleteById(saved.getId());
            System.out.println("Exists: " + repository.existsById(saved.getId()));
            System.out.println("Final count: " + repository.count());
        };
    }
}
```

Expected on a fresh database: initial count 5, new ID normally 6, updated amount 300.00, existence false, final count 5. Remove or disable this temporary runner after the experiment. It consumes an identity value even though it deletes its test record.

### Observe SQL

```properties
logging.level.org.springframework.jdbc.core=DEBUG
# Optional local parameter diagnostics (avoid sensitive values in production):
logging.level.org.springframework.jdbc.core.StatementCreatorUtils=TRACE
```

### Intentional breaks

1. Add `findByPaymentAmount(BigDecimal amount)` to the interface. The nonexistent `paymentAmount` property should cause repository initialization failure. Correct to `findByAmount`.
2. Load a payment, change its amount without calling `save()`, then reload it. The database value remains unchanged. Call `save()` to persist the update. Restore the original fixture afterward.
3. Create a Payment with a non-null ID that does not exist and call `save()`. Under the current state detection, Spring Data JDBC attempts an update rather than automatically inserting. Observe the resulting error/behaviour; do not assume upsert.

## 15. JdbcTemplate vs Spring Data JDBC vs Spring Data JPA

| Feature | JdbcTemplate | Spring Data JDBC | Spring Data JPA |
|---|---|---|---|
| SQL | Explicit | Generated or explicit | Generated, JPQL or native SQL |
| Row mapping | Usually manual | Automatic | Automatic |
| Repository interfaces | Not built in | Yes | Yes |
| Persistence context | No | No | Yes |
| Automatic dirty checking | No | No | Yes, for managed entities |
| Lazy-loading entity proxies | No | No | Supported |
| Hibernate | Not required | Not required | Common JPA provider, not mandatory |

Choose based on requirements, not abstraction level alone. JdbcTemplate is useful for SQL control and database-specific queries. Spring Data JDBC offers simpler aggregate-oriented persistence. JPA offers richer entity lifecycle and relationship management, with corresponding complexity.

---

# Practical extension — REST create and delete endpoints

## 16. DTO-to-domain conversion

Today's design discussion: map the transport DTO at the controller boundary using the existing `PaymentMapper`. Keep `PaymentService` independent of REST-specific request and response types.

```text
HTTP JSON → PaymentRequest → PaymentMapper.toDomain()
    → PaymentService.createPayment(Payment)
    → PaymentRepository.save(Payment)
    → PaymentMapper.toResponse() → HTTP response
```

Mapping is structural; business decisions belong in the service or domain. Mapping in a service is not universally wrong: an application-level command DTO can be an appropriate service contract, particularly when domain construction requires business rules.

Existing request shape: amount, method and reference. `reference` matches `PAY-YYYY-NNNNNN`. The old mapper maps only amount and method; a real creation operation must not silently discard an important business reference. In this lab the existing model is retained, so reference persistence, uniqueness and idempotency are deferred. Similarly, the existing response mapper produces `createdAt` using `Instant.now()`; it is not a persisted creation timestamp.

## 17. POST /payments

Add to the existing controller, assuming its class-level `@RequestMapping("/payments")` and existing injected `service` and `mapper` (adapt field names to actual code):

```java
@PostMapping
@ResponseStatus(HttpStatus.CREATED)
public PaymentResponse createPayment(@Valid @RequestBody PaymentRequest request) {
    Payment payment = mapper.toDomain(request);
    Payment saved = service.createPayment(payment);
    return mapper.toResponse(saved);
}
```

Relevant imports: `jakarta.validation.Valid`, `org.springframework.http.HttpStatus`, `org.springframework.web.bind.annotation.*`.

Add to `PaymentService`:

```java
public Payment createPayment(Payment payment) {
    if (payment.getId() != null) {
        throw new IllegalArgumentException("New payments cannot have an ID");
    }
    if (payment.getAmount() == null || payment.getAmount().signum() <= 0
            || payment.getMethod() == null) {
        throw new IllegalArgumentException("Invalid payment");
    }
    return paymentRepository.save(payment);
}
```

Request validation handles HTTP input; domain/service validation protects other entry points. Map business validation exceptions to an appropriate HTTP error through the application's exception handler. This endpoint creates a database record; it does not actually authorize, capture or settle a payment. Do not confuse persistence with payment processing.

Example request:

```json
{
  "amount": 250.00,
  "method": "PIX",
  "reference": "PAY-2026-000001"
}
```

```bash
curl -i -X POST http://localhost:8081/payments \
  -H 'Content-Type: application/json' \
  -d '{"amount":250.00,"method":"PIX","reference":"PAY-2026-000001"}'
```

Expected HTTP `201 Created`. Existing response shape:

```json
{
  "amount": 250.00,
  "method": "PIX",
  "createdAt": "2026-12-09T13:30:00Z"
}
```

Timestamp shown is illustrative. Recommended next improvement: add the generated `id` to `PaymentResponse`, map it from the saved record, and consider returning a `Location: /payments/{id}` header. This changes the response contract and should be intentional. Never accept a client-supplied ID for this create operation.

## 18. DELETE /payments/{id}

Use `@DeleteMapping`, not `@PostMapping`.

```java
@DeleteMapping("/{id}")
@ResponseStatus(HttpStatus.NO_CONTENT)
public void deletePayment(@PathVariable Long id) {
    service.deletePayment(id);
}
```

```java
public void deletePayment(Long id) {
    if (!paymentRepository.existsById(id)) {
        throw new PaymentNotFoundException(id);
    }
    paymentRepository.deleteById(id);
}
```

This lab uses a check-then-delete approach to return a not-found error for missing IDs. The two calls are not atomic under concurrency; another request could delete the record between them. In production, consider a single conditional delete with affected-row checking or an appropriate concurrency strategy. An API may instead define DELETE of an already-absent resource as successful. DELETE is idempotent in intended server effect, not necessarily response status.

```bash
# Replace 6 with the actual generated ID of your test payment.
curl -i -X DELETE http://localhost:8081/payments/6
```

Expected: `204 No Content`, without a response body. Missing ID: `404 Not Found` if the existing exception handler maps PaymentNotFoundException accordingly. No request body is needed. Hard deletion is a learning exercise; real payment records generally need audit-preserving cancellation/reversal workflows rather than deletion.

| HTTP verb | Spring annotation | Purpose |
|---|---|---|
| GET | `@GetMapping` | Retrieve |
| POST | `@PostMapping` | Create or submit operation |
| PUT | `@PutMapping` | Replace resource |
| PATCH | `@PatchMapping` | Partial update |
| DELETE | `@DeleteMapping` | Remove resource |

## 19. H2 Console in the browser

Add to local development properties:

```properties
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

Restart the application and open `http://localhost:8081/h2-console`.

| Setting | Value |
|---|---|
| Driver class | `org.h2.Driver` |
| JDBC URL | `jdbc:h2:mem:testdb` |
| User | `sa` |
| Password | empty |

Connect and execute:

```sql
select * from payment order by id;
select count(*) from payment;
select * from payment where amount > 0 order by id;
```

Run POST, inspect the generated ID, run DELETE using that ID, and query the table again. The in-memory database is tied to the application process and connection lifetime; restarting normally recreates the seeded records. Keep the console disabled outside local development. If Spring Security is introduced later, console-specific security configuration may be necessary; do not disable application security globally.

## 20. Endpoint verification

Before creating additional records (or after cleaning up the demo):

| Request | Expected |
|---|---|
| GET `/payments` | 5 original records |
| GET `/payments/1` | 100.00 PIX |
| GET `/payments/positive` | 4 records |
| GET `/payments/type/PIX` | 3 records, including -50.00 fixture |
| GET `/payments/type/CREDIT_CARD` | 2 records |
| POST `/payments` with valid payload | 201, record inserted |
| POST with nonpositive amount | validation error, typically 400 |
| DELETE `/payments/{generatedId}` | 204, record absent |

---

# Technical interview — PREP framework

## 21. Reusable rule

For technical explanations, use **Point → Reason → Example → Point**. Lead with the direct answer, explain the mechanism, give a relevant example, and conclude with a decision, limitation or trade-off. Do not force a repetitive conclusion if the answer is already complete. STAR is more appropriate for experience-based behavioural questions.

Agreed scoring rubric (out of 10):

| Criterion | Weight |
|---|---:|
| Technical accuracy | 40% |
| Technical depth | 25% |
| PREP structure | 20% |
| Conciseness and clarity | 15% |

Evaluate one question at a time, give constructive feedback and a model answer after the learner responds. Prioritise correctness over memorised wording.

## 22. Part A oral interview feedback

**Overall score given during today's voice session: approximately 8/10.** This was a qualitative score before the weighted PREP rubric was adopted, not a retrospectively calculated score.

| Question | Feedback |
|---|---|
| Statement vs PreparedStatement | Correct distinction, parameter binding, SQL injection, query/update methods. Lead with the direct comparison; mention potential plan reuse. |
| Why not bind a table name? | Correct intuition that parameters represent values. The key reason is SQL grammar: identifiers are part of the statement structure, not bind values. DTO complexity is secondary. |
| Auto-commit and disabling it | Good debit/credit example and Oracle DDL insight. Name `setAutoCommit(false)`; explain each completed statement is committed when enabled. |
| Second INSERT fails | Correct contrast between auto-commit on and off, assuming explicit rollback in the latter. Do not imply that a SQLException always rolls back the whole transaction automatically. |

Strengths: practical database knowledge, use of concrete examples, understanding of transaction atomicity. Improvement: answer the rule first, reduce repetition, explicitly distinguish statement failure from transaction rollback.

## 23. PREP model answers — Part A

### Statement vs PreparedStatement

**P:** Statement executes SQL directly, while PreparedStatement supports parameterized SQL. **R:** Binding separates SQL structure from values, helps prevent injection and can improve statement/plan reuse. **E:** In our Payment repository I would bind a payment ID using `setLong(1, id)`. **P:** I prefer PreparedStatement for dynamic values.

### Why cannot bind a table name?

**P:** Bind parameters represent data values, not SQL identifiers. **R:** Table and column names are part of the SQL structure the database must resolve. **E:** `WHERE id = ?` is valid; `FROM ?` cannot specify a table. **P:** For dynamic identifiers, choose from a controlled allowlist.

### What is auto-commit?

**P:** JDBC auto-commit commits each completed SQL statement automatically. **R:** Disable it to group several statements in one transaction. **E:** A debit and credit must both succeed, so I use `setAutoCommit(false)`, then commit or explicitly roll back on failure. **P:** This protects atomicity for related database operations.

### Two inserts; the second fails

**P:** With auto-commit on, the first successful insert remains committed. With auto-commit off, it can still be rolled back. **R:** Both statements must participate in the same local transaction. **E:** In H2, insert a new payment, then attempt a duplicate ID and call rollback. **P:** The entire intended unit of work is atomic only when its transaction is managed correctly.

### Can rollback on one connection undo operations on another?

No, not for independent local JDBC transactions. A local transaction is associated with a connection. Spring can coordinate repository operations to use the transaction-associated connection. Distributed transactions are a separate topic. This question was proposed but not answered in the oral session.

## 24. Part B interview questions (pending evaluation)

1. What is Spring Data JDBC, and how does it differ from JdbcTemplate?
2. How does Spring create a repository implementation from an interface?
3. How does `save()` decide whether to insert or update?
4. What are derived queries and what are their limitations?
5. What are the main differences between Spring Data JDBC and Spring Data JPA?

Answer using PREP before reviewing model answers. A Part B interview score has not been recorded in this conversation.

---

# Concise manual notes

```text
DAY 32 — PREPARED STATEMENTS + SPRING DATA JDBC

PreparedStatement extends Statement
SQL structure + bound values
? indexes start at 1
setLong / setBigDecimal / setString
executeQuery → ResultSet
executeUpdate → affected rows
Bound values prevent SQL injection; identifiers cannot be bound
Plan reuse possible, not guaranteed

ACID: Atomicity, Consistency, Isolation, Durability
Auto-commit default true → commit each completed statement
setAutoCommit(false) → group operations
commit() / rollback()
SQLException does not necessarily rollback the whole transaction
Same connection → same local transaction
DDL may implicitly commit (Oracle/H2)

spring-boot-starter-data-jdbc
@Id → org.springframework.data.annotation.Id
@Table → relational mapping annotation
Long id null → INSERT; non-null → UPDATE (default model)
Identity column generates ID
CrudRepository<T, ID> → Iterable
ListCrudRepository<T, ID> → List for applicable methods
save / findById / count / deleteById / existsById
findByMethodOrderByIdAsc → derived SQL
No persistence context or dirty checking in Spring Data JDBC
Explicit save() required

Controller: HTTP + DTO mapping through mapper
Service: business rules and transaction boundary
Repository: database access
POST → @PostMapping → 201
DELETE → @DeleteMapping → 204
H2 console: localhost:8081/h2-console
JDBC URL: jdbc:h2:mem:testdb

PREP: Point, Reason, Example, Point
Score: accuracy 40%, depth 25%, structure 20%, clarity 15%
Part A oral score: ~8/10
```

# Completion checklist

- [x] Study PreparedStatement, binding and SQL injection prevention.
- [x] Study local transaction boundaries and ACID.
- [x] Complete Part A oral interview practice (four questions; approximately 8/10).
- [x] Study Spring Data JDBC, persistent identity and repository interfaces.
- [x] Discuss REST creation/deletion and H2 Console configuration.
- [ ] Verify raw JDBC mini-lab and intentional failure locally.
- [ ] Verify Spring Data JDBC dependency, mapping, schema and repository implementation.
- [ ] Run CRUD mini-lab and verify expected SQL/results.
- [ ] Run and verify existing GET endpoints and new POST/DELETE endpoints.
- [ ] Perform at least one Spring Data JDBC break/debug experiment.
- [ ] Complete Part B PREP interview.
- [x] Generate detailed Joplin note (including concise manual notes).
- [ ] Generate/import Anki TSV if not already done.
- [ ] Mark Day 32 complete in the official roadmap once the remaining checks are satisfied.

## Next session

**Day 33 — JPA/Hibernate Entity Basics:** `@Entity`, JPA `@Id`, generated identity, `JpaRepository`, differences between Spring Data JDBC and JPA.

## Verification note

This note consolidates the lesson, oral interview, and follow-up implementation discussions, using the Day 31 repository baseline. The examples are proposed implementations, not a verified snapshot of the user's latest local changes. No new Java code was compiled or executed during note generation, and the GitHub repository was not modified. The lab uses generated IDs starting at 6, ListCrudRepository and ordered derived queries to preserve the existing service contract. The note strengthens the earlier transaction example by avoiding auto-commit restoration after a failed rollback.
