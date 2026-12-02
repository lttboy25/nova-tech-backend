package nhom11.nova.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ChatModel bọc 2 model: luôn gọi primary (Groq) trước,
 * nếu lỗi thì tự động chuyển sang fallback (Gemini).
 * Vì được đăng ký là @Primary nên mọi ChatClient / ChatClient.Builder
 * trong ứng dụng đều tự có cơ chế fallback, không cần xử lý riêng từng service.
 */
@Slf4j
public class FallbackChatModel implements ChatModel {

    private final List<ChatModel> groqModels;
    private final ChatModel fallback;
    private final AtomicInteger current = new AtomicInteger(0);

    public FallbackChatModel(List<ChatModel> groqModels, ChatModel fallback) {
        this.groqModels = groqModels;
        this.fallback = fallback;
    }

    @Override
    public ChatResponse call(Prompt prompt) {
        int size = groqModels.size();
        int startIdx = current.get();

        for (int i = 0; i < size; i++) {
            int idx = (startIdx + i) % size;
            long start = System.currentTimeMillis();
            try {
                ChatResponse res = groqModels.get(idx).call(prompt);
                current.set(idx);
                log.info("[AI] Groq #{} OK | model={} | {}ms", idx,
                        res.getMetadata().getModel(), System.currentTimeMillis() - start);
                return res;
            } catch (RuntimeException e) {
                log.warn("[AI] Groq #{} LỖI sau {}ms: {} -> thử slot tiếp theo",
                        idx, System.currentTimeMillis() - start, e.getMessage());
            }
        }

        log.warn("[AI] Tất cả Groq đều lỗi -> chuyển sang Gemini");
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

    @Override
    public Flux<ChatResponse> stream(Prompt prompt) {
        return streamFrom(current.get(), 0, prompt);
    }

    private Flux<ChatResponse> streamFrom(int startIdx, int tried, Prompt prompt) {
        if (tried >= groqModels.size()) {
            log.warn("[AI] Tất cả Groq stream đều lỗi -> chuyển sang Gemini");
            return fallback.stream(forFallback(prompt));
        }
        int idx = (startIdx + tried) % groqModels.size();
        return groqModels.get(idx).stream(prompt)
                .doOnComplete(() -> current.set(idx))
                .onErrorResume(e -> {
                    log.warn("[AI] Groq #{} stream LỖI: {} -> thử slot tiếp theo", idx, e.getMessage());
                    return streamFrom(startIdx, tried + 1, prompt);
                });
    }

    @Override
    public ChatOptions getDefaultOptions() {
        return groqModels.get(0).getDefaultOptions();
    }

    /** Option của Groq (tên model...) không dùng được cho Gemini, nên chỉ giữ nội dung message. */
    private Prompt forFallback(Prompt original) {
        return new Prompt(original.getInstructions());
    }
}
