package com.axiz.template.payments.adapter.in.rest.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentAuthorizationResponse(
        UUID paymentId,
        String status,
        BigDecimal amount,
        String currency,
        String authorizationCode,
        String reason
) {}
