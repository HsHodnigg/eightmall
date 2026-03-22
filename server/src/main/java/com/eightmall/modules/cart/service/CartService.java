package com.eightmall.modules.cart.service;

import com.eightmall.common.constants.ApiCode;
import com.eightmall.common.service.PricingService;
import com.eightmall.common.exception.BusinessException;
import com.eightmall.modules.cart.dto.AppCartAddRequest;
import com.eightmall.modules.cart.dto.AppCartResponse;
import com.eightmall.modules.cart.dto.AppCartUpdateRequest;
import com.eightmall.modules.cart.dto.CartItemResponse;
import com.eightmall.modules.cart.entity.CartItemEntity;
import com.eightmall.modules.product.dto.ProductResponse;
import com.eightmall.modules.product.service.ProductService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class CartService {

    private static final Logger log = LoggerFactory.getLogger(CartService.class);

    private final Map<Long, Map<Long, CartItemEntity>> cartsByUserId = new ConcurrentHashMap<>();
    private final ProductService productService;
    private final PricingService pricingService;

    public CartService(ProductService productService, PricingService pricingService) {
        this.productService = productService;
        this.pricingService = pricingService;
    }

    public AppCartResponse getCart(Long userId) {
        return buildCartResponse(userId);
    }

    public AppCartResponse addItem(Long userId, AppCartAddRequest request) {
        ProductResponse product = productService.getPublishedForApp(request.getProductId());
        LocalDateTime now = LocalDateTime.now();
        Map<Long, CartItemEntity> cart = getOrCreateCart(userId);
        CartItemEntity entity = cart.computeIfAbsent(product.getId(), key -> {
            CartItemEntity created = new CartItemEntity();
            created.setUserId(userId);
            created.setProductId(product.getId());
            created.setQuantity(0);
            created.setSelected(true);
            created.setCreatedAt(now);
            created.setUpdatedAt(now);
            return created;
        });
        entity.setQuantity(entity.getQuantity() + request.getQuantity());
        entity.setSelected(true);
        entity.setUpdatedAt(now);
        log.info("cart item added, userId={}, productId={}, quantity={}, totalQuantity={}",
                userId, product.getId(), request.getQuantity(), entity.getQuantity());
        return buildCartResponse(userId);
    }

    public AppCartResponse updateItem(Long userId, Long productId, AppCartUpdateRequest request) {
        if (request.getQuantity() == null && request.getSelected() == null) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "quantity 和 selected 不能同时为空");
        }
        CartItemEntity entity = getExistingItem(userId, productId);
        productService.getPublishedForApp(productId);
        Integer previousQuantity = entity.getQuantity();
        Boolean previousSelected = entity.getSelected();
        if (request.getQuantity() != null) {
            entity.setQuantity(request.getQuantity());
        }
        if (request.getSelected() != null) {
            entity.setSelected(request.getSelected());
        }
        entity.setUpdatedAt(LocalDateTime.now());
        log.info("cart item updated, userId={}, productId={}, quantity={} -> {}, selected={} -> {}",
                userId, productId, previousQuantity, entity.getQuantity(), previousSelected, entity.getSelected());
        return buildCartResponse(userId);
    }

    public AppCartResponse deleteItem(Long userId, Long productId) {
        Map<Long, CartItemEntity> cart = cartsByUserId.get(userId);
        CartItemEntity removed = cart == null ? null : cart.remove(productId);
        if (removed == null) {
            throw new BusinessException(ApiCode.NOT_FOUND, "购物车商品不存在");
        }
        log.info("cart item deleted, userId={}, productId={}, quantity={}", userId, productId, removed.getQuantity());
        return buildCartResponse(userId);
    }

    public AppCartResponse selectAll(Long userId, Boolean selected) {
        Map<Long, CartItemEntity> cart = cartsByUserId.get(userId);
        int affectedCount = 0;
        if (cart != null) {
            LocalDateTime now = LocalDateTime.now();
            for (CartItemEntity item : cart.values()) {
                item.setSelected(selected);
                item.setUpdatedAt(now);
                affectedCount++;
            }
        }
        log.info("cart select all updated, userId={}, selected={}, affectedItems={}", userId, selected, affectedCount);
        return buildCartResponse(userId);
    }

    public List<CartItemResponse> getSelectedItems(Long userId) {
        return buildCartResponse(userId).getItems().stream()
                .filter(CartItemResponse::getSelected)
                .toList();
    }

    public void removeItems(Long userId, List<Long> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return;
        }
        Map<Long, CartItemEntity> cart = cartsByUserId.get(userId);
        if (cart == null) {
            return;
        }
        int removedCount = 0;
        for (Long productId : productIds) {
            if (cart.remove(productId) != null) {
                removedCount++;
            }
        }
        log.info("cart items removed after order creation, userId={}, removedCount={}", userId, removedCount);
    }

    private Map<Long, CartItemEntity> getOrCreateCart(Long userId) {
        return cartsByUserId.computeIfAbsent(userId, key -> new ConcurrentHashMap<>());
    }

    private CartItemEntity getExistingItem(Long userId, Long productId) {
        Map<Long, CartItemEntity> cart = cartsByUserId.get(userId);
        if (cart == null || !cart.containsKey(productId)) {
            throw new BusinessException(ApiCode.NOT_FOUND, "购物车商品不存在");
        }
        return cart.get(productId);
    }

    private AppCartResponse buildCartResponse(Long userId) {
        Map<Long, CartItemEntity> cart = cartsByUserId.getOrDefault(userId, Map.of());
        List<CartItemResponse> items = new ArrayList<>();
        List<Long> invalidProductIds = new ArrayList<>();
        int totalQuantity = 0;
        int selectedQuantity = 0;
        int selectedItemCount = 0;
        int selectedAmount = 0;
        int selectedQuoteItemCount = 0;

        for (CartItemEntity item : cart.values()) {
            try {
                ProductResponse product = productService.getPublishedForApp(item.getProductId());
                CartItemResponse response = new CartItemResponse();
                response.setProductId(item.getProductId());
                response.setQuantity(item.getQuantity());
                response.setSelected(item.getSelected());
                response.setProduct(product);
                int subtotalAmount = pricingService.calculateProductSubtotal(product, item.getQuantity());
                response.setSubtotalAmount(subtotalAmount);
                items.add(response);

                totalQuantity += item.getQuantity();
                if (Boolean.TRUE.equals(item.getSelected())) {
                    selectedQuantity += item.getQuantity();
                    selectedItemCount += 1;
                    selectedAmount += subtotalAmount;
                    if (pricingService.isQuoteProduct(product)) {
                        selectedQuoteItemCount += 1;
                    }
                }
            } catch (BusinessException exception) {
                if (exception.getCode() == ApiCode.NOT_FOUND) {
                    invalidProductIds.add(item.getProductId());
                } else {
                    throw exception;
                }
            }
        }

        if (!invalidProductIds.isEmpty() && cartsByUserId.containsKey(userId)) {
            Map<Long, CartItemEntity> mutableCart = cartsByUserId.get(userId);
            for (Long productId : invalidProductIds) {
                mutableCart.remove(productId);
            }
        }

        items.sort(Comparator.comparing((CartItemResponse item) -> item.getProduct().getUpdatedAt()).reversed()
                .thenComparing(CartItemResponse::getProductId).reversed());

        AppCartResponse response = new AppCartResponse();
        response.setItems(items);
        response.setTotalQuantity(totalQuantity);
        response.setSelectedQuantity(selectedQuantity);
        response.setSelectedItemCount(selectedItemCount);
        response.setSelectedAmount(selectedAmount);
        response.setSelectedQuoteItemCount(selectedQuoteItemCount);
        return response;
    }

}
