package otus.api;

import static io.restassured.RestAssured.given;
import static io.restassured.config.HttpClientConfig.httpClientConfig;
import static io.restassured.config.RestAssuredConfig.config;
import static org.hamcrest.Matchers.oneOf;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.fasterxml.jackson.databind.JsonNode;
import io.restassured.http.ContentType;
import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.Test;

class LoginTest {

  @Test
  void rejectsLoginWithoutCredentials() {
    JsonNode response = given()
        .baseUri(System.getProperty("api.base.url"))
        .config(config().httpClient(httpClientConfig()
            .connectTimeout(Duration.ofSeconds(10))
            .readTimeout(Duration.ofSeconds(20))))
        .contentType(ContentType.JSON)
        .body(Map.of())
        .when()
        .post("/api/auth/login")
        .then()
        .statusCode(oneOf(400, 401, 422))
        .extract().as(JsonNode.class);

    assertFalse(response.hasNonNull("token"));
  }
}
