package otus.api.services;

import static io.restassured.RestAssured.given;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public abstract class AbstractAPI {
    private static final String BASE_URI = System.getProperty("api.base.url");

    protected final RequestSpecification requestSpecification = new RequestSpecBuilder()
            .setBaseUri(BASE_URI)
            .setContentType(ContentType.JSON)
            .log(LogDetail.ALL)
            .build();

    protected RequestSpecification authorizedRequest(String token) {
        return given().spec(requestSpecification).auth().oauth2(token);
    }
}
