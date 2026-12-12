package com.loopers.application.point;

import com.loopers.domain.point.PointResult;
import com.loopers.domain.point.PointService;
import com.loopers.domain.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PointFacade {

    private final PointService pointService;
    private final UserService userService;

    @Transactional
    public PointOutput.Charge charge(Long userId, PointInput.Charge input) {
        userService.getUser(userId);
        PointResult.Charge result = pointService.charge(userId, input.toCommand());
        return PointOutput.Charge.from(result);
    }

    public PointOutput.GetPoint getPoint(Long userId) {
        userService.getUser(userId);
        PointResult.GetPoint result = pointService.getPoint(userId);
        return PointOutput.GetPoint.from(result);
    }
}
