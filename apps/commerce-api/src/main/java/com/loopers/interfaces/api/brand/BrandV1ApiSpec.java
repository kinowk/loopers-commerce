package com.loopers.interfaces.api.brand;

import com.loopers.interfaces.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Brand V1 API", description = "브랜드 API 입니다.")
public interface BrandV1ApiSpec {

    @Operation(
            summary = "브랜드 조회",
            description = "브랜드 ID 로 브랜드 정보를 조회합니다. 존재하지 않는 브랜드이면 404 를 응답합니다."
    )
    ApiResponse<BrandResponse.GetBrand> getBrand(
            @Parameter(in = ParameterIn.PATH, name = "brandId", description = "조회할 브랜드 ID", required = true)
            Long brandId
    );
}
