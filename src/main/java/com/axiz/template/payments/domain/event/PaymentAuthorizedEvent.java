package com.axiz.template.payments.domain.event;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PaymentAuthorizedEvent(
        UUID paymentId,
        UUID merchantId,
        BigDecimal amount,
        String currency,
        String authorizationCode,
        OffsetDateTime occurredAt
) {}
