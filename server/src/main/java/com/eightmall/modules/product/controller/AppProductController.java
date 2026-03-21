package com.eightmall.modules.product.controller;

import com.eightmall.common.model.PageResponse;
import com.eightmall.modules.product.dto.AppProductQueryRequest;
import com.eightmall.modules.product.dto.ProductResponse;
import com.eightmall.modules.product.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/app/products")
public class AppProductController {

    private final ProductService productService;

    public AppProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public PageResponse<ProductResponse> list(@Valid @ModelAttribute AppProductQueryRequest request) {
        return productService.listForApp(request);
    }

    @GetMapping("/{id}")
    public ProductResponse detail(@PathVariable Long id) {
        return productService.getPublishedForApp(id);
    }
}
