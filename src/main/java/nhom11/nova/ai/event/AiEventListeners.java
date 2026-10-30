package nhom11.nova.ai.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nhom11.nova.ai.service.ProductInteractionService;
import nhom11.nova.ai.service.ProductVectorService;
import nhom11.nova.repository.ProductRepository;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
class AiEventListeners {
    private final ProductInteractionService interactions;
    private final ProductVectorService vectors;
    private final ProductRepository productRepository;

    @Async
    @EventListener
    void onInteraction(ProductInteractionEvent e) {
        try { interactions.record(e.productId(), e.actorKey(), e.type()); }
        catch (Exception ex) { log.warn("record interaction failed", ex); }
    }

    // fallbackExecution = true: deleteProduct/restoreProduct của bạn không có transaction
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    void onProductChanged(ProductChangedEvent e) {
        try {
            if (e.removed()) vectors.evictProduct(e.productId());
            else productRepository.findById(e.productId()).ifPresent(vectors::syncProduct);
        } catch (Exception ex) { log.warn("vector sync failed for {}", e.productId(), ex); }
    }
}
