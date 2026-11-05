package nhom11.nova.entity;

import jakarta.persistence.*;
import lombok.*;
import nhom11.nova.enums.CategoryStatus;

import java.time.LocalDate;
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
@Table(name = "categories")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID categoryId;

    private String categoryName;

    private String description;

    @Enumerated(EnumType.STRING)
    private CategoryStatus status;

    private LocalDate createAt;
    private LocalDate updateAt;

    @OneToMany(mappedBy = "category")
    private List<Product> products;
}
