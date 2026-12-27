package otus.api.services;

import static io.restassured.RestAssured.given;

import io.restassured.response.Response;
import java.util.Map;
import otus.api.dto.WishlistDTO;

public class WishlistAPI extends AbstractAPI {

    private static final String WISHLISTS = "/api/wishlists";
    private static final String BY_ID = WISHLISTS + "/{id}";

    public Response getWishlists(String token) {
        return authorizedRequest(token).get(WISHLISTS);
    }

    public Response createWishlist(String token, WishlistDTO wishlist) {
        return authorizedRequest(token).body(wishlist).post(WISHLISTS);
    }

    public Response getWishlistById(String token, String id) {
        return authorizedRequest(token).get(BY_ID, id);
    }

    public Response updateWishlist(String token, String id, WishlistDTO wishlist) {
        return authorizedRequest(token).body(wishlist).put(BY_ID, id);
    }

    public Response deleteWishlist(String token, String id) {
        return authorizedRequest(token).delete(BY_ID, id);
    }

    public Response createWishlistWithoutTitle(String token, String description) {
        return authorizedRequest(token).body(Map.of("description", description)).post(WISHLISTS);
    }

    public Response createWishlistWithoutAuth(WishlistDTO wishlist) {
        return given().spec(requestSpecification).body(wishlist).post(WISHLISTS);
    }
}
