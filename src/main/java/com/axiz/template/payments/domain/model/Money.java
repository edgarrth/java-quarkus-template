package com.axiz.template.payments.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

public record Money(BigDecimal amount, String currency) {
    public Money {
        Objects.requireNonNull(amount, "amount is required");
        Objects.requireNonNull(currency, "currency is required");
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be greater than zero");
        }
        if (currency.length() != 3) {
            throw new IllegalArgumentException("currency must be ISO-4217 alpha-3");
        }
        currency = currency.toUpperCase();
    }
}
