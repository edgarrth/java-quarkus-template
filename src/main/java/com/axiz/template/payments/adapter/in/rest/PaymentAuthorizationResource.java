package com.axiz.template.payments.adapter.in.rest;

import com.axiz.template.payments.adapter.in.rest.dto.PaymentAuthorizationRequest;
import com.axiz.template.payments.adapter.in.rest.dto.PaymentAuthorizationResponse;
import com.axiz.template.payments.application.port.in.AuthorizePaymentCommand;
import com.axiz.template.payments.application.port.in.AuthorizePaymentResult;
import com.axiz.template.payments.application.port.in.AuthorizePaymentUseCase;
import io.smallrye.common.annotation.Blocking;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
@Path("/v1/payments/authorizations")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PaymentAuthorizationResource {

    private final AuthorizePaymentUseCase authorizePaymentUseCase;

    @Inject
    public PaymentAuthorizationResource(AuthorizePaymentUseCase authorizePaymentUseCase) {
        this.authorizePaymentUseCase = authorizePaymentUseCase;
    }

    @POST
    public Uni<Response> authorize(@Valid PaymentAuthorizationRequest request) {
        var command = new AuthorizePaymentCommand(
                request.merchantId(),
                request.paymentMethodId(),
                request.amount(),
                request.currency()
        );

        return authorizePaymentUseCase.authorize(command)
                .map(result -> Response.status(Response.Status.CREATED)
                        .entity(toResponse(result))
                        .build());
    }

    private PaymentAuthorizationResponse toResponse(AuthorizePaymentResult result) {
        return new PaymentAuthorizationResponse(
                result.paymentId(),
                result.status().name(),
                result.amount(),
                result.currency(),
                result.authorizationCode(),
                result.reason()
        );
    }
}
