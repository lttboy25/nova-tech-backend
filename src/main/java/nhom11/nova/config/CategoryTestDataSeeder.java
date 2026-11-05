/*
 * @ (#) CategoryTestDataSeeder.java       1.0
 *
 * Copyright (c) 2026 IUH. All rights reserved
 */
package nhom11.nova.config;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nhom11.nova.entity.Category;
import nhom11.nova.enums.CategoryStatus;
import nhom11.nova.repository.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/*
 * @description:
 * @author: Duc Thuan
 * @date: 26/9/2026
 * @version:    1.0
 * @created:
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class CategoryTestDataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;

    @Override
    public void run(String... args) {
        if (categoryRepository.count() == 0) {
            for (String name : List.of("Giày thể thao", "Áo thun", "Phụ kiện")) {
                categoryRepository.save(Category.builder()
                        .categoryName(name)
                        .status(CategoryStatus.ACTIVE)
                        .build());
            }
        }
        categoryRepository.findAll().forEach(c ->
                log.info("CATEGORY: {} -> {}", c.getCategoryName(), c.getCategoryId()));
    }
}
