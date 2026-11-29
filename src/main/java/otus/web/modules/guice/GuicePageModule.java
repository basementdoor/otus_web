package otus.web.modules.guice;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import org.openqa.selenium.WebDriver;
import otus.web.pages.LoginPage;
import otus.web.pages.UsersPage;
import otus.web.pages.WishlistPage;
import otus.web.steps.LoginSteps;
import otus.web.steps.UsersSteps;
import otus.web.steps.WishlistSteps;

public class GuicePageModule extends AbstractModule {

    private WebDriver driver;

    public GuicePageModule(WebDriver driver) {
        this.driver = driver;
    }

    @Provides
    @Singleton
    public LoginPage getLoginPage() {
        return new LoginPage(driver);
    }

    @Provides
    @Singleton
    public WishlistPage getWishlistPage() {
        return new WishlistPage(driver);
    }

    @Provides
    @Singleton
    public UsersPage getUsersPage() {
        return new UsersPage(driver);
    }

    @Provides
    @Singleton
    public LoginSteps getLoginSteps() {
        return new LoginSteps(driver, getLoginPage());
    }

    @Provides
    @Singleton
    public WishlistSteps getWishlistSteps() {
        return new WishlistSteps(driver, getWishlistPage());
    }

    @Provides
    @Singleton
    public UsersSteps getUsersSteps() {
        return new UsersSteps(driver, getUsersPage());
    }


}
