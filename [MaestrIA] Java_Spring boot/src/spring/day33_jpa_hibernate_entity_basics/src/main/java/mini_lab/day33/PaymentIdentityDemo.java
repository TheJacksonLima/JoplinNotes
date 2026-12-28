package mini_lab.day33;

import org.jfl.domain.Payment;
import org.jfl.domain.PaymentMethod;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class PaymentIdentityDemo {

    public static void main(String[] args) {

        Payment p1 = new Payment(1L, new BigDecimal("100.00"), PaymentMethod.PIX);
        Payment p2 = new Payment(1L, new BigDecimal("100.00"), PaymentMethod.PIX);

        Payment p3 = p1;

        Payment p4 = new Payment(2L, new BigDecimal("100.00"), PaymentMethod.PIX);
        Payment p5 = new Payment(new BigDecimal("100.00"), PaymentMethod.PIX );

        System.out.println("\n1. Object identity");
        System.out.println(p1 == p2);
        System.out.println(p1 == p3);

        System.out.println("\n2. Object equality");
        System.out.println(p1.equals(p2));
        System.out.println(p1.equals(p4));

        System.out.println("\n3. Persistent identity");
        System.out.println(samePersistentIdentity(p1, p2));
        System.out.println(samePersistentIdentity(p1, p4));

        System.out.println("\n4. Modify object state");
        p2.setAmount(new BigDecimal("500.00"));
        System.out.println(p1.equals(p2));
        System.out.println(samePersistentIdentity(p1, p2));

        System.out.println("\n5. Shared reference");
        p3.setAmount(new BigDecimal("999.00"));
        System.out.println(p1.getAmount());
        System.out.println("\n6. New payment");
        System.out.println(p5.getId());

        System.out.println("\n7. Identity hash codes");
        System.out.println(System.identityHashCode(p1));
        System.out.println(System.identityHashCode(p2));
        System.out.println(System.identityHashCode(p3));

        System.out.println("\n============= Experiment 2 — Mutable HashSet elements =================");
        Payment p6 = new Payment(1L, new BigDecimal("100.00"), PaymentMethod.PIX);

        Set<Payment> payments = new HashSet<>();
        payments.add(p6);
        System.out.println(payments.contains(p6));
        p6.setAmount(new BigDecimal("900.00"));
        System.out.println(payments.contains(p6));

        System.out.println("\n============= Experiment 3 — Change the BigDecimal scale =================");
        Payment p7 = new Payment(1L, new BigDecimal("100.0"), PaymentMethod.PIX);
        System.out.println(p6.equals(p7));
        System.out.println(p6.getAmount().compareTo(p7.getAmount()));

    }

    private static boolean samePersistentIdentity(
            Payment first,
            Payment second) {

        return first.getId() != null
                && Objects.equals(
                first.getId(),
                second.getId()
        );
    }
}