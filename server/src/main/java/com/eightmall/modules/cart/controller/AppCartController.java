package com.eightmall.modules.cart.controller;

import com.eightmall.common.annotation.AppAuthRequired;
import com.eightmall.common.exception.UnauthorizedException;
import com.eightmall.common.security.AuthContext;
import com.eightmall.common.security.AuthUser;
import com.eightmall.modules.cart.dto.AppCartAddRequest;
import com.eightmall.modules.cart.dto.AppCartResponse;
import com.eightmall.modules.cart.dto.AppCartSelectAllRequest;
import com.eightmall.modules.cart.dto.AppCartUpdateRequest;
import com.eightmall.modules.cart.service.CartService;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/app/cart")
@AppAuthRequired
public class AppCartController {

    private final CartService cartService;

    public AppCartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public AppCartResponse getCart() {
        return cartService.getCart(requireUserId());
    }

    @PostMapping("/items")
    public AppCartResponse addItem(@Valid @RequestBody AppCartAddRequest request) {
        return cartService.addItem(requireUserId(), request);
    }

    @PutMapping("/items/{productId}")
    public AppCartResponse updateItem(@PathVariable Long productId, @Valid @RequestBody AppCartUpdateRequest request) {
        return cartService.updateItem(requireUserId(), productId, request);
    }

    @DeleteMapping("/items/{productId}")
    public AppCartResponse deleteItem(@PathVariable Long productId) {
        return cartService.deleteItem(requireUserId(), productId);
    }

    @PutMapping("/select-all")
    public AppCartResponse selectAll(@Valid @RequestBody AppCartSelectAllRequest request) {
        return cartService.selectAll(requireUserId(), request.getSelected());
    }

    private Long requireUserId() {
        AuthUser authUser = AuthContext.get();
        if (authUser == null) {
            throw new UnauthorizedException("未登录");
        }
        return authUser.getId();
    }
}
