package otus.web.prepare;

import java.io.IOException;
import java.net.http.HttpClient;
import java.util.Map;

public class WishlistsPrepareAPI extends AbstractRestClient {

    public WishlistsPrepareAPI(HttpClient client) {
        super(client);
    }

    public String createWishlist(String token, String title, String description)
            throws IOException, InterruptedException {
        String body = postJson("/api/wishlists", Map.of(
                "title", title,
                "description", description), token);
        return requiredString(body, "id");
    }

    public void addGift(String token, String wishlistId, String name, long price)
            throws IOException, InterruptedException {
        postJson("/api/gifts/wishlist/" + wishlistId, Map.of(
                "name", name,
                "description", name,
                "storeUrl", "https://example.com",
                "price", price,
                "reserved", false,
                "imageUrl", ""), token);
    }
}
