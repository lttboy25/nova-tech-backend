package nhom11.nova.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.PageResponse;
import nhom11.nova.dto.auth.response.Response;
import nhom11.nova.dto.review.MyReviewStatusResponse;
import nhom11.nova.dto.review.ReviewRequest;
import nhom11.nova.dto.review.ReviewResponse;
import nhom11.nova.dto.review.ReviewSummaryResponse;
import nhom11.nova.service.ReviewService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.UUID;

/**
 * Đánh giá sản phẩm.
 *  GET    /reviews?keyword=&rating=&page=&size=             Manager
 *  GET    /reviews/product/{productId}?rating=&page=&size=  công khai
 *  GET    /reviews/product/{productId}/summary              công khai
 *  GET    /reviews/me/product/{productId}                   đã đăng nhập
 *  POST   /reviews/product/{productId}                      Customer đã nhận hàng
 *  PUT    /reviews/{reviewId}                               chủ đánh giá
 *  DELETE /reviews/{reviewId}                               chủ đánh giá hoặc Manager
 */
@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    public Response<PageResponse<ReviewResponse>> search(@RequestParam(required = false) String keyword,
                                                         @RequestParam(required = false) Integer rating,
                                                         @RequestParam(defaultValue = "0") int page,
                                                         @RequestParam(defaultValue = "20") int size) {
        return Response.success("Lấy danh sách đánh giá thành công", reviewService.searchReviews(keyword, rating, page, size));
    }

    @GetMapping("/product/{productId}")
    public Response<PageResponse<ReviewResponse>> getReviews(@PathVariable UUID productId,
                                                             @RequestParam(required = false) Integer rating,
                                                             @RequestParam(defaultValue = "0") int page,
                                                             @RequestParam(defaultValue = "5") int size) {
        return Response.success("Lấy danh sách đánh giá thành công",
                reviewService.getReviews(productId, rating, page, size));
    }

    @GetMapping("/product/{productId}/summary")
    public Response<ReviewSummaryResponse> getSummary(@PathVariable UUID productId) {
        return Response.success("Lấy tổng hợp đánh giá thành công", reviewService.getSummary(productId));
    }

    @GetMapping("/me/product/{productId}")
    public Response<MyReviewStatusResponse> getMyStatus(Principal principal, @PathVariable UUID productId) {
        return Response.success("Lấy trạng thái đánh giá thành công",
                reviewService.getMyStatus(principal.getName(), productId));
    }

    @PostMapping("/product/{productId}")
    public Response<ReviewResponse> create(Principal principal, @PathVariable UUID productId,
                                           @Valid @RequestBody ReviewRequest request) {
        return Response.success("Đã gửi đánh giá", reviewService.createReview(principal.getName(), productId, request));
    }

    @PutMapping("/{reviewId}")
    public Response<ReviewResponse> update(Principal principal, @PathVariable UUID reviewId,
                                           @Valid @RequestBody ReviewRequest request) {
        return Response.success("Đã cập nhật đánh giá", reviewService.updateReview(principal.getName(), reviewId, request));
    }

    @DeleteMapping("/{reviewId}")
    public Response<Void> delete(Principal principal, @PathVariable UUID reviewId) {
        reviewService.deleteReview(principal.getName(), reviewId);
        return Response.success("Đã xóa đánh giá", null);
    }
}
