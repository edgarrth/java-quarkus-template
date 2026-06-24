package com.axiz.template.payments.application.service;

import com.axiz.template.payments.application.port.in.AuthorizePaymentCommand;
import com.axiz.template.payments.application.port.in.AuthorizePaymentResult;
import com.axiz.template.payments.application.port.in.AuthorizePaymentUseCase;
import com.axiz.template.payments.application.port.out.AcquirerGateway;
import com.axiz.template.payments.application.port.out.PaymentEventPublisher;
import com.axiz.template.payments.application.port.out.PaymentRepository;
import com.axiz.template.payments.domain.event.PaymentAuthorizedEvent;
import com.axiz.template.payments.domain.model.Money;
import com.axiz.template.payments.domain.model.Payment;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;

@ApplicationScoped
public class AuthorizePaymentService implements AuthorizePaymentUseCase {
    private final PaymentRepository paymentRepository;
    private final AcquirerGateway acquirerGateway;
    private final PaymentEventPublisher eventPublisher;
    private final Clock clock;

    @Inject
    public AuthorizePaymentService(PaymentRepository paymentRepository, AcquirerGateway acquirerGateway, PaymentEventPublisher eventPublisher, Clock clock) {
        this.paymentRepository = paymentRepository;
        this.acquirerGateway = acquirerGateway;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional
    public AuthorizePaymentResult authorize(AuthorizePaymentCommand command) {
        var money = new Money(command.amount(), command.currency());
        var payment = Payment.receive(command.merchantId(), command.paymentMethodId(), money);

        var acquirerAuthorization = acquirerGateway.authorize(money);
        if (acquirerAuthorization.approved()) {
            payment.authorize(acquirerAuthorization.authorizationCode());
        } else {
            payment.decline(acquirerAuthorization.reason());
        }

        var saved = paymentRepository.save(payment);
        if (saved.status().name().equals("AUTHORIZED")) {
            eventPublisher.publish(new PaymentAuthorizedEvent(saved.id(), saved.merchantId(), saved.money().amount(), saved.money().currency(), saved.authorizationCode(), OffsetDateTime.now(clock)));
        }

        return new AuthorizePaymentResult(saved.id(), saved.status(), saved.money().amount(), saved.money().currency(), saved.authorizationCode(), saved.reason());
    }
}
