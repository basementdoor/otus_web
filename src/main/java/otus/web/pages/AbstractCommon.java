package otus.web.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import otus.web.waiters.Waiters;

public abstract class AbstractCommon {

    protected WebDriver driver;
    protected Actions actions;
    protected Waiters waiters;

    public AbstractCommon(WebDriver driver) {
        this.driver = driver;
        this.actions = new Actions(driver);
        this.waiters = new Waiters(driver);

        PageFactory.initElements(driver, this);
    }
}
