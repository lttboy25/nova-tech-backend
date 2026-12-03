package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nhom11.nova.dto.ai.ProductChangedEvent;
import nhom11.nova.enums.ProductStatus;
import nhom11.nova.repository.ProductRepository;
import nhom11.nova.service.ProductIndexListenerService;
import nhom11.nova.service.ProductIngestionService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductIndexListenerServiceImpl implements ProductIndexListenerService {

    private final ProductRepository productRepository;
    private final ProductIngestionService ingestion;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Override
    public void onChanged(ProductChangedEvent e) {
        try {
            productRepository.findWithDetailsByProductId(e.productId()).ifPresentOrElse(p -> {
                if (p.getStatus() == ProductStatus.ACTIVE) {
                    ingestion.index(p);
                } else {
                    ingestion.unindex(p.getProductId());   // INACTIVE / OUT_OF_STOCK
                }
            }, () -> ingestion.unindex(e.productId()));
        } catch (Exception ex) {
            log.warn("Đồng bộ AI index lỗi cho {}: {}", e.productId(), ex.getMessage());
        }
    }
}
