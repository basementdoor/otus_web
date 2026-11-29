package otus.web.pages;

import lombok.Getter;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

@Getter
public class WishlistPage extends AbstractBasePage {

    public WishlistPage(WebDriver driver) {
        super(driver);
    }

    private final By wishlistHeader = By.xpath("//h2[normalize-space(.)='Мои списки желаний']");

    @FindBy(css = "span.navbar-toggler-icon")
    private WebElement navbarTogglerIcon;

}
