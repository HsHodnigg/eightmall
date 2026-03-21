package com.eightmall.modules.category.controller;

import com.eightmall.common.annotation.AdminAuthRequired;
import com.eightmall.modules.category.dto.AdminCategoryUpdateRequest;
import com.eightmall.modules.category.dto.CategoryResponse;
import com.eightmall.modules.category.service.CategoryService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/admin/categories")
public class AdminCategoryController {

    private final CategoryService categoryService;

    public AdminCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @AdminAuthRequired
    @GetMapping
    public List<CategoryResponse> list() {
        return categoryService.listForAdmin();
    }

    @AdminAuthRequired
    @PatchMapping("/{id}")
    public CategoryResponse update(
            @PathVariable Long id,
            @Valid @RequestBody AdminCategoryUpdateRequest request
    ) {
        return categoryService.update(id, request);
    }
}
