package otus.web.pages;

import lombok.Getter;
import org.openqa.selenium.By;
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

    private final By viewWishlistsButton = By.cssSelector("a.btn.btn-primary");

    private final By userCards = By.cssSelector(".card");

    private final By userCardTitle = By.cssSelector(".card-title");
}
