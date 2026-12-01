package nhom11.nova.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Biến thể (phiên bản) của sản phẩm, ví dụ "Đen / 32GB".
 * Mỗi biến thể có giá, tồn kho, mã SKU và ảnh riêng.
 * Khi sản phẩm có biến thể: tồn kho của Product = tổng tồn kho các biến thể đang bán,
 * giá của Product = giá thấp nhất trong các biến thể đang bán (giá "từ ..." ở trang danh sách).
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "product_variants",
        indexes = @Index(name = "idx_variant_product", columnList = "product_id"))
public class ProductVariant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "variant_id")
    private UUID variantId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    /** Tên hiển thị, ví dụ "Đen / 32GB" */
    @Column(nullable = false, length = 150)
    private String name;

    /** Thuộc tính dạng JSON {"Màu sắc": "Đen", "Dung lượng": "32GB"} để khách chọn theo từng nhóm */
    @Column(columnDefinition = "TEXT")
    private String options;

    @Column(length = 64)
    private String sku;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal price;

    @Builder.Default
    @Column(nullable = false)
    private Integer stock = 0;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    /** false = ngừng bán biến thể này (vẫn giữ để đơn hàng cũ hiển thị đúng) */
    @Builder.Default
    @Column(nullable = false)
    private Boolean active = true;

    @Builder.Default
    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }

    public boolean isSellable() {
        return Boolean.TRUE.equals(active) && stock != null && stock > 0;
    }

    public void updateStock(int delta) {
        if (stock + delta < 0) throw new IllegalArgumentException("Stock cannot be negative");
        stock += delta;
    }
}
