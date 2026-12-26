package otus.api.mapper;

import lombok.experimental.UtilityClass;
import otus.api.dto.user.UserDTO;
import otus.api.model.User;

@UtilityClass
public class UserMapper {

    public User toUser(UserDTO userDTO, String token) {
        return User.builder()
                .username(userDTO.getUsername())
                .password(userDTO.getPassword())
                .email(userDTO.getEmail())
                .token(token)
                .build();
    }
}
