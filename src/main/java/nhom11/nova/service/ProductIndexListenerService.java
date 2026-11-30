package nhom11.nova.service;

import nhom11.nova.dto.ai.ProductChangedEvent;
import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

public interface ProductIndexListenerService {
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    void onChanged(ProductChangedEvent e);
}
