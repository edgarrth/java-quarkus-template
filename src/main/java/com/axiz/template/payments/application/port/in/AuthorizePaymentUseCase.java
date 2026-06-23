package com.axiz.template.payments.application.port.in;

public interface AuthorizePaymentUseCase {
    AuthorizePaymentResult authorize(AuthorizePaymentCommand command);
}
