package com.loopers.domain.like;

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

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class ProductLikeServiceTest {

    @Mock
    private ProductLikeRepository productLikeRepository;

    @InjectMocks
    private ProductLikeService productLikeService;

    @DisplayName("좋아요를 등록할 때, ")
    @Nested
    class Like {

        @DisplayName("아직 좋아요하지 않은 상품이면, 저장하고 true를 반환한다.")
        @Test
        void savesAndReturnsTrue_whenNotLikedYet() {
            // arrange
            given(productLikeRepository.existsByProductIdAndUserId(1L, 2L)).willReturn(false);

            // act
            boolean result = productLikeService.like(1L, 2L);

            // assert
            assertThat(result).isTrue();
            then(productLikeRepository).should().save(any(ProductLike.class));
        }

        @DisplayName("이미 좋아요한 상품이면, 저장하지 않고 false를 반환한다.")
        @Test
        void returnsFalseWithoutSaving_whenAlreadyLiked() {
            // arrange
            given(productLikeRepository.existsByProductIdAndUserId(1L, 2L)).willReturn(true);

            // act
            boolean result = productLikeService.like(1L, 2L);

            // assert
            assertThat(result).isFalse();
            then(productLikeRepository).should(never()).save(any());
        }

        @DisplayName("상품 ID가 null이면, BAD_REQUEST 예외가 발생하고 저장하지 않는다.")
        @Test
        void throwsBadRequest_whenProductIdIsNull() {
            // act
            CoreException result = assertThrows(CoreException.class, () -> productLikeService.like(null, 2L));

            // assert
            assertThat(result.getErrorType()).isEqualTo(ErrorType.BAD_REQUEST);
            then(productLikeRepository).should(never()).save(any());
        }
    }

    @DisplayName("좋아요를 취소할 때, ")
    @Nested
    class Unlike {

        @DisplayName("좋아요한 상품이면, 삭제하고 true를 반환한다.")
        @Test
        void returnsTrue_whenLikeIsDeleted() {
            // arrange
            given(productLikeRepository.deleteByProductIdAndUserId(1L, 2L)).willReturn(1);

            // act
            boolean result = productLikeService.unlike(1L, 2L);

            // assert
            assertThat(result).isTrue();
        }

        @DisplayName("좋아요하지 않은 상품이면, false를 반환한다.")
        @Test
        void returnsFalse_whenNothingIsDeleted() {
            // arrange
            given(productLikeRepository.deleteByProductIdAndUserId(1L, 2L)).willReturn(0);

            // act
            boolean result = productLikeService.unlike(1L, 2L);

            // assert
            assertThat(result).isFalse();
        }
    }

    @DisplayName("좋아요한 상품 ID 목록을 조회할 때, ")
    @Nested
    class GetLikedProductIds {

        @DisplayName("저장소가 반환한 순서대로 상품 ID를 반환한다.")
        @Test
        void returnsProductIdsInRepositoryOrder() {
            // arrange
            given(productLikeRepository.findByUserIdOrderByProductLikeIdDesc(2L)).willReturn(List.of(
                    ProductLike.of(30L, 2L),
                    ProductLike.of(10L, 2L),
                    ProductLike.of(20L, 2L)
            ));

            // act
            List<Long> result = productLikeService.getLikedProductIds(2L);

            // assert
            assertThat(result).containsExactly(30L, 10L, 20L);
        }

        @DisplayName("좋아요한 상품이 없으면, 빈 목록을 반환한다.")
        @Test
        void returnsEmpty_whenNoLikes() {
            // arrange
            given(productLikeRepository.findByUserIdOrderByProductLikeIdDesc(2L)).willReturn(List.of());

            // act
            List<Long> result = productLikeService.getLikedProductIds(2L);

            // assert
            assertThat(result).isEmpty();
        }
    }
}
