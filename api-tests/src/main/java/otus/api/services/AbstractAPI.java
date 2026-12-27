package otus.api.services;

import static io.restassured.RestAssured.given;
import static io.restassured.config.HttpClientConfig.httpClientConfig;
import static io.restassured.config.RestAssuredConfig.config;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import java.time.Duration;

public abstract class AbstractAPI {
    protected final RequestSpecification requestSpecification = new RequestSpecBuilder()
            .setBaseUri(System.getProperty("api.base.url"))
            .setConfig(config().httpClient(httpClientConfig()
                    .connectTimeout(Duration.ofSeconds(10))
                    .readTimeout(Duration.ofSeconds(20))))
            .setContentType(ContentType.JSON)
            .build();

    protected RequestSpecification authorizedRequest(String token) {
        return given().spec(requestSpecification).auth().oauth2(token);
    }
}
