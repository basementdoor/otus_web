package otus.web.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.PageFactory;

public abstract class AbstractCommon {

    protected WebDriver driver;

    public AbstractCommon(WebDriver driver) {
        this.driver = driver;

        PageFactory.initElements(driver, this);
    }
}
