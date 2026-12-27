package otus.api.services;

import com.google.inject.Inject;
import io.restassured.response.Response;
import java.util.Map;
import otus.api.dto.GiftDTO;

public class GiftAPI extends AbstractAPI {

    private static final String BY_WISHLIST = "/api/gifts/wishlist/{wishlistId}";
    private static final String BY_ID = "/api/gifts/{id}";

    private final CreatedResources resources;

    @Inject
    GiftAPI(CreatedResources resources) {
        this.resources = resources;
    }

    public Response createGift(String token, String wishlistId, GiftDTO gift) {
        Response response = authorizedRequest(token).body(gift).post(BY_WISHLIST, wishlistId);
        return resources.created(response, id -> deleteGift(token, id));
    }

    public Response createGiftWithoutRequiredFields(String token, String wishlistId) {
        Response response = authorizedRequest(token).body(Map.of()).post(BY_WISHLIST, wishlistId);
        return resources.created(response, id -> deleteGift(token, id));
    }

    public Response getGiftById(String token, String id) {
        return authorizedRequest(token).get(BY_ID, id);
    }

    public Response updateGift(String token, String id, GiftDTO gift) {
        return authorizedRequest(token).body(gift).put(BY_ID, id);
    }

    public Response deleteGift(String token, String id) {
        return resources.deleted(id, authorizedRequest(token).delete(BY_ID, id));
    }

    public Response toggleReservation(String token, String id) {
        return authorizedRequest(token).put(BY_ID + "/reserve", id);
    }
}
