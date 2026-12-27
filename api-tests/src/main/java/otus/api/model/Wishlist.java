package otus.api.model;

import lombok.*;

import java.util.List;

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
    private List<Gift> gifts;
}
