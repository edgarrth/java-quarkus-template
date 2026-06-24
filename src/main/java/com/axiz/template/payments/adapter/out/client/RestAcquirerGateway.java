package com.axiz.template.payments.adapter.out.client;

import com.axiz.template.payments.adapter.out.client.dto.AcquirerAuthorizationRequest;
import com.axiz.template.payments.application.port.out.AcquirerGateway;
import com.axiz.template.payments.domain.model.Money;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.time.temporal.ChronoUnit;

@ApplicationScoped
public class RestAcquirerGateway implements AcquirerGateway {
    private final AcquirerRestClient restClient;

    @Inject
    public RestAcquirerGateway(@RestClient AcquirerRestClient restClient) {

        this.restClient = restClient;
    }

    @Override
    @Retry(maxRetries = 2, delay = 150, delayUnit = ChronoUnit.MILLIS)
    @Timeout(value = 2, unit = ChronoUnit.SECONDS)
    @CircuitBreaker(requestVolumeThreshold = 4, failureRatio = 0.5, delay = 5, delayUnit = ChronoUnit.SECONDS)
    public AcquirerAuthorization authorize(Money money) {
        try {
            var response = restClient.authorize(new AcquirerAuthorizationRequest(money.amount(), money.currency()));
            return new AcquirerAuthorization(response.approved(), response.authorizationCode(), response.reason());
        } catch (RuntimeException exception) {
            return new AcquirerAuthorization(false, null, "Acquirer unavailable: " + exception.getMessage());
        }
    }
}
