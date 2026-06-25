package com.axiz.template.payments.adapter.out.persistence.repository;

import com.axiz.template.payments.adapter.out.persistence.entity.PaymentEntity;
import io.quarkus.hibernate.reactive.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.UUID;

@ApplicationScoped
public class PaymentEntityRepository implements PanacheRepositoryBase<PaymentEntity, UUID> {
}
