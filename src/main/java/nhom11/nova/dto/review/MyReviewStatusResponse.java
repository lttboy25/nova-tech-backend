package nhom11.nova.dto.review;

import lombok.Builder;
import lombok.Getter;

/** Trạng thái đánh giá của người đang đăng nhập với 1 sản phẩm. */
@Getter
@Builder
public class MyReviewStatusResponse {
    private boolean canReview;      // được viết đánh giá mới
    private String reason;          // lý do khi không được viết (hiển thị cho khách)
    private ReviewResponse myReview; // đánh giá đã viết (nếu có) để sửa / xóa
}
