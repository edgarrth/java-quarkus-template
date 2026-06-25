package com.axiz.template.payments.adapter.out.persistence.repository;

import com.axiz.template.payments.adapter.out.persistence.entity.PaymentEntity;
import com.axiz.template.payments.adapter.out.persistence.mapper.PaymentMapper;
import com.axiz.template.payments.application.port.out.PaymentRepository;
import com.axiz.template.payments.domain.model.Money;
import com.axiz.template.payments.domain.model.Payment;
import com.axiz.template.payments.domain.model.PaymentStatus;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class PanachePaymentRepository implements PaymentRepository {

    private final PaymentEntityRepository repository;
    private final PaymentMapper mapper;

    @Inject
    public PanachePaymentRepository(PaymentEntityRepository repository, PaymentMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public Uni<Payment> save(Payment payment) {
        return Uni.createFrom().item(() -> {
            var entity = mapper.toEntity(payment);
            repository.persist(entity);
            return mapper.toDomain(entity);
        });
    }

    @Override
    public Uni<Optional<Payment>> findById(UUID paymentId) {
        return Uni.createFrom().item(() ->
                repository.findByIdOptional(paymentId).map(mapper::toDomain)
        );
    }

    /*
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
    */

}