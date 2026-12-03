package nhom11.nova.config.ai;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Thay cho MongoChatMemoryRepository mặc định của Spring AI 1.1.x.
 * Bản mặc định: mỗi lần lưu xóa hết rồi chèn lại từng tin với timestamp = Instant.now() (gần như trùng nhau),
 * khi đọc chỉ sắp theo timestamp -> thứ tự tin nhắn không xác định (xáo trộn), cửa sổ 20 tin có thể cắt nhầm tin mới nhất.
 * Bản này lưu cả hội thoại trong 1 document (mảng giữ đúng thứ tự), ghi đè nguyên tử bằng save().
 */
@RequiredArgsConstructor
public class OrderedMongoChatMemoryRepository implements ChatMemoryRepository {

    private final MongoTemplate mongoTemplate;

    @Override
    public List<String> findConversationIds() {
        return mongoTemplate.findDistinct(new Query(), "_id", AiConversationDocument.class, String.class);
    }

    @Override
    public List<Message> findByConversationId(String conversationId) {
        AiConversationDocument doc = mongoTemplate.findById(conversationId, AiConversationDocument.class);
        if (doc == null || doc.getMessages() == null) return List.of();
        return doc.getMessages().stream().map(OrderedMongoChatMemoryRepository::toMessage).filter(Objects::nonNull).toList();
    }

    @Override
    public void saveAll(String conversationId, List<Message> messages) {
        List<AiConversationDocument.Item> items = messages.stream()
                .filter(m -> m.getMessageType() == MessageType.USER
                        || m.getMessageType() == MessageType.ASSISTANT
                        || m.getMessageType() == MessageType.SYSTEM)
                .map(m -> new AiConversationDocument.Item(m.getMessageType().name(), m.getText()))
                .toList();
        mongoTemplate.save(new AiConversationDocument(conversationId, items, Instant.now()));
    }

    @Override
    public void deleteByConversationId(String conversationId) {
        mongoTemplate.remove(Query.query(Criteria.where("_id").is(conversationId)), AiConversationDocument.class);
    }

    private static Message toMessage(AiConversationDocument.Item item) {
        String text = item.content() == null ? "" : item.content();
        return switch (item.type()) {
            case "USER" -> new UserMessage(text);
            case "ASSISTANT" -> new AssistantMessage(text);
            case "SYSTEM" -> new SystemMessage(text);
            default -> null;
        };
    }
}
