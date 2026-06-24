package com.axiz.template.payments.application.port.out;

import com.axiz.template.payments.domain.model.Money;

public interface AcquirerGateway {

    AcquirerAuthorization authorize(Money money);

    record AcquirerAuthorization(
            boolean approved,
            String authorizationCode,
            String reason
    ) {
    }
}
