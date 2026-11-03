/*
 * @ (#) ProductImageResponse.java       1.0
 *
 * Copyright (c) 2026 IUH. All rights reserved
 */
package nhom11.nova.dto.product;


import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

/*
 * @description:
 * @author: Duc Thuan
 * @date: 27/9/2026
 * @version:    1.0
 * @created:
 */
@Builder
@Getter
public class ProductImageResponse {
    private UUID imageId;
    private String imageUrl;
    private String publicId;
    private Boolean isPrimary;
}
