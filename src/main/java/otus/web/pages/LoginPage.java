package otus.web.pages;

import lombok.Getter;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

@Getter
public class LoginPage extends AbstractBasePage {

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @FindBy(tagName = "h2")
    private WebElement loginHeader;

    @FindBy(css = "form input[type='text']")
    private WebElement usernameInput;

    @FindBy(css = "form input[type='password']")
    private WebElement passwordInput;

    @FindBy(css = "form button[type='submit']")
    private WebElement loginButton;
}
