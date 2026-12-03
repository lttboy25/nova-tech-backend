package nhom11.nova.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.ai.ChatHistoryMessage;
import nhom11.nova.dto.ai.ConsultRequest;
import nhom11.nova.dto.ai.ConsultResponse;
import nhom11.nova.dto.auth.response.Response;
import nhom11.nova.service.ConsultService;
import nhom11.nova.service.ProductIngestionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiController {

    private final ConsultService consultService;
    private final ProductIngestionService ingestionService;

    @PostMapping("/consult")
    public Response<ConsultResponse> consult(Principal principal, @Valid @RequestBody ConsultRequest req) {
        return Response.success("OK", consultService.consult(req, principal.getName()));
    }

    /** Lịch sử hội thoại của chính người đang đăng nhập (FE gọi khi tải lại trang để hiện lại khung chat). */
    @GetMapping("/conversations/{conversationId}")
    public Response<List<ChatHistoryMessage>> history(
            Principal principal,
            @PathVariable String conversationId) {
        return Response.success("OK", consultService.history(conversationId, principal.getName()));
    }

    @PostMapping("/admin/reindex")
    @PreAuthorize("hasRole('MANAGER')")
    public Response<Integer> reindex() {
        return Response.success("Đã nạp xong", ingestionService.reindexAll());
    }
}