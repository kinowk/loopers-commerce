package com.loopers.interfaces.api.order;

import com.loopers.interfaces.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Order V1 API", description = "주문 API 입니다.")
public interface OrderV1ApiSpec {

    @Operation(
            summary = "주문 생성",
            description = "주문할 상품 ID 와 수량 목록으로 주문을 생성하고 포인트로 결제합니다. "
    )
    ApiResponse<OrderResponse.Create> order(
            @Parameter(in = ParameterIn.HEADER, name = "X-USER-ID", description = "주문하는 사용자 ID", required = true)
            Long userId,
            OrderRequest.Create request
    );

    @Operation(
            summary = "내 주문 목록 조회",
            description = "X-USER-ID 헤더의 사용자가 주문한 목록을 조회합니다."
    )
    ApiResponse<OrderResponse.GetOrders> getOrders(
            @Parameter(in = ParameterIn.HEADER, name = "X-USER-ID", description = "조회할 사용자 ID", required = true)
            Long userId
    );

    @Operation(
            summary = "주문 상세 조회",
            description = "주문 ID 로 주문 정보와 주문 상품 목록을 조회합니다. 존재하지 않는 주문이면 404 를 응답합니다."
    )
    ApiResponse<OrderResponse.GetOrder> getOrder(
            @Parameter(in = ParameterIn.PATH, name = "orderId", description = "조회할 주문 ID", required = true)
            Long orderId
    );
}
