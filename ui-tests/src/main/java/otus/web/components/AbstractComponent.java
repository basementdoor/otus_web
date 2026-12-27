package otus.web.components;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import otus.web.annotations.Component;
import otus.web.exceptions.ComponentNotFoundException;
import otus.web.exceptions.MissingComponentAnnotationException;
import otus.web.exceptions.UnsupportedLocatorStrategyException;
import otus.web.pages.AbstractCommon;

public abstract class AbstractComponent extends AbstractCommon {

    public AbstractComponent(WebDriver driver) {
        super(driver);
    }

    private By componentMetadataAdapter() {
        Class<?> clazz = getClass();
        if (clazz.isAnnotationPresent(Component.class)) {
            Component component = clazz.getDeclaredAnnotation(Component.class);
            String componentMetadata = component.value();
            String[] componentData = componentMetadata.split(":", 2);
            String strategy = componentData[0];
            String strategyValue = componentData[1];

            return switch (strategy) {
                case "css" -> By.cssSelector(strategyValue);
                case "xpath" -> By.xpath(strategyValue);
                case "id" -> By.id(strategyValue);
                case "name" -> By.name(strategyValue);

                default -> throw new UnsupportedLocatorStrategyException(strategy);
            };
        }
        throw new MissingComponentAnnotationException(clazz);
    }

    protected WebElement getComponentEntry() {
        By locator = componentMetadataAdapter();
        if (!waiters.waitForElementPresent(locator)) {
            throw new ComponentNotFoundException("Компонент не найден: " + locator);
        }
        try {
            return driver.findElement(locator);
        } catch (NoSuchElementException exception) {
            throw new ComponentNotFoundException(exception.getMessage());
        }
    }
}
