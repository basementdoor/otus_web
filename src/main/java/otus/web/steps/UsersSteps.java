package otus.web.steps;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import otus.web.annotations.Path;
import otus.web.pages.UsersPage;

import static org.assertj.core.api.Assertions.assertThat;

@Path("/users")
public class UsersSteps extends AbstractSteps<UsersSteps> {

    private final UsersPage usersPage;

    public UsersSteps(WebDriver driver, UsersPage usersPage) {
        super(driver);
        this.usersPage = usersPage;
    }

    public void waitAndCheckUsersHeader() {
        waiters.waitForElementVisible(usersPage.getUsersHeader());
        assertThat(usersPage.getUsersHeader().getText())
                .as("Header is wrong")
                .isEqualTo("Пользователи");
    }

    public void highlightSecondUserAndOpenWishlists(String expectedUsername) {
        assertThat(waiters.waitForCondition(ExpectedConditions.numberOfElementsToBeMoreThan(
                usersPage.getUserCards(), 1)))
                .as("В списке должны появиться как минимум две карточки")
                .isTrue();

        WebElement card = driver.findElements(usersPage.getUserCards()).get(1);
        assertThat(card.findElement(usersPage.getUserCardTitle()).getText())
                .as("Имя пользователя во второй карточке")
                .isEqualTo(expectedUsername);

        WebElement viewWishlistsButton = card.findElement(usersPage.getViewWishlistsButton());
        JavascriptExecutor javascript = (JavascriptExecutor) driver;
        javascript.executeScript(
                "arguments[0].style.outline = '3px solid red';"
                        + "arguments[1].scrollIntoView({block: 'center', behavior: 'instant'});",
                card, viewWishlistsButton);
        viewWishlistsButton.click();
    }
}
