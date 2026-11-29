package otus.web.steps;

import org.openqa.selenium.WebDriver;
import otus.web.annotations.Path;
import otus.web.pages.LoginPage;

import static org.assertj.core.api.Assertions.assertThat;

@Path("/login")
public class LoginSteps extends AbstractSteps<LoginSteps> {

    private final LoginPage loginPage;

    public LoginSteps(WebDriver driver, LoginPage loginPage) {
        super(driver);
        this.loginPage = loginPage;
    }

    public void checkLoginHeader() {
        assertThat(loginPage.getLoginHeader().getText())
                .as("Header is wrong")
                .isEqualTo("Вход в систему");
    }

    public void fillCredentialsAndLogin(String username, String password) {
        var usernameInput = loginPage.getUsernameInput();
        usernameInput.clear();
        usernameInput.sendKeys(username);

        var passwordInput = loginPage.getPasswordInput();
        passwordInput.clear();
        passwordInput.sendKeys(password);

        loginPage.getLoginButton().click();
    }




}
