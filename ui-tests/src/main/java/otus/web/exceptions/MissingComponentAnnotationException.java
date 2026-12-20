package otus.web.exceptions;

public class MissingComponentAnnotationException extends RuntimeException {
    public MissingComponentAnnotationException(Class clazz) {
        super("Class '%s' is not annotated with @Component"
                .formatted(clazz.getName()));
    }
}
