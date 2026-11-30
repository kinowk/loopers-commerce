package com.loopers.interfaces.api.user;

import com.loopers.application.user.UserInput;
import com.loopers.domain.user.Gender;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class UserRequest {
    public record Join(
            String loginId,
            String name,
            Gender gender,
            LocalDate birthDate,
            String email
    ) {
        public UserInput.Join toInput() {
            return new UserInput.Join(loginId, name, gender, birthDate, email);
        }
    }
}
