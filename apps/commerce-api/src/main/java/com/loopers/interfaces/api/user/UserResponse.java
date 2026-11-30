package com.loopers.interfaces.api.user;

import com.loopers.application.user.UserOutput;
import com.loopers.domain.user.Gender;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class UserResponse {
    public record Join(
            Long userId,
            String loginId,
            String name,
            Gender gender,
            LocalDate birthDate,
            String email,
            LocalDateTime createdAt
    ) {
        public static Join from(UserOutput.Join output) {
            return new Join(
                    output.userId(),
                    output.loginId(),
                    output.name(),
                    output.gender(),
                    output.birthDate(),
                    output.email(),
                    output.createdAt()
            );
        }
    }

    public record MyInfo(
            Long userId,
            String loginId,
            String name,
            Gender gender,
            LocalDate birthDate,
            String email,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        public static MyInfo from(UserOutput.MyInfo output) {
            return new MyInfo(
                    output.userId(),
                    output.loginId(),
                    output.name(),
                    output.gender(),
                    output.birthDate(),
                    output.email(),
                    output.createdAt(),
                    output.updatedAt()
            );
        }
    }
}
