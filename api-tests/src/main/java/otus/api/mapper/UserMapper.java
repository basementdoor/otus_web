package otus.api.mapper;

import lombok.experimental.UtilityClass;
import otus.api.dto.UserDTO;
import otus.api.model.User;

@UtilityClass
public class UserMapper {

    public User toUser(UserDTO userDTO, String token, String userId, String wishlistId) {
        return User.builder()
                .id(userId)
                .username(userDTO.getUsername())
                .password(userDTO.getPassword())
                .email(userDTO.getEmail())
                .token(token)
                .initialWishListId(wishlistId)
                .build();
    }
}
