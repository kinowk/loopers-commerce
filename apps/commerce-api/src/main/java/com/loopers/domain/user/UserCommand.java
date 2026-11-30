package com.loopers.domain.user;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class UserCommand {
    public record Join(
            String loginId,
            String name,
            Gender gender,
            LocalDate birthDate,
            String email
    ) {
    }
}
