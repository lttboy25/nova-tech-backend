package nhom11.nova.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.Brand.BrandRequest;
import nhom11.nova.dto.Brand.BrandResponse;
import nhom11.nova.dto.PageResponse;
import nhom11.nova.dto.product.ProductResponse;
import nhom11.nova.enums.BrandStatus;
import nhom11.nova.service.BrandService;
import nhom11.nova.service.ProductService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

/**
 * MODULE 1 (suy luận lại, đặc biệt phần parse brand JSON tay + validate thủ công)
 * MODULE 2, 3, 4, 5, 7, 8 (đã xác nhận qua hội thoại)
 */
@RestController
@RequestMapping("/api/brands")
@RequiredArgsConstructor
public class BrandController {

    private final BrandService brandService;
    private final ProductService productService;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    // ===== MODULE 1 (suy luận lại) =====
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BrandResponse> createBrand(
            @RequestPart("brand") String brandJson,
            @RequestPart(value = "logo", required = false) MultipartFile logo) {

        BrandRequest request;
        try {
            request = objectMapper.readValue(brandJson, BrandRequest.class);
        } catch (Exception e) {
            throw new IllegalArgumentException("Dữ liệu brand không hợp lệ: " + e.getMessage());
        }
        var violations = validator.validate(request);
        if (!violations.isEmpty()) {
            throw new IllegalArgumentException(violations.iterator().next().getMessage());
        }

        BrandResponse created = brandService.createBrand(request, logo);
        return ResponseEntity
                .created(java.net.URI.create("/api/brands/" + created.brandId()))
                .body(created);
    }

    // ===== MODULE 2 =====
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BrandResponse> updateBrand(
            @PathVariable("id") UUID id,
            @RequestPart("brand") String brandJson,
            @RequestPart(value = "logo", required = false) MultipartFile logo) {

        BrandRequest request;
        try {
            request = objectMapper.readValue(brandJson, BrandRequest.class);
        } catch (Exception e) {
            throw new IllegalArgumentException("Dữ liệu brand không hợp lệ: " + e.getMessage());
        }
        var violations = validator.validate(request);
        if (!violations.isEmpty()) {
            throw new IllegalArgumentException(violations.iterator().next().getMessage());
        }

        return ResponseEntity.ok(brandService.updateBrand(id, request, logo));
    }

    // ===== MODULE 3 / 4 =====
    @PatchMapping("/{id}/activate")
    public ResponseEntity<BrandResponse> activateBrand(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(brandService.activateBrand(id));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<BrandResponse> deactivateBrand(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(brandService.deactivateBrand(id));
    }

    // ===== MODULE 5 =====
    @GetMapping
    public ResponseEntity<PageResponse<BrandResponse>> getBrands(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "status", required = false) BrandStatus status,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sortBy", defaultValue = "createdAt") String sortBy,
            @RequestParam(name = "direction", defaultValue = "desc") String direction) {
        return ResponseEntity.ok(brandService.getBrands(keyword, status, page, size, sortBy, direction));
    }

    // ===== MODULE 7 =====
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBrand(@PathVariable("id") UUID id) {
        brandService.deleteBrand(id);
        return ResponseEntity.noContent().build();
    }

    // ===== MODULE 8 =====
    @GetMapping("/{id}/products")
    public ResponseEntity<List<ProductResponse>> getProductsByBrand(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(productService.getProductsByBrand(id));
    }
}
