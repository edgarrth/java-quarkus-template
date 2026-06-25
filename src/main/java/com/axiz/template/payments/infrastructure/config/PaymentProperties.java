package com.axiz.template.payments.infrastructure.config;

import io.smallrye.config.ConfigMapping;

import java.math.BigDecimal;

@ConfigMapping(prefix = "payments")
public interface PaymentProperties {
    BigDecimal maxAmount();
}
