package com.loopers.application.order;

import com.loopers.domain.order.OrderCommand;
import com.loopers.domain.order.OrderResult;
import com.loopers.domain.order.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderFacade {

    private final OrderService orderService;

    @Transactional
    public OrderOutput.Create order(Long userId, OrderInput.Create input) {
        OrderCommand.Create command = input.toCommand();
        OrderResult.Create result = orderService.order(userId, command);
        return OrderOutput.Create.from(result);
    }

    public OrderOutput.GetOrders getOrders(Long userId) {
        OrderResult.GetOrders result = orderService.getOrders(userId);
        return OrderOutput.GetOrders.from(result);
    }

    public OrderOutput.GetOrder getOrder(Long orderId) {
        OrderResult.GetOrder result = orderService.getOrder(orderId);
        return OrderOutput.GetOrder.from(result);
    }
}
