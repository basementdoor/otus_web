package otus.web.steps;

import org.openqa.selenium.WebDriver;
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
}
