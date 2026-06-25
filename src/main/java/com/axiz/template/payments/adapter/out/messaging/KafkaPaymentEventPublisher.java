package com.axiz.template.payments.adapter.out.messaging;

import com.axiz.template.payments.application.port.out.PaymentEventPublisher;
import com.axiz.template.payments.domain.event.PaymentAuthorizedEvent;
import com.axiz.template.payments.domain.model.Payment;
import io.smallrye.mutiny.Uni;
import io.smallrye.reactive.messaging.MutinyEmitter;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Channel;

@ApplicationScoped
public class KafkaPaymentEventPublisher implements PaymentEventPublisher {

    private final MutinyEmitter<PaymentAuthorizedEvent> emitter;

    @Inject
    public KafkaPaymentEventPublisher(
            @Channel("payment-events") MutinyEmitter<PaymentAuthorizedEvent> emitter
    ) {
        this.emitter = emitter;
    }

    @Override
    public Uni<Void> publish(Payment payment) {
        var event = new PaymentAuthorizedEvent(
                payment.id(),
                payment.merchantId(),
                payment.money().amount(),
                payment.money().currency(),
                payment.authorizationCode(),
                payment.updatedAt()
        );

        return emitter.send(event);
    }
}
