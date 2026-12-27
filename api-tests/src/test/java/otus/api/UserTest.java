package otus.api;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.github.javafaker.Faker;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import otus.api.extensions.APIExtension;
import otus.api.model.User;
import otus.api.services.UserAPI;
import otus.api.services.WishlistAPI;

@ExtendWith(APIExtension.class)
class UserTest {

    @Inject
    @Named("firstUser")
    private User firstUser;
    @Inject
    @Named("secondUser")
    private User secondUser;
    @Inject
    private UserAPI userAPI;
    @Inject
    private WishlistAPI wishlistAPI;
    @Inject
    private Faker faker;

    /** Находит пользователя по имени и проверяет его исходный список через ресурс пользователей. */
    @Test
    @DisplayName("Список второго пользователя доступен через /users/{userId}/wishlists")
    void getUserWishlistsTest() {
        String userId = findSecondUserId();
        Response response = userAPI.getUserWishlists(firstUser.getToken(), userId);
        checkSecondUserWishlists(response);
    }

    /** Проверяет тот же поиск через ресурс списков и сверяет владельца каждого результата. */
    @Test
    @DisplayName("Список второго пользователя доступен через /wishlists/user/{userId}")
    void getWishlistsByUserIdTest() {
        String userId = findSecondUserId();
        Response response = wishlistAPI.getWishlistsByUserId(firstUser.getToken(), userId);
        checkSecondUserWishlists(response);
    }

    /** Проверяет ответ ресурса пользователей на запрос списков по неизвестному ID. */
    @Test
    @DisplayName("Несуществующий пользователь в /users/{userId}/wishlists")
    void getMissingUserWishlistsErrorTest() {
        userAPI.getUserWishlists(faker.internet().uuid(), faker.internet().uuid())
                .then()
                .statusCode(401);
    }

    /** Проверяет ответ ресурса списков на запрос по неизвестному ID пользователя. */
    @Test
    @DisplayName("Несуществующий пользователь в /wishlists/user/{userId}")
    void getWishlistsByMissingUserIdErrorTest() {
        wishlistAPI.getWishlistsByUserId(faker.internet().uuid(), faker.internet().uuid())
                .then()
                .statusCode(401);
    }

    private String findSecondUserId() {
        Response response = userAPI.getUsers(firstUser.getToken());
        response.then().statusCode(200);
        String id = response.jsonPath()
                .param("expectedName", secondUser.getUsername())
                .getString("find { it.username == expectedName }.id");
        assertEquals(secondUser.getId(), id, "ID найденного пользователя");
        return id;
    }

    private void checkSecondUserWishlists(Response response) {
        response.then()
                .statusCode(200)
                .body("id", hasItem(secondUser.getInitialWishListId()))
                .body("owner.id", everyItem(equalTo(secondUser.getId())));
    }
}
