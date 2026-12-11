package com.loopers.domain.user;

import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserResult.Join join(UserCommand.Join command) {
        if (userRepository.existsByLoginId(command.loginId())) {
            throw new CoreException(ErrorType.CONFLICT, "이미 사용 중인 ID 입니다.");
        }

        User user = com.loopers.domain.user.User.of(
                command.loginId(),
                command.name(),
                command.gender(),
                command.birthDate(),
                command.email()
        );
        User savedUser = userRepository.save(user);
        return UserResult.Join.from(savedUser);
    }

    public UserResult.GetUser getUser(Long userId) {
        User user = userRepository.findById(userId)
                .filter(found -> !found.isDeleted())
                .orElseThrow(() -> new CoreException(ErrorType.NOT_FOUND, "존재하지 않는 사용자입니다."));
        return UserResult.GetUser.from(user);
    }
}
