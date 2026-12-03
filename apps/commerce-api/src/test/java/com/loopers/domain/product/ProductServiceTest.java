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

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @DisplayName("상품을 ID로 조회할 때, ")
    @Nested
    class GetLikeProducts {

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

    @DisplayName("여러 상품을 ID 목록으로 조회할 때, ")
    @Nested
    class GetProducts {

        @DisplayName("ID 목록이 비어 있으면, 조회하지 않고 빈 목록을 반환한다.")
        @Test
        void returnsEmptyWithoutQuery_whenIdsAreEmpty() {
            // act
            List<ProductResult.GetProduct> result = productService.getProducts(List.of());

            // assert
            assertThat(result).isEmpty();
            then(productRepository).should(never()).findAllActiveByIds(any());
        }

        @DisplayName("조회된 상품들을 결과로 변환해 반환한다.")
        @Test
        void returnsProductResults_whenProductsExist() {
            // arrange
            List<Long> productIds = List.of(1L, 2L);
            given(productRepository.findAllActiveByIds(productIds)).willReturn(List.of(
                    Product.of("루퍼스 티셔츠", 1L, 10_000L, 100L, ProductStatus.ON_SALE),
                    Product.of("루퍼스 모자", 1L, 20_000L, 50L, ProductStatus.STOPPED)
            ));

            // act
            List<ProductResult.GetProduct> result = productService.getProducts(productIds);

            // assert
            assertThat(result)
                    .extracting(ProductResult.GetProduct::name)
                    .containsExactly("루퍼스 티셔츠", "루퍼스 모자");
        }
    }
}
