package com.axiz.template.payments.application.port.out;

import com.axiz.template.payments.domain.event.PaymentAuthorizedEvent;

public interface PaymentEventPublisher {
    void publish(PaymentAuthorizedEvent event);
}
