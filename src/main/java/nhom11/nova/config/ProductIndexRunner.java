package nhom11.nova.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nhom11.nova.service.impl.ProductIngestionServiceImpl;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
@Slf4j
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.ai.index-on-startup", havingValue = "true")
public class ProductIndexRunner {

    private final ProductIngestionServiceImpl ingestionService;

    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        // chạy nền: server vẫn khởi động bình thường, không phải chờ nạp xong
        CompletableFuture.runAsync(() -> {
            try {
                int n = ingestionService.indexMissing();
                log.info("AI auto-index: đã nạp {} sản phẩm mới", n);
            } catch (Exception e) {
                log.warn("AI auto-index lỗi, app vẫn chạy: {}", e.getMessage());
            }
        });
    }
}
