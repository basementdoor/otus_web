package otus.api.model;

import lombok.*;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Gift {
    private String id;
    private String name;
    private String description;
    private String imageUrl;
    private String storeUrl;
    private long price;
    private boolean reserved;
    private String wishlistId;
}
