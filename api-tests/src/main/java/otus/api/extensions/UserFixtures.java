package otus.api.extensions;

import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.oneOf;

import com.github.javafaker.Faker;
import com.google.inject.Inject;
import io.restassured.response.Response;
import java.util.Locale;
import otus.api.dto.GiftDTO;
import otus.api.dto.UserDTO;
import otus.api.dto.WishlistDTO;
import otus.api.enums.Users;
import otus.api.mapper.UserMapper;
import otus.api.model.User;
import otus.api.services.GiftAPI;
import otus.api.services.UserAPI;
import otus.api.services.WishlistAPI;

final class UserFixtures {
    @Inject
    private UserAPI userAPI;
    @Inject
    private WishlistAPI wishlistAPI;
    @Inject
    private GiftAPI giftAPI;
    @Inject
    private Faker faker;

    private final UserDTO first = existingAccount("api.username", "api.password");
    private final UserDTO second = existingAccount("api.second.username", "api.second.password");

    private static UserDTO existingAccount(String loginKey, String passwordKey) {
        String login = setting(loginKey);
        String password = setting(passwordKey);
        if (login == null && password == null) {
            return null;
        }
        if (login == null || login.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Нужны оба параметра: " + loginKey + " и " + passwordKey);
        }
        return UserDTO.builder().username(login).password(password).build();
    }

    private static String setting(String key) {
        return System.getProperty(key, System.getenv(key.toUpperCase(Locale.ROOT).replace('.', '_')));
    }

    private UserDTO registerUser() {
        UserDTO user = UserDTO.builder()
                .username(faker.name().username())
                .password(faker.internet().password(9, 12))
                .email(faker.internet().emailAddress())
                .build();
        userAPI.createUser(user).then().statusCode(200);
        return user;
    }

    User prepareUser(Users role) {
        if (first != null && second != null && first.getUsername().equalsIgnoreCase(second.getUsername())) {
            throw new IllegalArgumentException("Для тестов нужны две разные учётные записи");
        }
        UserDTO credentials = role == Users.FIRST_USER ? first : second;
        if (credentials == null) {
            credentials = registerUser();
        }
        String token = userAPI.loginUser(credentials)
                .then().statusCode(200)
                .body("token", not(blankOrNullString()))
                .extract().path("token");

        WishlistDTO wishlist = WishlistDTO.builder()
                .title(faker.book().title())
                .description("Initial wishlist")
                .build();
        Response response = wishlistAPI.createWishlist(token, wishlist);
        response.then()
                .statusCode(oneOf(200, 201))
                .body("owner.username", equalTo(credentials.getUsername()))
                .body("owner.id", not(blankOrNullString()))
                .body("id", not(blankOrNullString()));

        String wishlistId = response.jsonPath().getString("id");
        String userId = response.jsonPath().getString("owner.id");
        if (role == Users.SECOND_USER) {
            prepareGift(token, wishlistId);
        }
        return UserMapper.toUser(credentials, token, userId, wishlistId);
    }

    private void prepareGift(String token, String wishlistId) {
        GiftDTO gift = GiftDTO.builder()
                .name("Book")
                .description("Second user gift")
                .storeUrl("https://example.com/gift")
                .imageUrl("https://example.com/example.jpg")
                .price(1000)
                .reserved(false)
                .build();

        giftAPI.createGift(token, wishlistId, gift)
                .then().statusCode(200)
                .body("id", not(blankOrNullString()))
                .body("wishList.id", equalTo(wishlistId));
    }
}
