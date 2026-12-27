package otus.api.modules.guice;

import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import java.util.EnumMap;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtensionContext;
import otus.api.enums.Users;
import otus.api.model.User;

/** Привязывает пользователей из общего контекста JUnit к именам из @Named. */
public final class GuiceAPIModule extends AbstractModule {
    private final Map<Users, User> users = new EnumMap<>(Users.class);

    public GuiceAPIModule(ExtensionContext.Store store) {
        for (Users role : Users.values()) {
            users.put(role, store.get(role, User.class));
        }
    }

    @Override
    protected void configure() {
        users.forEach((role, user) -> bind(User.class)
                .annotatedWith(Names.named(role.getValue()))
                .toInstance(user));
    }
}
