# SOLID Principles with Dragon Ball Z

A Java interview revision guide using fictional Dragon Ball Z analogies and payment-processing examples. The anime scenarios are memory aids, not literal descriptions of software or canonical events.

## S — Single Responsibility Principle (SRP)

**Definition:** A class should have one reason to change, representing one cohesive responsibility to an actor or stakeholder.

**Dragon Ball Z:** Bulma maintains the spaceship; Goku trains and fights. If Goku were also responsible for maintaining the spaceship and organizing the tournament, unrelated changes would affect the same character's role.

**Memory hook:** One warrior, one mission.

**Java example:** A payment processor should not also send emails and generate financial reports. Separate those responsibilities.

```java
class PaymentService {
    void process(Payment payment) { /* payment logic */ }
}

class NotificationService {
    void sendConfirmation(Payment payment) { /* notification */ }
}

class ReportService {
    void generateReport() { /* reporting */ }
}
```

A class may have many methods. Supporting multiple payment types does not automatically violate SRP if the responsibility is still cohesive.

**Interview question:** Does SRP mean one method per class?
**Answer:** No. It means one reason to change.

## O — Open-Closed Principle (OCP)

**Definition:** Software entities should be **open for extension, closed for modification**.

**Dragon Ball Z:** Imagine Goku unlocking a new transformation without removing or rewriting his previous forms. New capabilities extend what already works.

**Memory hook:** Extend the power, protect the core. Open to evolve, closed to rewrite.

**Java example:** Introduce a new payment strategy without changing existing processors or the service.

```java
interface PaymentProcessor {
    void process();
}

class CreditCardProcessor implements PaymentProcessor {
    public void process() { /* credit card logic */ }
}

class PixProcessor implements PaymentProcessor {
    public void process() { /* PIX logic */ }
}

class CryptoProcessor implements PaymentProcessor {
    public void process() { /* new behavior */ }
}

class PaymentService {
    void process(PaymentProcessor processor) {
        processor.process();
    }
}
```

An extensible registry can select implementations without a growing switch statement. OCP is about protecting stable behavior, not forbidding all edits.

**Interview question:** Why might a factory with a switch violate OCP?
**Answer:** Every new payment type requires changing the selection logic. A registry of strategies can avoid that repeated modification.

## L — Liskov Substitution Principle (LSP)

**Definition:** A subtype must be substitutable for its parent type without violating its behavioral contract.

**Dragon Ball Z:** Suppose a Saiyan abstraction guarantees a Super Saiyan transformation. Goku and Vegeta can satisfy the contract, but Raditz cannot. If Raditz is forced to implement the transformation by throwing an UnsupportedOperationException, the abstraction is wrong.

**Memory hook:** Replace the warrior without breaking the mission.

**Java violation:**

```java
interface DigitalPayment {
    void processElectronically();
}

class CashPayment implements DigitalPayment {
    public void processElectronically() {
        throw new UnsupportedOperationException();
    }
}
```

**Fix:** Model cash separately. Only payment types capable of electronic processing should implement DigitalPayment.

```java
interface Payment {
    void process();
}

interface DigitalPayment extends Payment {
    void processElectronically();
}

interface PhysicalPayment extends Payment {
    void acceptCash();
}
```

A legitimate payment decline is not inherently an LSP violation if the contract permits it. Subtypes should preserve expected behavior, avoid strengthening preconditions or weakening postconditions, and maintain invariants.

**Interview question:** How does cash violate the digital payment contract?
**Answer:** Code expecting a digital payment cannot safely substitute cash because cash cannot fulfill the promised electronic operation.

## I — Interface Segregation Principle (ISP)

**Definition:** Clients should not be forced to depend on methods they do not use.

**Dragon Ball Z:** Imagine a Fighter interface requiring every warrior to fight, fly, transform into a Super Saiyan, and regenerate. Goku cannot regenerate like Piccolo; Piccolo cannot become a Super Saiyan; Mr. Satan cannot fly. Split the contract into abilities.

**Memory hook:** Give each warrior only the abilities they need.

```java
interface Fighter { void fight(); }
interface Flyable { void fly(); }
interface Transformable { void transform(); }
interface Regenerable { void regenerate(); }
```

Goku can implement Fighter, Flyable and Transformable; Piccolo can implement Fighter, Flyable and Regenerable.

**Payment example:** Instead of requiring all payment clients to validate cards, generate PIX QR codes and accept cash, provide separate interfaces such as CardValidator, PixQrGenerator and CashAcceptor.

**Interview question:** How do LSP and ISP differ?
**Answer:** LSP protects substitutability and behavioral contracts. ISP prevents clients from depending on unnecessary operations.

## D — Dependency Inversion Principle (DIP)

**Definition:** High-level modules should not depend on low-level modules. Both should depend on abstractions. Abstractions should not depend on details; details should depend on abstractions.

**Dragon Ball Z:** Bulma builds a spaceship that needs energy. If it depends specifically on Goku, it cannot use Vegeta or Gohan instead. Define an EnergyProvider contract so the spaceship can use any compatible provider.

**Memory hook:** Depend on the power, not the warrior.

```java
interface EnergyProvider {
    void provideEnergy();
}

class Goku implements EnergyProvider {
    public void provideEnergy() { /* supply energy */ }
}

class Spaceship {
    private final EnergyProvider energy;

    Spaceship(EnergyProvider energy) {
        this.energy = energy;
    }

    void launch() {
        energy.provideEnergy();
    }
}
```

**Payment example:** PaymentService depends on a PaymentRepository interface rather than an Oracle-specific repository implementation. Oracle and PostgreSQL adapters can implement that contract. Database-specific SQL and configuration may still need changes, but the business logic need not know them.

### DIP vs DI vs IoC

| Concept | Meaning | Memory question |
|---|---|---|
| DIP | Design principle: depend on abstractions | What do I depend on? |
| DI | Supply dependencies from outside the object | How do I receive them? |
| IoC | Delegate control, such as bean lifecycle management to Spring | Who controls the objects? |

```java
Spaceship ship = new Spaceship(new Goku());
```

This is constructor injection without Spring. It also applies DIP because Spaceship depends on EnergyProvider, not Goku directly. Spring can automate the wiring. Injecting a concrete class is still DI, but may violate DIP at an architectural boundary.

## Quick recall

| Letter | Principle | Dragon Ball Z memory hook |
|---|---|---|
| S | Single Responsibility | One warrior, one mission |
| O | Open-Closed | Extend the power, protect the core |
| L | Liskov Substitution | Replace the warrior without breaking the mission |
| I | Interface Segregation | Give each warrior only the abilities they need |
| D | Dependency Inversion | Depend on the power, not the warrior |

## Bonus — Strategy and Factory

- Strategy is behavioral: interchangeable ways to perform an operation.
- Factory is creational: encapsulates obtaining or creating the appropriate object. A registry of Spring beans can serve as a selector.
- Factory selects the warrior; Strategy determines how the warrior fights.

## Closed-book interview challenge

1. Name all five principles in order.
2. Explain each in one sentence without reading the anime example.
3. Give a payment-processing example of each violation and its fix.
4. Explain why injecting a concrete processor is still DI but may violate DIP.
5. Explain how a registry of payment strategies can support OCP.

These Java snippets are independent illustrative examples, not a single tested application.
