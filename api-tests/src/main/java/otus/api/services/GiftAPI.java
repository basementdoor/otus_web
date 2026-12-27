package otus.api.services;

import io.restassured.response.Response;
import otus.api.dto.GiftDTO;

public class GiftAPI extends AbstractAPI {

    public Response createGift(String token, String wishlistId, GiftDTO gift) {
        return authorizedRequest(token)
                .body(gift)
                .post("/api/gifts/wishlist/{wishlistId}", wishlistId);
    }
}
