package nhom11.nova.ai.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import reactor.core.publisher.Flux;

/**
 * ChatModel bọc 2 model: luôn gọi primary (Gemini) trước,
 * nếu lỗi thì tự động chuyển sang fallback (Ollama).
 * Vì được đăng ký là @Primary nên mọi ChatClient / ChatClient.Builder
 * trong ứng dụng đều tự có cơ chế fallback, không cần xử lý riêng từng service.
 */
@Slf4j
public class FallbackChatModel implements ChatModel {

    private final ChatModel primary;
    private final ChatModel fallback;

    public FallbackChatModel(ChatModel primary, ChatModel fallback) {
        this.primary = primary;
        this.fallback = fallback;
    }

    @Override
    public ChatResponse call(Prompt prompt) {
        log.info("[AI] Đang gọi Groq (primary)...");
        long start = System.currentTimeMillis();
        try {
            ChatResponse res = primary.call(prompt);
            log.info("[AI] Groq OK | model={} | {}ms",
                    res.getMetadata().getModel(), System.currentTimeMillis() - start);
            return res;
        } catch (RuntimeException e) {
            log.warn("[AI] Groq LỖI sau {}ms: {} -> chuyển sang Gemini",
                    System.currentTimeMillis() - start, e.getMessage());

            long start2 = System.currentTimeMillis();
            try {
                ChatResponse res = fallback.call(forFallback(prompt));
                log.info("[AI] Gemini (fallback) OK | model={} | {}ms",
                        res.getMetadata().getModel(), System.currentTimeMillis() - start2);
                return res;
            } catch (RuntimeException e2) {
                log.error("[AI] Gemini (fallback) cũng LỖI: {}", e2.getMessage());
                throw e2;
            }
        }
    }

    @Override
    public Flux<ChatResponse> stream(Prompt prompt) {
        log.info("[AI] Đang stream từ Groq (primary)...");
        return primary.stream(prompt)
                .onErrorResume(e -> {
                    log.warn("[AI] Groq stream LỖI: {} -> chuyển sang Gemini", e.getMessage());
                    return fallback.stream(forFallback(prompt));
                });
    }

    @Override
    public ChatOptions getDefaultOptions() {
        return primary.getDefaultOptions();
    }

    /**
     * Option của Gemini (tên model, v.v.) không dùng được cho Ollama,
     * nên khi fallback chỉ giữ nội dung message và dùng option mặc định của Ollama.
     */
    private Prompt forFallback(Prompt original) {
        return new Prompt(original.getInstructions());
    }
}
