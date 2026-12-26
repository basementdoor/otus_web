package otus.api.extensions;

import com.github.javafaker.Faker;
import org.junit.jupiter.api.extension.*;
import otus.api.dto.user.UserDTO;
import otus.api.enums.Users;
import otus.api.mapper.UserMapper;
import otus.api.model.User;
import otus.api.services.UserAPI;

import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.not;

public class APIExtension implements BeforeAllCallback, ParameterResolver {

    private static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create(APIExtension.class);

    private final Faker faker = new Faker();
    private final UserAPI userAPI = new UserAPI();

    @Override
    public void beforeAll(ExtensionContext context) {
        getStore(context).computeIfAbsent(
                Users.FIRST_USER.getValue(),
                key -> prepareUser(),
                User.class
        );

        getStore(context).computeIfAbsent(
                Users.SECOND_USER.getValue(),
                key -> prepareUser(),
                User.class
        );
    }

    @Override
    public boolean supportsParameter(ParameterContext parameterContext,
                                     ExtensionContext extensionContext) throws ParameterResolutionException {
        return parameterContext.getParameter()
                .getType()
                .equals(ExtensionContext.Store.class);
    }

    @Override
    public ExtensionContext.Store resolveParameter(ParameterContext parameterContext,
                                             ExtensionContext extensionContext) throws ParameterResolutionException {
        return getStore(extensionContext);
    }

    private ExtensionContext.Store getStore(ExtensionContext context) {
        return context.getRoot().getStore(NAMESPACE);
    }

    private User prepareUser() {
        UserDTO userDTO = UserDTO.builder()
                .username(faker.name().username())
                .password(faker.internet().password(9, 12))
                .email(faker.internet().emailAddress())
                .build();

        userAPI.createUser(userDTO)
                .then()
                .statusCode(201);

        String token = userAPI.loginUser(userDTO)
                .then()
                .statusCode(200)
                .body("token", not(blankOrNullString()))
                .extract()
                .path("token");

        return UserMapper.toUser(userDTO, token);
    }
}
