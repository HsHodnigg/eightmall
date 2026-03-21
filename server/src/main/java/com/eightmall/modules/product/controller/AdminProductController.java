package com.eightmall.modules.product.controller;

import com.eightmall.common.annotation.AdminAuthRequired;
import com.eightmall.common.model.PageResponse;
import com.eightmall.modules.product.dto.AdminProductQueryRequest;
import com.eightmall.modules.product.dto.AdminProductSaveRequest;
import com.eightmall.modules.product.dto.ProductResponse;
import com.eightmall.modules.product.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/admin/products")
public class AdminProductController {

    private final ProductService productService;

    public AdminProductController(ProductService productService) {
        this.productService = productService;
    }

    @AdminAuthRequired
    @GetMapping
    public PageResponse<ProductResponse> list(@Valid @ModelAttribute AdminProductQueryRequest request) {
        return productService.listForAdmin(request);
    }

    @AdminAuthRequired
    @GetMapping("/{id}")
    public ProductResponse detail(@PathVariable Long id) {
        return productService.getForAdmin(id);
    }

    @AdminAuthRequired
    @PostMapping
    public ProductResponse create(@Valid @RequestBody AdminProductSaveRequest request) {
        return productService.create(request);
    }

    @AdminAuthRequired
    @PatchMapping("/{id}")
    public ProductResponse update(
            @PathVariable Long id,
            @Valid @RequestBody AdminProductSaveRequest request
    ) {
        return productService.update(id, request);
    }

    @AdminAuthRequired
    @PostMapping("/{id}/publish")
    public ProductResponse publish(@PathVariable Long id) {
        return productService.publish(id);
    }

    @AdminAuthRequired
    @PostMapping("/{id}/unpublish")
    public ProductResponse unpublish(@PathVariable Long id) {
        return productService.unpublish(id);
    }

    @AdminAuthRequired
    @DeleteMapping("/{id}")
    public Boolean delete(@PathVariable Long id) {
        return productService.delete(id);
    }
}
