package org.jfl.repository;

import org.jfl.domain.Payment;
import org.jfl.domain.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import java.math.BigDecimal;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByAmountGreaterThan(BigDecimal zero);
    List<Payment> findByMethod(PaymentMethod method);
}