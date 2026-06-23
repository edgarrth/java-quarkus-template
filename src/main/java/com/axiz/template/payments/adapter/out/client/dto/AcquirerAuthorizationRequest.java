package com.axiz.template.payments.adapter.out.client.dto;

import java.math.BigDecimal;

public record AcquirerAuthorizationRequest(BigDecimal amount, String currency) {}
