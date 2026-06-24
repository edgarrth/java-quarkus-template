package com.axiz.template.payments.adapter.out.persistence.repository;

import com.axiz.template.payments.adapter.out.persistence.entity.PaymentEntity;
import com.axiz.template.payments.application.port.out.PaymentRepository;
import com.axiz.template.payments.domain.model.Money;
import com.axiz.template.payments.domain.model.Payment;
import com.axiz.template.payments.domain.model.PaymentStatus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class PanachePaymentRepository implements PaymentRepository {

    private final PaymentEntityRepository repository;

    @Inject
    public PanachePaymentRepository(PaymentEntityRepository repository) {
        this.repository = repository;
    }

    @Override
    public Payment save(Payment payment) {
        var entity = toEntity(payment);
        repository.persist(entity);
        return toDomain(entity);
    }

    @Override
    public Optional<Payment> findById(UUID paymentId) {
        return repository.findByIdOptional(paymentId).map(this::toDomain);
    }

    private PaymentEntity toEntity(Payment payment) {
        var entity = new PaymentEntity();
        entity.id = payment.id();
        entity.merchantId = payment.merchantId();
        entity.paymentMethodId = payment.paymentMethodId();
        entity.amount = payment.money().amount();
        entity.currency = payment.money().currency();
        entity.status = payment.status().name();
        entity.authorizationCode = payment.authorizationCode();
        entity.reason = payment.reason();
        entity.createdAt = payment.createdAt();
        entity.updatedAt = payment.updatedAt();
        return entity;
    }

    private Payment toDomain(PaymentEntity entity) {
        return Payment.restore(
                entity.id,
                entity.merchantId,
                entity.paymentMethodId,
                new Money(entity.amount, entity.currency),
                PaymentStatus.valueOf(entity.status),
                entity.authorizationCode,
                entity.reason,
                entity.createdAt,
                entity.updatedAt
        );
    }
}