package com.loopers.application.order;

import com.loopers.domain.order.OrderResult;
import com.loopers.domain.order.OrderStatus;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class OrderOutput {
    public record GetOrders(
            List<OrderSummary> getOrders
    ) {
        public static GetOrders from(OrderResult.GetOrders result) {
            return new GetOrders(
                    result.getOrders().stream()
                            .map(OrderSummary::from)
                            .toList()
            );
        }
    }

    public record OrderSummary(
            Long orderId,
            Long userId,
            Long totalAmount,
            OrderStatus status
    ) {
        public static OrderSummary from(OrderResult.OrderSummary result) {
            return new OrderSummary(
                    result.orderId(),
                    result.userId(),
                    result.totalAmount(),
                    result.status()
            );
        }
    }

    public record GetOrder(
            Long orderId,
            Long userId,
            Long totalAmount,
            OrderStatus status,
            List<Item> items
    ) {
        public static GetOrder from(OrderResult.GetOrder result) {
            return new GetOrder(
                    result.orderId(),
                    result.userId(),
                    result.totalAmount(),
                    result.status(),
                    result.items().stream()
                            .map(Item::from)
                            .toList()
            );
        }
    }

    public record Item(
            Long orderItemId,
            Long productId,
            String productName,
            Long price,
            Long quantity
    ) {
        public static Item from(OrderResult.Item result) {
            return new Item(
                    result.orderItemId(),
                    result.productId(),
                    result.productName(),
                    result.price(),
                    result.quantity()
            );
        }
    }

    public record Create(
            Long orderId,
            Long userId,
            Long totalAmount,
            OrderStatus status
    ) {
        public static Create from(OrderResult.Create result) {
            return new Create(
                    result.orderId(),
                    result.userId(),
                    result.totalAmount(),
                    result.status()
            );
        }
    }
}
