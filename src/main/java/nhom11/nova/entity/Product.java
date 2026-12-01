package nhom11.nova.entity;

import jakarta.persistence.*;
import lombok.*;
import nhom11.nova.enums.ProductStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 08/09/2026
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID productId;

    private String name;

    private String description;

    // Thông số kỹ thuật lưu dạng JSON {"Tên thông số": "Giá trị"}, giữ nguyên thứ tự hiển thị
    @Column(name = "specifications", columnDefinition = "TEXT")
    private String specifications;

    private BigDecimal price;

    @Builder.Default
    private Integer stock = 0;

    // Số biến thể đang bán (màu, dung lượng...). > 0 thì khách phải chọn biến thể khi mua;
    // lưu sẵn để trang danh sách biết mà không phải đếm lại.
    @Builder.Default
    @Column(name = "variant_count", columnDefinition = "INT NOT NULL DEFAULT 0")
    private Integer variantCount = 0;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    private ProductStatus status;

    @Builder.Default
    @OneToMany(
            mappedBy = "product",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<ProductImage> images = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "brand_id")
    private Brand brand;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    @PrePersist
    protected void onCreate(){
        if(this.createdAt == null) this.createdAt = LocalDateTime.now();
    }

    public void updateStock(Integer quantity) {
        if (quantity == null) {
            throw new IllegalArgumentException("Quantity cannot be null");
        }

        if (stock + quantity < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }

        this.stock += quantity;
    }

    public boolean hasVariants() {
        return variantCount != null && variantCount > 0;
    }

    public void activate() {
        this.status = ProductStatus.ACTIVE;
    }

    public void deactivate() {
        this.status = ProductStatus.INACTIVE;
    }

    public void updateStockProduct(Integer quantity) {
        if (quantity == null) throw new IllegalArgumentException("Quantity cannot be null");
        if (stock + quantity < 0) throw new IllegalArgumentException("Stock cannot be negative");
        this.stock += quantity;
    }
}
