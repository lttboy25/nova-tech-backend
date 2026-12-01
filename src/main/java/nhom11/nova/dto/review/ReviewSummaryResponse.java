package nhom11.nova.dto.review;

import lombok.Builder;
import lombok.Getter;

import java.util.Map;

/** Tổng hợp đánh giá của 1 sản phẩm: điểm trung bình, tổng số và số lượng theo từng mức sao. */
@Getter
@Builder
public class ReviewSummaryResponse {
    private Double averageRating;          // làm tròn 1 chữ số, null nếu chưa có đánh giá
    private long reviewCount;
    private Map<Integer, Long> ratingCounts; // {5: 10, 4: 3, 3: 0, 2: 0, 1: 1}
}
