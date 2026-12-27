package otus.api.services;

import io.restassured.response.Response;
import otus.api.dto.user.UserDTO;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class UserAPI extends AbstractAPI {

    private final static String AUTH = "/api/auth";

    public Response createUser(UserDTO userDTO) {
        return given()
                .spec(requestSpecification)
                .with()
                .body(userDTO)
                .post(AUTH + "/register");
    }

    public Response loginUser(UserDTO userDTO) {
        return given()
                .spec(requestSpecification)
                .with()
                .body(Map.of(
                        "username", userDTO.getUsername(),
                        "password", userDTO.getPassword()))
                .post(AUTH + "/login");
    }
}
