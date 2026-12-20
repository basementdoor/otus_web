package otus.web;

import com.google.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import otus.web.extensions.UIExtension;
import otus.web.prepare.Gift;
import otus.web.prepare.User;
import otus.web.prepare.UsersPrepareAPI;
import otus.web.prepare.WishlistsPrepareAPI;
import otus.web.steps.LoginSteps;
import otus.web.steps.WishlistSteps;

import java.io.IOException;
import java.net.http.HttpClient;
import java.util.List;

@ExtendWith(UIExtension.class)
public class MostAndLeastExpensiveGoodTest {

    private static final String WISHLIST_TITLE = "Test list";
    private static final Gift CHEAPEST_GIFT = new Gift("test gift 1", 1000L);
    private static final Gift MOST_EXPENSIVE_GIFT = new Gift("test gift 3", 3000L);
    private static final List<Gift> GIFTS = List.of(
            new Gift("test gift 2", 2000L), MOST_EXPENSIVE_GIFT, CHEAPEST_GIFT);

    @Inject
    private User user;

    @Inject
    private LoginSteps loginSteps;

    @Inject
    private WishlistSteps wishlistSteps;

    private String wishlistId;

    @BeforeEach
    void createWishlistWithGifts() throws IOException, InterruptedException {
        try (HttpClient client = HttpClient.newHttpClient()) {
            String token = new UsersPrepareAPI(client).login(user);
            WishlistsPrepareAPI wishlistsApi = new WishlistsPrepareAPI(client);
            wishlistId = wishlistsApi.createWishlist(token, WISHLIST_TITLE, "test list");
            for (Gift gift : GIFTS) {
                wishlistsApi.addGift(token, wishlistId, gift.getName(), gift.getPrice());
            }
        }
    }

    @Test
    public void mostAndLeastExpensiveGoodTest() {
        loginSteps.openPage();
        loginSteps.checkLoginHeader();
        loginSteps.fillCredentialsAndLogin(user.getUsername(), user.getPassword());
        wishlistSteps.viewWishlist(wishlistId, WISHLIST_TITLE);
        wishlistSteps.checkGiftPriceExtremes(GIFTS.size(), CHEAPEST_GIFT, MOST_EXPENSIVE_GIFT);
    }
}
