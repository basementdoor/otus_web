package otus.web.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.PageFactory;
import otus.web.waiters.Waiters;

public abstract class AbstractCommon {

    protected WebDriver driver;
    protected Waiters waiters;

    public AbstractCommon(WebDriver driver) {
        this.driver = driver;
        this.waiters = new Waiters(driver);

        PageFactory.initElements(driver, this);
    }
}
