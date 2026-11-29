package otus.web;

import com.google.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import otus.web.extensions.UIExtension;
import otus.web.pages.LoginPage;
import otus.web.prepare.User;

@ExtendWith(UIExtension.class)
public class WaitUsersListLoadTest {

    @Inject
    private User user;

    @Inject
    private LoginPage loginPage;

    @Test
    public void waitUsersListLoadTest() {
        loginPage.open();
    }
}
