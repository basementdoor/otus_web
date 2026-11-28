package otus.web.eceptions;

public class UnsupportedLocatorStrategyException extends RuntimeException {
    public UnsupportedLocatorStrategyException(String strategy) {
        super("Unsupported locator strategy: '%s'".formatted(strategy));
    }
}
