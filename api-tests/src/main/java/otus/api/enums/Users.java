package otus.api.enums;


import lombok.Getter;

@Getter
public enum Users {
    FIRST_USER("firstUser"),
    SECOND_USER("secondUser");

    private final String value;

    Users(String value) {
        this.value = value;
    }

}
