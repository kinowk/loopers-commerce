package com.loopers.interfaces.api.order;

import com.loopers.application.order.OrderOutput;
import com.loopers.domain.order.OrderStatus;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class OrderResponse {
    public record Create(
            Long orderId,
            Long userId,
            Long totalAmount,
            OrderStatus status
    ) {
        public static Create from(OrderOutput.Create output) {
            return new Create(
                    output.orderId(),
                    output.userId(),
                    output.totalAmount(),
                    output.status()
            );
        }
    }

    public record GetOrders(
            List<OrderSummary> orders
    ) {
        public static GetOrders from(OrderOutput.GetOrders output) {
            return new GetOrders(
                    output.getOrders().stream()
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
        public static OrderSummary from(OrderOutput.OrderSummary output) {
            return new OrderSummary(
                    output.orderId(),
                    output.userId(),
                    output.totalAmount(),
                    output.status()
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
        public static GetOrder from(OrderOutput.GetOrder output) {
            return new GetOrder(
                    output.orderId(),
                    output.userId(),
                    output.totalAmount(),
                    output.status(),
                    output.items().stream()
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
        public static Item from(OrderOutput.Item output) {
            return new Item(
                    output.orderItemId(),
                    output.productId(),
                    output.productName(),
                    output.price(),
                    output.quantity()
            );
        }
    }
}
