package com.loopers.domain.product;

import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @DisplayName("상품을 ID로 조회할 때, ")
    @Nested
    class GetProduct {

        @DisplayName("존재하는 상품이면, 해당 상품 정보를 반환한다.")
        @Test
        void returnsProductResult_whenProductExists() {
            // arrange
            Long productId = 1L;
            Product product = Product.of("루퍼스 티셔츠", 1L, 10_000L, 100L, ProductStatus.ON_SALE);
            given(productRepository.findById(productId)).willReturn(Optional.of(product));

            // act
            ProductResult.GetProduct result = productService.getProduct(productId);

            // assert
            assertAll(
                    () -> assertThat(result.productId()).isEqualTo(product.getProductId()),
                    () -> assertThat(result.name()).isEqualTo("루퍼스 티셔츠"),
                    () -> assertThat(result.brandId()).isEqualTo(1L),
                    () -> assertThat(result.price()).isEqualTo(10_000L),
                    () -> assertThat(result.stock()).isEqualTo(100L),
                    () -> assertThat(result.status()).isEqualTo(ProductStatus.ON_SALE),
                    () -> assertThat(result.createdAt()).isEqualTo(product.getCreatedAt()),
                    () -> assertThat(result.updatedAt()).isEqualTo(product.getUpdatedAt())
            );
        }

        @DisplayName("존재하지 않는 상품이면, NOT_FOUND 예외가 발생한다.")
        @Test
        void throwsNotFound_whenProductDoesNotExist() {
            // arrange
            Long productId = 999L;
            given(productRepository.findById(productId)).willReturn(Optional.empty());

            // act
            CoreException result = assertThrows(CoreException.class, () -> productService.getProduct(productId));

            // assert
            assertThat(result.getErrorType()).isEqualTo(ErrorType.NOT_FOUND);
        }
    }
}
