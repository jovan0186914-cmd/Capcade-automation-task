package com.qaautomation.api;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.List;
import java.util.Map;

public class BookStoreApiClient {

    public Response createUser(String username, String password) {
        return expectJson(jsonRequest()
                .body(Map.of("userName", username, "password", password))
                .post("/Account/v1/User"));
    }

    public Response generateToken(String username, String password) {
        return expectJson(jsonRequest()
                .body(Map.of("userName", username, "password", password))
                .post("/Account/v1/GenerateToken"));
    }

    public Response getBooks() {
        return expectJson(jsonRequest().get("/BookStore/v1/Books"));
    }

    public Response addBook(String userId, String token, String isbn) {
        return expectJson(jsonRequest()
                .auth().oauth2(token)
                .body(Map.of(
                        "userId", userId,
                        "collectionOfIsbns", List.of(Map.of("isbn", isbn))))
                .post("/BookStore/v1/Books"));
    }

    public Response addBookWithoutToken(String userId, String isbn) {
        return expectJson(jsonRequest()
                .body(Map.of(
                        "userId", userId,
                        "collectionOfIsbns", List.of(Map.of("isbn", isbn))))
                .post("/BookStore/v1/Books"));
    }

    public Response getUser(String userId, String token) {
        return expectJson(jsonRequest()
                .auth().oauth2(token)
                .pathParam("userId", userId)
                .get("/Account/v1/User/{userId}"));
    }

    public Response replaceBook(String userId, String token, String currentIsbn, String replacementIsbn) {
        return expectJson(jsonRequest()
                .auth().oauth2(token)
                .pathParam("isbn", currentIsbn)
                .body(Map.of("userId", userId, "isbn", replacementIsbn))
                .put("/BookStore/v1/Books/{isbn}"));
    }

    public Response removeBook(String userId, String token, String isbn) {
        return jsonRequest()
                .auth().oauth2(token)
                .body(Map.of("userId", userId, "isbn", isbn))
                .delete("/BookStore/v1/Book");
    }

    public Response deleteUser(String userId, String token) {
        return jsonRequest()
                .auth().oauth2(token)
                .pathParam("userId", userId)
                .delete("/Account/v1/User/{userId}");
    }

    private RequestSpecification jsonRequest() {
        return ApiSpecifications.request();
    }

    private Response expectJson(Response response) {
        return response.then()
                .spec(ApiSpecifications.jsonResponse())
                .extract()
                .response();
    }
}
