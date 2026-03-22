package com.eightmall.common.service;

import com.eightmall.modules.order.dto.OrderItemSnapshotResponse;
import com.eightmall.modules.product.dto.ProductResponse;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PricingService {

    public boolean isQuoteProduct(ProductResponse product) {
        return "quote".equals(product.getPriceMode()) || product.getDisplayPrice() == null || product.getDisplayPrice() <= 0;
    }

    public boolean supportsDirectOrder(ProductResponse product) {
        return "standard".equals(product.getProductType())
                && "fixed".equals(product.getPriceMode())
                && product.getDisplayPrice() != null
                && product.getDisplayPrice() > 0;
    }

    public int calculateProductSubtotal(ProductResponse product, Integer quantity) {
        if (isQuoteProduct(product)) {
            return 0;
        }
        return product.getDisplayPrice() * quantity;
    }

    public OrderAmountSummary summarizeOrderItems(List<OrderItemSnapshotResponse> items) {
        int totalQuantity = items.stream().mapToInt(OrderItemSnapshotResponse::getQuantity).sum();
        int totalAmount = items.stream().mapToInt(OrderItemSnapshotResponse::getSubtotalAmount).sum();
        int freightAmount = 0;
        int payAmount = totalAmount + freightAmount;
        return new OrderAmountSummary(totalQuantity, totalAmount, freightAmount, payAmount, payAmount);
    }

    public record OrderAmountSummary(
            int totalQuantity,
            int totalAmount,
            int freightAmount,
            int payAmount,
            int finalAmount
    ) {
    }
}
