package otus.web.steps;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import otus.web.annotations.Path;
import otus.web.pages.WishlistPage;
import otus.web.prepare.Gift;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.function.BinaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

@Path("/wishlists")
public class WishlistSteps extends AbstractSteps<WishlistSteps> {

    private static final Pattern GIFT_PRICE = Pattern.compile("Цена:\\s*(\\d+)(?:[.,]0+)?\\s*руб\\.");

    public WishlistSteps(WebDriver driver, WishlistPage wishlistPage) {
        super(driver);
        this.wishlistPage = wishlistPage;
    }

    private final WishlistPage wishlistPage;

    public void waitAndCheckWishlistHeader() {
        var header = wishlistPage.getWishlistHeader();
        assertThat(waiters.waitForCondition(ExpectedConditions.refreshed(ignored ->
                header.isDisplayed() && "Мои списки желаний".equals(header.getText()))))
                .as("После входа должна открыться страница «Мои списки желаний»")
                .isTrue();
    }

    public void goToUsers() {
        var navbarIcon = wishlistPage.getNavbarTogglerIcon();
        if (waiters.waitForElementVisible(navbarIcon, Duration.ofSeconds(4))) {
            actions.click(navbarIcon).perform();
        }

        var usersLink = wishlistPage.getUsersLink();
        assertThat(waiters.waitForElementVisible(usersLink))
                .as("Ссылка «Пользователи» должна быть видимой")
                .isTrue();
        actions.click(usersLink).perform();
    }

    public void waitAndCheckUserWishlistsHeader() {
        var header = wishlistPage.getWishlistHeader();
        assertThat(waiters.waitForCondition(ExpectedConditions.refreshed(ignored ->
                header.isDisplayed() && header.getText().startsWith("Списки желаний пользователя"))))
                .as("Страница «Списки желаний пользователя» должна открыться")
                .isTrue();
    }

    public void viewWishlist(String wishlistId, String title) {
        var button = wishlistPage.viewWishlistButton(wishlistId);
        assertThat(waiters.waitForCondition(ExpectedConditions.elementToBeClickable(button)))
                .as("Кнопка «Просмотр» списка «%s» должна быть доступна", title)
                .isTrue();
        driver.findElement(button).click();

        var header = wishlistPage.getWishlistHeader();
        assertThat(waiters.waitForCondition(ExpectedConditions.refreshed(ignored ->
                header.isDisplayed() && title.equals(header.getText()))))
                .as("Должен открыться список «%s»", title)
                .isTrue();
    }

    public void checkGiftPriceExtremes(int giftCount, Gift expectedCheapest, Gift expectedMostExpensive) {
        var cardLocator = wishlistPage.getGiftCards();
        assertThat(waiters.waitForCondition(ExpectedConditions.numberOfElementsToBe(cardLocator, giftCount)))
                .as("В списке должно быть %s карточки подарков", giftCount)
                .isTrue();

        List<Gift> gifts = driver.findElements(cardLocator).stream()
                .map(this::readGift)
                .toList();
        Comparator<Gift> byPrice = Comparator.comparingLong(Gift::getPrice);
        Gift cheapest = gifts.stream().reduce(BinaryOperator.minBy(byPrice)).orElseThrow();
        Gift mostExpensive = gifts.stream().reduce(BinaryOperator.maxBy(byPrice)).orElseThrow();

        assertGift(cheapest, expectedCheapest, "Самый дешёвый подарок не совпадает");
        assertGift(mostExpensive, expectedMostExpensive, "Самый дорогой подарок не совпадает");
    }

    private Gift readGift(WebElement card) {
        String name = card.findElement(wishlistPage.getGiftName()).getText();
        long price = card.findElements(wishlistPage.getGiftTexts()).stream()
                .map(WebElement::getText)
                .map(GIFT_PRICE::matcher)
                .filter(Matcher::matches)
                .mapToLong(match -> Long.parseLong(match.group(1)))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Не найдена цена в целых рублях для подарка «" + name + "»"));
        return new Gift(name, price);
    }

    private void assertGift(Gift actual, Gift expected, String description) {
        assertThat(actual.getName()).as("%s, название", description).isEqualTo(expected.getName());
        assertThat(actual.getPrice()).as("%s, цена", description).isEqualTo(expected.getPrice());
    }
}
