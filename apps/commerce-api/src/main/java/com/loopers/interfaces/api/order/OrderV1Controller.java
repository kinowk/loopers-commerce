package com.loopers.interfaces.api.order;

import com.loopers.application.order.OrderFacade;
import com.loopers.application.order.OrderInput;
import com.loopers.application.order.OrderOutput;
import com.loopers.interfaces.api.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/orders")
public class OrderV1Controller implements OrderV1ApiSpec {

    private final OrderFacade orderFacade;

    @PostMapping
    public ApiResponse<OrderResponse.Create> order(
            @RequestHeader("X-USER-ID") Long userId,
            @RequestBody OrderRequest.Create request
    ) {
        OrderInput.Create input = request.toInput();
        OrderOutput.Create output = orderFacade.order(userId, input);
        OrderResponse.Create response = OrderResponse.Create.from(output);
        return ApiResponse.success(response);
    }

    @GetMapping
    public ApiResponse<OrderResponse.GetOrders> getOrders(@RequestHeader("X-USER-ID") Long userId) {
        OrderOutput.GetOrders output = orderFacade.getOrders(userId);
        OrderResponse.GetOrders response = OrderResponse.GetOrders.from(output);
        return ApiResponse.success(response);
    }

    @GetMapping("/{orderId}")
    public ApiResponse<OrderResponse.GetOrder> getOrder(@PathVariable("orderId") Long orderId) {
        OrderOutput.GetOrder output = orderFacade.getOrder(orderId);
        OrderResponse.GetOrder response = OrderResponse.GetOrder.from(output);
        return ApiResponse.success(response);
    }
}
