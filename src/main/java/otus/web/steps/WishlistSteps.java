package otus.web.steps;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import otus.web.annotations.Path;
import otus.web.pages.WishlistPage;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@Path("/wishlists")
public class WishlistSteps extends AbstractSteps<WishlistSteps> {

    public WishlistSteps(WebDriver driver, WishlistPage wishlistPage) {
        super(driver);
        this.wishlistPage = wishlistPage;
    }

    private final WishlistPage wishlistPage;

    public void waitAndCheckWishlistHeader() {
        waiters.waitForElementVisible(wishlistPage.getNavbarTogglerIcon());
        assertThat(wishlistPage.getWishlistHeader().getText())
                .as("Header is wrong")
                .isEqualTo("Мои списки желаний");
    }

    public void goToUsers() {
        var navbarIcon = wishlistPage.getNavbarTogglerIcon();
        if (waiters.waitForElementVisible(navbarIcon, Duration.ofSeconds(4))) {
            navbarIcon.click();
        }

        var usersLink = wishlistPage.getUsersLink();
        assertThat(waiters.waitForElementVisible(usersLink))
                .as("Ссылка «Пользователи» должна быть видимой")
                .isTrue();
        usersLink.click();
    }

    public void waitAndCheckUserWishlistsHeader() {
        var header = wishlistPage.getWishlistHeader();
        assertThat(waiters.waitForCondition(ExpectedConditions.refreshed(ignored ->
                header.isDisplayed() && header.getText().startsWith("Списки желаний пользователя"))))
                .as("Страница «Списки желаний пользователя» должна открыться")
                .isTrue();
    }
}
