package com.eightmall.modules.order.service;

import com.eightmall.common.constants.ApiCode;
import com.eightmall.common.constants.OrderStatus;
import com.eightmall.common.exception.BusinessException;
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
import com.eightmall.modules.product.dto.ProductResponse;
import com.eightmall.modules.product.service.ProductService;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final Map<Long, Map<Long, OrderEntity>> ordersByUserId = new ConcurrentHashMap<>();
    private final AtomicLong orderIdGenerator = new AtomicLong(1000L);
    private final ProductService productService;
    private final AddressService addressService;
    private final CartService cartService;
    private final PricingService pricingService;

    public OrderService(
            ProductService productService,
            AddressService addressService,
            CartService cartService,
            PricingService pricingService
    ) {
        this.productService = productService;
        this.addressService = addressService;
        this.cartService = cartService;
        this.pricingService = pricingService;
    }

    public OrderSettlementResponse preview(Long userId, AppOrderPreviewRequest request) {
        return buildSettlement(userId, request, false);
    }

    public OrderResponse create(Long userId, AppOrderCreateRequest request) {
        OrderSettlementBundle settlement = buildSettlementBundle(userId, request, true);
        LocalDateTime now = LocalDateTime.now();
        long orderId = orderIdGenerator.incrementAndGet();

        OrderEntity entity = new OrderEntity();
        entity.setId(orderId);
        entity.setUserId(userId);
        entity.setOrderNo(generateOrderNo(orderId, now));
        entity.setStatus(OrderStatus.PENDING_PAYMENT);
        entity.setSource(settlement.response.getSource());
        entity.setRemark(settlement.response.getRemark());
        entity.setItemCount(settlement.response.getItemCount());
        entity.setTotalQuantity(settlement.response.getTotalQuantity());
        entity.setTotalAmount(settlement.response.getTotalAmount());
        entity.setFreightAmount(settlement.response.getFreightAmount());
        entity.setPayAmount(settlement.response.getPayAmount());
        entity.setFinalAmount(settlement.response.getFinalAmount());
        entity.setAddressSnapshot(copyAddressSnapshot(settlement.response.getAddress()));
        entity.setItemsSnapshot(copyItemSnapshots(settlement.response.getItems()));
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);

        ordersByUserId.computeIfAbsent(userId, key -> new ConcurrentHashMap<>()).put(entity.getId(), entity);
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
        log.info("order paid, userId={}, orderId={}, orderNo={}, paidAt={}",
                userId, entity.getId(), entity.getOrderNo(), entity.getPaidAt());
        return toResponse(entity);
    }

    public List<OrderResponse> list(Long userId, String status) {
        return ordersByUserId.getOrDefault(userId, Map.of()).values().stream()
                .filter(order -> status == null || status.isBlank() || status.equals(order.getStatus()))
                .sorted(Comparator.comparing(OrderEntity::getCreatedAt).reversed()
                        .thenComparing(OrderEntity::getId).reversed())
                .map(this::toResponse)
                .toList();
    }

    public OrderResponse detail(Long userId, Long orderId) {
        return toResponse(getExistingOrder(userId, orderId));
    }

    public List<OrderResponse> listForAdmin(String status) {
        return ordersByUserId.values().stream()
                .flatMap(orderMap -> orderMap.values().stream())
                .filter(order -> status == null || status.isBlank() || status.equals(order.getStatus()))
                .sorted(Comparator.comparing(OrderEntity::getCreatedAt).reversed()
                        .thenComparing(OrderEntity::getId).reversed())
                .map(this::toResponse)
                .toList();
    }

    public OrderResponse detailForAdmin(Long orderId) {
        return toResponse(getExistingOrderForAdmin(orderId));
    }

    public OrderResponse ship(Long orderId) {
        OrderEntity entity = getExistingOrderForAdmin(orderId);
        transitionStatus(entity, OrderStatus.SHIPPED);
        entity.setUpdatedAt(LocalDateTime.now());
        log.info("order shipped by admin, orderId={}, orderNo={}", entity.getId(), entity.getOrderNo());
        return toResponse(entity);
    }

    public OrderResponse complete(Long orderId) {
        OrderEntity entity = getExistingOrderForAdmin(orderId);
        transitionStatus(entity, OrderStatus.COMPLETED);
        entity.setUpdatedAt(LocalDateTime.now());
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
        OrderEntity entity = ordersByUserId.getOrDefault(userId, Map.of()).get(orderId);
        if (entity == null) {
            throw new BusinessException(ApiCode.NOT_FOUND, "订单不存在");
        }
        return entity;
    }

    private OrderEntity getExistingOrderForAdmin(Long orderId) {
        return ordersByUserId.values().stream()
                .map(orderMap -> orderMap.get(orderId))
                .filter(entity -> entity != null)
                .findFirst()
                .orElseThrow(() -> new BusinessException(ApiCode.NOT_FOUND, "订单不存在"));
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
        response.setTotalQuantity(entity.getTotalQuantity());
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

    private String generateOrderNo(long orderId, LocalDateTime now) {
        return "EM" + now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + orderId;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static class OrderSettlementBundle {
        private OrderSettlementResponse response;
        private List<Long> productIdsToRemove = List.of();
    }
}
