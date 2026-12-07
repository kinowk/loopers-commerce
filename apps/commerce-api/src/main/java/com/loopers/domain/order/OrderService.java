package com.loopers.domain.order;

import com.loopers.domain.product.Product;
import com.loopers.domain.product.ProductRepository;
import com.loopers.domain.product.ProductStatus;
import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;

    public OrderResult.Create order(Long userId, OrderCommand.Create command) {
        List<OrderCommand.Item> items = command.items();
        validateItems(items);

        List<Long> productIds = items.stream()
                .map(OrderCommand.Item::productId)
                .toList();
        Map<Long, Product> productMap = getOrderableProducts(productIds);

        long totalAmount = items.stream()
                .mapToLong(item -> Math.multiplyExact(productMap.get(item.productId()).getPrice(), item.quantity()))
                .reduce(0L, Math::addExact);

        Order order = orderRepository.save(Order.create(userId, totalAmount));

        List<OrderItem> orderItems = items.stream()
                .map(item -> {
                    Product product = productMap.get(item.productId());
                    return OrderItem.of(order.getOrderId(), product.getProductId(), product.getName(), product.getPrice(), item.quantity());
                })
                .toList();
        orderItemRepository.saveAll(orderItems);

        return OrderResult.Create.from(order);
    }

    private void validateItems(List<OrderCommand.Item> items) {
        if (items == null || items.isEmpty()) {
            throw new CoreException(ErrorType.BAD_REQUEST, "주문 상품이 비어 있습니다.");
        }
        for (OrderCommand.Item item : items) {
            if (item == null || item.productId() == null) {
                throw new CoreException(ErrorType.BAD_REQUEST, "주문 상품 ID 는 필수입니다.");
            }
            if (item.quantity() == null || item.quantity() <= 0) {
                throw new CoreException(ErrorType.BAD_REQUEST, "주문 수량은 1개 이상이어야 합니다.");
            }
        }
        long distinctCount = new HashSet<>(items.stream().map(OrderCommand.Item::productId).toList()).size();
        if (distinctCount != items.size()) {
            throw new CoreException(ErrorType.BAD_REQUEST, "같은 상품을 중복으로 주문할 수 없습니다.");
        }
    }

    private Map<Long, Product> getOrderableProducts(List<Long> productIds) {
        Map<Long, Product> productMap = productRepository.findAllActiveByIds(productIds).stream()
                .collect(Collectors.toMap(Product::getProductId, Function.identity()));
        if (productMap.size() != productIds.size()) {
            throw new CoreException(ErrorType.NOT_FOUND, "존재하지 않는 상품이 포함되어 있습니다.");
        }
        boolean hasNotOnSale = productMap.values().stream()
                .anyMatch(product -> product.getStatus() != ProductStatus.ON_SALE);
        if (hasNotOnSale) {
            throw new CoreException(ErrorType.BAD_REQUEST, "판매 중이 아닌 상품이 포함되어 있습니다.");
        }
        return productMap;
    }

    public OrderResult.GetOrders getOrders(Long userId) {
        List<Order> orders = orderRepository.findByUserId(userId);
        return OrderResult.GetOrders.from(orders);
    }

    public OrderResult.GetOrder getOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new CoreException(ErrorType.NOT_FOUND, "주문을 찾을 수 없습니다."));
        List<OrderItem> orderItems = orderItemRepository.findByOrderId(order.getOrderId());
        return OrderResult.GetOrder.from(order, orderItems);
    }
}
