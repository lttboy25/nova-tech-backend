package nhom11.nova.ai.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import nhom11.nova.ai.dto.ConsultRequest;
import nhom11.nova.ai.dto.ConsultResponse;
import nhom11.nova.ai.service.ConsultService;
import nhom11.nova.ai.service.ProductIngestionService;
import nhom11.nova.dto.auth.response.Response;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiController {

    private final ConsultService consultService;
    private final ProductIngestionService ingestionService;

    @PostMapping("/consult")
    public Response<ConsultResponse> consult(@Valid @RequestBody ConsultRequest req) {
        return Response.success("OK", consultService.consult(req.message()));
    }

    @PostMapping("/admin/reindex")
    @PreAuthorize("hasRole('MANAGER')")
    public Response<Integer> reindex() {
        return Response.success("Đã nạp xong", ingestionService.reindexAll());
    }
}