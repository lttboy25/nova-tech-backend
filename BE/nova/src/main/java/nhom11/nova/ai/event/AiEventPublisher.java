package nhom11.nova.ai.event;

import lombok.RequiredArgsConstructor;
import nhom11.nova.util.SecurityUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AiEventPublisher {
    private final ApplicationEventPublisher publisher;

    public void interaction(UUID productId, InteractionType type) {
        String actor;
        try {
            actor = SecurityUtils.getCurrentUserId().toString();
        }   // gọi ở request thread
        catch (RuntimeException e) {
            actor = "anon";
        }
        publisher.publishEvent(new ProductInteractionEvent(productId.toString(), actor, type));
    }

    public void productChanged(UUID productId, boolean removed) {
        publisher.publishEvent(new ProductChangedEvent(productId, removed));
    }
}
