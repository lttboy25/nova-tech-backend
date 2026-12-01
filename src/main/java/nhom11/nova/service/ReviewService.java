package nhom11.nova.service;

import nhom11.nova.dto.PageResponse;
import nhom11.nova.dto.review.MyReviewStatusResponse;
import nhom11.nova.dto.review.ReviewRequest;
import nhom11.nova.dto.review.ReviewResponse;
import nhom11.nova.dto.review.ReviewSummaryResponse;

import java.util.UUID;

public interface ReviewService {

    /** Manager: danh sách mọi đánh giá */
    PageResponse<ReviewResponse> searchReviews(String keyword, Integer rating, int page, int size);

    PageResponse<ReviewResponse> getReviews(UUID productId, Integer rating, int page, int size);

    ReviewSummaryResponse getSummary(UUID productId);

    MyReviewStatusResponse getMyStatus(String email, UUID productId);

    ReviewResponse createReview(String email, UUID productId, ReviewRequest request);

    ReviewResponse updateReview(String email, UUID reviewId, ReviewRequest request);

    void deleteReview(String email, UUID reviewId);
}
