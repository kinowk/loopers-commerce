package com.loopers.interfaces.api.point;

import com.loopers.application.point.PointFacade;
import com.loopers.application.point.PointInput;
import com.loopers.application.point.PointOutput;
import com.loopers.interfaces.api.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/points")
public class PointV1Controller implements PointV1ApiSpec {

    private final PointFacade pointFacade;

    @Override
    @PostMapping("/charge")
    public ApiResponse<PointResponse.Charge> charge(
            @RequestHeader("X-USER-ID") Long userId,
            @RequestBody PointRequest.Charge request
    ) {
        PointOutput.Charge output = pointFacade.charge(userId, request.toInput());
        PointResponse.Charge response = PointResponse.Charge.from(output);
        return ApiResponse.success(response);
    }

    @Override
    @GetMapping
    public ApiResponse<PointResponse.GetPoint> getPoint(@RequestHeader("X-USER-ID") Long userId) {
        PointOutput.GetPoint output = pointFacade.getPoint(userId);
        PointResponse.GetPoint response = PointResponse.GetPoint.from(output);
        return ApiResponse.success(response);
    }
}
