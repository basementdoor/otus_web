package otus.web.components;

import org.assertj.core.api.Assertions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import otus.web.annotations.Component;
import otus.web.eceptions.MissingComponentAnnotationException;
import otus.web.eceptions.UnsupportedLocatorStrategyException;
import otus.web.pages.AbstractCommon;

public abstract class AbstractComponent extends AbstractCommon {

    public AbstractComponent(WebDriver driver) {
        super(driver);
    }

    {
        try {
            Assertions.assertThat(waiters.waitForElementPresent(componentMetadataAdapter()))
                    .as("Error")
                    .isTrue();
        } catch (Exception ignored) {}

    }

    private By componentMetadataAdapter() {
        Class clazz = getClass();
        if (clazz.isAnnotationPresent(Component.class)) {
            Component component = (Component) clazz.getDeclaredAnnotation(Component.class);
            String componentMetadata = component.value();
            String[] componentData = componentMetadata.split(":");
            String strategy = componentData[0];
            String strategyValue = componentData[1];

            switch (strategy) {
                case "css" -> By.cssSelector(strategyValue);
                case "xpath" -> By.xpath(strategyValue);
                case "id" -> By.id(strategyValue);
                case "name" -> By.name(strategyValue);

                default -> throw new UnsupportedLocatorStrategyException(strategy);
            }
        }
        throw new MissingComponentAnnotationException(clazz);
    }

    protected WebElement getComponentEntry() {
        try {
            return driver.findElement(componentMetadataAdapter());
        } catch (Exception ignored) {
            return null; // TODO: добавить свой эксепшн
        }
    }
}
