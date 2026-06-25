package com.axiz.template.payments.application.port.out;

import com.axiz.template.payments.domain.model.Payment;
import io.smallrye.mutiny.Uni;

public interface PaymentEventPublisher {
    Uni<Void> publish(Payment payment);
}
