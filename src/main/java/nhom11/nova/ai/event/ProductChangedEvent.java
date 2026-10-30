package nhom11.nova.ai.event;

import java.util.UUID;

public record ProductChangedEvent(UUID productId, boolean removed) {}

