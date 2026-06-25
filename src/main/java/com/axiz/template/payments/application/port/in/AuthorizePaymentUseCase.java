package com.axiz.template.payments.application.port.in;

import io.smallrye.mutiny.Uni;

public interface AuthorizePaymentUseCase {
    Uni<AuthorizePaymentResult> authorize(AuthorizePaymentCommand command);
}