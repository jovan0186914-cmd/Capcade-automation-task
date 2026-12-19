package com.qaautomation.api;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;

public final class ApiSpecifications {

    private ApiSpecifications() {
    }

    public static RequestSpecification request() {
        return given()
                .baseUri(ApiConfiguration.baseUrl())
                .contentType(JSON)
                .accept(JSON);
    }

    public static ResponseSpecification jsonResponse() {
        return new ResponseSpecBuilder()
                .expectContentType(JSON)
                .build();
    }
}
