package com.loopers.interfaces.api.point;

import com.loopers.interfaces.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Point V1 API", description = "포인트 API 입니다.")
public interface PointV1ApiSpec {

    @Operation(
            summary = "포인트 충전",
            description = "X-USER-ID 헤더의 사용자 포인트를 충전하고 충전 후 잔액과 충전 이력을 응답합니다. 충전 금액이 0 이하이면 400, 존재하지 않는 사용자이면 404 를 응답합니다."
    )
    ApiResponse<PointResponse.Charge> charge(
            @Parameter(in = ParameterIn.HEADER, name = "X-USER-ID", description = "충전할 사용자 ID", required = true)
            Long userId,
            PointRequest.Charge request
    );

    @Operation(
            summary = "포인트 조회",
            description = "X-USER-ID 헤더의 사용자 포인트 잔액을 조회합니다. 존재하지 않는 사용자이면 404 를 응답합니다."
    )
    ApiResponse<PointResponse.GetPoint> getPoint(
            @Parameter(in = ParameterIn.HEADER, name = "X-USER-ID", description = "조회할 사용자 ID", required = true)
            Long userId
    );
}
