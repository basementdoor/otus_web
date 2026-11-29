package otus.web.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import otus.web.annotations.Path;

@Path("/login")
public class LoginPage extends AbstractBasePage<LoginPage> {

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @FindBy(tagName = "h2")
    private WebElement loginHeader;

    @FindBy(css = "form input[type='text']")
    private WebElement usernameInput;

    @FindBy(css = "form input[type='password']")
    private WebElement passwordInput;
}
