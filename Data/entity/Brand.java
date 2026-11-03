package nhom11.nova.entity;

import jakarta.persistence.*;
import lombok.*;
import nhom11.nova.enums.BrandStatus;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "brands")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Brand {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID brandId;

    @Column(nullable = false, unique = true)
    private String brandName;

    private String logo;

    private String description;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private BrandStatus brandStatus;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public void activate() {
        this.brandStatus = BrandStatus.ACTIVE;
    }

    public void deactivate() {
        this.brandStatus = BrandStatus.INACTIVE;
    }
}