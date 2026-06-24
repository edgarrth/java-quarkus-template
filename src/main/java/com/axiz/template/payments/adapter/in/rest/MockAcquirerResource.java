package com.axiz.template.payments.adapter.in.rest;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.math.BigDecimal;
import java.util.UUID;

@ApplicationScoped
@Path("/mock-acquirer")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MockAcquirerResource {
    public record AcquirerRequest(BigDecimal amount, String currency) {}
    public record AcquirerResponse(boolean approved, String authorizationCode, String reason) {}

    @POST
    @Path("/authorizations")
    public AcquirerResponse authorize(AcquirerRequest request) {
        if (request.amount().compareTo(new BigDecimal("1000.00")) > 0) {
            return new AcquirerResponse(false, null, "Amount exceeds acquirer limit");
        }
        return new AcquirerResponse(true, "AUTH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(), null);
    }
}
