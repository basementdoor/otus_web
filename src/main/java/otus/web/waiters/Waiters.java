package otus.web.waiters;

import lombok.AllArgsConstructor;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

@AllArgsConstructor
public class Waiters {

    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(10);

    private WebDriver driver;

    public boolean waitForCondition(ExpectedCondition condition, Duration timeout) {
        try {
            new WebDriverWait(driver, timeout).until(condition);
            return true;
        } catch (TimeoutException ignored) {
            return false;
        }
    }

    public boolean waitForCondition(ExpectedCondition condition) {
        return waitForCondition(condition, DEFAULT_TIMEOUT);
    }

    public boolean waitForElementVisible(By locator) {
        return waitForElementVisible(locator, DEFAULT_TIMEOUT);
    }

    public boolean waitForElementVisible(By locator, Duration timeout) {
        return waitForCondition(ExpectedConditions.visibilityOfElementLocated(locator), timeout);
    }

    public boolean waitForElementVisible(WebElement element) {
        return waitForElementVisible(element, DEFAULT_TIMEOUT);
    }

    public boolean waitForElementVisible(WebElement element, Duration timeout) {
        return waitForCondition(ExpectedConditions.visibilityOf(element), timeout);
    }

    public boolean waitForElementPresent(By locator) {
        return waitForElementPresent(locator, DEFAULT_TIMEOUT);
    }

    public boolean waitForElementPresent(By locator, Duration timeout) {
        return waitForCondition(ExpectedConditions.presenceOfElementLocated(locator), timeout);
    }

}
