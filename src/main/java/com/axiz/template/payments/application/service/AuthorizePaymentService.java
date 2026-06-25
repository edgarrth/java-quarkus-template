package com.axiz.template.payments.application.service;

import com.axiz.template.payments.application.port.in.AuthorizePaymentCommand;
import com.axiz.template.payments.application.port.in.AuthorizePaymentResult;
import com.axiz.template.payments.application.port.in.AuthorizePaymentUseCase;
import com.axiz.template.payments.application.port.out.AcquirerGateway;
import com.axiz.template.payments.application.port.out.PaymentEventPublisher;
import com.axiz.template.payments.application.port.out.PaymentRepository;
import com.axiz.template.payments.domain.model.Money;
import com.axiz.template.payments.domain.model.Payment;
import com.axiz.template.payments.infrastructure.config.PaymentProperties;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Clock;
import java.time.OffsetDateTime;
import com.axiz.template.payments.domain.model.PaymentStatus;

@ApplicationScoped
public class AuthorizePaymentService implements AuthorizePaymentUseCase {
    private final PaymentRepository paymentRepository;
    private final AcquirerGateway acquirerGateway;
    private final PaymentEventPublisher eventPublisher;
    private final PaymentProperties paymentProperties;
    private final Clock clock;

    @Inject
    public AuthorizePaymentService(
            PaymentRepository paymentRepository,
            AcquirerGateway acquirerGateway,
            PaymentEventPublisher eventPublisher,
            PaymentProperties paymentProperties,
            Clock clock
    ) {
        this.paymentRepository = paymentRepository;
        this.acquirerGateway = acquirerGateway;
        this.eventPublisher = eventPublisher;
        this.paymentProperties = paymentProperties;
        this.clock = clock;
    }

    @Override
    public Uni<AuthorizePaymentResult> authorize(AuthorizePaymentCommand command) {
        if (command.amount().compareTo(paymentProperties.maxAmount()) > 0) {
            return Uni.createFrom().failure(
                    new IllegalArgumentException("Payment amount exceeds max allowed amount")
            );
        }
        var payment = Payment.receive(
                command.merchantId(),
                command.paymentMethodId(),
                new Money(command.amount(), command.currency())
        );

        return acquirerGateway.authorize(payment.money())
                .flatMap(acquirerResponse -> {
                    if (acquirerResponse.approved()) {
                        payment.authorize(acquirerResponse.authorizationCode(), OffsetDateTime.now(clock));
                    } else {
                        payment.decline(acquirerResponse.reason(), OffsetDateTime.now(clock));
                    }

                    return paymentRepository.save(payment);
                })
                .flatMap(saved -> {
                    if (saved.status() == PaymentStatus.AUTHORIZED) {
                        return eventPublisher.publish(saved).replaceWith(saved);
                    }

                    return Uni.createFrom().item(saved);
                })
                .map(saved -> new AuthorizePaymentResult(
                        saved.id(),
                        saved.status(),
                        saved.money().amount(),
                        saved.money().currency(),
                        saved.authorizationCode(),
                        saved.reason()
                ));
    }
}
