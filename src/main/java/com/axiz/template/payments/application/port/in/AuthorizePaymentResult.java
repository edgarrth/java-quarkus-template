package com.axiz.template.payments.application.port.in;

import com.axiz.template.payments.domain.model.PaymentStatus;
import java.math.BigDecimal;
import java.util.UUID;

public record AuthorizePaymentResult(
        UUID paymentId,
        PaymentStatus status,
        BigDecimal amount,
        String currency,
        String authorizationCode,
        String reason
) {}
