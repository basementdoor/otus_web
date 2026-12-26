package otus.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import otus.api.enums.Users;
import otus.api.extensions.APIExtension;
import otus.api.model.User;

@ExtendWith(APIExtension.class)
public abstract class AbstractAPITest {

    protected User firstUser;
    protected User secondUser;

    @BeforeEach
    public void setUp(ExtensionContext.Store store) {
        firstUser = store.get(Users.FIRST_USER.getValue(), User.class);
        secondUser = store.get(Users.SECOND_USER.getValue(), User.class);
    }
}
