package otus.api;

import io.restassured.response.Response;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import otus.api.dto.GiftDTO;
import otus.api.model.Gift;
import otus.api.services.GiftAPI;
import otus.api.services.WishlistAPI;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.hamcrest.Matchers.*;

public class GiftTest extends AbstractAPITest {

    private final GiftAPI giftAPI = new GiftAPI();
    private final WishlistAPI wishlistAPI = new WishlistAPI();
    List<GiftDTO> giftDTOs = createGiftDTOs();

    @Test
    @DisplayName("Создание подарков в текущем списке желаний и поиск самого дешевого и дорогого подарка")
    void createGiftsAndFindMaxAndMinPriceTest() {
        String token = secondUser.getToken();
        String wishlistId = secondUser.getInitialWishListId();

        for (GiftDTO giftDTO : giftDTOs) {
            giftAPI.createGift(token, wishlistId, giftDTO)
                    .then()
                    .statusCode(200)
                    .body("id", not(blankOrNullString()))
                    .body("wishList.id", equalTo(wishlistId));
        }

        Response response = wishlistAPI.getWishlistById(token, wishlistId);
        response.
                then()
                .statusCode(200);

        List<Gift> gifts = response.jsonPath()
                .getList("gifts", Gift.class);

        Gift mostExpensiveGift = gifts.stream()
                .max(Comparator.comparingLong(Gift::getPrice))
                .orElseThrow();

        Gift lessExpensiveGift = gifts.stream()
                .min(Comparator.comparingLong(Gift::getPrice))
                .orElseThrow();

        Assertions.assertAll(
                () -> Assertions.assertEquals(3000, mostExpensiveGift.getPrice()),
                () -> Assertions.assertEquals(200, lessExpensiveGift.getPrice())
        );



    }

    private List<GiftDTO> createGiftDTOs() {
        List<GiftDTO> giftDTOs = new ArrayList<>();
        GiftDTO firstGiftDTO = GiftDTO.builder()
                .name("CD player")
                .description("Music is fun!")
                .storeUrl("https://example.com/gift")
                .imageUrl("https://example.com/example.jpg")
                .price(200)
                .reserved(false)
                .build();

        GiftDTO secondGiftDTO = GiftDTO.builder()
                .name("CD player")
                .description("Music is fun!")
                .storeUrl("https://example.com/gift")
                .imageUrl("https://example.com/example.jpg")
                .price(3000)
                .reserved(false)
                .build();

        giftDTOs.add(firstGiftDTO);
        giftDTOs.add(secondGiftDTO);

        return giftDTOs;
    }
}
