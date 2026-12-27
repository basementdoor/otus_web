package otus.api.extensions;

import com.google.inject.Guice;
import com.google.inject.Injector;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import otus.api.enums.Users;
import otus.api.model.User;
import otus.api.modules.guice.GuiceAPIModule;
import otus.api.services.CreatedResources;

/** Общие пользователи живут до конца прогона, отдельный набор сервисов создаётся для каждого теста. */
public class APIExtension implements BeforeAllCallback, BeforeEachCallback {
    private static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create(APIExtension.class);

    @Override
    public void beforeAll(ExtensionContext context) {
        ExtensionContext.Store root = context.getRoot().getStore(NAMESPACE);
        UserFixtures fixtures = root.computeIfAbsent(UserFixtures.class, key -> {
            Injector injector = Guice.createInjector();
            root.put(CreatedResources.class, injector.getInstance(CreatedResources.class));
            return injector.getInstance(UserFixtures.class);
        }, UserFixtures.class);

        for (Users role : Users.values()) {
            root.computeIfAbsent(role, fixtures::prepareUser, User.class);
        }
    }

    @Override
    public void beforeEach(ExtensionContext context) {
        ExtensionContext.Store root = context.getRoot().getStore(NAMESPACE);
        Injector injector = Guice.createInjector(new GuiceAPIModule(root));

        context.getStore(NAMESPACE).put(CreatedResources.class, injector.getInstance(CreatedResources.class));
        injector.injectMembers(context.getRequiredTestInstance());
    }
}
