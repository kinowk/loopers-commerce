package com.loopers.application.user;

import com.loopers.domain.user.Gender;
import com.loopers.domain.user.UserCommand;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class UserInput {
    public record Join(
            String loginId,
            String name,
            Gender gender,
            LocalDate birthDate,
            String email
    ) {
        public UserCommand.Join toCommand() {
            return new UserCommand.Join(loginId, name, gender, birthDate, email);
        }
    }
}
