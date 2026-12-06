package com.loopers.interfaces.api.like;

import com.loopers.interfaces.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Product Like V1 API", description = "상품 좋아요 API 입니다.")
public interface ProductLikeV1ApiSpec {

    @Operation(
            summary = "상품 좋아요 등록",
            description = "상품에 좋아요를 등록합니다. 이미 좋아요한 상품이면 아무 변화 없이 성공을 응답합니다."
    )
    ApiResponse<Void> like(
            @Parameter(in = ParameterIn.HEADER, name = "X-USER-ID", description = "사용자 ID", required = true)
            Long userId,
            @Parameter(in = ParameterIn.PATH, name = "productId", description = "좋아요할 상품 ID", required = true)
            Long productId
    );

    @Operation(
            summary = "상품 좋아요 취소",
            description = "상품 좋아요를 취소합니다. 좋아요하지 않은 상품이면 아무 변화 없이 성공을 응답합니다."
    )
    ApiResponse<Void> unlike(
            @Parameter(in = ParameterIn.HEADER, name = "X-USER-ID", description = "사용자 ID", required = true)
            Long userId,
            @Parameter(in = ParameterIn.PATH, name = "productId", description = "좋아요를 취소할 상품 ID", required = true)
            Long productId
    );

    @Operation(
            summary = "내가 좋아요한 상품 목록 조회",
            description = "X-USER-ID 헤더의 사용자가 좋아요한 상품 목록을 최근 좋아요 순으로 조회합니다. 삭제된 상품은 제외합니다."
    )
    ApiResponse<ProductLikeResponse.GetLikeProducts> getLikeProduct(
            @Parameter(in = ParameterIn.HEADER, name = "X-USER-ID", description = "조회할 사용자 ID", required = true)
            Long userId
    );
}
