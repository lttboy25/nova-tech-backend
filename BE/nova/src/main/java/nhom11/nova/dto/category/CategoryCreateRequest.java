package nhom11.nova.dto.category;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import nhom11.nova.enums.CategoryStatus;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class CategoryCreateRequest {
    private String categoryName;
    private String description;
    private CategoryStatus status;

}
