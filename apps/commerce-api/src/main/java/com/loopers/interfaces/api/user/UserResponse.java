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
        public static GetUser from(UserOutput.GetUser output) {
            return new GetUser(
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
