package otus.web.eceptions;

public class BrowserNotSupportedException extends RuntimeException {
    public BrowserNotSupportedException(String browserName) {
        super("Browser %s is not supported".formatted(browserName));
    }
}
