package otus.web.factory;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import otus.web.eceptions.BrowserNotSupportedException;
import otus.web.factory.settings.BrowserChromeOptions;

public class WebDriverFactory {

    private final String browserName = System.getProperty("browser.name");

    public WebDriver create() {
        switch (browserName) {
            case "chrome" -> {
                ChromeOptions browserOptions = (ChromeOptions) new BrowserChromeOptions().settings();
                WebDriverManager.chromedriver().setup();
                return new ChromeDriver(browserOptions);
            }
        }

        throw new BrowserNotSupportedException(browserName);
    }
}
