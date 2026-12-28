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

    public Payment(BigDecimal amount, PaymentMethod method){
        this.amount = amount;
        this.method = method;
    }
}