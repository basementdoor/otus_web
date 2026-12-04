package otus.web.prepare;

import org.openqa.selenium.json.Json;
import otus.web.exceptions.UserNotCreatedException;

import java.io.IOException;
import java.net.http.HttpClient;
import java.util.Map;

public class UsersPrepareAPI extends AbstractRestClient {

    public UsersPrepareAPI() {}

    public UsersPrepareAPI(HttpClient client) {
        super(client);
    }

    public String login(User user) throws IOException, InterruptedException {
        String body = postJson("/api/auth/login", Map.of(
                "username", user.getUsername(),
                "password", user.getPassword()), null);
        return requiredString(body, "token");
    }

    public void registerUser(User user) throws IOException, InterruptedException {
        String body = new Json().toJson(Map.of(
                "username", user.getUsername(),
                "email", user.getEmail(),
                "password", user.getPassword()));
        int status = post("/api/auth/register", body).statusCode();
        if (status < 200 || status >= 300) {
            throw new UserNotCreatedException("Не удалось зарегистрировать пользователя. HTTP " + status);
        }
    }


}
