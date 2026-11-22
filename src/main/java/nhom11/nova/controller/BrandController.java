package nhom11.nova.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.Brand.BrandRequest;
import nhom11.nova.dto.Brand.BrandResponse;
import nhom11.nova.dto.PageResponse;
import nhom11.nova.dto.auth.response.Response;
import nhom11.nova.dto.product.ProductResponse;
import nhom11.nova.enums.BrandStatus;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import nhom11.nova.service.BrandService;
import nhom11.nova.service.ProductService;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/brands")
@RequiredArgsConstructor
public class BrandController {

    private final BrandService brandService;
    private final ProductService productService;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    // 1. Thêm thương hiệu
    @PreAuthorize("hasRole('MANAGER')")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Response<BrandResponse> createBrand(
            @RequestPart("brand") String brandJson,
            @RequestPart(value = "logo", required = false) MultipartFile logo) {

        BrandRequest request = parseAndValidate(brandJson);
        BrandResponse result = brandService.createBrand(request, logo);
        return Response.success("Tạo thương hiệu thành công", result);
    }

    // 2. Sửa thương hiệu
    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Response<BrandResponse> updateBrand(
            @PathVariable("id") UUID id,
            @RequestPart("brand") String brandJson,
            @RequestPart(value = "logo", required = false) MultipartFile logo) {

        BrandRequest request = parseAndValidate(brandJson);
        BrandResponse result = brandService.updateBrand(id, request, logo);
        return Response.success("Cập nhật thương hiệu thành công", result);
    }

    // 3. Kích hoạt
    @PreAuthorize("hasRole('MANAGER')")
    @PatchMapping("/{id}/activate")
    public Response<BrandResponse> activateBrand(@PathVariable("id") UUID id) {
        return Response.success("Kích hoạt thương hiệu thành công", brandService.activateBrand(id));
    }

    // 4. Vô hiệu hóa
    @PreAuthorize("hasRole('MANAGER')")
    @PatchMapping("/{id}/deactivate")
    public Response<BrandResponse> deactivateBrand(@PathVariable("id") UUID id) {
        return Response.success("Vô hiệu hóa thương hiệu thành công", brandService.deactivateBrand(id));
    }

    // 6. Danh sách (phân trang, tìm kiếm)
    @GetMapping
    public Response<PageResponse<BrandResponse>> getBrands(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "status", required = false) BrandStatus status,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sortBy", defaultValue = "createdAt") String sortBy,
            @RequestParam(name = "direction", defaultValue = "desc") String direction) {
        PageResponse<BrandResponse> result =
                brandService.getBrands(keyword, status, page, size, sortBy, direction);
        return Response.success("Lấy danh sách thương hiệu thành công", result);
    }

    // 5. Xóa
    @PreAuthorize("hasRole('MANAGER')")
    @DeleteMapping("/{id}")
    public Response<Void> deleteBrand(@PathVariable("id") UUID id) {
        brandService.deleteBrand(id);
        return Response.success("Xóa thương hiệu thành công", null);
    }

    // 7. Sản phẩm theo thương hiệu
    @GetMapping("/{id}/products")
    public Response<List<ProductResponse>> getProductsByBrand(@PathVariable("id") UUID id) {
        return Response.success("Lấy danh sách sản phẩm theo thương hiệu thành công",
                productService.getProductsByBrand(id));
    }

    /**
     * Brand gửi dạng multipart (JSON string + file) nên phải parse tay.
     * Đây là trường hợp đổi lỗi thư viện sang AppException (giống bước 4e trong tài liệu),
     * không phải tự trả lỗi trong Controller.
     */
    private BrandRequest parseAndValidate(String brandJson) {
        BrandRequest request;
        try {
            request = objectMapper.readValue(brandJson, BrandRequest.class);
        } catch (JsonProcessingException e) {
            throw new AppException(ErrorCode.INVALID_KEY, "Dữ liệu brand không hợp lệ");
        }

        var violations = validator.validate(request);
        if (!violations.isEmpty()) {
            throw new AppException(ErrorCode.INVALID_KEY,
                    violations.iterator().next().getMessage());
        }
        return request;
    }
}