package otus.api;

import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.oneOf;

import java.util.UUID;

import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import otus.api.dto.WishlistDTO;
import otus.api.services.WishlistAPI;

class WishlistTest extends AbstractAPITest {

    private final WishlistAPI wishlistAPI = new WishlistAPI();
    private String createdWishlistId;

    @AfterEach
    void deleteCreatedWishlist() {
        if (createdWishlistId != null) {
            wishlistAPI.deleteWishlist(firstUser.getToken(), createdWishlistId)
                    .then().statusCode(oneOf(200, 204));
        }
    }

    @Test
    @DisplayName("Созданный список отображается среди списков текущего пользователя")
    void findCreatedWishlistTest() {
        String id = createWishlist(newWishlist());

        wishlistAPI.getWishlists(firstUser.getToken())
                .then()
                .statusCode(200)
                .body("id", hasItem(id))
                .body("owner.username", not(hasItem(secondUser.getUsername())));
    }

    @Test
    @DisplayName("У списка, полученного по ID, можно изменить название и описание")
    void updateWishlistTest() {
        WishlistDTO original = newWishlist();
        String id = createWishlist(original);
        checkWishlist(id, original);

        WishlistDTO updated = WishlistDTO.builder()
                .title("Обновлённый список")
                .description("Обновлённое описание")
                .build();
        wishlistAPI.updateWishlist(firstUser.getToken(), id, updated)
                .then().statusCode(oneOf(200, 204));

        checkWishlist(id, updated);
    }

    @Test
    @DisplayName("Удалённый список отсутствует среди списков пользователя")
    void deleteWishlistTest() {
        String id = createWishlist(newWishlist());
        String token = firstUser.getToken();

        wishlistAPI.deleteWishlist(token, id)
                .then()
                .statusCode(200);
        createdWishlistId = null;

        wishlistAPI.getWishlists(token)
                .then()
                .statusCode(200)
                .body("id", not(hasItem(id)));
    }

    @Test
    @DisplayName("Нельзя создать список без поля title")
    void createWishlistWithoutTitleErrorTest() {
        wishlistAPI.createWishlistWithoutTitle(firstUser.getToken(), "Описание без названия")
                .then()
                .statusCode(oneOf(400, 403));
    }

    @Test
    @DisplayName("Нельзя создать список без авторизации")
    void createWishlistWithoutAuthorizationErrorTest() {
        wishlistAPI.createWishlistWithoutAuth(newWishlist())
                .then()
                .statusCode(oneOf(401, 403));
    }

    private WishlistDTO newWishlist() {
        return WishlistDTO.builder()
                .title("Список " + UUID.randomUUID())
                .description("Описание нового списка")
                .build();
    }

    private String createWishlist(WishlistDTO wishlist) {
        createdWishlistId = wishlistAPI.createWishlist(firstUser.getToken(), wishlist)
                .then()
                .statusCode(oneOf(200, 201))
                .body("owner.username", equalTo(firstUser.getUsername()))
                .body("id", not(blankOrNullString()))
                .extract().path("id");
        return createdWishlistId;
    }

    private void checkWishlist(String id, WishlistDTO expected) {
        wishlistAPI.getWishlistById(firstUser.getToken(), id)
                .then()
                .statusCode(200)
                .body("id", equalTo(id))
                .body("owner.username", equalTo(firstUser.getUsername()))
                .body("title", equalTo(expected.getTitle()))
                .body("description", equalTo(expected.getDescription()));
    }
}
