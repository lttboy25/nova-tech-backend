package nhom11.nova.dto.category;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class CategoryUpdateInfoRequest {
    private UUID cateId;
    private String categoryName;
    private String description;

}
