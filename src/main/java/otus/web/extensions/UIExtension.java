package otus.web.extensions;

import com.google.inject.Guice;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.WebDriver;
import otus.web.factory.WebDriverFactory;
import otus.web.modules.guice.CommonModule;
import otus.web.modules.guice.GuicePageModule;

public class UIExtension implements BeforeEachCallback, AfterEachCallback {

    private WebDriver driver;

    @Override
    public void beforeEach(ExtensionContext context) {
        driver = new WebDriverFactory().create();

        Guice.createInjector(new GuicePageModule(driver), new CommonModule()).injectMembers(context.getTestInstance().get());
    }

    @Override
    public void afterEach(ExtensionContext context) throws Exception {
        if (driver != null) {
            driver.quit();
        }
    }
}
