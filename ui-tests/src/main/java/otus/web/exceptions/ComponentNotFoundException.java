package otus.web.exceptions;

public class ComponentNotFoundException extends RuntimeException {
    public ComponentNotFoundException(String message) {
        super("Component not found: " + message);
    }
}
