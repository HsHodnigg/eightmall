package com.eightmall.modules.order.controller;

import com.eightmall.common.annotation.AppAuthRequired;
import com.eightmall.common.exception.UnauthorizedException;
import com.eightmall.common.security.AuthContext;
import com.eightmall.common.security.AuthUser;
import com.eightmall.modules.order.dto.AppOrderCreateRequest;
import com.eightmall.modules.order.dto.AppOrderPreviewRequest;
import com.eightmall.modules.order.dto.OrderResponse;
import com.eightmall.modules.order.dto.OrderSettlementResponse;
import com.eightmall.modules.order.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

@Validated
@RestController
@RequestMapping("/api/app/orders")
@AppAuthRequired
public class AppOrderController {

    private final OrderService orderService;

    public AppOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public List<OrderResponse> list(@RequestParam(required = false) String status) {
        return orderService.list(requireUserId(), status);
    }

    @GetMapping("/{orderId}")
    public OrderResponse detail(@PathVariable Long orderId) {
        return orderService.detail(requireUserId(), orderId);
    }

    @PostMapping("/preview")
    public OrderSettlementResponse preview(@Valid @RequestBody AppOrderPreviewRequest request) {
        return orderService.preview(requireUserId(), request);
    }

    @PostMapping
    public OrderResponse create(@Valid @RequestBody AppOrderCreateRequest request) {
        return orderService.create(requireUserId(), request);
    }

    @PostMapping("/{orderId}/pay")
    public OrderResponse pay(@PathVariable Long orderId) {
        return orderService.pay(requireUserId(), orderId);
    }

    private Long requireUserId() {
        AuthUser authUser = AuthContext.get();
        if (authUser == null) {
            throw new UnauthorizedException("未登录");
        }
        return authUser.getId();
    }
}
