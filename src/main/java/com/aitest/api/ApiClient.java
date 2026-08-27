package com.aitest.api;

import com.aitest.config.ConfigManager;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

/**
 * Thin REST Assured wrapper — keeps tests readable and reusable.
 */
public class ApiClient {

    private final String baseUri;

    public ApiClient() {
        this.baseUri = ConfigManager.get("api.base.url");
    }

    public ApiClient(String baseUri) {
        this.baseUri = baseUri;
    }

    private RequestSpecification givenJson() {
        return RestAssured.given()
                .baseUri(baseUri)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .log().ifValidationFails();
    }

    public Response get(String path) {
        return givenJson().when().get(path).then().log().ifError().extract().response();
    }

    public Response get(String path, Map<String, ?> queryParams) {
        return givenJson().queryParams(queryParams)
                .when().get(path).then().log().ifError().extract().response();
    }

    public Response post(String path, Object body) {
        return givenJson().body(body)
                .when().post(path).then().log().ifError().extract().response();
    }

    public Response put(String path, Object body) {
        return givenJson().body(body)
                .when().put(path).then().log().ifError().extract().response();
    }

    public Response delete(String path) {
        return givenJson().when().delete(path).then().log().ifError().extract().response();
    }
}
