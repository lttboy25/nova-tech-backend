package nhom11.nova.config.ai;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.mongodb.core.MongoTemplate;

/**
 * Bộ nhớ chat AI: giữ 20 tin gần nhất mỗi hội thoại, lưu bằng OrderedMongoChatMemoryRepository
 * (đúng thứ tự). @Primary để dùng thay cho repository / ChatMemory Spring AI tự cấu hình.
 */
@Configuration
public class ChatMemoryConfig {

    private static final int MAX_MESSAGES = 20;

    @Bean
    @Primary
    public ChatMemoryRepository orderedChatMemoryRepository(MongoTemplate mongoTemplate) {
        return new OrderedMongoChatMemoryRepository(mongoTemplate);
    }

    @Bean
    @Primary
    public ChatMemory chatMemory(ChatMemoryRepository orderedChatMemoryRepository) {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(orderedChatMemoryRepository)
                .maxMessages(MAX_MESSAGES)
                .build();
    }
}
