package com.axiz.template.payments.application.port.in;

import java.math.BigDecimal;
import java.util.UUID;

public record AuthorizePaymentCommand(UUID merchantId, UUID paymentMethodId, BigDecimal amount, String currency) {}
