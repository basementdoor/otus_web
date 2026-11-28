package otus.web.components;

import org.openqa.selenium.WebDriver;
import otus.web.annotations.Component;

@Component("css:[data-qa='Feature']")
public class FeatureComponent extends AbstractComponent {

    public FeatureComponent(WebDriver driver) {
        super(driver);
    }
}
