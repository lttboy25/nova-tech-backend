package nhom11.nova.dto.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import nhom11.nova.enums.CategoryStatus;
import nhom11.nova.util.PatternUtils;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class CategoryCreateRequest {
    @NotBlank(message = "CATEGORY_NAME_REQUIRED")
    @Size(min = 3, max = 255, message = "CATEGORY_NAME_INVALID_LENGTH")
    @Pattern(regexp = PatternUtils.CATEGORY_NAME_PATTERN, message = "CATEGORY_NAME_INVALID")
    private String categoryName;

    @Size(max = 1000, message = "CATEGORY_DESCRIPTION_INVALID_LENGTH")
    private String description;

}
