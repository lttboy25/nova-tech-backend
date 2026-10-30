package nhom11.nova.dto.category;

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
public class CategoryUpdateStatus {
    private UUID cateId;
    private CategoryStatus status;
}
