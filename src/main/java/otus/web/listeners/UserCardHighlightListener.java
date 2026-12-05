package otus.web.listeners;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.events.WebDriverListener;

public class UserCardHighlightListener implements WebDriverListener {

    private final JavascriptExecutor javascript;

    public UserCardHighlightListener(JavascriptExecutor javascript) {
        this.javascript = javascript;
    }

    @Override
    public void beforeClick(WebElement element) {
        javascript.executeAsyncScript("""
                const link = arguments[0];
                const done = arguments[arguments.length - 1];
                const card = link.closest('.card');
                if (!card || !link.matches("a[href^='/users/'][href$='/wishlists']")) {
                    done();
                    return;
                }

                link.scrollIntoView({block: 'center', behavior: 'instant'});
                card.style.outline = '3px solid red';
                window.setTimeout(done, 150);
                """, element);
    }
}
