package otus.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GiftDTO {

    private String description;
    private String imageUrl;
    private String name;
    private long price;
    private boolean reserved;
    private String storeUrl;
}
