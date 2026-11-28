package otus.web.modules.guice;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import org.openqa.selenium.WebDriver;
import otus.web.pages.MainPage;

public class GuicePageModule extends AbstractModule {

    private WebDriver driver;

    public GuicePageModule(WebDriver driver) {
        this.driver = driver;
    }

    @Provides
    @Singleton
    public MainPage getMainPage() {
        return new MainPage(driver);
    }
}
