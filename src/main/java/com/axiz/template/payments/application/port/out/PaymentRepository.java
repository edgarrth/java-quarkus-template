package com.axiz.template.payments.application.port.out;

import com.axiz.template.payments.domain.model.Payment;
import io.smallrye.mutiny.Uni;

import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository {
    Uni<Payment> save(Payment payment);
    Uni<Optional<Payment>> findById(UUID paymentId);
}