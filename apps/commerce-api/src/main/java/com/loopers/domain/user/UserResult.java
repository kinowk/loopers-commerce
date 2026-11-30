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
        public static Join from(User user) {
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
        public static MyInfo from(User user) {
            return new MyInfo(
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
