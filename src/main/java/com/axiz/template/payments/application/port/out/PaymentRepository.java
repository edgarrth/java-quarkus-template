package com.axiz.template.payments.application.port.out;

import com.axiz.template.payments.domain.model.Payment;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository {
    Payment save(Payment payment);
    Optional<Payment> findById(UUID paymentId);
}
