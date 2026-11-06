package nhom11.nova.dto.category;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import nhom11.nova.enums.CategoryStatus;

import java.time.LocalDate;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class CategoryResponse {
    private UUID categoryId;
    private String categoryName;
    private String description;
    private CategoryStatus status;
    private Long productCount;
    private LocalDate createAt;
    private LocalDate updateAt;
}
