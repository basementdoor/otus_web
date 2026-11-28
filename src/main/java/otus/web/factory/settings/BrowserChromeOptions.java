package otus.web.factory.settings;

import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.AbstractDriverOptions;

public class BrowserChromeOptions implements IBrowserSettings {

    @Override
    public AbstractDriverOptions settings(String... additionalSettings) {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-fullscreen");

        return options;
    }
}
