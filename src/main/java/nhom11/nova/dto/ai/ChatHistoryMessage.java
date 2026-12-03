package nhom11.nova.dto.ai;

import java.util.List;
import java.util.UUID;

/** Một tin nhắn trong lịch sử chat AI. role: "user" | "ai"; productIds: sản phẩm AI đã giới thiệu ở tin đó. */
public record ChatHistoryMessage(String role, String text, List<UUID> productIds) {}
