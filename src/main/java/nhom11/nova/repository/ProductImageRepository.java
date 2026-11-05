/*
 * @ (#) ProductImageRepository.java       1.0
 *
 * Copyright (c) 2026 IUH. All rights reserved
 */

package nhom11.nova.repository;

/*
 * @description:
 * @author: Duc Thuan
 * @date: 27/9/2026
 * @version:    1.0
 * @created:
 */

import nhom11.nova.entity.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductImageRepository extends JpaRepository<ProductImage, UUID> {
    List<ProductImage> findByProduct_ProductId(UUID productId);
    long countByProduct_ProductId(UUID productId);
    Optional<ProductImage> findByProduct_ProductIdAndIsPrimaryTrue(UUID productId);
    Optional<ProductImage> findFirstByProduct_ProductId(UUID productId);
    List<ProductImage> findByProduct_ProductIdOrderByIsPrimaryDesc(UUID productId);
}
