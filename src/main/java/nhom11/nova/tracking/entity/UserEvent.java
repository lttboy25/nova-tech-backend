package nhom11.nova.tracking.entity;

import org.springframework.data.annotation.Id;
import lombok.*;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.Instant;

@org.springframework.data.mongodb.core.mapping.Document("user_events")
@CompoundIndex(def = "{'type': 1, 'createdAt': -1, 'productId': 1}")
@CompoundIndex(def = "{'userId': 1, 'createdAt': -1}")
@CompoundIndex(def = "{'visitorId': 1, 'createdAt': -1}")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserEvent {
    @Id
    private String id;
    private String type;        // VIEW_PRODUCT | SEARCH | ADD_TO_CART
    private String visitorId;   // id ẩn danh do FE sinh
    private String userId;      // lấy từ JWT ở backend, KHÔNG tin client
    private String productId;
    private String query;       // đã trim + lowercase
    private Integer resultCount;   // chỉ dùng cho SEARCH
    private String source;         // home | search | category | detail | trending
    @Indexed(expireAfter = "90d")   // TTL: Mongo tự xóa sự kiện cũ sau 90 ngày (phải đặt trên trường thời gian)
    private Instant createdAt;
}