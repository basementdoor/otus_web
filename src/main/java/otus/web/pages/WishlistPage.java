package otus.web.pages;

import lombok.Getter;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

@Getter
public class WishlistPage extends AbstractBasePage {

    public WishlistPage(WebDriver driver) {
        super(driver);
    }

    @FindBy(tagName = "h2")
    private WebElement wishlistHeader;

    @FindBy(css = "span.navbar-toggler-icon")
    private WebElement navbarTogglerIcon;

    @FindBy(css = "a.navbar-brand[href='/']")
    private WebElement navbarBrandLink;

    @FindBy(css = "a.nav-link[href='/users']")
    private WebElement usersLink;
}
