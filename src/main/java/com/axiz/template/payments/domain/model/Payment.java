package com.axiz.template.payments.domain.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public class Payment {
    private final UUID id;
    private final UUID merchantId;
    private final UUID paymentMethodId;
    private final Money money;
    private PaymentStatus status;
    private String authorizationCode;
    private String reason;
    private final OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    private Payment(UUID id, UUID merchantId, UUID paymentMethodId, Money money, PaymentStatus status,
                    String authorizationCode, String reason, OffsetDateTime createdAt, OffsetDateTime updatedAt) {
        this.id = id;
        this.merchantId = merchantId;
        this.paymentMethodId = paymentMethodId;
        this.money = money;
        this.status = status;
        this.authorizationCode = authorizationCode;
        this.reason = reason;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Payment receive(UUID merchantId, UUID paymentMethodId, Money money) {
        var now = OffsetDateTime.now();
        return new Payment(UUID.randomUUID(), merchantId, paymentMethodId, money, PaymentStatus.RECEIVED, null, null, now, now);
    }

    public static Payment restore(UUID id, UUID merchantId, UUID paymentMethodId, Money money, PaymentStatus status,
                                  String authorizationCode, String reason, OffsetDateTime createdAt, OffsetDateTime updatedAt) {
        return new Payment(id, merchantId, paymentMethodId, money, status, authorizationCode, reason, createdAt, updatedAt);
    }

    public void authorize(String authorizationCode, OffsetDateTime now) {
        this.status = PaymentStatus.AUTHORIZED;
        this.authorizationCode = authorizationCode;
        this.reason = null;
        this.updatedAt = OffsetDateTime.now();
    }

    public void decline(String reason, OffsetDateTime now) {
        this.status = PaymentStatus.DECLINED;
        this.authorizationCode = null;
        this.reason = reason;
        this.updatedAt = OffsetDateTime.now();
    }

    public UUID id() { return id; }
    public UUID merchantId() { return merchantId; }
    public UUID paymentMethodId() { return paymentMethodId; }
    public Money money() { return money; }
    public PaymentStatus status() { return status; }
    public String authorizationCode() { return authorizationCode; }
    public String reason() { return reason; }
    public OffsetDateTime createdAt() { return createdAt; }
    public OffsetDateTime updatedAt() { return updatedAt; }
}
