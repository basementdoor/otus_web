package otus.web.modules.guice;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import otus.web.exceptions.UserNotCreatedException;
import otus.web.prepare.User;
import otus.web.prepare.UsersPrepareAPI;

public class CommonModule extends AbstractModule {

    @Provides
    @Singleton
    public User getUser() {
        User user = new User();
        try {
            new UsersPrepareAPI().registerUser(user);
        } catch (Exception exception) {
            throw new UserNotCreatedException(exception.getMessage());
        }
        return user;
    }
}
