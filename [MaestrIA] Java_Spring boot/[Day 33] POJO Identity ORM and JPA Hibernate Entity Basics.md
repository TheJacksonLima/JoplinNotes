# Day 33 — Part A: POJO Identity and Object-Relational Mapping

**Track:** Java & Spring Boot Mastery  
**Original session:** December 12, 2026  
**Consolidated review:** December 28, 2026  
**Project:** Payment application  
**Module:** `day33_jpa_hibernate_entity_basics`  
**Interview score:** 7.2/10 (72%)

> This is a consolidated review of the original Part A note, now paired with the completed Part B oral interview. It preserves the original interview results. Code examples below illustrate the lesson; execution of the Part A mini-lab was not confirmed.

---

## 1. Learning objectives

- Distinguish POJOs, DTOs, entities and value objects.
- Understand Java reference identity, logical equality and persistent identity.
- Explain surrogate keys, business keys, generated IDs and their lifecycle.
- Identify issues involving mutable fields and equality.
- Understand why ORM exists and how it relates to JDBC, JPA and Hibernate.

## 2. POJO, JavaBean, DTO, entity and value object

| Concept | Definition | Payment example |
|---|---|---|
| POJO | Ordinary Java object not required to extend a specific framework class or implement its interface | A plain Payment class |
| JavaBean | Object following JavaBean conventions, such as bean properties and a public no-argument constructor | Conventional getter/setter class |
| DTO | Object designed to transfer data across application boundaries | PaymentRequest, PaymentResponse |
| Entity | Domain object distinguished by its identity, which survives state changes | Payment |
| Value object | Object distinguished by its values; preferably immutable | Money (conceptual) |

These concepts are not mutually exclusive. An entity or DTO can be implemented as a POJO. A POJO does not require getters, setters or a no-argument constructor. A DTO transfers information; a mapper performs conversion.

Example:

```java
public record PaymentResponse(Long id, BigDecimal amount, PaymentMethod method) {}
```

The response DTO represents the data exposed by the API; it need not be a managed persistence entity.

## 3. The three types of identity

| Comparison | Mechanism | Meaning |
|---|---|---|
| Reference identity | `a == b` | Same Java instance (or both null) |
| Logical equality | `a.equals(b)` | Equivalent according to the class's equality implementation |
| Persistent identity | Entity type + primary key | Same persistent entity |

### Reference identity

```java
Payment p1 = new Payment(1L, new BigDecimal("100.00"), PaymentMethod.PIX);
Payment p2 = new Payment(1L, new BigDecimal("100.00"), PaymentMethod.PIX);
Payment p3 = p1;

System.out.println(p1 == p2); // false
System.out.println(p1 == p3); // true
```

Two instances can represent the same database record without being the same Java object. Assignment copies a reference, not the object.

```java
p3.setAmount(new BigDecimal("500.00"));
System.out.println(p1.getAmount()); // 500.00
```

`System.identityHashCode(object)` returns an identity-based hash code, not a memory address or a globally unique identifier.

### Logical equality

The default implementation of `Object.equals()` uses reference identity. An overridden implementation may define value-based equality.

The original Spring Data JDBC Payment used Lombok `@Data`, which generated equality based on the fields. With equal field values, the original p1 and p2 would compare equal; after changing amount, they would not.

Persistent identity is a separate concept: Payment ID 1 still identifies the same persistent entity even when the amount changes.

### Business identity and database identifiers

- **Surrogate key:** technical identifier independent of business meaning (e.g. generated Long ID).
- **Business key:** domain-defined unique identifier (e.g. a payment reference, if actually enforced).
- **Primary key:** database identity constraint.
- **Persistent identity:** mapped entity type and primary-key value.

An entity can already exist as a Java object before the database generates its primary key. Two null IDs do not establish a shared persistent identity. An assigned ID alone does not prove a database row exists.

```java
Payment payment = new Payment(new BigDecimal("250.00"), PaymentMethod.PIX);
System.out.println(payment.getId()); // null

Payment saved = repository.save(payment);
System.out.println(saved.getId()); // generated ID in the IDENTITY example
```

Use the returned instance from `save()`, especially when the operation delegates to merge in JPA.

## 4. Spring Data JDBC vs JPA identity

```java
Payment p1 = repository.findById(1L).orElseThrow();
Payment p2 = repository.findById(1L).orElseThrow();
```

- **Spring Data JDBC:** separate reads normally materialize separate objects.
- **JPA:** within the same persistence context, the same managed entity identity corresponds to the same managed instance.
- **Different persistence contexts:** the same row may be represented by different Java instances again.

The determining condition is the shared persistence context and continued management of the instance, not merely the presence of a transaction.

Illustrative JPA service method:

```java
@Transactional(readOnly = true)
public boolean checkIdentity(Long id) {
    Payment first = repository.findById(id).orElseThrow();
    Payment second = repository.findById(id).orElseThrow();
    return first == second; // true in this shared persistence context
}
```

The persistence context is also known as the first-level cache. Its lifecycle, entity states and dirty checking are explored more deeply in Day 34.

## 5. Entity vs value object

Two payments with different identities can have the same amount and method:

```java
Payment p1 = new Payment(1L, new BigDecimal("100.00"), PaymentMethod.PIX);
Payment p2 = new Payment(2L, new BigDecimal("100.00"), PaymentMethod.PIX);
```

They are different payments because their identities differ.

A conceptual value object:

```java
public record Money(BigDecimal amount, Currency currency) {}
```

```java
Money a = new Money(new BigDecimal("100.00"), Currency.getInstance("BRL"));
Money b = new Money(new BigDecimal("100.00"), Currency.getInstance("BRL"));
System.out.println(a.equals(b)); // true
```

Money is an example, not a confirmed implemented feature. Production monetary value objects also require validation, scale and rounding rules.

## 6. Equality pitfalls

### Mutable fields in equals() and hashCode()

```java
Payment payment = new Payment(1L, new BigDecimal("100.00"), PaymentMethod.PIX);
Set<Payment> payments = new HashSet<>();
payments.add(payment);

payment.setAmount(new BigDecimal("900.00"));
System.out.println(payments.contains(payment)); // may be false
```

If the amount participates in hashCode, changing it after placing the object in a HashSet can send lookup to the wrong hash bucket. The same issue applies to HashMap keys.

Generated IDs can also change from null to non-null. Entity equality requires explicit thinking about transient instances, identifiers, mutability and Hibernate proxies. Avoid blindly applying Lombok `@Data` to JPA entities.

### BigDecimal equality

```java
BigDecimal a = new BigDecimal("100.00");
BigDecimal b = new BigDecimal("100.0");

System.out.println(a.equals(b));         // false: scale differs
System.out.println(a.compareTo(b) == 0); // true: numerical values equal
```

This matters in payment comparisons and value-object design.

## 7. ORM: Object-Relational Mapping

Object models use instances, field values, references, collections and behavior. Relational databases use tables, rows, columns and constraints. ORM bridges that mismatch.

| Object model | Relational model |
|---|---|
| Payment entity | payment table |
| Payment instance | corresponding row in this simple mapping |
| Long id | BIGINT primary key |
| BigDecimal amount | DECIMAL(19,2), for example |
| PaymentMethod enum | VARCHAR with explicit STRING mapping |
| Associations | Foreign keys or join tables, depending on the mapping |

ORM does not mean that Java classes are literally transformed into tables. Mapping and schema generation are separate concerns.

### Evolution through the Payment project

```text
JDBC / JdbcTemplate -> Spring Data JDBC -> Spring Data JPA / Hibernate
```

With JdbcTemplate, a RowMapper often performs manual conversion:

```java
private Payment mapPayment(ResultSet rs, int rowNum) throws SQLException {
    return new Payment(
        rs.getLong("id"),
        rs.getBigDecimal("amount"),
        PaymentMethod.valueOf(rs.getString("method"))
    );
}
```

| Capability | JdbcTemplate | Spring Data JDBC | Spring Data JPA / Hibernate |
|---|---|---|---|
| SQL execution | Yes | Yes | Yes |
| Automatic domain mapping | Manual mapper commonly used | Yes | Yes |
| Repository abstraction | No built-in repository | Yes | Yes |
| JPA persistence context | No | No | Yes |
| Dirty checking | No | No | Yes, for managed entities |
| JPA lazy associations | No | No | Supported |

JPA defines the contract; Hibernate implements the contract, maps objects, executes SQL and manages persistence. Spring Data JPA supplies a repository abstraction. ORM reduces boilerplate but does not replace SQL, database design or performance tuning.

## 8. Practical mini-lab

Suggested file: `src/main/java/mini_lab/day33/PaymentIdentityDemo.java`.

Exercises:

1. Create p1 and p2 with the same ID and field values; verify `p1 == p2` is false.
2. Assign p3 = p1; verify `p1 == p3` is true.
3. Compare logical equality before and after modifying p2, using the original Lombok-based implementation.
4. Compare assigned IDs only when non-null, remembering that equal IDs do not verify row existence.
5. Create two new payments with null IDs; explain why they are not necessarily the same entity.
6. Try the mutable HashSet experiment.
7. Compare BigDecimal values with different scales.

The historical Git status showed the mini-lab file staged, but execution and expected output were not verified in the records available for this review.

## 9. Interview review — PREP

**P — Point:** Give the direct answer.  
**R — Reason:** Explain the mechanism.  
**E — Example:** Use the Payment application.  
**P — Point:** Reinforce the distinction.

### Q1. What is the difference between a POJO, DTO and entity?

**Original score:** 7.5/10.

**Feedback:** Correct terminology and DTO mapping example. Avoid saying POJOs require constructors/getters/setters; define DTO by transfer purpose and entity by identity.

**Model answer:**

> A POJO is an ordinary Java object, a DTO transfers data across application boundaries, and an entity represents a domain object with a distinct identity. For example, Payment is an entity, while PaymentResponse is a DTO used to expose selected information through the REST API. Both can be implemented as POJOs. The distinction is between object style, data-transfer purpose and domain identity.

### Q2. What is the difference between object identity, logical equality and persistent identity?

**Original score:** 6.0/10.

**Feedback:** Reference identity does not compare field values. Persistent identity requires entity type and primary key, not just the type.

**Model answer:**

> Reference identity checks whether both references point to the same Java instance with double equals. Logical equality uses equals according to its implementation. Persistent identity identifies an entity by its type and primary key. For example, two Payment objects with ID 10 may represent the same database record, even though they are different Java instances. These comparisons answer different questions.

### Q3. Can different Java objects represent the same database row?

**Original score:** 7.0/10.

**Feedback:** The Spring Data JDBC answer was correct. Strengthen the explanation of JPA's persistence context.

**Model answer:**

> Yes. Two separate JDBC queries can map the same row into two distinct objects. In JPA, within one persistence context, repeated lookups of Payment ID 1 return the same managed instance, provided it remains managed. Different contexts can again return different instances. The persistent identity is the same, but Java reference identity depends on the persistence context.

### Q4. What is the difference between an entity and a value object?

**Original score:** 8.0/10.

**Feedback:** Strong conceptual distinction; prepare a concrete example without prompting.

**Model answer:**

> An entity is identified by its identity, while a value object is identified by its attributes and is preferably immutable. Two payments with different IDs are different transactions even if their amounts are equal, while two Money values containing the same amount and currency can be logically equivalent. We track entities by identity and compare value objects by value.

### Q5. What is ORM and how does Hibernate help?

**Original score:** 7.5/10.

**Feedback:** Recognized the mapping layer; explain the object-relational mismatch and the mechanisms rather than saying classes are transformed into tables.

**Model answer:**

> ORM maps object-oriented models to relational data structures. It reduces manual mapping between Java objects and table rows. Hibernate is a JPA provider that maps our Payment entity to the payment table, generates and executes SQL, and manages the entity lifecycle. It reduces persistence boilerplate but still requires an understanding of SQL and transactions.

### Assessment

| Question | Score |
|---|---:|
| POJO, DTO and entity | 7.5/10 |
| Three identities | 6.0/10 |
| JDBC and JPA identity | 7.0/10 |
| Entity vs value object | 8.0/10 |
| ORM and Hibernate | 7.5/10 |
| **Overall (equal-weight average)** | **7.2/10** |

Main improvement priorities: technical precision, examples without prompting and concise conclusions.

## 10. Quick manual review

- POJO: ordinary Java object; DTO: transfers data; entity: identity; value object: values.
- `==`: same instance; `equals()`: implementation-defined logical equality.
- Persistent identity: entity type + primary key.
- Same persistence context + same managed identity = same instance.
- Mutable hash-relevant fields can break hash collection lookups.
- BigDecimal equals considers scale; compareTo compares numeric value.
- ORM maps object models to relational models.
- JPA: contract. Hibernate: provider. Spring Data JPA: repository abstraction.

## 11. Checkpoint

- [x] Theory and original oral interview completed (December 12).
- [x] Part A notes retained and consolidated for review.
- [x] Part B oral interview completed (December 28); see the companion note.
- [ ] Independently verify Part A mini-lab execution and debug experiments.
- [ ] Review entity lifecycle and equality in the corresponding future sessions.

The original Part A assessment is preserved; no new grade is inferred.


---

# Day 33 — Part B: JPA and Hibernate Entity Basics

**Track:** Java & Spring Boot Mastery  
**Date:** December 28, 2026  
**Project:** Payment application  
**Module:** `day33_jpa_hibernate_entity_basics`  
**Interview score:** 7/10 (formative assessment)

> Continuation of Part A: POJO Identity and ORM. The Payment application was migrated from Spring Data JDBC to Spring Data JPA. The startup and SQL observations recorded below were reported during the earlier practical session. Code in this note is representative of the lesson, not a byte-for-byte copy of the current repository.

---

## 1. Learning objectives

- Distinguish JPA, Hibernate and Spring Data JPA.
- Map the Payment domain model with Jakarta Persistence annotations.
- Understand generated primary keys and enum persistence.
- Use JpaRepository in place of the Spring Data JDBC repository.
- Understand schema validation, generated SQL and the persistence context.
- Distinguish flush from commit.
- Explain Open Session/EntityManager in View (OSIV) and why it matters to REST APIs.

## 2. JPA, Hibernate and Spring Data JPA

| Technology | Responsibility |
|---|---|
| Jakarta Persistence (JPA) | Standard specification and API for persistence and ORM |
| Hibernate ORM | Provider implementing the JPA contract; mapping, SQL, entity management |
| Spring Data JPA | Spring repository abstraction; generates repository implementations and query methods |
| JDBC | Low-level API used to communicate with the relational database |
| H2 | Database used by our Payment application |

### Request-to-database flow

```text
REST Controller
    |
PaymentService
    |
PaymentRepository (interface extending JpaRepository)
    |
Spring Data JPA repository implementation
    |
JPA EntityManager
    |
Hibernate ORM
    |
JDBC / DataSource
    |
H2 Database
```

JPA is not a database or a concrete ORM implementation. Hibernate implements JPA and also offers its own additional APIs. Spring Data JPA reduces repository boilerplate; the repository interface is not itself a handwritten concrete class.

## 3. Migration from Spring Data JDBC

Replace the JDBC starter with the JPA starter when migrating this repository/model. Retain H2 for this local project.

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>

<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>runtime</scope>
</dependency>
```

The JPA starter still uses JDBC under the ORM layer; replacing a Spring Data JDBC repository is not the same as removing JDBC from the application.

### Annotation import changes

| Spring Data JDBC baseline | JPA migration |
|---|---|
| org.springframework.data.annotation.Id | jakarta.persistence.Id |
| org.springframework.data.relational.core.mapping.Table | jakarta.persistence.Table |
| Spring Data relational mapping | Jakarta Persistence @Entity, @Column, etc. |
| ListCrudRepository | JpaRepository |

Use `jakarta.persistence.*` with the Spring Boot 3 / Jakarta EE stack.

## 4. Payment entity mapping

Representative implementation:

```java
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "payment")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "amount", precision = 19, scale = 2, nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "method", nullable = false)
    private PaymentMethod method;

    protected Payment() {
        // Required by JPA for entity instantiation.
    }

    public Payment(BigDecimal amount, PaymentMethod method) {
        this.amount = amount;
        this.method = method;
    }

    public Long getId() { return id; }
    public BigDecimal getAmount() { return amount; }
    public PaymentMethod getMethod() { return method; }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setMethod(PaymentMethod method) {
        this.method = method;
    }
}
```

Use the existing package, enum constants, service interfaces and constructor/accessor requirements from the actual project. The precision, scale and nullability shown here illustrate mapping constraints; check the real schema when applying them.

| Annotation | Meaning |
|---|---|
| @Entity | Declares a managed JPA entity type |
| @Table | Configures relational table mapping; optional when defaults suffice |
| @Id | Declares the primary-key attribute |
| @GeneratedValue | Configures generated identifier strategy |
| @Column | Configures column mapping and schema-generation metadata |
| @Enumerated | Configures the mapping of an enum attribute |

A JPA entity requires a public or protected no-argument constructor. Because the example puts the ID annotation on a field, the mapping uses field access unless explicitly overridden. Avoid using `@Data` indiscriminately because its generated equality, hash code and toString can cause entity-related problems.

### Precision and scale

For a conceptual `DECIMAL(19,2)` column:

- Precision = maximum total number of digits (19).
- Scale = number of fractional digits (2).
- Up to 17 integer digits remain.

Use BigDecimal for money rather than floating-point types. Mapping metadata is not a replacement for business validation; database constraints and application validation are distinct.

## 5. ID generation strategies

```java
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;
```

| Strategy | Who/what supplies the value? | Typical use |
|---|---|---|
| IDENTITY | Database identity/autoincrement column generates the ID at insert | H2 identity, MySQL AUTO_INCREMENT |
| SEQUENCE | Provider obtains identifiers using a database sequence | Oracle, PostgreSQL, H2 when configured |
| TABLE | Provider uses a generator table | Databases without a suitable native generator |
| AUTO | Provider chooses a strategy appropriate to the type and database | When explicit control is not needed |
| UUID | Provider generates a UUID identifier | UUID-based entity identifiers (JPA 3.1+) |

### IDENTITY operation

```java
Payment payment = new Payment(new BigDecimal("250.00"), PaymentMethod.PIX);
Payment saved = repository.save(payment);
System.out.println(saved.getId());
```

Conceptual SQL:

```sql
INSERT INTO payment (amount, method)
VALUES (250.00, 'PIX');
```

The database generates the identity; Hibernate obtains the generated key and assigns it to the entity. With an identity strategy, Hibernate commonly must execute an insert early to obtain the ID. This can limit JDBC insert batching compared with sequence-based allocation. The exact generated SQL and timing depend on context, provider and dialect.

A generated identifier is not proof of a committed insert. If the transaction rolls back, the ID can have been assigned but the row may not exist afterward.

## 6. Enum mapping

```java
@Enumerated(EnumType.STRING)
private PaymentMethod method;
```

For an illustrative enum:

```java
public enum PaymentMethod {
    PIX,
    CREDIT_CARD,
    DEBIT_CARD
}
```

| Enum constant | STRING | ORDINAL |
|---|---|---:|
| PIX | PIX | 0 |
| CREDIT_CARD | CREDIT_CARD | 1 |
| DEBIT_CARD | DEBIT_CARD | 2 |

ORDINAL stores the constant's zero-based position, not a stable business code. STRING stores its name.

If someone reorders the constants, existing ordinal values can silently acquire a different meaning. Using STRING protects against this particular risk and makes the database easier to read. Renaming a constant still requires a coordinated data migration. Adding a new constant in the middle of an ORDINAL enum is also dangerous.

For stable external business codes, an AttributeConverter is a possible design alternative; it was not part of the confirmed lab implementation.

## 7. Spring Data JPA repository

```java
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByMethod(PaymentMethod method);
}
```

The `findByMethod` signature is an illustrative derived query; retain the actual project methods.

- First generic argument: entity type.
- Second generic argument: identifier type.
- Spring Data creates the implementation; a repository interface is enough.
- Built-in methods include save, findById, findAll, deleteById, count, flush and saveAndFlush.

For standard entity persistence, Spring Data JPA typically uses persist for new entities and merge for existing ones, based on its new-entity detection. Use the object returned by save; merge may return a managed copy rather than the passed object.

## 8. Persistence context and dirty checking

The persistence context manages entity instances and their state. It supplies first-level cache/identity semantics and allows Hibernate to detect managed-entity changes.

```java
@Transactional
public void updateAmount(Long id, BigDecimal amount) {
    Payment payment = repository.findById(id).orElseThrow();
    payment.setAmount(amount);
    // No explicit repository.save(payment) is needed for this managed entity.
    // Hibernate detects the change and synchronizes it at flush.
}
```

In Spring Data JDBC, changing an ordinary loaded object does not automatically schedule an update; generally an explicit persistence operation is needed.

Dirty checking requires an entity to remain managed in a suitable persistence context and transaction. A detached object's changes are not automatically written. Detailed entity lifecycle and detached/managed transitions are next-day material.

## 9. Hibernate schema management (ddl-auto)

The lesson reviewed these modes and the use of validation against the existing schema:

```properties
spring.jpa.hibernate.ddl-auto=validate
```

| Value | Behavior |
|---|---|
| none | Hibernate performs no schema management |
| validate | Checks mapping compatibility with existing database schema; does not create or alter it |
| update | Attempts to adapt the schema to the mapping |
| create | Creates the schema at startup, typically dropping mapped schema first |
| create-drop | Creates it at startup and drops it at normal SessionFactory shutdown |

**Practice:** change a mapped column name to a missing column while using validate; startup should fail with a schema-validation error, commonly a Hibernate SchemaManagementException wrapped by Spring's startup exception. This was an expected debugging checkpoint, not a separately confirmed failure run.

For production, prefer controlled migrations (Flyway or Liquibase) and validation instead of relying on update or destructive creation modes. Coordinate SQL schema initialization with JPA settings; validate requires the schema to exist before Hibernate checks it.

## 10. Flush versus commit

| Flush | Commit |
|---|---|
| Synchronizes pending persistence-context changes to the database through SQL | Successfully completes the database transaction |
| Does not end the transaction | Ends the transaction |
| May execute INSERT/UPDATE/DELETE before commit | Normally triggers necessary flush before commit |
| Flushed changes can still be rolled back before commit | A successful commit cannot be rolled back as part of that same transaction |

```java
@Transactional
public void demonstrateFlush(Long id) {
    Payment payment = repository.findById(id).orElseThrow();
    payment.setAmount(new BigDecimal("300.00"));

    repository.flush(); // SQL can be sent now

    throw new IllegalStateException("Force rollback");
}
```

Illustrative expectation: with standard Spring transaction handling, the unchecked exception rolls back the transaction, including previously flushed changes. The method must be invoked through an applicable Spring transactional proxy. A flush can trigger constraints or database errors before commit.

```text
Begin transaction -> Modify managed entity -> Flush SQL -> Commit
                                             |
                                             +-> Rollback is still possible before successful commit
```

Flush may occur automatically before commit or certain queries, depending on flush mode. `saveAndFlush()` is not equivalent to committing the whole transaction.

## 11. Open Session in View (OSIV)

```properties
spring.jpa.open-in-view=false
```

In a Spring Boot JPA web application, OSIV can keep the EntityManager/persistence context bound to the web request beyond the service transaction. That can permit lazy-loaded data to be accessed during controller processing or JSON serialization.

It does **not** extend the original database transaction through the whole request, keep a query active, or exist mainly for debugging.

### Why disable OSIV in a REST API?

- Keep database access inside explicit service-layer transaction boundaries.
- Prevent unexpected lazy SQL queries during JSON serialization.
- Make query counts and fetch strategies predictable.
- Expose missing fetch plans rather than silently hiding N+1 problems.
- Avoid unnecessary database activity and potentially inconsistent reads outside the original business transaction.

OSIV does not itself cause every N+1 query or automatically slow all reads/writes; the main concern is where and when additional queries can occur.

### Disabling OSIV requires deliberate fetching

If an unfetched lazy association is accessed after the context has closed, Hibernate can throw LazyInitializationException. Use an appropriate fetch join, entity graph, projection or DTO mapping inside the service transaction.

Conceptual example:

```java
@Transactional(readOnly = true)
public PaymentResponse getPayment(Long id) {
    Payment payment = repository.findById(id).orElseThrow();
    return new PaymentResponse(
        payment.getId(), payment.getAmount(), payment.getMethod()
    );
}
```

The current simple Payment model does not need a demonstrated lazy association; this pattern is for future relationship mapping.

## 12. Practical session and observed results

The earlier session reported the following runtime evidence:

| Item | Reported observation |
|---|---|
| Spring Boot | 3.5.6 |
| Hibernate ORM | 6.6.29 |
| Jakarta Persistence | 3.1 |
| Spring Data JPA | 3.5.4 |
| Database | H2 |
| HTTP port | 8081 |
| Initialization | Repository and EntityManager initialized; application startup succeeded |
| Read operation | SQL SELECT for ID 5 logged |
| Write operation | INSERT for amount 250.00 and method PIX logged |
| Warning | OSIV warning appeared in startup logs |

The versions are recorded as reported in the earlier session, not re-verified against the current Maven dependency tree. The SQL log examples below are illustrative, not verbatim logs.

```sql
SELECT id, amount, method
FROM payment
WHERE id = ?;

INSERT INTO payment (amount, method)
VALUES (?, ?);
```

To inspect generated SQL and bind values on a local practice environment:

```properties
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.orm.jdbc.bind=TRACE
spring.jpa.properties.hibernate.format_sql=true
```

Bind-value logging is useful for learning but should not be enabled indiscriminately in production, where it can reveal sensitive information.

### Suggested verification checklist

- Start the Spring Boot application with the Maven wrapper or Maven command used by the module.
- Confirm the existing H2 schema passes validation.
- Invoke the existing find-by-ID and create-payment paths.
- Check the generated ID and persisted enum representation.
- Observe SQL sequence and bind values.
- Test a managed entity update and rollback after flush.
- Disable OSIV and verify the existing endpoint behavior.
- Run the project's tests and inspect Git status before committing.

The observed startup/read/insert are recorded as completed; the additional tests are recommendations, not claimed execution.

---

## 13. Oral interview — questions, answers and feedback

Interview method: **PREP** — Point, Reason, Example, Point. Below, the user's responses are summarized from the oral transcript. The model answers are separate, improved versions for study.

### Q1. What is the difference between JPA, Hibernate and Spring Data JPA?

**My answer, summarized:** JPA defines a standard persistence API; Hibernate handles ORM; Spring Data JPA is an abstraction over JPA and reduces boilerplate by generating repository code, while Hibernate uses JDBC to communicate with the database.

**Feedback:** Good core definitions and improved second attempt. PaymentRepository is an interface extending JpaRepository, not a concrete class. Explicitly include EntityManager and Hibernate's mapping/SQL responsibilities.

**Ideal PREP answer:**

> JPA is the specification, Hibernate is an implementation of that specification, and Spring Data JPA is a repository abstraction built on top of JPA. For example, our PaymentRepository extends JpaRepository. Spring Data provides its implementation, which uses JPA's EntityManager; Hibernate maps the Payment entity, generates SQL, and uses JDBC to communicate with H2. JPA defines the contract, Hibernate provides the persistence engine, and Spring Data JPA reduces repository boilerplate.

### Q2. What does GenerationType.IDENTITY mean, and what does the database do during insert?

**My answer, summarized:** GeneratedValue configures primary key generation so the application does not have to generate the ID. With IDENTITY, the database has that responsibility.

**Feedback:** Correct after restating. Make the insert and generated-ID retrieval explicit. Do not say Hibernate itself generates the ID for IDENTITY; the database does.

**Ideal PREP answer:**

> GenerationType.IDENTITY delegates identifier generation to an identity column in the database. When we save a new Payment, Hibernate executes an insert without supplying an application-generated key, the database creates the primary-key value, and Hibernate retrieves that value and populates the entity. The database is therefore responsible for creating the ID, while Hibernate makes it available to the Java application.

### Q3. What is the difference between EnumType.STRING and EnumType.ORDINAL, and why prefer STRING?

**My answer, summarized:** STRING stores the constant's string representation; ORDINAL stores an ordered value. STRING is preferable because the PaymentMethod value is easier to understand in the database.

**Feedback:** Readability is correct. The main senior-level reason is data integrity when an enum is reordered. Say numeric position and mention that renaming a STRING constant still requires migration.

**Ideal PREP answer:**

> STRING stores the name of the enum constant, while ORDINAL stores its numeric position. For example, PIX can be stored as PIX or as zero. If a developer reorders the enum values, the meaning of an existing numeric value may silently change. STRING avoids this reordering risk and is more readable, although renaming constants still requires a migration. That is why I prefer STRING for PaymentMethod.

### Q4. What is the difference between flush and commit in JPA?

**My answer, summarized:** Commit completes the transaction; flush synchronizes pending changes with the database. I initially said a flush could be rolled back after commit rather than before commit.

**Feedback:** Definitions were strong. Correct the sequence: flushed SQL can be rolled back before the transaction commits, not after successful commit.

**Ideal PREP answer:**

> Flush synchronizes pending persistence-context changes with the database by executing the required SQL. It does not finish the transaction. Commit completes the transaction and normally performs any required flush first. For example, if I modify a managed Payment and flush, then encounter an exception before commit, the transaction can still roll back the update. After successful commit, that transaction cannot be rolled back. Flush is synchronization; commit is transaction completion.

### Q5. What does spring.jpa.open-in-view do, and why might you disable it in a REST API?

**My answer, summarized:** It keeps the persistence context available across the request beyond the service transaction. I connected it to possible production performance issues, particularly for reads, but initially described it as useful for debugging.

**Feedback:** The persistence-context and performance ideas were correct. It is not primarily a debugging tool and it does not extend the original transaction. Explain hidden lazy SQL during response serialization and the benefit of deliberate data-access boundaries.

**Ideal PREP answer:**

> Open EntityManager in View keeps the persistence context available across the web request, even after the service transaction ends. This can allow lazy relationships to trigger additional SQL while a response is being serialized. In a REST API I generally disable it so I can fetch the necessary data and map DTOs inside explicit service transactions, avoiding hidden queries and improving predictability. Disabling it makes the data-access boundary clear.

## 14. Interview assessment

The following formative scores were given in the oral session. No per-question numeric marks were assigned, so none are invented.

| Criterion | Score |
|---|---:|
| Technical knowledge | 7.5/10 |
| Communication and structure | 6.5/10 |
| Practical understanding | 7.0/10 |
| Technical English | 7.0/10 |
| **Overall** | **7.0/10** |

### Strengths

- Correctly distinguished JPA, Hibernate and Spring Data JPA.
- Understood database-generated IDs on the second attempt.
- Identified the essential distinction between flush and commit.
- Recognized the performance implications of OSIV.
- Restated answers after feedback, improving technical precision.

### Improvement priorities

1. Start directly with the definition, not surrounding application context.
2. Explain the exact mechanism: database-generated key retrieval, enum position, transaction synchronization, lazy SQL.
3. Close with the practical consequence: stability, predictable performance or rollback behavior.
4. Make the PREP example brief and concrete.
5. Aim for 30–45 seconds per answer and a consistent 8.5/10 in future senior-level interview practice.

### Recommended English phrasing

| Avoid | Prefer |
|---|---|
| "Hibernate makes the connection" | "Hibernate generates SQL and executes it through JDBC." |
| "We have a class that extends JPA" | "Our repository interface extends JpaRepository." |
| "Hibernate generates the primary key" (IDENTITY) | "The database generates the identifier, and Hibernate retrieves it." |
| "A constant representing the string" (ORDINAL) | "The zero-based position of the enum constant." |
| "Flush can be rolled back after commit" | "Flushed changes can still be rolled back before commit." |
| "The query survives the transaction" | "The persistence context remains available after the service transaction." |

## 15. Quick review for interviews

```text
JPA = standard contract.
Hibernate = provider / ORM / EntityManager implementation.
Spring Data JPA = repositories, derived queries, less boilerplate.
JDBC = communication with the database.

@Entity / @Table / @Id / @GeneratedValue
IDENTITY: database generates key; Hibernate retrieves it.
STRING: enum name; ORDINAL: numeric position. Prefer STRING for stability.
JpaRepository<Entity, ID>: interface; Spring Data supplies implementation.

Persistence context: managed entity identity + change tracking.
Dirty checking: managed changes can be flushed without explicit save.
DDL validate: check schema, don't change it.

FLUSH = synchronize pending SQL; transaction remains open.
COMMIT = complete transaction; normally flush first.
ROLLBACK: possible after flush, before successful commit.

OSIV = persistence context available for whole web request.
Risk = lazy SQL after service transaction, N+1 surprises.
REST approach = disable OSIV; plan fetching and map DTOs in service.

PREP: Point -> Reason -> Example -> Point
Part B score: 7/10; target: 8.5/10.
```

## 16. Checkpoint and next session

- [x] Payment application migrated from Spring Data JDBC to JPA in the reported lab.
- [x] Successful startup using H2; reported SELECT and INSERT operations observed.
- [x] Entity mappings, IDENTITY, STRING, repository changes and DDL modes covered.
- [x] Flush, commit, dirty checking and OSIV introduced.
- [x] Manual notes and five-question oral interview completed on December 28.
- [x] Interview score and feedback recorded.
- [ ] Verify full test suite, the additional rollback/validation experiments and repository commit/push status.
- [ ] Next study session: persistence context and entity lifecycle (Day 34).

### Resume prompt

> Continue Day 34 — Persistence Context and Entity Lifecycle using the same Payment application. Day 33 Parts A and B theory and oral interviews have been covered. Part A score 7.2/10; Part B score 7/10. Review managed, transient, detached and removed state, dirty checking, persist versus merge, flush and first-level cache. Confirm outstanding practical checks before claiming they are complete. Continue with one interview question at a time and use PREP.
