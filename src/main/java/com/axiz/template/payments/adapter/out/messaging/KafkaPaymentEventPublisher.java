package com.axiz.template.payments.adapter.out.messaging;

import com.axiz.template.payments.application.port.out.PaymentEventPublisher;
import com.axiz.template.payments.domain.event.PaymentAuthorizedEvent;
import io.smallrye.reactive.messaging.MutinyEmitter;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.jboss.logging.Logger;

@ApplicationScoped
public class KafkaPaymentEventPublisher implements PaymentEventPublisher {
    private static final Logger LOG = Logger.getLogger(KafkaPaymentEventPublisher.class);
    private final MutinyEmitter<PaymentAuthorizedEvent> emitter;

    @Inject
    public KafkaPaymentEventPublisher(@Channel("payment-events") MutinyEmitter<PaymentAuthorizedEvent> emitter) {
        this.emitter = emitter;
    }

    @Override
    public void publish(PaymentAuthorizedEvent event) {
        emitter.send(event)
                .subscribe().with(
                        ignored -> LOG.debugf("Payment event published: %s", event.paymentId()),
                        failure -> LOG.errorf(failure, "Payment event publication failed: %s", event.paymentId())
                );
    }
}
