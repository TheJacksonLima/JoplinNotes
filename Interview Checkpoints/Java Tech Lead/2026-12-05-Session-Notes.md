# Java Tech Lead — Interview checkpoint

**December 5, 2026 | Java 21 / Spring Boot | English interview practice**

These are consolidated study notes, not a verbatim transcript. Dragon Ball Z scenarios are hypothetical software analogies, not claims about the anime's plot. The code is illustrative and was not executed in this session.

## 1. SOLID — questions, answers and memory hooks

### S — Single Responsibility Principle (SRP)
**Question:** What is SRP? Does a class need to have only one method?

**Interview answer:** A class should have one reason to change, generally representing one cohesive responsibility to a stakeholder or actor. It can have multiple methods. A payment processor should focus on processing payments, while notifications and reporting belong to separate responsibilities.

**Your answer:** Correctly identified that one responsibility does not mean one method. Separating credit, debit and PIX implementations was a reasonable example, but supporting multiple payment types is not inherently a violation: an orchestration service can coordinate all of them without owning unrelated responsibilities.

**Dragon Ball memory hook (new mnemonic):** Bulma maintains the spaceship; a fighter handles combat. Do not make a spaceship maintenance component responsible for fighting and reporting battle results. One job, one reason to change.

**Session score:** 4.5/5.

### O — Open-Closed Principle (OCP)
**Question:** How do you add a payment type without rewriting existing processing logic?

**Interview answer:** Software entities should be open for extension and closed for modification. Introduce a new implementation of a stable `PaymentProcessor` contract and register it without changing the existing service's selection logic. The principle targets anticipated changes, not an absolute ban on editing code.

**Follow-up:** What happens when a factory uses a switch on payment type?

**Answer:** Adding a payment rail requires editing the switch. A registry populated from injected processors avoids that change. A switch can still be a reasonable choice for a small, stable set; avoid speculative abstraction. If using an enum, adding a new value still requires changing the enum.

**Dragon Ball memory hook (new mnemonic):** Recruit a new fighter without rewriting the rules of the tournament.

**Session score:** 5/5 on the factory-switch follow-up. Remember the direction: OPEN for extension, CLOSED for modification (you briefly reversed it during recall).

### L — Liskov Substitution Principle (LSP)
**Question:** What is LSP? Give a practical Java violation.

**Interview answer:** A subtype must be substitutable for its parent type without violating the parent's behavioral contract. It must preserve promised behavior, not merely have the same method signatures. It should not strengthen preconditions, weaken postconditions or violate invariants of the abstraction.

**Payment example:** `DigitalPayment` promises electronic processing. CreditCardPayment, DebitCardPayment and PixPayment support that behavior. CashPayment cannot satisfy this specific promise; making it implement the contract and always throw `UnsupportedOperationException` for electronic processing violates LSP. A valid decline due to insufficient funds does not necessarily violate the contract, if that outcome is allowed.

**Dragon Ball Z:** A `Saiyan` abstraction promises `transformToSuperSaiyan()`. Goku and Vegeta fulfill this promise, but hypothetical Raditz cannot. The abstraction is too broad; define a separate capability for warriors able to transform.

**Memory hook:** Replace the warrior without breaking the mission.

**Session score:** 4.5/5.

### I — Interface Segregation Principle (ISP)
**Question:** Why prefer focused interfaces over a large generic interface?

**Interview answer:** Clients should not be forced to depend on methods they do not use. Separate contracts according to client needs and capabilities. Do not split every interface into tiny pieces without a reason.

**Payment example:** A giant interface with `process`, `validateCard`, `generatePixQrCode` and `acceptCash` forces unrelated clients and implementations to depend on irrelevant operations. Separate the general processing contract from card, PIX and cash capabilities.

**Dragon Ball Z:** A `Fighter` contract requires `fight`, `fly`, `transformToSuperSaiyan`, `regenerate`. Goku cannot regenerate like Piccolo, Piccolo cannot transform into a Super Saiyan, and Mr. Satan cannot fly. Split Fighter, Flyable, SuperSaiyanTransformable and Regenerable capabilities. Each character takes only the relevant contracts.

**Memory hook:** Give each warrior only the abilities they need.

**LSP vs ISP:** LSP means do not break a promised contract; ISP means do not force unnecessary dependencies on clients. A bad abstraction can violate both.

**Session score:** 4.5/5. Use the precise client-dependency definition rather than just saying each class has its own responsibility (which resembles SRP).

### D — Dependency Inversion Principle (DIP)
**Question:** What is DIP, and how does it differ from DI and IoC?

**Interview answer:** High-level policy and low-level details should both depend on abstractions. Abstractions should not depend on details; details should depend on abstractions. In a payment application, the service depends on a PaymentRepository or PaymentProcessor contract, not a specific Oracle or credit-card implementation. DI is a mechanism for supplying the dependency from outside, while IoC is the broader concept of handing control of creation and wiring to the container.

**Your database example:** PaymentService depends on PaymentRepository. OraclePaymentRepository, PostgreSQLPaymentRepository and MongoPaymentRepository are hypothetical adapters. The service need not know the persistence technology, provided each implementation preserves the contract. Swapping a driver alone does not establish DIP or guarantee portability: SQL, transaction semantics, mappings and configuration may differ.

**Dragon Ball Z:** Bulma's spaceship requires energy. Instead of depending directly on Goku, it depends on `EnergyProvider`. Goku, Vegeta or Gohan can implement it. Connecting Vegeta from outside is DI. Spring managing creation and wiring is IoC.

**Memory hook:** Depend on the power, not the warrior.

**Session score:** 4/5 on the database example; 4.5/5 on the earlier abstraction example. Retest: DIP is depending on abstractions, NOT depending on another concrete implementation.

## 2. Strategy and Factory

**Question:** What is Strategy? When would you use it?

Strategy is a behavioral pattern that encapsulates interchangeable algorithms or behaviors behind a common contract. Credit card, debit card and PIX processors implement `PaymentProcessor`. The service can delegate to the appropriate strategy at runtime. Polymorphism is the mechanism; selecting interchangeable behavior is the intent. Score: 4.5/5.

**Question:** What is Factory?

Factory encapsulates object creation or selection. A simple factory may accept a payment type and return a suitable processor. A Spring registry may return an existing managed bean rather than create a fresh instance. The registry example is not necessarily the GoF Factory Method pattern (which delegates creation to subclasses); Abstract Factory creates related families of objects.

**Memory hook:** Factory selects the warrior; Strategy determines how the warrior fights; Spring assembles the team.

**Question:** Which SOLID principle is challenged by the factory switch?

Open-Closed, when the anticipated extension requires changes to the existing switch. Register strategies automatically instead. Score: 5/5.

## 3. Spring dependency injection — practical interview Q&A

**Question:** Three PaymentProcessor beans exist. What happens when Spring injects a single PaymentProcessor?

If multiple eligible candidates remain and Spring cannot resolve one, it raises `NoUniqueBeanDefinitionException` (often wrapped by an injection/bean-creation exception at startup). `@Primary` gives a preferred candidate for single-valued injection. `@Qualifier` narrows eligible candidates. Spring can also use injection-point name matching under appropriate conditions. Score: 4.5/5; remember the exception name.

**Question:** What if the constructor takes `List<PaymentProcessor>`?

Spring injects all eligible matching beans. No `@Primary` or `@Qualifier` is necessary merely to resolve ambiguity because a collection is requested. Qualifiers can intentionally filter the collection. `@Primary` does not exclude other beans from collection injection. Spring can also inject a `Map<String, PaymentProcessor>` keyed by bean name, not by payment enum automatically.

**Question:** Does this require PECS?

No. `List<PaymentProcessor>` is sufficient; its elements can be implementations of PaymentProcessor. Spring is resolving beans; PECS concerns Java wildcard variance.

- `List<CreditCardProcessor>` is NOT a subtype of `List<PaymentProcessor>` (invariance).
- `List<? extends PaymentProcessor>`: read values as PaymentProcessor; cannot safely add a non-null processor because the exact element subtype is unknown.
- `List<? super PaymentProcessor>`: add PaymentProcessor or its subtypes; values read from it are only guaranteed to be Object.
- PECS = Producer Extends, Consumer Super. Use it to design flexible generic APIs; not as a general rule that every list must use wildcards.

## 4. Worked code — Strategy + registry factory + Spring DI

Each public type belongs in its own Java file; place them in a package scanned by Spring Boot. Simulated payments only. This is a reference solution, not evidence that the candidate completed the coding exercise.

```java
public enum PaymentType { CREDIT_CARD, DEBIT_CARD, PIX }
```

```java
import java.math.BigDecimal;
public interface PaymentProcessor {
    PaymentType getType();
    void process(BigDecimal amount);
}
```

```java
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class CreditCardProcessor implements PaymentProcessor {
    public PaymentType getType() { return PaymentType.CREDIT_CARD; }
    public void process(BigDecimal amount) {
        System.out.println("Credit card: " + amount);
    }
}
```

```java
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class DebitCardProcessor implements PaymentProcessor {
    public PaymentType getType() { return PaymentType.DEBIT_CARD; }
    public void process(BigDecimal amount) {
        System.out.println("Debit card: " + amount);
    }
}
```

```java
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class PixProcessor implements PaymentProcessor {
    public PaymentType getType() { return PaymentType.PIX; }
    public void process(BigDecimal amount) {
        System.out.println("PIX: " + amount);
    }
}
```

```java
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class PaymentProcessorFactory {
    private final Map<PaymentType, PaymentProcessor> processors;

    public PaymentProcessorFactory(List<PaymentProcessor> processorList) {
        Map<PaymentType, PaymentProcessor> registry = new HashMap<>();
        for (PaymentProcessor processor : processorList) {
            PaymentProcessor previous = registry.putIfAbsent(
                processor.getType(), processor);
            if (previous != null) {
                throw new IllegalStateException(
                    "Duplicate processor: " + processor.getType());
            }
        }
        this.processors = Map.copyOf(registry);
    }

    public PaymentProcessor getProcessor(PaymentType type) {
        PaymentProcessor processor = processors.get(type);
        if (processor == null) {
            throw new IllegalArgumentException("Unsupported payment type: " + type);
        }
        return processor;
    }
}
```

Alternative constructor (requires imports `java.util.function.Function` and `java.util.stream.Collectors`):

```java
public PaymentProcessorFactory(List<PaymentProcessor> processorList) {
    this.processors = processorList.stream().collect(
        Collectors.toUnmodifiableMap(PaymentProcessor::getType, Function.identity()));
}
```

Both versions reject duplicate keys rather than silently overwrite a strategy. The registry is immutable after construction; this does not automatically make its processor objects thread-safe.

```java
import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {
    private final PaymentProcessorFactory factory;
    public PaymentService(PaymentProcessorFactory factory) {
        this.factory = factory;
    }
    public void processPayment(PaymentType type, BigDecimal amount) {
        factory.getProcessor(type).process(amount);
    }
}
```

```java
import java.math.BigDecimal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
public class PaymentController {
    private final PaymentService paymentService;
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }
    @PostMapping
    public String process(@RequestParam PaymentType type,
                          @RequestParam BigDecimal amount) {
        paymentService.processPayment(type, amount);
        return "Payment processed";
    }
}
```

Example request: `curl -X POST 'http://localhost:8080/payments?type=PIX&amount=100.00'`.
Expected simulated console output: `PIX: 100.00`.

To extend: add CRYPTO to the enum and create a CryptoProcessor bean. Factory, service, controller and other strategies remain unchanged. A string identifier or another extensible key can avoid modifying the enum, at the cost of losing the enum's closed-set guarantees. Production work would need amount/currency validation, error mapping, authorization, durable state, idempotency, observability and actual provider integration; this is not that implementation.

## 5. Earlier Java Core/JVM review — recap, not a verbatim Q&A

The earlier checkpoint reports review of OOP, collections, HashMap, generics and JVM. Exact individual answers/scores are not fully available. Use these prompts for retesting:

| Prompt | Key answer |
|---|---|
| HashMap constant hashCode? | Correct if equality/hash contract holds, but collisions degrade performance; tree bins may help under implementation-specific thresholds. |
| equals/hashCode? | Equal objects must have equal hash codes; unequal objects can collide. Avoid mutating fields involved in key equality/hash while stored. |
| Static overriding? | Static methods are hidden; selected by compile-time reference type, unlike overridden instance methods. |
| Why generics? | Compile-time type safety and reusable abstractions; generic type information is largely erased at runtime. |
| JVM stack vs heap vs metaspace? | Per-thread frames/local variables vs shared object memory vs class metadata (HotSpot). Avoid claiming objects always physically allocate on heap regardless of optimization. |
| Memory leak despite GC? | Unneeded objects remain reachable, e.g. unbounded caches or ThreadLocal misuse. Monitor, dump, analyze retaining paths, fix, validate. |
| Xms / Xmx / Xss? | Initial heap / maximum heap / per-thread stack size. |

## 6. Review priorities and resume point

- [ ] Recite SOLID in order, with exact definitions, without notes. Especially DIP, ISP, and the direction of OCP.
- [ ] Explain Factory vs Strategy vs Factory Method; rebuild the registry from memory with duplicate-key detection.
- [ ] Recall `NoUniqueBeanDefinitionException`; explain single-bean vs list injection, Primary vs Qualifier.
- [ ] Retest PECS and invariance with compile-time examples.
- [ ] Java Core coding: implement and test payment domain, HashMap key/collision behavior and dispatch examples; completion not confirmed.
- [ ] Next oral question: What is the difference between GoF Singleton and Spring singleton scope? Is a singleton bean automatically thread-safe?
- [ ] Concurrency: JMM, happens-before, visibility vs atomicity, volatile vs synchronized, AtomicInteger, ReentrantLock, deadlock, ConcurrentHashMap, ExecutorService, CompletableFuture and virtual threads.
- [ ] Other patterns: Builder, Adapter, Facade, Proxy, Decorator, Observer, Template Method; Spring AOP, BeanFactory, JdbcTemplate.
- [ ] Candidate implements concurrent payment lab and tests; no completion credit for seeing the reference code.
- [ ] Continue remaining weekend sessions per roadmap.

**Assessment:** SOLID and Strategy/Factory oral practice completed, with scores generally 4–5/5; not a final overall readiness score. Spring collection-injection implementation was shown rather than independently demonstrated. Concurrency and hands-on evaluation remain pending. No exact elapsed time inferred from transcript timestamps.