package otus.web.exceptions;

public class UnsupportedLocatorStrategyException extends RuntimeException {
    public UnsupportedLocatorStrategyException(String strategy) {
        super("Unsupported locator strategy: '%s'".formatted(strategy));
    }
}
