package otus.web.steps;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import otus.web.annotations.Path;
import otus.web.exceptions.PathNotFoundException;
import otus.web.waiters.Waiters;

public abstract class AbstractSteps<T> {

    protected WebDriver driver;
    protected Actions actions;
    protected Waiters waiters;

    public AbstractSteps(WebDriver driver) {
        this.driver = driver;
        this.actions = new Actions(driver);
        this.waiters = new Waiters(driver);

        PageFactory.initElements(driver, this);
    }

    private String baseUrl = System.getProperty("base.url");

    public T openPage() {
        driver.get(baseUrl + getPath());
        return (T) this;
    }

    private String getPath() {
        Class clazz = getClass();
        if (clazz.isAnnotationPresent(Path.class)) {
            Path path = (Path) clazz.getDeclaredAnnotation(Path.class);
            return path.value();
        }

        throw new PathNotFoundException("No path found for " + getClass().getSimpleName());
    }
}
