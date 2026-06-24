package com.axiz.template.payments.adapter.out.client;

import com.axiz.template.payments.adapter.out.client.dto.AcquirerAuthorizationRequest;
import com.axiz.template.payments.application.port.out.AcquirerGateway;
import com.axiz.template.payments.application.port.out.AcquirerGateway.AcquirerAuthorization;
import com.axiz.template.payments.domain.model.Money;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@ApplicationScoped
public class RestAcquirerGateway implements AcquirerGateway {

    private final AcquirerRestClient restClient;

    @Inject
    public RestAcquirerGateway(@RestClient AcquirerRestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public AcquirerAuthorization authorize(Money money) {
        var request = new AcquirerAuthorizationRequest(
                money.amount(),
                money.currency()
        );

        var response = restClient.authorize(request)
                .await()
                .indefinitely();

        return new AcquirerAuthorization(
                response.approved(),
                response.authorizationCode(),
                response.reason()
        );
    }
}

//var response = restClient.authorize(new AcquirerAuthorizationRequest(money.amount(), money.currency()));
//return new AcquirerAuthorization(response.approved(), response.authorizationCode(), response.reason());
