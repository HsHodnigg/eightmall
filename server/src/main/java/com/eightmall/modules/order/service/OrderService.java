package com.eightmall.modules.order.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eightmall.common.constants.ApiCode;
import com.eightmall.common.constants.OrderStatus;
import com.eightmall.common.exception.BusinessException;
import com.eightmall.common.model.PageResponse;
import com.eightmall.common.service.PricingService;
import com.eightmall.common.service.PricingService.OrderAmountSummary;
import com.eightmall.modules.address.dto.AddressResponse;
import com.eightmall.modules.address.service.AddressService;
import com.eightmall.modules.cart.dto.CartItemResponse;
import com.eightmall.modules.cart.service.CartService;
import com.eightmall.modules.order.dto.AppOrderCreateRequest;
import com.eightmall.modules.order.dto.AppOrderPreviewRequest;
import com.eightmall.modules.order.dto.OrderAddressSnapshotResponse;
import com.eightmall.modules.order.dto.OrderItemSnapshotResponse;
import com.eightmall.modules.order.dto.OrderResponse;
import com.eightmall.modules.order.dto.OrderSettlementResponse;
import com.eightmall.modules.order.entity.OrderEntity;
import com.eightmall.modules.order.entity.OrderItemEntity;
import com.eightmall.modules.order.mapper.OrderItemMapper;
import com.eightmall.modules.order.mapper.OrderMapper;
import com.eightmall.modules.product.dto.ProductResponse;
import com.eightmall.modules.product.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductService productService;
    private final AddressService addressService;
    private final CartService cartService;
    private final PricingService pricingService;

    public OrderService(
            OrderMapper orderMapper,
            OrderItemMapper orderItemMapper,
            ProductService productService,
            AddressService addressService,
            CartService cartService,
            PricingService pricingService
    ) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.productService = productService;
        this.addressService = addressService;
        this.cartService = cartService;
        this.pricingService = pricingService;
    }

    public OrderSettlementResponse preview(Long userId, AppOrderPreviewRequest request) {
        return buildSettlement(userId, request, false);
    }

    @Transactional
    public OrderResponse create(Long userId, AppOrderCreateRequest request) {
        OrderSettlementBundle settlement = buildSettlementBundle(userId, request, true);
        LocalDateTime now = LocalDateTime.now();

        OrderEntity entity = new OrderEntity();
        entity.setUserId(userId);
        entity.setStatus(OrderStatus.PENDING_PAYMENT);
        entity.setSource(settlement.response.getSource());
        entity.setRemark(settlement.response.getRemark());
        entity.setItemCount(settlement.response.getItemCount());
        entity.setDisplayAmount(settlement.response.getTotalAmount());
        entity.setTotalAmount(settlement.response.getTotalAmount());
        entity.setFreightAmount(settlement.response.getFreightAmount());
        entity.setPayAmount(settlement.response.getPayAmount());
        entity.setFinalAmount(settlement.response.getFinalAmount());
        entity.setAddressSnapshot(copyAddressSnapshot(settlement.response.getAddress()));
        entity.setItemsSnapshot(copyItemSnapshots(settlement.response.getItems()));
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        
        // 生成订单号（在insert前设置，因为orderNo字段为NOT NULL）
        entity.setOrderNo(generateOrderNo(now));
        
        // 插入订单
        orderMapper.insert(entity);
        persistOrderItems(entity.getId(), settlement.response.getItems(), now);

        if ("cart".equals(entity.getSource())) {
            cartService.removeItems(userId, settlement.productIdsToRemove);
        }
        log.info("order created, userId={}, orderId={}, orderNo={}, source={}, itemCount={}, finalAmount={}",
                userId, entity.getId(), entity.getOrderNo(), entity.getSource(), entity.getItemCount(), entity.getFinalAmount());
        return toResponse(entity);
    }

    public OrderResponse pay(Long userId, Long orderId) {
        OrderEntity entity = getExistingOrder(userId, orderId);
        transitionStatus(entity, OrderStatus.PAID);
        entity.setPaidAt(LocalDateTime.now());
        entity.setUpdatedAt(entity.getPaidAt());
        orderMapper.updateById(entity);
        log.info("order paid, userId={}, orderId={}, orderNo={}, paidAt={}",
                userId, entity.getId(), entity.getOrderNo(), entity.getPaidAt());
        return toResponse(entity);
    }

    public PageResponse<OrderResponse> list(Long userId, String status, int page, int pageSize) {
        Page<OrderEntity> pageObj = new Page<>(page, pageSize);
        LambdaQueryWrapper<OrderEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderEntity::getUserId, userId);
        
        if (status != null && !status.isBlank()) {
            wrapper.eq(OrderEntity::getStatus, status);
        }
        
        wrapper.orderByDesc(OrderEntity::getCreatedAt)
                .orderByDesc(OrderEntity::getId);
        
        Page<OrderEntity> resultPage = orderMapper.selectPage(pageObj, wrapper);
        List<OrderResponse> items = resultPage.getRecords().stream()
                .map(this::toResponse)
                .toList();
        
        return PageResponse.of(items, resultPage.getTotal(), page, pageSize);
    }

    public List<OrderResponse> list(Long userId, String status) {
        LambdaQueryWrapper<OrderEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderEntity::getUserId, userId);
        
        if (status != null && !status.isBlank()) {
            wrapper.eq(OrderEntity::getStatus, status);
        }
        
        wrapper.orderByDesc(OrderEntity::getCreatedAt)
                .orderByDesc(OrderEntity::getId);
        
        return orderMapper.selectList(wrapper).stream()
                .map(this::toResponse)
                .toList();
    }

    public OrderResponse detail(Long userId, Long orderId) {
        return toResponse(getExistingOrder(userId, orderId));
    }

    public PageResponse<OrderResponse> listForAdmin(String status, int page, int pageSize) {
        Page<OrderEntity> pageObj = new Page<>(page, pageSize);
        LambdaQueryWrapper<OrderEntity> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null && !status.isBlank()) {
            wrapper.eq(OrderEntity::getStatus, status);
        }
        
        wrapper.orderByDesc(OrderEntity::getCreatedAt)
                .orderByDesc(OrderEntity::getId);
        
        Page<OrderEntity> resultPage = orderMapper.selectPage(pageObj, wrapper);
        List<OrderResponse> items = resultPage.getRecords().stream()
                .map(this::toResponse)
                .toList();
        
        return PageResponse.of(items, resultPage.getTotal(), page, pageSize);
    }

    public List<OrderResponse> listForAdmin(String status) {
        LambdaQueryWrapper<OrderEntity> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null && !status.isBlank()) {
            wrapper.eq(OrderEntity::getStatus, status);
        }
        
        wrapper.orderByDesc(OrderEntity::getCreatedAt)
                .orderByDesc(OrderEntity::getId);
        
        return orderMapper.selectList(wrapper).stream()
                .map(this::toResponse)
                .toList();
    }

    public OrderResponse detailForAdmin(Long orderId) {
        return toResponse(getExistingOrderForAdmin(orderId));
    }

    public OrderResponse ship(Long orderId) {
        OrderEntity entity = getExistingOrderForAdmin(orderId);
        transitionStatus(entity, OrderStatus.SHIPPED);
        entity.setShippedAt(LocalDateTime.now());
        entity.setUpdatedAt(entity.getShippedAt());
        orderMapper.updateById(entity);
        log.info("order shipped by admin, orderId={}, orderNo={}", entity.getId(), entity.getOrderNo());
        return toResponse(entity);
    }

    public OrderResponse complete(Long orderId) {
        OrderEntity entity = getExistingOrderForAdmin(orderId);
        transitionStatus(entity, OrderStatus.COMPLETED);
        entity.setCompletedAt(LocalDateTime.now());
        entity.setUpdatedAt(entity.getCompletedAt());
        orderMapper.updateById(entity);
        log.info("order completed by admin, orderId={}, orderNo={}", entity.getId(), entity.getOrderNo());
        return toResponse(entity);
    }

    private OrderSettlementResponse buildSettlement(Long userId, AppOrderPreviewRequest request, boolean requireAddress) {
        return buildSettlementBundle(userId, request, requireAddress).response;
    }

    private OrderSettlementBundle buildSettlementBundle(Long userId, AppOrderPreviewRequest request, boolean requireAddress) {
        validateRequest(request);
        List<OrderItemSnapshotResponse> items = resolveItems(userId, request);
        if (items.isEmpty()) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "暂无可下单商品");
        }

        OrderAmountSummary amountSummary = pricingService.summarizeOrderItems(items);
        OrderAddressSnapshotResponse addressSnapshot = null;
        if (request.getAddressId() != null) {
            addressSnapshot = copyAddressSnapshot(addressService.getDetail(userId, request.getAddressId()));
        } else if (requireAddress) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "收货地址不能为空");
        }

        OrderSettlementResponse response = new OrderSettlementResponse();
        response.setSource(request.getSource());
        response.setRemark(trimToNull(request.getRemark()));
        response.setItems(copyItemSnapshots(items));
        response.setItemCount(items.size());
        response.setTotalQuantity(amountSummary.totalQuantity());
        response.setTotalAmount(amountSummary.totalAmount());
        response.setFreightAmount(amountSummary.freightAmount());
        response.setPayAmount(amountSummary.payAmount());
        response.setFinalAmount(amountSummary.finalAmount());
        response.setAddress(addressSnapshot);

        OrderSettlementBundle bundle = new OrderSettlementBundle();
        bundle.response = response;
        bundle.productIdsToRemove = items.stream().map(OrderItemSnapshotResponse::getProductId).toList();
        return bundle;
    }

    private void validateRequest(AppOrderPreviewRequest request) {
        if (request.getSource() == null || request.getSource().isBlank()) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "订单来源不能为空");
        }
        if ("buy_now".equals(request.getSource())) {
            if (request.getProductId() == null) {
                throw new BusinessException(ApiCode.BAD_REQUEST, "商品不能为空");
            }
            if (request.getQuantity() == null) {
                throw new BusinessException(ApiCode.BAD_REQUEST, "购买数量不能为空");
            }
        }
    }

    private List<OrderItemSnapshotResponse> resolveItems(Long userId, AppOrderPreviewRequest request) {
        if ("cart".equals(request.getSource())) {
            List<CartItemResponse> cartItems = cartService.getSelectedItems(userId);
            if (cartItems.isEmpty()) {
                throw new BusinessException(ApiCode.BAD_REQUEST, "请先勾选结算商品");
            }
            return cartItems.stream()
                    .map(this::toItemSnapshot)
                    .toList();
        }

        ProductResponse product = productService.getPublishedForApp(request.getProductId());
        OrderItemSnapshotResponse item = buildItemSnapshot(product, request.getQuantity());
        return List.of(item);
    }

    private OrderItemSnapshotResponse toItemSnapshot(CartItemResponse cartItem) {
        return buildItemSnapshot(cartItem.getProduct(), cartItem.getQuantity());
    }

    private OrderItemSnapshotResponse buildItemSnapshot(ProductResponse product, Integer quantity) {
        int price = normalizeProductPrice(product);
        OrderItemSnapshotResponse snapshot = new OrderItemSnapshotResponse();
        snapshot.setProductId(product.getId());
        snapshot.setName(product.getName());
        snapshot.setSubtitle(product.getSubtitle());
        snapshot.setCoverImage(product.getCoverImage());
        snapshot.setCategoryName(product.getCategory() == null ? "" : product.getCategory().getName());
        snapshot.setDisplayPrice(price);
        snapshot.setOriginalPrice(product.getOriginalPrice());
        snapshot.setPriceMode(product.getPriceMode());
        snapshot.setSupportsCustom(product.getSupportsCustom());
        snapshot.setCustomMode(product.getCustomMode());
        snapshot.setNeedManualConfirm(product.getNeedManualConfirm());
        snapshot.setCustomInfoSnapshot(null);
        snapshot.setQuantity(quantity);
        snapshot.setSubtotalAmount(price * quantity);
        return snapshot;
    }

    private int normalizeProductPrice(ProductResponse product) {
        if (!pricingService.supportsDirectOrder(product)) {
            throw new BusinessException(ApiCode.BAD_REQUEST, "当前商品暂不支持直接下单");
        }
        return product.getDisplayPrice();
    }

    private OrderEntity getExistingOrder(Long userId, Long orderId) {
        LambdaQueryWrapper<OrderEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderEntity::getUserId, userId)
                .eq(OrderEntity::getId, orderId);
        OrderEntity entity = orderMapper.selectOne(wrapper);
        if (entity == null) {
            throw new BusinessException(ApiCode.NOT_FOUND, "订单不存在");
        }
        return entity;
    }

    private OrderEntity getExistingOrderForAdmin(Long orderId) {
        OrderEntity entity = orderMapper.selectById(orderId);
        if (entity == null) {
            throw new BusinessException(ApiCode.NOT_FOUND, "订单不存在");
        }
        return entity;
    }

    private void transitionStatus(OrderEntity entity, String targetStatus) {
        String currentStatus = entity.getStatus();
        boolean allowed = switch (currentStatus) {
            case OrderStatus.PENDING_PAYMENT ->
                    OrderStatus.PAID.equals(targetStatus) || OrderStatus.CANCELLED.equals(targetStatus);
            case OrderStatus.PAID ->
                    OrderStatus.SHIPPED.equals(targetStatus) || OrderStatus.CANCELLED.equals(targetStatus);
            case OrderStatus.SHIPPED -> OrderStatus.COMPLETED.equals(targetStatus);
            default -> false;
        };
        if (!allowed) {
            throw new BusinessException(ApiCode.BAD_REQUEST,
                    String.format("订单状态无法从 %s 流转到 %s", currentStatus, targetStatus));
        }
        entity.setStatus(targetStatus);
    }

    private OrderResponse toResponse(OrderEntity entity) {
        OrderResponse response = new OrderResponse();
        response.setId(entity.getId());
        response.setUserId(entity.getUserId());
        response.setOrderNo(entity.getOrderNo());
        response.setStatus(entity.getStatus());
        response.setSource(entity.getSource());
        response.setRemark(entity.getRemark());
        response.setItems(copyItemSnapshots(entity.getItemsSnapshot()));
        response.setItemCount(entity.getItemCount());
        response.setTotalQuantity(entity.getItemsSnapshot() != null ?
                entity.getItemsSnapshot().stream().mapToInt(i -> i.getQuantity() != null ? i.getQuantity() : 0).sum() : 0);
        response.setTotalAmount(entity.getTotalAmount());
        response.setFreightAmount(entity.getFreightAmount());
        response.setPayAmount(entity.getPayAmount());
        response.setFinalAmount(entity.getFinalAmount());
        response.setAddress(copyAddressSnapshot(entity.getAddressSnapshot()));
        response.setCreatedAt(entity.getCreatedAt());
        response.setPaidAt(entity.getPaidAt());
        return response;
    }

    private OrderAddressSnapshotResponse copyAddressSnapshot(AddressResponse address) {
        OrderAddressSnapshotResponse response = new OrderAddressSnapshotResponse();
        response.setAddressId(address.getId());
        response.setReceiverName(address.getReceiverName());
        response.setPhone(address.getPhone());
        response.setProvince(address.getProvince());
        response.setCity(address.getCity());
        response.setDistrict(address.getDistrict());
        response.setDetailAddress(address.getDetailAddress());
        response.setFullAddress(address.getFullAddress());
        return response;
    }

    private OrderAddressSnapshotResponse copyAddressSnapshot(OrderAddressSnapshotResponse address) {
        if (address == null) {
            return null;
        }
        OrderAddressSnapshotResponse response = new OrderAddressSnapshotResponse();
        response.setAddressId(address.getAddressId());
        response.setReceiverName(address.getReceiverName());
        response.setPhone(address.getPhone());
        response.setProvince(address.getProvince());
        response.setCity(address.getCity());
        response.setDistrict(address.getDistrict());
        response.setDetailAddress(address.getDetailAddress());
        response.setFullAddress(address.getFullAddress());
        return response;
    }

    private List<OrderItemSnapshotResponse> copyItemSnapshots(List<OrderItemSnapshotResponse> items) {
        if (items == null) {
            return new ArrayList<>();
        }
        List<OrderItemSnapshotResponse> copied = new ArrayList<>();
        for (OrderItemSnapshotResponse item : items) {
            OrderItemSnapshotResponse response = new OrderItemSnapshotResponse();
            response.setProductId(item.getProductId());
            response.setName(item.getName());
            response.setSubtitle(item.getSubtitle());
            response.setCoverImage(item.getCoverImage());
            response.setCategoryName(item.getCategoryName());
            response.setDisplayPrice(item.getDisplayPrice());
            response.setOriginalPrice(item.getOriginalPrice());
            response.setPriceMode(item.getPriceMode());
            response.setSupportsCustom(item.getSupportsCustom());
            response.setCustomMode(item.getCustomMode());
            response.setNeedManualConfirm(item.getNeedManualConfirm());
            response.setCustomInfoSnapshot(item.getCustomInfoSnapshot());
            response.setQuantity(item.getQuantity());
            response.setSubtotalAmount(item.getSubtotalAmount());
            copied.add(response);
        }
        copied.sort(Comparator.comparing(OrderItemSnapshotResponse::getProductId).reversed());
        return copied;
    }

    private void persistOrderItems(Long orderId, List<OrderItemSnapshotResponse> items, LocalDateTime now) {
        for (OrderItemSnapshotResponse item : items) {
            OrderItemEntity orderItem = new OrderItemEntity();
            orderItem.setOrderId(orderId);
            orderItem.setProductId(item.getProductId());
            orderItem.setProductName(item.getName());
            orderItem.setProductImage(item.getCoverImage());
            orderItem.setProductPrice(item.getDisplayPrice());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setSubtotal(item.getSubtotalAmount());
            orderItem.setProductSnapshot(toJson(item));
            orderItem.setCustomInfoSnapshot(normalizeJsonText(item.getCustomInfoSnapshot()));
            orderItem.setCreatedAt(now);
            orderItem.setUpdatedAt(now);
            orderItemMapper.insert(orderItem);
        }
    }

    private String generateOrderNo(LocalDateTime now) {
        // 订单号格式：EM + yyyyMMddHHmmss + 6位随机数
        int random = ThreadLocalRandom.current().nextInt(100000, 1000000);
        return "EM" + now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + random;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String toJson(Object value) {
        try {
            return OBJECT_MAPPER.writeValueAsString(value);
        } catch (Exception exception) {
            throw new BusinessException(ApiCode.INTERNAL_ERROR, "订单快照序列化失败");
        }
    }

    private String normalizeJsonText(String value) {
        String trimmed = trimToNull(value);
        if (trimmed == null) {
            return null;
        }
        try {
            OBJECT_MAPPER.readTree(trimmed);
            return trimmed;
        } catch (Exception exception) {
            return toJson(trimmed);
        }
    }

    private static class OrderSettlementBundle {
        private OrderSettlementResponse response;
        private List<Long> productIdsToRemove = List.of();
    }
}
