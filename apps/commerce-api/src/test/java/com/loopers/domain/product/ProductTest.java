package com.loopers.domain.product;

import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductTest {

    private static final String NAME = "루퍼스 티셔츠";
    private static final Long BRAND_ID = 1L;
    private static final Long PRICE = 10_000L;
    private static final Long STOCK = 100L;
    private static final ProductStatus STATUS = ProductStatus.ON_SALE;

    @DisplayName("상품을 생성할 때, ")
    @Nested
    class Create {

        @DisplayName("모든 값이 올바르면, 정상적으로 생성된다.")
        @Test
        void createsProduct_whenAllValuesAreValid() {
            // act
            Product product = Product.of(NAME, BRAND_ID, PRICE, STOCK, STATUS);

            // assert
            assertAll(
                    () -> assertThat(product.getName()).isEqualTo(NAME),
                    () -> assertThat(product.getBrandId()).isEqualTo(BRAND_ID),
                    () -> assertThat(product.getPrice()).isEqualTo(PRICE),
                    () -> assertThat(product.getStock()).isEqualTo(STOCK),
                    () -> assertThat(product.getStatus()).isEqualTo(STATUS),
                    () -> assertThat(product.isDeleted()).isFalse()
            );
        }

        @DisplayName("이름이 비어 있으면, BAD_REQUEST 예외가 발생한다.")
        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {" ", "\t", "\n"})
        void throwsBadRequest_whenNameIsBlank(String name) {
            // act
            CoreException result = assertThrows(CoreException.class,
                    () -> Product.of(name, BRAND_ID, PRICE, STOCK, STATUS));

            // assert
            assertThat(result.getErrorType()).isEqualTo(ErrorType.BAD_REQUEST);
        }

        @DisplayName("브랜드 ID가 없으면, BAD_REQUEST 예외가 발생한다.")
        @Test
        void throwsBadRequest_whenBrandIdIsNull() {
            // act
            CoreException result = assertThrows(CoreException.class,
                    () -> Product.of(NAME, null, PRICE, STOCK, STATUS));

            // assert
            assertThat(result.getErrorType()).isEqualTo(ErrorType.BAD_REQUEST);
        }

        @DisplayName("가격이 1원 이상이면, 정상적으로 생성된다.")
        @ParameterizedTest
        @ValueSource(longs = {1L, 10_000L, Long.MAX_VALUE})
        void createsProduct_whenPriceIsPositive(Long price) {
            // act
            Product product = Product.of(NAME, BRAND_ID, price, STOCK, STATUS);

            // assert
            assertThat(product.getPrice()).isEqualTo(price);
        }

        @DisplayName("가격이 없거나 0원 이하이면, BAD_REQUEST 예외가 발생한다.")
        @ParameterizedTest
        @NullSource
        @ValueSource(longs = {0L, -1L, Long.MIN_VALUE})
        void throwsBadRequest_whenPriceIsNotPositive(Long price) {
            // act
            CoreException result = assertThrows(CoreException.class,
                    () -> Product.of(NAME, BRAND_ID, price, STOCK, STATUS));

            // assert
            assertAll(
                    () -> assertThat(result.getErrorType()).isEqualTo(ErrorType.BAD_REQUEST),
                    () -> assertThat(result.getCustomMessage()).contains("가격")
            );
        }

        @DisplayName("재고가 0개 이상이면, 정상적으로 생성된다.")
        @ParameterizedTest
        @ValueSource(longs = {0L, 1L, Long.MAX_VALUE})
        void createsProduct_whenStockIsZeroOrMore(Long stock) {
            // act
            Product product = Product.of(NAME, BRAND_ID, PRICE, stock, STATUS);

            // assert
            assertThat(product.getStock()).isEqualTo(stock);
        }

        @DisplayName("재고가 없거나 음수이면, BAD_REQUEST 예외가 발생한다.")
        @ParameterizedTest
        @NullSource
        @ValueSource(longs = {-1L, Long.MIN_VALUE})
        void throwsBadRequest_whenStockIsNegative(Long stock) {
            // act
            CoreException result = assertThrows(CoreException.class,
                    () -> Product.of(NAME, BRAND_ID, PRICE, stock, STATUS));

            // assert
            assertAll(
                    () -> assertThat(result.getErrorType()).isEqualTo(ErrorType.BAD_REQUEST),
                    () -> assertThat(result.getCustomMessage()).contains("재고")
            );
        }

        @DisplayName("상태가 없으면, BAD_REQUEST 예외가 발생한다.")
        @Test
        void throwsBadRequest_whenStatusIsNull() {
            // act
            CoreException result = assertThrows(CoreException.class,
                    () -> Product.of(NAME, BRAND_ID, PRICE, STOCK, null));

            // assert
            assertThat(result.getErrorType()).isEqualTo(ErrorType.BAD_REQUEST);
        }
    }

    @DisplayName("상품을 삭제할 때, ")
    @Nested
    class Delete {

        @DisplayName("삭제하면, 삭제 상태가 된다.")
        @Test
        void marksDeleted() {
            // arrange
            Product product = Product.of(NAME, BRAND_ID, PRICE, STOCK, STATUS);

            // act
            product.delete();

            // assert
            assertAll(
                    () -> assertThat(product.isDeleted()).isTrue(),
                    () -> assertThat(product.getDeletedAt()).isNotNull()
            );
        }

        @DisplayName("이미 삭제된 상품을 다시 삭제해도, 최초 삭제 시각이 유지된다.")
        @Test
        void keepsFirstDeletedAt_whenDeletedTwice() {
            // arrange
            Product product = Product.of(NAME, BRAND_ID, PRICE, STOCK, STATUS);
            product.delete();
            var firstDeletedAt = product.getDeletedAt();

            // act
            product.delete();

            // assert
            assertThat(product.getDeletedAt()).isEqualTo(firstDeletedAt);
        }
    }
}
