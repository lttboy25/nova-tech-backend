package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.PageResponse;
import nhom11.nova.dto.review.MyReviewStatusResponse;
import nhom11.nova.dto.review.ReviewRequest;
import nhom11.nova.dto.review.ReviewResponse;
import nhom11.nova.dto.review.ReviewSummaryResponse;
import nhom11.nova.entity.Product;
import nhom11.nova.entity.Review;
import nhom11.nova.entity.User;
import nhom11.nova.enums.OrderStatus;
import nhom11.nova.enums.UserRole;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import nhom11.nova.repository.ProductRepository;
import nhom11.nova.repository.ReviewRepository;
import nhom11.nova.repository.UserRepository;
import nhom11.nova.service.ReviewService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Nghiệp vụ đánh giá sản phẩm:
 * - Ai cũng xem được danh sách và điểm trung bình.
 * - Chỉ Customer đã NHẬN HÀNG (đơn DELIVERED có sản phẩm đó) mới được đánh giá.
 * - Mỗi khách 1 đánh giá / sản phẩm; tự sửa hoặc xóa được đánh giá của mình.
 * - Manager xóa được mọi đánh giá (kiểm duyệt nội dung).
 */
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private static final int MAX_PAGE_SIZE = 50;

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> getReviews(UUID productId, Integer rating, int page, int size) {
        ensureProductExists(productId);
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Review> result = (rating != null && rating >= 1 && rating <= 5)
                ? reviewRepository.findByProduct_ProductIdAndRating(productId, rating, pageable)
                : reviewRepository.findByProduct_ProductId(productId, pageable);
        return PageResponse.from(result.map(this::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> searchReviews(String keyword, Integer rating, int page, int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        String kw = (keyword == null || keyword.isBlank()) ? null : "%" + keyword.trim().toLowerCase() + "%";
        Integer star = (rating != null && rating >= 1 && rating <= 5) ? rating : null;
        return PageResponse.from(reviewRepository.search(star, kw, pageable).map(r -> toResponse(r, true)));
    }

    @Override
    @Transactional(readOnly = true)
    public ReviewSummaryResponse getSummary(UUID productId) {
        ensureProductExists(productId);
        return summarize(productId);
    }

    private ReviewSummaryResponse summarize(UUID productId) {
        Map<Integer, Long> counts = new LinkedHashMap<>();
        for (int star = 5; star >= 1; star--) counts.put(star, 0L);

        long total = 0;
        long sum = 0;
        for (Object[] row : reviewRepository.countByRating(productId)) {
            int star = ((Number) row[0]).intValue();
            long n = ((Number) row[1]).longValue();
            counts.put(star, n);
            total += n;
            sum += (long) star * n;
        }
        Double average = total == 0 ? null : Math.round(sum * 10.0 / total) / 10.0;
        return ReviewSummaryResponse.builder()
                .averageRating(average)
                .reviewCount(total)
                .ratingCounts(counts)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public MyReviewStatusResponse getMyStatus(String email, UUID productId) {
        ensureProductExists(productId);
        User user = findUser(email);

        var existing = reviewRepository.findByProduct_ProductIdAndUser_Id(productId, user.getId());
        if (existing.isPresent()) {
            return MyReviewStatusResponse.builder()
                    .canReview(false)
                    .reason("Bạn đã đánh giá sản phẩm này")
                    .myReview(toResponse(existing.get()))
                    .build();
        }
        if (user.getRole() == UserRole.MANAGER) {
            return MyReviewStatusResponse.builder().canReview(false)
                    .reason("Tài khoản quản lý không viết đánh giá").build();
        }
        if (!reviewRepository.hasPurchased(user.getId(), productId, OrderStatus.DELIVERED)) {
            return MyReviewStatusResponse.builder().canReview(false)
                    .reason("Bạn cần mua và nhận sản phẩm này trước khi đánh giá").build();
        }
        return MyReviewStatusResponse.builder().canReview(true).build();
    }

    @Override
    @Transactional
    public ReviewResponse createReview(String email, UUID productId, ReviewRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        User user = findUser(email);

        if (user.getRole() != UserRole.CUSTOMER) {
            throw new AppException(ErrorCode.REVIEW_ACCESS_DENIED, "Chỉ khách hàng mới được viết đánh giá");
        }
        if (reviewRepository.existsByProduct_ProductIdAndUser_Id(productId, user.getId())) {
            throw new AppException(ErrorCode.REVIEW_ALREADY_EXISTS);
        }
        if (!reviewRepository.hasPurchased(user.getId(), productId, OrderStatus.DELIVERED)) {
            throw new AppException(ErrorCode.REVIEW_NOT_PURCHASED);
        }

        Review review = Review.builder()
                .product(product)
                .user(user)
                .rating(request.rating())
                .comment(clean(request.comment()))
                .build();
        return toResponse(reviewRepository.save(review));
    }

    @Override
    @Transactional
    public ReviewResponse updateReview(String email, UUID reviewId, ReviewRequest request) {
        Review review = findReview(reviewId);
        User user = findUser(email);
        if (!review.getUser().getId().equals(user.getId())) {
            throw new AppException(ErrorCode.REVIEW_ACCESS_DENIED);
        }
        review.setRating(request.rating());
        review.setComment(clean(request.comment()));
        return toResponse(reviewRepository.save(review));
    }

    @Override
    @Transactional
    public void deleteReview(String email, UUID reviewId) {
        Review review = findReview(reviewId);
        User user = findUser(email);
        boolean owner = review.getUser().getId().equals(user.getId());
        if (!owner && user.getRole() != UserRole.MANAGER) {
            throw new AppException(ErrorCode.REVIEW_ACCESS_DENIED);
        }
        reviewRepository.delete(review);
    }

    // ---------------------------------------------------------------------

    private void ensureProductExists(UUID productId) {
        if (!productRepository.existsById(productId)) {
            throw new AppException(ErrorCode.PRODUCT_NOT_FOUND);
        }
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
    }

    private Review findReview(UUID reviewId) {
        return reviewRepository.findById(reviewId)
                .orElseThrow(() -> new AppException(ErrorCode.REVIEW_NOT_FOUND));
    }

    private static String clean(String comment) {
        if (comment == null) return null;
        String c = comment.trim();
        return c.isEmpty() ? null : c;
    }

    private ReviewResponse toResponse(Review r) {
        return toResponse(r, false);
    }

    /** forManager = true: kèm email khách (trang quản trị); trang công khai không lộ email */
    private ReviewResponse toResponse(Review r, boolean forManager) {
        User u = r.getUser();
        return ReviewResponse.builder()
                .reviewId(r.getReviewId())
                .productId(r.getProduct().getProductId())
                .productName(r.getProduct().getName())
                .userEmail(forManager ? u.getEmail() : null)
                .userId(u.getId())
                .userName(u.getFullName() == null || u.getFullName().isBlank() ? "Khách hàng" : u.getFullName())
                .userAvatar(u.getAvatar())
                .rating(r.getRating())
                .comment(r.getComment())
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }
}
