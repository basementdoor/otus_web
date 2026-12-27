package otus.web.prepare;

import com.github.javafaker.Faker;
import lombok.Getter;

@Getter
public class User {

    private final Faker faker = new Faker();

    private String username;
    private String password;
    private String email;

    public User() {
        this.username = faker.name().username();
        this.password = faker.internet().password(9, 12);
        this.email = faker.internet().emailAddress();
    }
}
