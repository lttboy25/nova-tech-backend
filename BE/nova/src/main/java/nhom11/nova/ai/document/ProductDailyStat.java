package nhom11.nova.ai.document;

import jakarta.persistence.Id;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document("product_daily_stats")
public class ProductDailyStat {
    @Id
    private String id;        // productId_yyyy-MM-dd
    private String productId;
    private String day;           // ISO, so sánh chuỗi được
    private int views, carts, orders;
}
