package nhom11.nova.service;

import nhom11.nova.dto.Brand.BrandRequest;
import nhom11.nova.dto.Brand.BrandResponse;
import nhom11.nova.dto.PageResponse;
import nhom11.nova.enums.BrandStatus;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface BrandService {

    // MODULE 1 (suy luận lại)
    BrandResponse createBrand(BrandRequest request, MultipartFile logo);

    // MODULE 2
    BrandResponse updateBrand(UUID brandId, BrandRequest request, MultipartFile logo);

    // MODULE 3 / 4
    BrandResponse activateBrand(UUID brandId);

    BrandResponse deactivateBrand(UUID brandId);

    // MODULE 5
    PageResponse<BrandResponse> getBrands(String keyword, BrandStatus status,
                                          int page, int size,
                                          String sortBy, String direction);

    // MODULE 7
    void deleteBrand(UUID brandId);
}
