package com.loopers.domain.brand;

import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BrandTest {

    private static final String NAME = "루퍼스";

    @DisplayName("브랜드를 생성할 때, ")
    @Nested
    class Create {

        @DisplayName("이름이 올바르면, 정상적으로 생성된다.")
        @Test
        void createsBrand_whenNameIsValid() {
            // act
            Brand brand = Brand.of(NAME);

            // assert
            assertAll(
                    () -> assertThat(brand.getName()).isEqualTo(NAME),
                    () -> assertThat(brand.isDeleted()).isFalse()
            );
        }

        @DisplayName("이름이 비어 있으면, BAD_REQUEST 예외가 발생한다.")
        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {" ", "\t", "\n"})
        void throwsBadRequest_whenNameIsBlank(String name) {
            // act
            CoreException result = assertThrows(CoreException.class, () -> Brand.of(name));

            // assert
            assertThat(result.getErrorType()).isEqualTo(ErrorType.BAD_REQUEST);
        }
    }

    @DisplayName("브랜드를 삭제할 때, ")
    @Nested
    class Delete {

        @DisplayName("삭제하면, 삭제 상태가 된다.")
        @Test
        void marksDeleted() {
            // arrange
            Brand brand = Brand.of(NAME);

            // act
            brand.delete();

            // assert
            assertAll(
                    () -> assertThat(brand.isDeleted()).isTrue(),
                    () -> assertThat(brand.getDeletedAt()).isNotNull()
            );
        }

        @DisplayName("이미 삭제된 브랜드를 다시 삭제해도, 최초 삭제 시각이 유지된다.")
        @Test
        void keepsFirstDeletedAt_whenDeletedTwice() {
            // arrange
            Brand brand = Brand.of(NAME);
            brand.delete();
            var firstDeletedAt = brand.getDeletedAt();

            // act
            brand.delete();

            // assert
            assertThat(brand.getDeletedAt()).isEqualTo(firstDeletedAt);
        }
    }
}
