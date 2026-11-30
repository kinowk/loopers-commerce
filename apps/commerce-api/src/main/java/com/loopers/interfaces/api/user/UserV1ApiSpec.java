package com.loopers.interfaces.api.user;

import com.loopers.interfaces.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "User V1 API", description = "회원 API 입니다.")
public interface UserV1ApiSpec {

    @Operation(
            summary = "회원 가입",
            description = "ID, 이름, 성별, 생년월일, 이메일로 회원 가입합니다. 이미 사용 중인 ID 이면 409 를 응답합니다."
    )
    ApiResponse<UserResponse.Join> join(UserRequest.Join request);

    @Operation(
            summary = "내 정보 조회",
            description = "X-USER-ID 헤더의 사용자 정보를 조회합니다. 존재하지 않거나 탈퇴한 사용자이면 404 를 응답합니다."
    )
    ApiResponse<UserResponse.MyInfo> getMyInfo(
            @Parameter(in = ParameterIn.HEADER, name = "X-USER-ID", description = "조회할 사용자 ID", required = true)
            Long userId
    );
}
