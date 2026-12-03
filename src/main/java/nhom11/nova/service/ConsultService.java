package nhom11.nova.service;

import nhom11.nova.dto.ai.ConsultRequest;
import nhom11.nova.dto.ai.ConsultResponse;

public interface ConsultService {
    ConsultResponse consult(ConsultRequest req);
}
