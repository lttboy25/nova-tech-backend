package nhom11.nova.category.dto;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import nhom11.nova.enums.CategoryStatus;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class CategoryUpdateInfoRequest {
    private UUID cateId;
    private String categoryName;
    private String description;

}
