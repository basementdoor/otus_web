package otus.web;

import com.google.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import otus.web.extensions.UIExtension;
import otus.web.prepare.User;
import otus.web.steps.LoginSteps;
import otus.web.steps.UsersSteps;
import otus.web.steps.WishlistSteps;

@ExtendWith(UIExtension.class)
public class FindAndHighlightUserTest {

    @Inject
    private User user;

    @Inject
    private LoginSteps loginSteps;

    @Inject
    private WishlistSteps wishlistSteps;

    @Inject
    private UsersSteps usersSteps;

    private User secondUser;

    @Test
    public void findAndHighlightUserTest() {
        loginSteps.openPage();
        loginSteps.checkLoginHeader();
        loginSteps.fillCredentialsAndLogin(user.getUsername(), user.getPassword());
        wishlistSteps.waitAndCheckWishlistHeader();
        wishlistSteps.goToUsers();
        usersSteps.waitAndCheckUsersHeader();
        String secondUserName = "Admin123";
        usersSteps.highlightSecondUserAndOpenWishlists(secondUserName);
        wishlistSteps.waitAndCheckUserWishlistsHeader();
    }
}
