package com.eightmall.modules.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eightmall.modules.customdemand.entity.CustomDemandEntity;
import com.eightmall.modules.customdemand.mapper.CustomDemandMapper;
import com.eightmall.modules.order.entity.OrderEntity;
import com.eightmall.modules.order.mapper.OrderMapper;
import com.eightmall.modules.product.entity.ProductEntity;
import com.eightmall.modules.product.mapper.ProductMapper;
import com.eightmall.modules.system.dto.DashboardSummaryResponse;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 工作台服务。
 */
@Service
public class DashboardService {

    private final ProductMapper productMapper;
    private final OrderMapper orderMapper;
    private final CustomDemandMapper customDemandMapper;

    public DashboardService(ProductMapper productMapper, OrderMapper orderMapper, CustomDemandMapper customDemandMapper) {
        this.productMapper = productMapper;
        this.orderMapper = orderMapper;
        this.customDemandMapper = customDemandMapper;
    }

    /**
     * 获取工作台汇总数据。
     */
    public DashboardSummaryResponse getSummary() {
        DashboardSummaryResponse response = new DashboardSummaryResponse();

        // 商品总数（排除已删除）
        long totalProducts = productMapper.selectCount(
                new LambdaQueryWrapper<ProductEntity>()
                        .isNull(ProductEntity::getDeletedAt)
        );
        response.setTotalProducts(totalProducts);

        // 上架商品数
        long publishedProducts = productMapper.selectCount(
                new LambdaQueryWrapper<ProductEntity>()
                        .isNull(ProductEntity::getDeletedAt)
                        .eq(ProductEntity::getStatus, "published")
        );
        response.setPublishedProducts(publishedProducts);

        // 订单总数
        long totalOrders = orderMapper.selectCount(null);
        response.setTotalOrders(totalOrders);

        // 待支付订单数
        long pendingPaymentOrders = orderMapper.selectCount(
                new LambdaQueryWrapper<OrderEntity>()
                        .eq(OrderEntity::getStatus, "pending_payment")
        );
        response.setPendingPaymentOrders(pendingPaymentOrders);

        // 待发货订单数（已支付）
        long paidOrders = orderMapper.selectCount(
                new LambdaQueryWrapper<OrderEntity>()
                        .eq(OrderEntity::getStatus, "paid")
        );
        response.setPaidOrders(paidOrders);

        // 近7日订单金额
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        List<OrderEntity> recentOrders = orderMapper.selectList(
                new LambdaQueryWrapper<OrderEntity>()
                        .ge(OrderEntity::getCreatedAt, sevenDaysAgo)
                        .ne(OrderEntity::getStatus, "cancelled")
        );
        long recentAmount = recentOrders.stream()
                .mapToLong(order -> order.getFinalAmount() != null ? order.getFinalAmount() : 0L)
                .sum();
        response.setRecentSevenDaysAmount(recentAmount);

        // 新需求数（status='new'）
        long newDemandCount = customDemandMapper.selectCount(
                new LambdaQueryWrapper<CustomDemandEntity>()
                        .eq(CustomDemandEntity::getStatus, "new")
        );
        response.setNewDemandCount(newDemandCount);

        // 待联系数（status='new'）
        response.setPendingContactCount(newDemandCount);

        // 总需求数
        long totalDemandCount = customDemandMapper.selectCount(null);
        response.setTotalDemandCount(totalDemandCount);

        return response;
    }
}
