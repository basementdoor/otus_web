package otus.web.prepare;

import java.io.IOException;

public class UsersPrepareAPI extends AbstractRestClient {

    public void registerUser(User user) throws IOException, InterruptedException {
        String body = "{username: \"%s\", email: \"%s\", password: \"%s\"}".formatted(user.getUsername(),
                user.getEmail(), user.getPassword());
        this.post("/api/auth/register", body);
    }


}
