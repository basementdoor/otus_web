package otus.web;

import com.google.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import otus.web.extensions.UIExtension;
import otus.web.prepare.User;

@ExtendWith(UIExtension.class)
public class FindAndHighlightUserTest {

    @Inject
    private User user;

    @Test
    public void findAndHighlightUserTest() {

    }
}
