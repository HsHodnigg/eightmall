package com.eightmall.modules.cart.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eightmall.common.constants.ApiCode;
import com.eightmall.common.exception.BusinessException;
import com.eightmall.common.service.PricingService;
import com.eightmall.modules.cart.dto.AppCartAddRequest;
import com.eightmall.modules.cart.dto.AppCartResponse;
import com.eightmall.modules.cart.dto.AppCartUpdateRequest;
import com.eightmall.modules.cart.dto.CartItemResponse;
import com.eightmall.modules.cart.entity.CartItemEntity;
import com.eightmall.modules.cart.mapper.CartItemMapper;
import com.eightmall.modules.product.dto.ProductResponse;
import com.eightmall.modules.product.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class CartService {

    private static final Logger log = LoggerFactory.getLogger(CartService.class);

    private final CartItemMapper cartItemMapper;
    private final ProductService productService;
    private final PricingService pricingService;

    public CartService(CartItemMapper cartItemMapper, ProductService productService, PricingService pricingService) {
        this.cartItemMapper = cartItemMapper;
        this.productService = productService;
        this.pricingService = pricingService;
    }

    public AppCartResponse getCart(Long userId) {
        return buildCartResponse(userId);
    }

    public AppCartResponse addItem(Long userId, AppCartAddRequest request) {
        ProductResponse product = requireDirectOrderProduct(request.getProductId());
        LocalDateTime now = LocalDateTime.now();
        
        // 查找是否已存在该商品
        LambdaQueryWrapper<CartItemEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CartItemEntity::getUserId, userId)
                .eq(CartItemEntity::getProductId, product.getId());
        CartItemEntity entity = cartItemMapper.selectOne(wrapper);
        
        if (entity == null) {
            entity = new CartItemEntity();
            entity.setUserId(userId);
            entity.setProductId(product.getId());
            entity.setQuantity(request.getQuantity());
            entity.setSelected(true);
            entity.setProductSnapshot("{}");
            entity.setCreatedAt(now);
            entity.setUpdatedAt(now);
            cartItemMapper.insert(entity);
        } else {
            entity.setQuantity(entity.getQuantity() + request.getQuantity());
            entity.setSelected(true);
            entity.setUpdatedAt(now);
            cartItemMapper.updateById(entity);
        }
        
        log.info("cart item added, userId={}, productId={}, quantity={}, totalQuantity={}",
                userId, product.getId(), request.getQuantity(), entity.getQuantity());
        return buildCartResponse(userId);
    }

    public AppCartResponse updateItem(Long userId, Long productId, AppCartUpdateRequest request) {
        if (request.getQuantity() == null && request.getSelected() == null) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "quantity 和 selected 不能同时为空");
        }
        CartItemEntity entity = getExistingItem(userId, productId);
        requireDirectOrderProduct(productId);
        
        Integer previousQuantity = entity.getQuantity();
        Boolean previousSelected = entity.getSelected();
        if (request.getQuantity() != null) {
            entity.setQuantity(request.getQuantity());
        }
        if (request.getSelected() != null) {
            entity.setSelected(request.getSelected());
        }
        entity.setUpdatedAt(LocalDateTime.now());
        cartItemMapper.updateById(entity);
        
        log.info("cart item updated, userId={}, productId={}, quantity={} -> {}, selected={} -> {}",
                userId, productId, previousQuantity, entity.getQuantity(), previousSelected, entity.getSelected());
        return buildCartResponse(userId);
    }

    public AppCartResponse deleteItem(Long userId, Long productId) {
        CartItemEntity entity = getExistingItem(userId, productId);
        cartItemMapper.deleteById(entity.getId());
        log.info("cart item deleted, userId={}, productId={}, quantity={}", userId, productId, entity.getQuantity());
        return buildCartResponse(userId);
    }

    public AppCartResponse selectAll(Long userId, Boolean selected) {
        LambdaQueryWrapper<CartItemEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CartItemEntity::getUserId, userId);
        List<CartItemEntity> items = cartItemMapper.selectList(wrapper);
        
        LocalDateTime now = LocalDateTime.now();
        int affectedCount = 0;
        for (CartItemEntity item : items) {
            item.setSelected(selected);
            item.setUpdatedAt(now);
            cartItemMapper.updateById(item);
            affectedCount++;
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
        
        LambdaQueryWrapper<CartItemEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CartItemEntity::getUserId, userId)
                .in(CartItemEntity::getProductId, productIds);
        int removedCount = cartItemMapper.delete(wrapper);
        
        log.info("cart items removed after order creation, userId={}, removedCount={}", userId, removedCount);
    }

    private CartItemEntity getExistingItem(Long userId, Long productId) {
        LambdaQueryWrapper<CartItemEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CartItemEntity::getUserId, userId)
                .eq(CartItemEntity::getProductId, productId);
        CartItemEntity entity = cartItemMapper.selectOne(wrapper);
        if (entity == null) {
            throw new BusinessException(ApiCode.NOT_FOUND, "购物车商品不存在");
        }
        return entity;
    }

    private AppCartResponse buildCartResponse(Long userId) {
        LambdaQueryWrapper<CartItemEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CartItemEntity::getUserId, userId);
        List<CartItemEntity> cartItems = cartItemMapper.selectList(wrapper);
        
        List<CartItemResponse> items = new ArrayList<>();
        List<Long> invalidProductIds = new ArrayList<>();
        int totalQuantity = 0;
        int selectedQuantity = 0;
        int selectedItemCount = 0;
        int selectedAmount = 0;
        int selectedQuoteItemCount = 0;

        for (CartItemEntity item : cartItems) {
            try {
                ProductResponse product = productService.getPublishedForApp(item.getProductId());
                if (!pricingService.supportsDirectOrder(product)) {
                    invalidProductIds.add(item.getProductId());
                    continue;
                }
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

        // 清理无效商品
        if (!invalidProductIds.isEmpty()) {
            LambdaQueryWrapper<CartItemEntity> deleteWrapper = new LambdaQueryWrapper<>();
            deleteWrapper.eq(CartItemEntity::getUserId, userId)
                    .in(CartItemEntity::getProductId, invalidProductIds);
            cartItemMapper.delete(deleteWrapper);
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

    private ProductResponse requireDirectOrderProduct(Long productId) {
        ProductResponse product = productService.getPublishedForApp(productId);
        if (!pricingService.supportsDirectOrder(product)) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "当前商品暂不支持直接下单");
        }
        return product;
    }
}
