package otus.web.pages;

import lombok.Getter;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

@Getter
public class UsersPage extends AbstractBasePage {

    @FindBy(css = "h2.mb-4")
    private WebElement usersHeader;

    public UsersPage(WebDriver driver) {
        super(driver);
    }
}
