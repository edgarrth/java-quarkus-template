package com.axiz.template.payments.adapter.out.client.dto;

public record AcquirerAuthorizationResponse(boolean approved, String authorizationCode, String reason) {}
