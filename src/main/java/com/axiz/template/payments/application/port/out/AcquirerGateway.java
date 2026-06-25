package com.axiz.template.payments.application.port.out;

import com.axiz.template.payments.domain.model.Money;
import io.smallrye.mutiny.Uni;

public interface AcquirerGateway {

    Uni<AcquirerAuthorization> authorize(Money money);

    record AcquirerAuthorization(
            boolean approved,
            String authorizationCode,
            String reason
    ) {
    }
}
