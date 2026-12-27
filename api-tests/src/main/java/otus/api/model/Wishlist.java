package otus.api.model;

import lombok.*;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Wishlist {
    private String id;
    private String title;
    private String description;
    private String ownerId;
}
