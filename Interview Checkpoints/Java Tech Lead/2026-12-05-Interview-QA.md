# Java Tech Lead — Saturday interview questions and corrected answers

**December 5, 2026 | EY / Raymond James preparation | Java 21 / Spring Boot**

This consolidates the reviewed material from the morning checkpoint, V5 roadmap and evening oral interview. Questions are normalized or grouped for study, not verbatim transcripts; exact morning wording is not available for all topics. Scores are coaching estimates where recorded. Additional clarifications in model answers are study guidance, not claims that the candidate answered them independently. See [morning notes](2026-12-05-Session-Notes.md) for earlier detailed SOLID scores and registry code and [design patterns](2026-12-05-Design-Patterns-Payment-Examples.md) for examples.

## 1. What is abstraction, encapsulation and polymorphism?

**Correct answer:** Abstraction exposes essential contracts; encapsulation protects internal state and invariants; polymorphism lets clients use a common type while runtime dispatch selects the implementation.

## 2. Interface versus abstract class? Composition versus inheritance?

**Correct answer:** Interfaces define capabilities/contracts and may have default methods. Abstract classes can hold instance state, constructors and shared implementation. Prefer composition for interchangeable collaborators; use inheritance where a genuine substitutable relationship exists. For conflicting interface defaults, override explicitly; a concrete superclass method takes precedence.

## 3. Overloading, overriding and static method hiding?

**Correct answer:** Overloading selects a signature at compile time; overriding dispatches instance methods according to runtime type. Static methods are hidden, selected by compile-time type, not overridden. Final methods cannot be overridden.

## 4. What is the equals/hashCode contract? What happens when a key changes?

**Correct answer:** Equal objects must have equal hash codes; unequal objects may collide. Mutating key fields used by equality/hash can make a stored entry unreachable through normal lookup. Prefer immutable keys.

## 5. What happens if hashCode always returns 1? How does HashMap handle collisions?

**Correct answer:** Correctness can survive if equals is correct, but collision cost rises. Java 21 HashMap uses bucket lists and may treeify heavily populated bins (threshold 8, minimum table capacity 64; otherwise resizing is preferred). Tree bins do not guarantee logarithmic lookup for every key distribution. Full resizing walkthrough remains pending.

## 6. Why is List<Integer> not a subtype of List<Number>? Explain PECS and type erasure.

**Correct answer:** Generics are invariant to prevent unsafe insertion. Producer Extends, Consumer Super: read from ? extends T, write T into ? super T. Most generic type information is erased; new T() is not directly possible because the runtime concrete type is not known.

## 7. Explain JVM stack, heap, Metaspace and memory leaks.

**Correct answer:** Stack holds per-thread frames; heap is shared object storage; Metaspace holds class metadata in HotSpot. GC reclaims unreachable objects, not all unused objects; caches or references can retain unwanted objects. Heap dumps reveal retained objects; thread dumps reveal thread stacks and blocking. Class loading and GC tuning remain pending.

## 8. Checked vs unchecked exceptions?

**Correct answer:** Checked exceptions must be caught or declared; unchecked exceptions (RuntimeException and Error subclasses) do not have this compile-time requirement. Both arise at runtime. Try-with-resources remains pending.

## 9. What are the SOLID principles?

**Correct answer:** SRP: one cohesive reason to change. OCP: open for extension, closed for modification. LSP: subtypes preserve the contract. ISP: clients should not depend on methods they do not use. DIP: high- and low-level modules depend on abstractions.

## 10. DIP vs DI vs IoC?

**Correct answer:** DIP is a design principle; DI supplies dependencies externally, for example through a constructor; IoC delegates control of creation and wiring, for example to Spring.

## 11. Strategy vs Factory? Does a switch violate OCP?

**Correct answer:** Strategy chooses interchangeable behavior; a factory encapsulates creation/selection. A factory switch may require modification for each anticipated extension; an injected registry avoids that change in selection logic. A small stable switch may be simpler. Simple factory is not necessarily GoF Factory Method.

## 12. How does Spring resolve multiple PaymentProcessor beans?

**Correct answer:** For single injection, use @Primary or @Qualifier when ambiguous; unresolved ambiguity raises NoUniqueBeanDefinitionException, often wrapped. List<PaymentProcessor> injects eligible beans; Map<String, PaymentProcessor> keys are bean names. A registry can index by getType() and reject duplicates, then expose an immutable map. PECS is not required for this list.

## 13. How does @Transactional work? What about self-invocation?

**Correct answer:** By default Spring uses a proxy around eligible method calls. It joins or creates transactions as configured and commits or rolls back. Calls from a method directly to another method on the same target bypass default proxy interception; move the boundary to a separate injected bean or use appropriate alternatives.

## 14. Which exceptions trigger rollback?

**Correct answer:** By default RuntimeException and Error trigger rollback; checked exceptions do not unless configured, e.g. rollbackFor. Catching an exception may prevent it reaching the interceptor; an already rollback-only transaction can still fail at commit.

## 15. REQUIRED vs REQUIRES_NEW vs NESTED? What is UnexpectedRollbackException?

**Correct answer:** REQUIRED joins the current transaction or creates one. REQUIRES_NEW suspends the current one and starts an independent transaction. NESTED typically uses a savepoint within the existing transaction when supported. An inner REQUIRED participant marking a shared transaction rollback-only can cause UnexpectedRollbackException when the outer scope attempts commit. NESTED support depends on transaction manager and savepoints; JPA entity changes are not generally nested. Independent propagation tests remain pending.

## 16. Classic Singleton versus Spring singleton: automatically thread-safe?

**Correct answer:** Classic Singleton controls construction via a private constructor and static instance accessor, usually scoped to a classloader. Spring manages one instance per bean definition per container. Neither guarantees safe business methods. Prefer stateless services or protect shared mutable state. Eager static initialization is safe; naive lazy initialization is not. (4/5)

## 17. What is Builder?

**Correct answer:** A creational pattern for step-by-step construction, useful for complex objects and optional fields, avoiding telescoping constructors and supporting immutable objects. Not merely cosmetic. (2.5/5; retest)

## 18. What is Adapter?

**Correct answer:** A structural pattern translating an incompatible interface into the expected contract, e.g. LegacyPaymentAdapter delegates PaymentProcessor calls to a legacy payment API. (Needed explanation)

## 19. What is Facade?

**Correct answer:** A simplified entry point coordinating a complex subsystem, e.g. PaymentFacade coordinates fraud, balance and processing. Adapter translates; Facade simplifies. (Needed explanation)

## 20. What is Proxy and how does Spring use it?

**Correct answer:** A substitute/intermediary controlling access to an object, e.g. Spring transaction interception around a service call. Not simply a network gateway. (3/5)

## 21. What is Decorator? How does it differ from Proxy?

**Correct answer:** Wraps an object through a common contract to add behavior by composition; decorators can be stacked. BufferedInputStream wraps another input stream; logging and metrics can wrap a PaymentProcessor. Proxy primarily controls access; Decorator primarily enhances behavior. (5/5)

## 22. What is Observer? How does Spring implement it?

**Correct answer:** One-to-many event notification with loose coupling. PaymentService publishes PaymentCompletedEvent; audit and notification listeners react via ApplicationEventPublisher and @EventListener. Spring application events are synchronous by default and not durable. (4.5/5)

## 23. What is Template Method?

**Correct answer:** Superclass defines algorithm skeleton; subclasses customize selected steps. A final process method can enforce validate, execute, notify sequence. A DAO qualifies only if it actually defines such a workflow. Strategy uses composition; Template Method uses inheritance. (4.5/5)

## 24. What is the Java Memory Model and happens-before?

**Correct answer:** JMM defines rules for visibility, ordering and shared-memory interactions. Happens-before ensures effects of earlier actions are visible to later actions in the relationship, e.g. a write to a volatile variable and subsequent read of that variable, or monitor unlock and subsequent lock of the same monitor. (Needed explanation)

## 25. Race condition vs deadlock?

**Correct answer:** Race condition: correctness depends on timing/interleaving. Deadlock: threads wait indefinitely in a cycle of resource dependencies. Prevent lock cycles with consistent acquisition order; diagnose using thread dumps. (4/5)

## 26. synchronized vs volatile?

**Correct answer:** synchronized provides mutual exclusion and visibility for threads using the same monitor. volatile provides visibility and ordering but no mutual exclusion for compound operations. count++ is read-modify-write and is not made atomic by volatile. Use a running flag vs a protected counter. (4/5)

## 27. AtomicInteger vs ReentrantLock?

**Correct answer:** AtomicInteger supports atomic updates such as incrementAndGet without explicit locking. ReentrantLock provides explicit locking, timed tryLock and interruptible acquisition; unlock in finally after successful acquisition. synchronized handles release automatically. (2/5; retest)

## 28. HashMap vs ConcurrentHashMap?

**Correct answer:** HashMap is unsafe for unsynchronized concurrent modification. ConcurrentHashMap supports concurrent access and atomic per-key operations such as computeIfAbsent and merge; compound workflows still need coordination. Use merge for counters by payment type. It disallows null keys and values. (4/5)

## 29. Thread vs Runnable vs Callable?

**Correct answer:** Thread represents execution and start launches it separately. Runnable.run returns void and cannot declare checked exceptions. Callable.call returns a value and may throw checked exceptions. Both can throw unchecked exceptions. Prefer executor-managed tasks over manual platform threads. (Needed refresher)

## 30. ExecutorService and Future?

**Correct answer:** ExecutorService separates task submission from scheduling/execution. A fixed pool can process 100 submitted tasks using 10 workers; submit returns a Future; get waits if needed, cancellation is a request, and shutdown stops new submissions while existing tasks finish. Fixed thread pools created by Executors use an unbounded queue; configure bounds in production. (3.5/5)

## 31. CompletableFuture vs Future?

**Correct answer:** Future represents a pending result. CompletableFuture additionally implements CompletionStage and enables composition, combination and error handling without blocking between steps. thenApply transforms a result; thenCompose flattens a dependent asynchronous stage; thenAccept consumes a result. Use explicit executors when isolation matters; join/get can still block. (Needed explanation)

## 32. How do you size a CPU-bound versus I/O-bound thread pool?

**Correct answer:** Start near available cores for CPU-bound tasks. I/O-bound tasks may benefit from more workers. A heuristic is cores × target CPU utilization × (1 + wait time / compute time); at full target utilization, 8 cores, 90 ms wait, 10 ms compute gives 80. Validate under load; respect downstream limits and latency. (Needed explanation)

## 33. What happens when tasks arrive faster than workers can process them?

**Correct answer:** Queues grow, increasing latency and memory use. Bound queues, use rejection policies, admission control/rate limits and backpressure. CallerRunsPolicy can slow the submitting thread by running the task there when saturated (unless executor is shut down). Avoid unbounded queues and silent loss of payment tasks. (Needed explanation)

## 34. Virtual threads vs platform threads?

**Correct answer:** Java 21 virtual threads are lightweight JVM-scheduled threads multiplexed over platform threads; supported blocking I/O can release the carrier. Useful for high-concurrency I/O, not faster CPU work. Do not pool virtual threads merely to limit concurrency; bound scarce downstream resources separately. (4/5)

## Stop point and next steps

- Session 1: oral review partial; collections comparison, full resizing walkthrough, class loading/GC tuning, access modifiers, try-with-resources, domain implementation, JUnit and exit evaluation remain pending.
- Session 2: all ten patterns and the main concurrency topics orally reviewed; weak topics above require closed-book retest. Async continuation execution, exception/cancellation/interruption details and independent coding still need validation. Concurrent payment lab remains pending.
- Session 3: communication protocols, APIs and messaging not started. No completion claimed for Saturday coding exercises or Sunday sessions; Spring transaction theory was reviewed ahead of Session 4.
- Resume with the concurrent payment lab (race-condition reproduction and fix, strategy/adapter, executor/future, tests), then Session 3. If resuming with theory only, begin TCP vs UDP and return to coding before marking the sessions complete.

**Priority retest:** JMM/happens-before, AtomicInteger/ReentrantLock, Runnable/Callable, CompletableFuture, pool sizing, backpressure, Builder/Adapter/Facade/Proxy, transaction propagation, PECS. No overall mastery score is inferred.
