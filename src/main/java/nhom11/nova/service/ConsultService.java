package nhom11.nova.service;

import nhom11.nova.dto.ai.ConsultRequest;
import nhom11.nova.dto.ai.ConsultResponse;

public interface ConsultService {
    /** email: người dùng đang đăng nhập (dùng khi AI thêm sản phẩm vào giỏ). */
    ConsultResponse consult(ConsultRequest req, String email);
}
