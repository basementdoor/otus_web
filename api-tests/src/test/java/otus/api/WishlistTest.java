package otus.api;

import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.oneOf;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import io.restassured.response.Response;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import otus.api.dto.WishlistDTO;
import otus.api.extensions.APIExtension;
import otus.api.model.User;
import otus.api.services.WishlistAPI;

@ExtendWith(APIExtension.class)
class WishlistTest {

    @Inject
    @Named("firstUser")
    private User firstUser;
    @Inject
    private WishlistAPI wishlistAPI;

    /** Проверяет, что найденный по ID список принадлежит именно создавшему его пользователю. */
    @Test
    @DisplayName("Созданный список отображается среди списков текущего пользователя")
    void findCreatedWishlistTest() {
        String id = createWishlist(newWishlist());

        Response response = wishlistAPI.getWishlists(firstUser.getToken());
        response.
                then()
                .statusCode(200)
                .body("id", hasItem(id));
    }

    /** Сравнивает данные до и после изменения, повторно читая список по тому же ID. */
    @Test
    @DisplayName("У списка, полученного по ID, можно изменить название и описание")
    void updateWishlistTest() {
        WishlistDTO original = newWishlist();
        String id = createWishlist(original);
        checkWishlist(id, original);

        WishlistDTO updatedDTO = WishlistDTO.builder()
                .title("Обновлённый список")
                .description("Обновлённое описание")
                .build();
        wishlistAPI.updateWishlist(firstUser.getToken(), id, updatedDTO)
                .then()
                .statusCode(200);

        checkWishlist(id, updatedDTO);
    }

    /** Проверяет исчезновение удалённого списка из выдачи текущего пользователя. */
    @Test
    @DisplayName("Удалённый список отсутствует среди списков пользователя")
    void deleteWishlistTest() {
        String id = createWishlist(newWishlist());
        String token = firstUser.getToken();

        wishlistAPI.deleteWishlist(token, id)
                .then()
                .statusCode(200);

        wishlistAPI.getWishlists(token)
                .then()
                .statusCode(200)
                .body("id", not(hasItem(id)));
    }

    /** Отправляет описание без поля title и проверяет отказ сервера. */
    @Test
    @DisplayName("Нельзя создать список без поля title")
    void createWishlistWithoutTitleErrorTest() {
        wishlistAPI.createWishlistWithoutTitle(firstUser.getToken(), "Описание без названия")
                .then()
                .statusCode(oneOf(400, 403));
    }

    /** Проверяет отказ при корректном теле запроса без заголовка Authorization. */
    @Test
    @DisplayName("Нельзя создать список без авторизации")
    void createWishlistWithoutAuthorizationErrorTest() {
        wishlistAPI.createWishlistWithoutAuth(newWishlist(), firstUser.getToken())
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
        return wishlistAPI.createWishlist(firstUser.getToken(), wishlist)
                .then()
                .statusCode(200)
                .body("owner.username", equalTo(firstUser.getUsername()))
                .body("id", not(blankOrNullString()))
                .extract().path("id");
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
