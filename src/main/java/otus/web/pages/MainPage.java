package otus.web.pages;

import org.openqa.selenium.WebDriver;
import otus.web.annotations.Path;

@Path()
public class MainPage extends AbstractBasePage<MainPage> {

    public MainPage(WebDriver driver) {
        super(driver);
    }
}
