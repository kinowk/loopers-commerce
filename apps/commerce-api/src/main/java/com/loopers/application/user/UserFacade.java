package com.loopers.application.user;

import com.loopers.domain.point.PointService;
import com.loopers.domain.user.UserResult;
import com.loopers.domain.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserFacade {

    private final UserService userService;
    private final PointService pointService;

    @Transactional
    public UserOutput.Join join(UserInput.Join input) {
        UserResult.Join result = userService.join(input.toCommand());
        pointService.createInit(result.userId());
        return UserOutput.Join.from(result);
    }

    public UserOutput.GetUser getUser(Long userId) {
        UserResult.GetUser result = userService.getUser(userId);
        return UserOutput.GetUser.from(result);
    }
}
