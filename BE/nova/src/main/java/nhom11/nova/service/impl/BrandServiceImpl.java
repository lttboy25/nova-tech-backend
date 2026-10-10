package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.Brand.BrandRequest;
import nhom11.nova.dto.Brand.BrandResponse;
import nhom11.nova.dto.PageResponse;
import nhom11.nova.entity.Brand;
import nhom11.nova.enums.BrandStatus;
import nhom11.nova.exception.brand.BrandAlreadyExistsException;
import nhom11.nova.exception.brand.BrandInUseException;
import nhom11.nova.exception.brand.BrandNotFoundException;
import nhom11.nova.exception.brand.BrandStatusConflictException;
import nhom11.nova.repository.BrandRepository;
import nhom11.nova.repository.ProductRepository;
import nhom11.nova.service.BrandService;
import nhom11.nova.util.FileStorageUtil;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BrandServiceImpl implements BrandService {

    private static final Set<String> SORTABLE_FIELDS = Set.of("brandName", "createdAt", "updatedAt");
    private static final int MAX_PAGE_SIZE = 100;

    private final BrandRepository brandRepository;
    private final ProductRepository productRepository;
    private final FileStorageUtil fileStorageUtil;

    // ===== MODULE 1 (suy luận lại — đối chiếu kỹ với bản gốc nếu có) =====
    @Override
    @Transactional
    public BrandResponse createBrand(BrandRequest request, MultipartFile logo) {
        String name = request.brandName().trim();
        if (brandRepository.existsByBrandNameIgnoreCase(name)) {
            throw new BrandAlreadyExistsException(name);
        }

        String logoPath = fileStorageUtil.storeLogo(logo);

        Brand brand = Brand.builder()
                .brandName(name)
                .description(request.description())
                .logo(logoPath)
                .brandStatus(BrandStatus.ACTIVE)
                .build();

        return toResponse(brandRepository.save(brand));
    }

    // ===== MODULE 2 =====
    @Override
    @Transactional
    public BrandResponse updateBrand(UUID brandId, BrandRequest request, MultipartFile logo) {
        Brand brand = brandRepository.findById(brandId)
                .orElseThrow(() -> new BrandNotFoundException(brandId));

        String name = request.brandName().trim();
        if (brandRepository.existsByBrandNameIgnoreCaseAndBrandIdNot(name, brandId)) {
            throw new BrandAlreadyExistsException(name);
        }

        brand.setBrandName(name);
        brand.setDescription(request.description());

        String oldLogo = brand.getLogo();
        String newLogo = oldLogo;
        if (logo != null && !logo.isEmpty()) {
            newLogo = fileStorageUtil.storeLogo(logo);
            brand.setLogo(newLogo);
        }

        try {
            Brand saved = brandRepository.save(brand);
            if (logo != null && !logo.isEmpty() && oldLogo != null && !oldLogo.isBlank()) {
                fileStorageUtil.deleteFile(oldLogo);
            }
            return toResponse(saved);
        } catch (RuntimeException e) {
            if (logo != null && !logo.isEmpty() && newLogo != null) {
                fileStorageUtil.deleteFile(newLogo);
            }
            throw e;
        }
    }

    // ===== MODULE 3 / 4 =====
    @Override
    @Transactional
    public BrandResponse activateBrand(UUID brandId) {
        Brand brand = brandRepository.findById(brandId)
                .orElseThrow(() -> new BrandNotFoundException(brandId));

        if (brand.getBrandStatus() == BrandStatus.ACTIVE) {
            throw new BrandStatusConflictException("Thương hiệu đã ở trạng thái ACTIVE");
        }
        brand.setBrandStatus(BrandStatus.ACTIVE);
        return toResponse(brandRepository.save(brand));
    }

    @Override
    @Transactional
    public BrandResponse deactivateBrand(UUID brandId) {
        Brand brand = brandRepository.findById(brandId)
                .orElseThrow(() -> new BrandNotFoundException(brandId));

        if (brand.getBrandStatus() == BrandStatus.INACTIVE) {
            throw new BrandStatusConflictException("Thương hiệu đã ở trạng thái INACTIVE");
        }
        brand.setBrandStatus(BrandStatus.INACTIVE);
        return toResponse(brandRepository.save(brand));
    }

    // ===== MODULE 5 =====
    @Override
    @Transactional(readOnly = true)
    public PageResponse<BrandResponse> getBrands(String keyword, BrandStatus status,
                                                 int page, int size,
                                                 String sortBy, String direction) {
        if (!SORTABLE_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException("sortBy không hợp lệ, chỉ nhận: " + SORTABLE_FIELDS);
        }
        if (size < 1) {
            throw new IllegalArgumentException("size phải >= 1");
        }
        size = Math.min(size, MAX_PAGE_SIZE);

        Sort.Direction dir = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(dir, sortBy));

        String kw = keyword == null ? "" : keyword.trim();
        return PageResponse.from(brandRepository.search(kw, status, pageable).map(this::toResponse));
    }

    // ===== MODULE 7 =====
    @Override
    @Transactional
    public void deleteBrand(UUID brandId) {
        Brand brand = brandRepository.findById(brandId)
                .orElseThrow(() -> new BrandNotFoundException(brandId));

        long productCount = productRepository.countByBrand_BrandId(brandId);
        if (productCount > 0) {
            throw new BrandInUseException(
                    "Không thể xóa thương hiệu vì vẫn còn " + productCount + " sản phẩm");
        }

        String logoPath = brand.getLogo();

        try {
            brandRepository.delete(brand);
            brandRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new BrandInUseException("Không thể xóa thương hiệu vì vẫn còn sản phẩm liên quan");
        }

        if (logoPath != null && !logoPath.isBlank()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    fileStorageUtil.deleteFile(logoPath);
                }
            });
        }
    }

    private BrandResponse toResponse(Brand b) {
        return new BrandResponse(
                b.getBrandId(), b.getBrandName(), b.getDescription(), b.getLogo(),
                b.getBrandStatus(), b.getCreatedAt()
                , b.getUpdatedAt());
    }
}
