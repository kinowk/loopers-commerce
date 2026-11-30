package com.loopers.domain.user;

import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UserTest {

    private static final String LOGIN_ID = "loopers01";
    private static final String NAME = "루퍼스";
    private static final Gender GENDER = Gender.MALE;
    private static final LocalDate BIRTH_DATE = LocalDate.of(1995, 3, 15);
    private static final String EMAIL = "loopers@example.com";

    @DisplayName("사용자를 생성할 때, ")
    @Nested
    class Create {

        @DisplayName("모든 값이 올바르면, 정상적으로 생성된다.")
        @Test
        void createsUser_whenAllValuesAreValid() {
            // act
            User user = User.of(LOGIN_ID, NAME, GENDER, BIRTH_DATE, EMAIL);

            // assert
            assertAll(
                    () -> assertThat(user.getLoginId()).isEqualTo(LOGIN_ID),
                    () -> assertThat(user.getName()).isEqualTo(NAME),
                    () -> assertThat(user.getGender()).isEqualTo(GENDER),
                    () -> assertThat(user.getBirthDate()).isEqualTo(BIRTH_DATE),
                    () -> assertThat(user.getEmail()).isEqualTo(EMAIL),
                    () -> assertThat(user.isDeleted()).isFalse()
            );
        }

        @DisplayName("ID가 영문 및 숫자 10자 이내이면, 정상적으로 생성된다.")
        @ParameterizedTest
        @ValueSource(strings = {"a", "A1", "abcdefghij", "0123456789"})
        void createsUser_whenLoginIdIsValid(String loginId) {
            // act
            User user = User.of(loginId, NAME, GENDER, BIRTH_DATE, EMAIL);

            // assert
            assertThat(user.getLoginId()).isEqualTo(loginId);
        }

        @DisplayName("ID가 비어 있거나, 10자를 초과하거나, 영문/숫자 외 문자를 포함하면, BAD_REQUEST 예외가 발생한다.")
        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {" ", "abcdefghijk", "loop_ers", "루퍼스", "loop ers"})
        void throwsBadRequest_whenLoginIdIsInvalid(String loginId) {
            // act
            CoreException result = assertThrows(CoreException.class,
                    () -> User.of(loginId, NAME, GENDER, BIRTH_DATE, EMAIL));

            // assert
            assertThat(result.getErrorType()).isEqualTo(ErrorType.BAD_REQUEST);
        }

        @DisplayName("이름이 비어 있으면, BAD_REQUEST 예외가 발생한다.")
        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {" "})
        void throwsBadRequest_whenNameIsBlank(String name) {
            // act
            CoreException result = assertThrows(CoreException.class,
                    () -> User.of(LOGIN_ID, name, GENDER, BIRTH_DATE, EMAIL));

            // assert
            assertThat(result.getErrorType()).isEqualTo(ErrorType.BAD_REQUEST);
        }

        @DisplayName("성별이 없으면, BAD_REQUEST 예외가 발생한다.")
        @Test
        void throwsBadRequest_whenGenderIsNull() {
            // act
            CoreException result = assertThrows(CoreException.class,
                    () -> User.of(LOGIN_ID, NAME, null, BIRTH_DATE, EMAIL));

            // assert
            assertThat(result.getErrorType()).isEqualTo(ErrorType.BAD_REQUEST);
        }

        @DisplayName("생년월일이 오늘이면, 정상적으로 생성된다.")
        @Test
        void createsUser_whenBirthDateIsToday() {
            // arrange
            LocalDate today = LocalDate.now();

            // act
            User user = User.of(LOGIN_ID, NAME, GENDER, today, EMAIL);

            // assert
            assertThat(user.getBirthDate()).isEqualTo(today);
        }

        @DisplayName("생년월일이 없으면, BAD_REQUEST 예외가 발생한다.")
        @Test
        void throwsBadRequest_whenBirthDateIsNull() {
            // act
            CoreException result = assertThrows(CoreException.class,
                    () -> User.of(LOGIN_ID, NAME, GENDER, null, EMAIL));

            // assert
            assertThat(result.getErrorType()).isEqualTo(ErrorType.BAD_REQUEST);
        }

        @DisplayName("생년월일이 미래이면, BAD_REQUEST 예외가 발생한다.")
        @Test
        void throwsBadRequest_whenBirthDateIsInFuture() {
            // arrange
            LocalDate tomorrow = LocalDate.now().plusDays(1);

            // act
            CoreException result = assertThrows(CoreException.class,
                    () -> User.of(LOGIN_ID, NAME, GENDER, tomorrow, EMAIL));

            // assert
            assertThat(result.getErrorType()).isEqualTo(ErrorType.BAD_REQUEST);
        }

        @DisplayName("이메일이 xx@yy.zz 형식이 아니면, BAD_REQUEST 예외가 발생한다.")
        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {" ", "loopers", "loopers@", "@example.com", "loopers@example", "loopers@@example.com"})
        void throwsBadRequest_whenEmailIsInvalid(String email) {
            // act
            CoreException result = assertThrows(CoreException.class,
                    () -> User.of(LOGIN_ID, NAME, GENDER, BIRTH_DATE, email));

            // assert
            assertAll(
                    () -> assertThat(result.getErrorType()).isEqualTo(ErrorType.BAD_REQUEST),
                    () -> assertThat(result.getCustomMessage()).contains("이메일")
            );
        }
    }

    @DisplayName("사용자를 삭제할 때, ")
    @Nested
    class Delete {

        @DisplayName("삭제하면, 삭제 상태가 된다.")
        @Test
        void marksDeleted() {
            // arrange
            User user = User.of(LOGIN_ID, NAME, GENDER, BIRTH_DATE, EMAIL);

            // act
            user.delete();

            // assert
            assertAll(
                    () -> assertThat(user.isDeleted()).isTrue(),
                    () -> assertThat(user.getDeletedAt()).isNotNull()
            );
        }

        @DisplayName("이미 삭제된 사용자를 다시 삭제해도, 최초 삭제 시각이 유지된다.")
        @Test
        void keepsFirstDeletedAt_whenDeletedTwice() {
            // arrange
            User user = User.of(LOGIN_ID, NAME, GENDER, BIRTH_DATE, EMAIL);
            user.delete();
            var firstDeletedAt = user.getDeletedAt();

            // act
            user.delete();

            // assert
            assertThat(user.getDeletedAt()).isEqualTo(firstDeletedAt);
        }
    }
}
