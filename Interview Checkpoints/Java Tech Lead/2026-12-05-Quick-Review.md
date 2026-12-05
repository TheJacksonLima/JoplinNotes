# Quick review — Java Tech Lead (December 5)

Use closed-book recall first, then check the answers.

| Concept | Interview memory hook |
|---|---|
| SRP | One reason to change; not one method. Bulma maintains, warrior fights. |
| OCP | Open for extension, closed for modification. Recruit without rewriting tournament rules. |
| LSP | Subtypes preserve behavioral contracts. Replace the warrior without breaking the mission. |
| ISP | Clients should not depend on unused methods. Give each warrior only the abilities needed. |
| DIP | High-level and low-level modules depend on abstractions. Depend on the power, not the warrior. |
| DI | Supply dependencies from outside. |
| IoC | Container takes control of creation and wiring. |
| Strategy | Interchangeable behavior: how the warrior fights. |
| Factory / registry | Obtain/select appropriate object: choose the warrior. |
| Spring ambiguity | NoUniqueBeanDefinitionException if no unique eligible bean can be resolved. |
| @Primary | Preferred single-valued injection candidate. |
| @Qualifier | Narrows eligible candidates. |
| List injection | All eligible processors; no qualifier/primary required to select one. |
| Registry | Map keyed by payment type; reject duplicates; immutable after creation. |
| PECS | Producer Extends (read as T); Consumer Super (write T, read as Object). |
| HashMap | Equal keys require equal hashCode; collisions are allowed. |
| JVM | Stack: frames; heap: objects; metaspace: class metadata. |

## Five-minute oral retest

1. Explain all five SOLID principles using payments, without mixing DIP and DI or ISP and SRP.
2. Why is cash implementing a digital-only payment contract a violation, but an allowed insufficient-funds decline is not necessarily one?
3. Which principle is threatened by an extensible factory's switch? How do you avoid it?
4. What does Spring inject into a List<PaymentProcessor>? How does it differ from a single processor? How do you handle duplicate types?
5. Is List<CreditCardProcessor> a subtype of List<PaymentProcessor>? Explain PECS.
6. Next topic: GoF Singleton vs Spring singleton scope, and whether singleton implies thread safety.

## Practice before marking complete

Rebuild the payment registry without notes, test successful selection, duplicate registrations and unsupported types. Then reproduce and fix a shared-counter race. Review volatile vs synchronized, AtomicInteger, ExecutorService, CompletableFuture, virtual threads and Spring AOP. Coding completion is not yet confirmed.