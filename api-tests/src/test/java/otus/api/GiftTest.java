package otus.api;

import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.oneOf;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import io.restassured.response.Response;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import otus.api.dto.GiftDTO;
import otus.api.extensions.APIExtension;
import otus.api.model.Gift;
import otus.api.model.User;
import otus.api.services.GiftAPI;
import otus.api.services.WishlistAPI;

@ExtendWith(APIExtension.class)
class GiftTest {

    @Inject
    @Named("firstUser")
    private User firstUser;
    @Inject
    @Named("secondUser")
    private User secondUser;
    @Inject
    private GiftAPI giftAPI;
    @Inject
    private WishlistAPI wishlistAPI;

    /** Сравнивает по цене только добавленные подарки и сверяет ID обоих результатов. */
    @Test
    @DisplayName("Поиск самого дешёвого и самого дорогого среди добавленных подарков")
    void createGiftsAndFindMaxAndMinPriceTest() {
        String cheapId = createGift(newGift("CD", 200));
        String expensiveId = createGift(newGift("CD player", 3000));

        Response response = wishlistAPI.getWishlistById(
                firstUser.getToken(), firstUser.getInitialWishListId());
        response.then()
                .statusCode(200)
                .body("gifts.id", hasItems(cheapId, expensiveId));

        List<Gift> gifts = response.jsonPath().getList("gifts", Gift.class).stream()
                .filter(gift -> gift.getId().equals(cheapId) || gift.getId().equals(expensiveId))
                .toList();

        Comparator<Gift> byPrice = Comparator.comparingLong(Gift::getPrice);
        Gift mostExpensive = gifts.stream().max(byPrice).orElseThrow();
        Gift cheapest = gifts.stream().min(byPrice).orElseThrow();

        assertAll(
                () -> assertEquals(expensiveId, mostExpensive.getId()),
                () -> assertEquals(3000, mostExpensive.getPrice()),
                () -> assertEquals(cheapId, cheapest.getId()),
                () -> assertEquals(200, cheapest.getPrice())
        );
    }

    /** Проверяет сохранение новых названия, описания и цены при повторном чтении подарка. */
    @Test
    @DisplayName("Изменение подарка с проверкой по ID до и после обновления")
    void updateGiftTest() {
        GiftDTO original = newGift("Headphones", 1500);
        String id = createGift(original);
        checkGift(id, original);

        GiftDTO updated = newGift("Wireless headphones", 2500);
        giftAPI.updateGift(firstUser.getToken(), id, updated)
                .then().statusCode(oneOf(200, 204));

        checkGift(id, updated);
    }

    /** Проверяет обе смены состояния подарка другого пользователя через отдельные запросы чтения. */
    @Test
    @DisplayName("Первый пользователь резервирует подарок второго и снимает резерв")
    void reserveAndUnreserveGiftTest() {
        String token = firstUser.getToken();
        Response wishlist = wishlistAPI.getWishlistById(token, secondUser.getInitialWishListId());
        wishlist.then()
                .statusCode(200)
                .body("owner.id", equalTo(secondUser.getId()))
                .body("gifts", hasSize(1))
                .body("gifts[0].id", not(blankOrNullString()))
                .body("gifts[0].reserved", equalTo(false));
        String giftId = wishlist.jsonPath().getString("gifts[0].id");

        toggleReservation(giftId, true);
        try {
            checkReservation(giftId, true);
        } finally {
            toggleReservation(giftId, false);
        }
        checkReservation(giftId, false);
    }

    /** Проверяет недоступность удалённого подарка по ID и его отсутствие в исходном списке. */
    @Test
    @DisplayName("Удалённый подарок недоступен по ID и отсутствует в списке желаний")
    void deleteGiftTest() {
        String token = firstUser.getToken();
        String id = createGift(newGift("Backpack", 1200));

        giftAPI.deleteGift(token, id).then().statusCode(oneOf(200, 204));

        giftAPI.getGiftById(token, id)
                .then()
                .statusCode(401);
        wishlistAPI.getWishlistById(token, firstUser.getInitialWishListId())
                .then()
                .statusCode(200)
                .body("gifts.id", not(hasItem(id)));
    }

    /** Проверяет отказ на пустой JSON при существующем списке и действующем токене. */
    @Test
    @DisplayName("Нельзя добавить подарок без обязательных полей")
    void createGiftWithoutRequiredFieldsErrorTest() {
        giftAPI.createGiftWithoutRequiredFields(firstUser.getToken(), firstUser.getInitialWishListId())
                .then()
                .statusCode(403);
    }

    /** Отправляет корректный подарок для отсутствующего списка со случайным UUID. */
    @Test
    @DisplayName("Нельзя добавить подарок в несуществующий список")
    void createGiftInMissingWishlistErrorTest() {
        String missingId = UUID.randomUUID().toString();
        giftAPI.createGift(firstUser.getToken(), missingId, newGift("Camera", 5000))
                .then()
                .statusCode(401);
    }

    private GiftDTO newGift(String name, long price) {
        return GiftDTO.builder()
                .name(name)
                .description("Gift: " + name)
                .storeUrl("https://example.com/gift")
                .imageUrl("https://example.com/example.jpg")
                .price(price)
                .reserved(false)
                .build();
    }

    private String createGift(GiftDTO gift) {
        String wishlistId = firstUser.getInitialWishListId();
        Response response = giftAPI.createGift(firstUser.getToken(), wishlistId, gift);
        response.then()
                .statusCode(200)
                .body("id", not(blankOrNullString()));
        String id = response.jsonPath().getString("id");
        response.then().body("wishList.id", equalTo(wishlistId));
        return id;
    }

    private void checkGift(String id, GiftDTO expected) {
        Response response = giftAPI.getGiftById(firstUser.getToken(), id);
        response.then()
                .statusCode(200)
                .body("id", equalTo(id))
                .body("name", equalTo(expected.getName()))
                .body("description", equalTo(expected.getDescription()));
        assertEquals(expected.getPrice(), response.jsonPath().getDouble("price"));
    }

    private void toggleReservation(String id, boolean reserved) {
        giftAPI.toggleReservation(firstUser.getToken(), id)
                .then().statusCode(200)
                .body("id", equalTo(id))
                .body("reserved", equalTo(reserved));
    }

    private void checkReservation(String id, boolean reserved) {
        giftAPI.getGiftById(firstUser.getToken(), id)
                .then().statusCode(200)
                .body("id", equalTo(id))
                .body("reserved", equalTo(reserved));
    }
}
