package nhom11.nova.service;

import nhom11.nova.dto.ai.ChatHistoryMessage;
import nhom11.nova.dto.ai.ConsultRequest;
import nhom11.nova.dto.ai.ConsultResponse;

import java.util.List;

public interface ConsultService {
    /** email: người dùng đang đăng nhập (dùng khi AI thêm sản phẩm vào giỏ). */
    ConsultResponse consult(ConsultRequest req, String email);

    /** Lịch sử của một cuộc trò chuyện (chỉ của chính người dùng này), cũ trước mới sau. */
    List<ChatHistoryMessage> history(String conversationId, String email);
}
