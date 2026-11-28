package otus.web.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import otus.web.annotations.Path;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public abstract class AbstractBasePage<T> extends AbstractCommon {

    private String baseUrl = System.getProperty("base.url");

    @FindBy(tagName = "h1")
    private WebElement header;

    private By titleElement = By.id("Id");

    public AbstractBasePage(WebDriver driver) {
        super(driver);
    }

    public T open() {
        driver.get(baseUrl + getPath());
        return (T) this;
    }

    private String getPath() {
        Class clazz = getClass();
        if (clazz.isAnnotationPresent(Path.class)) {
            Path path = (Path) clazz.getDeclaredAnnotation(Path.class);
            return path.value();
        }

        // exception
        return "";
    }

    public void checkHeader(String expectedText) {
        assertThat(header.getText())
                .as("Header should be {}", expectedText)
                .isEqualTo(expectedText);
    }


}
