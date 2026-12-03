package nhom11.nova.config.ai;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

/**
 * Một cuộc trò chuyện với AI = 1 document; tin nhắn nằm trong MẢNG theo đúng thứ tự gửi.
 * _id = khóa hội thoại (email|conversationId). Mongo tự xóa sau 7 ngày không hoạt động.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Document("ai_conversations")
public class AiConversationDocument {

    @Id
    private String id;

    private List<Item> messages;

    @Indexed(expireAfter = "7d")
    private Instant updatedAt;

    /** type: USER | ASSISTANT | SYSTEM */
    public record Item(String type, String content) {}
}
