package nhom11.nova.entity;

import jakarta.persistence.*;
import lombok.*;
import nhom11.nova.enums.BrandStatus;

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
@Table(name = "brands")
public class Brand {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID brandId;

    private String brandName;

    private String logo;

    private String description;

    @Enumerated(EnumType.STRING)
    private BrandStatus brandStatus;

    @OneToMany(mappedBy = "brand")
    private List<Product> products;

    public void activate() {
        this.brandStatus = BrandStatus.ACTIVE;
    }

    public void deactivate() {
        this.brandStatus = BrandStatus.INACTIVE;
    }
}
