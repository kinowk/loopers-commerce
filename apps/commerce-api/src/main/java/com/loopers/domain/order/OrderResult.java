package com.loopers.domain.order;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class OrderResult {
    public record GetOrders(
            List<OrderSummary> getOrders
    ) {
        public static GetOrders from(List<Order> orders) {
            return new GetOrders(
                    orders.stream()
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
        public static OrderSummary from(Order order) {
            return new OrderSummary(
                    order.getOrderId(),
                    order.getUserId(),
                    order.getTotalAmount(),
                    order.getStatus()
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
        public static GetOrder from(Order order, List<OrderItem> orderItems) {
            return new GetOrder(
                    order.getOrderId(),
                    order.getUserId(),
                    order.getTotalAmount(),
                    order.getStatus(),
                    orderItems.stream()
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
        public static Item from(OrderItem orderItem) {
            return new Item(
                    orderItem.getOrderItemId(),
                    orderItem.getProductId(),
                    orderItem.getProductName(),
                    orderItem.getPrice(),
                    orderItem.getQuantity()
            );
        }
    }

    public record Create(
            Long orderId,
            Long userId,
            Long totalAmount,
            OrderStatus status
    ) {
        public static Create from(Order order) {
            return new Create(
                    order.getOrderId(),
                    order.getUserId(),
                    order.getTotalAmount(),
                    order.getStatus()
            );
        }
    }
}
