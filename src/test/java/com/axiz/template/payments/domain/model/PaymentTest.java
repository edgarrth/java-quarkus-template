package com.axiz.template.payments.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PaymentTest {

    @Test
    void shouldAuthorizePayment() {
        var payment = Payment.receive(
                UUID.randomUUID(),
                UUID.randomUUID(),
                new Money(new BigDecimal("125.50"), "PEN")
        );

        var now = OffsetDateTime.parse("2026-06-25T03:00:00Z");

        payment.authorize("AUTH-123456", now);

        assertEquals(PaymentStatus.AUTHORIZED, payment.status());
        assertEquals("AUTH-123456", payment.authorizationCode());
        assertNull(payment.reason());
        assertEquals(now, payment.updatedAt());
    }

    @Test
    void shouldDeclinePayment() {
        var payment = Payment.receive(
                UUID.randomUUID(),
                UUID.randomUUID(),
                new Money(new BigDecimal("125.50"), "PEN")
        );

        var now = OffsetDateTime.parse("2026-06-25T03:00:00Z");

        payment.decline("INSUFFICIENT_FUNDS", now);

        assertEquals(PaymentStatus.DECLINED, payment.status());
        assertNull(payment.authorizationCode());
        assertEquals("INSUFFICIENT_FUNDS", payment.reason());
        assertEquals(now, payment.updatedAt());
    }
}