package otus.web.steps;

import org.openqa.selenium.WebDriver;
import otus.web.pages.WishlistPage;

import static org.assertj.core.api.Assertions.assertThat;

public class WishlistSteps extends AbstractSteps<WishlistSteps> {

    public WishlistSteps(WebDriver driver, WishlistPage wishlistPage) {
        super(driver);
        this.wishlistPage = wishlistPage;
    }

    private final WishlistPage wishlistPage;

    public void waitWishlistHeader() {
        waiters.waitForElementVisible(wishlistPage.getWishlistHeader());
    }
}
