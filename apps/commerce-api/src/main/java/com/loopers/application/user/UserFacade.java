package com.loopers.application.user;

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

    @Transactional
    public UserOutput.Join join(UserInput.Join input) {
        UserResult.Join result = userService.join(input.toCommand());
        return UserOutput.Join.from(result);
    }

    public UserOutput.MyInfo getMyInfo(Long userId) {
        UserResult.MyInfo result = userService.getMyInfo(userId);
        return UserOutput.MyInfo.from(result);
    }
}
