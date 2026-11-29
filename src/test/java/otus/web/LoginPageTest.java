package otus.web;

import com.google.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import otus.web.extensions.UIExtension;
import otus.web.prepare.User;
import otus.web.steps.LoginSteps;

@ExtendWith(UIExtension.class)
public class LoginPageTest {

    @Inject
    private LoginSteps loginSteps;

    @Inject
    private User user;

    @Test
    public void checkHeaderTest() {
        loginSteps.openPage();
        loginSteps.checkLoginHeader();
    }
}
