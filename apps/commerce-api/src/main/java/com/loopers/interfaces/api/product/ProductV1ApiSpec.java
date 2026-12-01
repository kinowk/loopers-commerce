package com.loopers.interfaces.api.product;

import com.loopers.interfaces.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Product V1 API", description = "상품 API 입니다.")
public interface ProductV1ApiSpec {

    @Operation(
            summary = "상품 조회",
            description = "상품 ID 로 상품 정보를 조회합니다. 존재하지 않는 상품이면 404 를 응답합니다."
    )
    ApiResponse<ProductResponse.GetProduct> getProduct(
            @Parameter(in = ParameterIn.PATH, name = "productId", description = "조회할 상품 ID", required = true)
            Long productId
    );
}
