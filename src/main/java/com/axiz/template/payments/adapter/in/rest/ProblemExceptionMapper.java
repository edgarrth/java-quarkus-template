package com.axiz.template.payments.adapter.in.rest;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@ApplicationScoped
@Provider
public class ProblemExceptionMapper implements ExceptionMapper<RuntimeException> {
    public record Problem(String type, String title, int status, String detail) {}

    @Override
    public Response toResponse(RuntimeException exception) {
        if (exception instanceof ConstraintViolationException) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(new Problem("validation-error", "Invalid request", 400, exception.getMessage()))
                    .build();
        }
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity(new Problem("internal-error", "Unexpected error", 500, exception.getMessage()))
                .build();
    }
}
