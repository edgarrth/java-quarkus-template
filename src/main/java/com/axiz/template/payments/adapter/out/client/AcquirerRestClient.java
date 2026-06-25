package com.axiz.template.payments.adapter.out.client;

import com.axiz.template.payments.adapter.out.client.dto.AcquirerAuthorizationRequest;
import com.axiz.template.payments.adapter.out.client.dto.AcquirerAuthorizationResponse;
import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/mock-acquirer")
@RegisterRestClient(configKey = "acquirer-api")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AcquirerRestClient {

    @POST
    @Path("/authorizations")
    Uni<AcquirerAuthorizationResponse> authorize(AcquirerAuthorizationRequest request);
    //AcquirerAuthorizationResponse authorize(AcquirerAuthorizationRequest request);


}
