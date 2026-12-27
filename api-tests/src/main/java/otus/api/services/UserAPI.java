package otus.api.services;

import io.restassured.response.Response;
import otus.api.dto.UserDTO;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class UserAPI extends AbstractAPI {

    private static final String AUTH = "/api/auth";
    private static final String USERS = "/api/users";

    public Response getUsers(String token) {
        return authorizedRequest(token).get(USERS);
    }

    public Response getUserWishlists(String token, String userId) {
        return authorizedRequest(token).get(USERS + "/{userId}/wishlists", userId);
    }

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
