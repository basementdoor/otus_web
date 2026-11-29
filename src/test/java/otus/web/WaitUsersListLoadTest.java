package otus.web;

import com.google.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import otus.web.extensions.UIExtension;
import otus.web.prepare.User;
import otus.web.steps.LoginSteps;import otus.web.steps.WishlistSteps;

@ExtendWith(UIExtension.class)
public class WaitUsersListLoadTest {

    @Inject
    private User user;

    @Inject
    private LoginSteps loginSteps;

    @Inject
    private WishlistSteps wishlistSteps;

    @Test
    public void waitUsersListLoadTest() {
        loginSteps.openPage();
        loginSteps.checkLoginHeader();
        loginSteps.fillCredentialsAndLogin(user.getUsername(), user.getPassword());
        wishlistSteps.waitWishlistHeader();
    }
}
