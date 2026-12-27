package otus.api.extensions;

import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.oneOf;

import com.github.javafaker.Faker;
import io.restassured.response.Response;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;
import otus.api.dto.GiftDTO;
import otus.api.dto.WishlistDTO;
import otus.api.dto.UserDTO;
import otus.api.enums.Users;
import otus.api.mapper.UserMapper;
import otus.api.model.User;
import otus.api.services.GiftAPI;
import otus.api.services.UserAPI;
import otus.api.services.WishlistAPI;

public class APIExtension implements BeforeAllCallback, ParameterResolver {

    private static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create(APIExtension.class);

    private final Faker faker = new Faker();
    private final UserAPI userAPI = new UserAPI();
    private final WishlistAPI wishlistAPI = new WishlistAPI();
    private final GiftAPI giftAPI = new GiftAPI();

    @Override
    public void beforeAll(ExtensionContext context) {
        ExtensionContext.Store store = getStore(context);
        for (Users user : Users.values()) {
            store.computeIfAbsent(user.getValue(), key -> prepareUser(user), User.class);
        }
    }

    @Override
    public boolean supportsParameter(ParameterContext parameterContext,
                                     ExtensionContext extensionContext) {
        return parameterContext.getParameter()
                .getType()
                .equals(ExtensionContext.Store.class);
    }

    @Override
    public ExtensionContext.Store resolveParameter(ParameterContext parameterContext,
                                                    ExtensionContext extensionContext) {
        return getStore(extensionContext);
    }

    private ExtensionContext.Store getStore(ExtensionContext context) {
        return context.getRoot().getStore(NAMESPACE);
    }

    private User prepareUser(Users user) {
        UserDTO userDTO = UserDTO.builder()
                .username(faker.name().username())
                .password(faker.internet().password(9, 12))
                .email(faker.internet().emailAddress())
                .build();

        userAPI.createUser(userDTO)
                .then()
                .statusCode(200);

        String token = userAPI.loginUser(userDTO)
                .then()
                .statusCode(200)
                .body("token", not(blankOrNullString()))
                .extract()
                .path("token");

        WishlistDTO wishlist = WishlistDTO.builder()
                .title("Wishlist of %s".formatted(userDTO.getUsername()))
                .description("Initial wishlist")
                .build();

        Response wishlistResponse = wishlistAPI.createWishlist(token, wishlist);

        wishlistResponse
                .then()
                .statusCode(oneOf(200, 201))
                .body("owner.username", equalTo(userDTO.getUsername()))
                .body("id", not(blankOrNullString()));

        String wishlistId = wishlistResponse.jsonPath().getString("id");
        String userId = wishlistResponse.jsonPath().getString("owner.id");

        if (user == Users.SECOND_USER) {
            prepareGift(token, wishlistId);
        }
        return UserMapper.toUser(userDTO, token, userId);
    }

    private void prepareGift(String token, String wishlistId) {
        GiftDTO giftDTO = GiftDTO.builder()
                .name("Book")
                .description("Second user gift")
                .storeUrl("https://example.com/gift")
                .imageUrl("https://example.com/example.jpg")
                .price(1000)
                .reserved(false)
                .build();

        giftAPI.createGift(token, wishlistId, giftDTO)
                .then()
                .statusCode(oneOf(200, 201))
                .body("id", not(blankOrNullString()))
                .body("wishList.id", equalTo(wishlistId));
    }
}
