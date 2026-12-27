package otus.api.services;

import static io.restassured.RestAssured.given;

import com.google.inject.Inject;
import io.restassured.response.Response;
import java.util.Map;
import otus.api.dto.WishlistDTO;

public class WishlistAPI extends AbstractAPI {

    private static final String WISHLISTS = "/api/wishlists";
    private static final String BY_ID = WISHLISTS + "/{id}";

    private final CreatedResources resources;

    @Inject
    WishlistAPI(CreatedResources resources) {
        this.resources = resources;
    }

    public Response getWishlists(String token) {
        return authorizedRequest(token).get(WISHLISTS);
    }

    public Response getWishlistsByUserId(String token, String userId) {
        return authorizedRequest(token).get(WISHLISTS + "/user/{userId}", userId);
    }

    public Response createWishlist(String token, WishlistDTO wishlist) {
        Response response = authorizedRequest(token).body(wishlist).post(WISHLISTS);
        return resources.created(response, id -> deleteWishlist(token, id));
    }

    public Response getWishlistById(String token, String id) {
        return authorizedRequest(token).get(BY_ID, id);
    }

    public Response updateWishlist(String token, String id, WishlistDTO wishlist) {
        return authorizedRequest(token).body(wishlist).put(BY_ID, id);
    }

    public Response deleteWishlist(String token, String id) {
        return resources.deleted(id, authorizedRequest(token).delete(BY_ID, id));
    }

    public Response createWishlistWithoutTitle(String token, String description) {
        Response response = authorizedRequest(token).body(Map.of("description", description)).post(WISHLISTS);
        return resources.created(response, id -> deleteWishlist(token, id));
    }

    /** Токен нужен только для очистки, если сервер ошибочно разрешит создание. */
    public Response createWishlistWithoutAuth(WishlistDTO wishlist, String cleanupToken) {
        Response response = given().spec(requestSpecification).body(wishlist).post(WISHLISTS);
        return resources.created(response, id -> deleteWishlist(cleanupToken, id));
    }
}
