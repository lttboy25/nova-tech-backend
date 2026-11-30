package nhom11.nova.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.ai.ConsultRequest;
import nhom11.nova.dto.ai.ConsultResponse;
import nhom11.nova.service.impl.ConsultServiceImpl;
import nhom11.nova.service.impl.ProductIngestionServiceImpl;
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

    private final ConsultServiceImpl consultServiceImpl;
    private final ProductIngestionServiceImpl ingestionService;

    @PostMapping("/consult")
    public Response<ConsultResponse> consult(@Valid @RequestBody ConsultRequest req) {
        return Response.success("OK", consultServiceImpl.consult(req));
    }

    @PostMapping("/admin/reindex")
    @PreAuthorize("hasRole('MANAGER')")
    public Response<Integer> reindex() {
        return Response.success("Đã nạp xong", ingestionService.reindexAll());
    }
}