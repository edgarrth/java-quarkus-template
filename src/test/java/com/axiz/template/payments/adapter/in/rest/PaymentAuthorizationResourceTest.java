package com.axiz.template.payments.adapter.in.rest;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class PaymentAuthorizationResourceTest {

    @Test
    void shouldAuthorizePayment() {
        given()
                .contentType("application/json")
                .body("""
                        {
                          "merchantId": "11111111-1111-1111-1111-111111111111",
                          "paymentMethodId": "22222222-2222-2222-2222-222222222222",
                          "amount": 125.50,
                          "currency": "PEN"
                        }
                        """)
                .when()
                .post("/v1/payments/authorizations")
                .then()
                .statusCode(201)
                .body("paymentId", notNullValue())
                .body("status", equalTo("AUTHORIZED"))
                .body("amount", equalTo(125.50F))
                .body("currency", equalTo("PEN"))
                .body("authorizationCode", startsWith("AUTH-"));
    }
}