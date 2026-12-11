package com.loopers.application.user;

import com.loopers.domain.user.Gender;
import com.loopers.domain.user.UserResult;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class UserOutput {
    public record Join(
            Long userId,
            String loginId,
            String name,
            Gender gender,
            LocalDate birthDate,
            String email,
            LocalDateTime createdAt
    ) {
        public static Join from(UserResult.Join result) {
            return new Join(
                    result.userId(),
                    result.loginId(),
                    result.name(),
                    result.gender(),
                    result.birthDate(),
                    result.email(),
                    result.createdAt()
            );
        }
    }

    public record GetUser(
            Long userId,
            String loginId,
            String name,
            Gender gender,
            LocalDate birthDate,
            String email,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        public static GetUser from(UserResult.GetUser result) {
            return new GetUser(
                    result.userId(),
                    result.loginId(),
                    result.name(),
                    result.gender(),
                    result.birthDate(),
                    result.email(),
                    result.createdAt(),
                    result.updatedAt()
            );
        }
    }
}
