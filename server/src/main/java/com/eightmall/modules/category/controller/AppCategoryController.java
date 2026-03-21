package com.eightmall.modules.category.controller;

import com.eightmall.modules.category.dto.CategoryResponse;
import com.eightmall.modules.category.service.CategoryService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/app/categories")
public class AppCategoryController {

    private final CategoryService categoryService;

    public AppCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<CategoryResponse> list() {
        return categoryService.listEnabledForApp();
    }
}
