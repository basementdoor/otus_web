package otus.web.exceptions;

public class UserNotCreatedException extends RuntimeException {
    public UserNotCreatedException(String message) {
        super("User wasn't created: " + message);
    }
}
