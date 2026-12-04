package com.loopers.domain.like;

import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductLikeTest {

    @DisplayName("상품 좋아요를 생성할 때, ")
    @Nested
    class Create {

        @DisplayName("상품 ID와 유저 ID가 주어지면, 정상적으로 생성된다.")
        @Test
        void createsProductLike_whenIdsAreProvided() {
            // arrange
            Long productId = 1L;
            Long userId = 2L;

            // act
            ProductLike productLike = ProductLike.of(productId, userId);

            // assert
            assertAll(
                    () -> assertThat(productLike.getProductId()).isEqualTo(productId),
                    () -> assertThat(productLike.getUserId()).isEqualTo(userId)
            );
        }

        @DisplayName("상품 ID가 null이면, BAD_REQUEST 예외가 발생한다.")
        @Test
        void throwsBadRequest_whenProductIdIsNull() {
            // act
            CoreException result = assertThrows(CoreException.class, () -> ProductLike.of(null, 1L));

            // assert
            assertThat(result.getErrorType()).isEqualTo(ErrorType.BAD_REQUEST);
        }

        @DisplayName("유저 ID가 null이면, BAD_REQUEST 예외가 발생한다.")
        @Test
        void throwsBadRequest_whenUserIdIsNull() {
            // act
            CoreException result = assertThrows(CoreException.class, () -> ProductLike.of(1L, null));

            // assert
            assertThat(result.getErrorType()).isEqualTo(ErrorType.BAD_REQUEST);
        }
    }
}
