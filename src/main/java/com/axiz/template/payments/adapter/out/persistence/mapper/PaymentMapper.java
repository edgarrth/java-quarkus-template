package com.axiz.template.payments.adapter.out.persistence.mapper;

import com.axiz.template.payments.adapter.out.persistence.entity.PaymentEntity;
import com.axiz.template.payments.domain.model.Money;
import com.axiz.template.payments.domain.model.Payment;
import com.axiz.template.payments.domain.model.PaymentStatus;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PaymentMapper {

    public PaymentEntity toEntity(Payment payment) {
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

    public Payment toDomain(PaymentEntity entity) {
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
