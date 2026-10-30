package nhom11.nova.ai.event;

public record ProductInteractionEvent(String productId, String actorKey, InteractionType type) {}

