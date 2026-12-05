# Design Patterns — Payment Platform

**December 5, 2026 | EY / Raymond James Java Tech Lead preparation | Java 21 / Spring Boot**

All ten patterns reviewed in the Saturday oral session. Each section contains the pattern, explanation, DBZ memory aid and Java example. Examples are independent illustrative snippets, not one compilable project; imports, supporting services, Lombok configuration and some domain details are omitted. The snippets were not executed. Payment processing is simulated. These examples use the Payment-object contract from the evening review; the morning registry used a BigDecimal-based contract, so adapt the signature consistently if integrating them.

Shared vocabulary: `PaymentType` has CREDIT_CARD, DEBIT_CARD and PIX; `PaymentProcessor` exposes `void process(Payment payment)`; `Payment` exposes `getAmount()` and `getId()`.

## 1. Singleton — Creational

**Explanation:** One instance within an intended scope. Eager static initialization is thread-safe; business methods are not automatically thread-safe. Spring singleton means one instance per bean definition per container.

**DBZ memory aid:** King Kai: one assigned guardian.

**Java example:**

```java
final class PaymentService {
    private static final PaymentService INSTANCE = new PaymentService();
    private PaymentService() {}
    public static PaymentService getInstance() { return INSTANCE; }
}
```

## 2. Factory — Creational

**Explanation:** Encapsulates creation or selection. A simple factory is not necessarily GoF Factory Method. A registry of Spring-managed processors avoids changing a selection switch for every new rail.

**DBZ memory aid:** King Kai selects a warrior.

**Java example:**

```java
class PaymentFactory {
    PaymentProcessor getProcessor(PaymentType type) {
        return switch (type) {
            case CREDIT_CARD -> new CreditCardProcessor();
            case DEBIT_CARD -> new DebitCardProcessor();
            case PIX -> new PixProcessor();
        };
    }
}
```

## 3. Builder — Creational

**Explanation:** Constructs an object step by step, especially with optional parameters. Improves readability and can support immutable objects; validation still needs to be implemented.

**DBZ memory aid:** Customize a warrior's armor and abilities.

**Java example:**

```java
@lombok.Builder
@lombok.Getter
class Payment {
    private final String id;
    private final BigDecimal amount;
    private final PaymentType type;
    private final String description;
}
// Usage:
Payment payment = Payment.builder()
    .id("PAY-001").amount(new BigDecimal("100.00"))
    .type(PaymentType.PIX).description("Invoice").build();
```

## 4. Adapter — Structural

**Explanation:** Translates an incompatible interface into the expected contract without changing the legacy implementation.

**DBZ memory aid:** A translator between humans and Namekians.

**Java example:**

```java
class LegacyPaymentSystem {
    void executeTransaction(BigDecimal amount) {
        System.out.println("Legacy payment: " + amount);
    }
}
class LegacyPaymentAdapter implements PaymentProcessor {
    private final LegacyPaymentSystem legacy;
    LegacyPaymentAdapter(LegacyPaymentSystem legacy) { this.legacy = legacy; }
    public void process(Payment payment) {
        legacy.executeTransaction(payment.getAmount());
    }
}
```

## 5. Facade — Structural

**Explanation:** Provides a simplified entry point to a complex subsystem; the client need not coordinate every component.

**DBZ memory aid:** Ask Shenron for a wish without knowing the magic.

**Java example:**

```java
@Service
@lombok.RequiredArgsConstructor
class PaymentFacade {
    private final FraudService fraudService;
    private final BalanceService balanceService;
    private final PaymentService paymentService;
    public void process(Payment payment) {
        fraudService.validate(payment);
        balanceService.validate(payment);
        paymentService.process(payment);
    }
}
```

## 6. Proxy — Structural

**Explanation:** Represents another object to control access or intercept calls. Spring transaction proxies manage a transaction around an eligible external method call; self-invocation normally bypasses interception.

**DBZ memory aid:** King Kai acts as an intermediary.

**Java example:**

```java
@Service
class PaymentService {
    @Transactional
    public void process(Payment payment) {
        // Database operations
    }
}
// Client -> Spring proxy -> target -> commit or rollback
```

## 7. Decorator — Structural

**Explanation:** Wraps an object through the same contract to add behavior without changing its implementation. Multiple wrappers can be composed. Unlike Proxy, the primary intent is enhancement rather than access control. Java's BufferedInputStream is a standard example.

**DBZ memory aid:** Kaioken enhances Goku's existing abilities.

**Java example:**

```java
class LoggingPaymentDecorator implements PaymentProcessor {
    private final PaymentProcessor delegate;
    LoggingPaymentDecorator(PaymentProcessor delegate) {
        this.delegate = delegate;
    }
    public void process(Payment payment) {
        System.out.println("Starting payment");
        delegate.process(payment);
        System.out.println("Payment completed");
    }
}
class MetricsPaymentDecorator implements PaymentProcessor {
    private final PaymentProcessor delegate;
    MetricsPaymentDecorator(PaymentProcessor delegate) {
        this.delegate = delegate;
    }
    public void process(Payment payment) {
        long start = System.nanoTime();
        try { delegate.process(payment); }
        finally {
            System.out.println("Elapsed ns: " + (System.nanoTime() - start));
        }
    }
}
// Usage:
PaymentProcessor processor = new MetricsPaymentDecorator(
    new LoggingPaymentDecorator(new PixProcessor()));
processor.process(payment);
```

## 8. Strategy — Behavioral

**Explanation:** Encapsulates interchangeable behavior behind a common contract. The caller selects the appropriate strategy; the factory may select or create it.

**DBZ memory aid:** Goku selects a fighting technique.

**Java example:**

```java
interface PaymentProcessor {
    void process(Payment payment);
}
class PixProcessor implements PaymentProcessor {
    public void process(Payment payment) {
        System.out.println("Processing PIX");
    }
}
class CreditCardProcessor implements PaymentProcessor {
    public void process(Payment payment) {
        System.out.println("Processing credit card");
    }
}
class DebitCardProcessor implements PaymentProcessor {
    public void process(Payment payment) {
        System.out.println("Processing debit card");
    }
}
// Usage:
PaymentProcessor strategy = new PixProcessor();
strategy.process(payment);
```

## 9. Observer — Behavioral

**Explanation:** A publisher notifies multiple interested observers without knowing their concrete implementations. Spring application events are synchronous by default and not durable; use after-commit handling where appropriate, and durable messaging/outbox for reliable external effects.

**DBZ memory aid:** Warriors sense Shenron's energy and react independently.

**Java example:**

```java
record PaymentCompletedEvent(String paymentId) {}
@Service
@lombok.RequiredArgsConstructor
class PaymentService {
    private final ApplicationEventPublisher publisher;
    public void process(Payment payment) {
        // Simulated successful payment
        publisher.publishEvent(new PaymentCompletedEvent(payment.getId()));
    }
}
@Component
class NotificationListener {
    @EventListener
    public void notify(PaymentCompletedEvent event) {
        System.out.println("Sending notification");
    }
}
@Component
class AuditListener {
    @EventListener
    public void audit(PaymentCompletedEvent event) {
        System.out.println("Recording audit");
    }
}
```

## 10. Template Method — Behavioral

**Explanation:** Defines a fixed algorithm skeleton in a superclass and lets subclasses customize selected steps. Unlike Strategy, it relies on inheritance for customization.

**DBZ memory aid:** Warriors follow the same training routine with different techniques.

**Java example:**

```java
abstract class AbstractPaymentProcessor implements PaymentProcessor {
    public final void process(Payment payment) {
        validate(payment);
        execute(payment);
        notifyCustomer(payment);
    }
    protected void validate(Payment payment) {
        if (payment.getAmount().signum() <= 0)
            throw new IllegalArgumentException("Invalid amount");
    }
    protected abstract void execute(Payment payment);
    protected void notifyCustomer(Payment payment) {
        System.out.println("Notifying customer");
    }
}
class PixProcessor extends AbstractPaymentProcessor {
    protected void execute(Payment payment) {
        System.out.println("Executing PIX");
    }
}
```

## Quick recall

| Pattern | Intent |
|---|---|
| Singleton | One instance |
| Factory | Select/create |
| Builder | Construct step by step |
| Adapter | Translate interfaces |
| Facade | Simplify subsystem |
| Proxy | Control access |
| Decorator | Wrap and enhance |
| Strategy | Choose behavior |
| Observer | Notify subscribers |
| Template Method | Fixed sequence, customizable steps |

**Retest:** Builder (2.5/5), Adapter and Facade (needed explanation), Proxy (3/5). Singleton 4/5, Decorator 5/5, Observer 4.5/5, Template Method 4.5/5; Strategy and Factory reviewed earlier. Oral review is not proof of implementation mastery.
