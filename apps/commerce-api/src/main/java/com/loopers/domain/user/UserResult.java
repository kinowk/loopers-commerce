package com.loopers.domain.user;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class UserResult {
    public record Join(
            Long userId,
            String loginId,
            String name,
            Gender gender,
            LocalDate birthDate,
            String email,
            LocalDateTime createdAt
    ) {
        public static Join from(com.loopers.domain.user.User user) {
            return new Join(
                    user.getUserId(),
                    user.getLoginId(),
                    user.getName(),
                    user.getGender(),
                    user.getBirthDate(),
                    user.getEmail(),
                    user.getCreatedAt()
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
        public static GetUser from(com.loopers.domain.user.User user) {
            return new GetUser(
                    user.getUserId(),
                    user.getLoginId(),
                    user.getName(),
                    user.getGender(),
                    user.getBirthDate(),
                    user.getEmail(),
                    user.getCreatedAt(),
                    user.getUpdatedAt()
            );
        }
    }
}
