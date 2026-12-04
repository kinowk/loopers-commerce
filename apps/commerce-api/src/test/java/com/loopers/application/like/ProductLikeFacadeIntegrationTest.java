package com.loopers.application.like;

import com.loopers.domain.like.ProductLikeCount;
import com.loopers.domain.product.Product;
import com.loopers.domain.product.ProductStatus;
import com.loopers.infrastructure.like.ProductLikeCountJpaRepository;
import com.loopers.infrastructure.like.ProductLikeJpaRepository;
import com.loopers.infrastructure.product.ProductJpaRepository;
import com.loopers.utils.DatabaseCleanUp;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

@SpringBootTest
class ProductLikeFacadeIntegrationTest {

    @Autowired
    private ProductLikeFacade productLikeFacade;

    @Autowired
    private ProductJpaRepository productJpaRepository;

    @Autowired
    private ProductLikeJpaRepository productLikeJpaRepository;

    @Autowired
    private ProductLikeCountJpaRepository productLikeCountJpaRepository;

    @Autowired
    private DatabaseCleanUp databaseCleanUp;

    @AfterEach
    void tearDown() {
        databaseCleanUp.truncateAllTables();
    }

    private Product saveProduct(String name) {
        return productJpaRepository.save(Product.of(name, 1L, 10_000L, 100L, ProductStatus.ON_SALE));
    }

    private long likeCountOf(Long productId) {
        return productLikeCountJpaRepository.findByProductId(productId)
                .map(ProductLikeCount::getLikeCount)
                .orElse(0L);
    }

    @DisplayName("좋아요를 등록할 때, ")
    @Nested
    class Like {

        @DisplayName("처음 좋아요하면, 좋아요가 저장되고 좋아요 수가 1이 된다.")
        @Test
        void increasesCount_whenFirstLike() {
            // arrange
            Product product = saveProduct("루퍼스 티셔츠");

            // act
            productLikeFacade.like(product.getProductId(), 1L);

            // assert
            assertAll(
                    () -> assertThat(productLikeJpaRepository.count()).isEqualTo(1),
                    () -> assertThat(likeCountOf(product.getProductId())).isEqualTo(1L)
            );
        }

        @DisplayName("같은 유저가 여러 번 좋아요해도, 좋아요와 좋아요 수는 1로 유지된다.")
        @Test
        void keepsCountOne_whenSameUserLikesRepeatedly() {
            // arrange
            Product product = saveProduct("루퍼스 티셔츠");

            // act
            productLikeFacade.like(product.getProductId(), 1L);
            productLikeFacade.like(product.getProductId(), 1L);
            productLikeFacade.like(product.getProductId(), 1L);

            // assert
            assertAll(
                    () -> assertThat(productLikeJpaRepository.count()).isEqualTo(1),
                    () -> assertThat(likeCountOf(product.getProductId())).isEqualTo(1L)
            );
        }

        @DisplayName("서로 다른 유저들이 동시에 좋아요하면, 좋아요 수가 유저 수만큼 증가한다.")
        @Test
        void countsAllLikes_whenDifferentUsersLikeConcurrently() throws InterruptedException {
            // arrange
            Product product = saveProduct("루퍼스 티셔츠");
            int userCount = 10;

            // act
            runConcurrently(userCount, i -> productLikeFacade.like(product.getProductId(), (long) i + 1));

            // assert
            assertAll(
                    () -> assertThat(productLikeJpaRepository.count()).isEqualTo(userCount),
                    () -> assertThat(likeCountOf(product.getProductId())).isEqualTo(userCount)
            );
        }

        @DisplayName("같은 유저가 동시에 여러 번 좋아요해도, 좋아요와 좋아요 수는 1로 유지된다.")
        @Test
        void keepsCountOne_whenSameUserLikesConcurrently() throws InterruptedException {
            // arrange
            Product product = saveProduct("루퍼스 티셔츠");

            // act
            runConcurrently(10, i -> productLikeFacade.like(product.getProductId(), 1L));

            // assert
            assertAll(
                    () -> assertThat(productLikeJpaRepository.count()).isEqualTo(1),
                    () -> assertThat(likeCountOf(product.getProductId())).isEqualTo(1L)
            );
        }
    }

    @DisplayName("좋아요를 취소할 때, ")
    @Nested
    class Unlike {

        @DisplayName("좋아요한 상품을 취소하면, 좋아요가 삭제되고 좋아요 수가 감소한다.")
        @Test
        void decreasesCount_whenLikedProductIsUnliked() {
            // arrange
            Product product = saveProduct("루퍼스 티셔츠");
            productLikeFacade.like(product.getProductId(), 1L);
            productLikeFacade.like(product.getProductId(), 2L);

            // act
            productLikeFacade.unlike(product.getProductId(), 1L);

            // assert
            assertAll(
                    () -> assertThat(productLikeJpaRepository.count()).isEqualTo(1),
                    () -> assertThat(likeCountOf(product.getProductId())).isEqualTo(1L)
            );
        }

        @DisplayName("같은 유저가 여러 번 취소해도, 좋아요 수는 한 번만 감소한다.")
        @Test
        void decreasesOnlyOnce_whenSameUserUnlikesRepeatedly() {
            // arrange
            Product product = saveProduct("루퍼스 티셔츠");
            productLikeFacade.like(product.getProductId(), 1L);
            productLikeFacade.like(product.getProductId(), 2L);

            // act
            productLikeFacade.unlike(product.getProductId(), 1L);
            productLikeFacade.unlike(product.getProductId(), 1L);
            productLikeFacade.unlike(product.getProductId(), 1L);

            // assert
            assertThat(likeCountOf(product.getProductId())).isEqualTo(1L);
        }

        @DisplayName("좋아요하지 않은 상품을 취소해도, 좋아요 수는 변하지 않는다.")
        @Test
        void keepsCount_whenNotLikedProductIsUnliked() {
            // arrange
            Product product = saveProduct("루퍼스 티셔츠");
            productLikeFacade.like(product.getProductId(), 2L);

            // act
            productLikeFacade.unlike(product.getProductId(), 1L);

            // assert
            assertThat(likeCountOf(product.getProductId())).isEqualTo(1L);
        }
    }

    @DisplayName("좋아요한 상품 목록을 조회할 때, ")
    @Nested
    class GetLikeProducts {

        @DisplayName("최근에 좋아요한 순서대로 상품 정보를 반환한다.")
        @Test
        void returnsProductsInRecentLikeOrder() {
            // arrange
            Product first = saveProduct("첫번째 상품");
            Product second = saveProduct("두번째 상품");
            Product third = saveProduct("세번째 상품");
            productLikeFacade.like(second.getProductId(), 1L);
            productLikeFacade.like(first.getProductId(), 1L);
            productLikeFacade.like(third.getProductId(), 1L);

            // act
            ProductLikeOutput.GetLikeProducts result = productLikeFacade.getLikeProduct(1L);

            // assert
            assertThat(result.products())
                    .extracting(ProductLikeOutput.LikeProduct::productId)
                    .containsExactly(third.getProductId(), first.getProductId(), second.getProductId());
        }

        @DisplayName("삭제된 상품은 목록에서 제외한다.")
        @Test
        void excludesDeletedProducts() {
            // arrange
            Product alive = saveProduct("판매 상품");
            Product deleted = saveProduct("삭제 상품");
            productLikeFacade.like(alive.getProductId(), 1L);
            productLikeFacade.like(deleted.getProductId(), 1L);
            deleted.delete();
            productJpaRepository.save(deleted);

            // act
            ProductLikeOutput.GetLikeProducts result = productLikeFacade.getLikeProduct(1L);

            // assert
            assertThat(result.products())
                    .extracting(ProductLikeOutput.LikeProduct::productId)
                    .containsExactly(alive.getProductId());
        }

        @DisplayName("다른 유저의 좋아요는 포함하지 않는다.")
        @Test
        void excludesOtherUsersLikes() {
            // arrange
            Product mine = saveProduct("내 상품");
            Product others = saveProduct("남의 상품");
            productLikeFacade.like(mine.getProductId(), 1L);
            productLikeFacade.like(others.getProductId(), 2L);

            // act
            ProductLikeOutput.GetLikeProducts result = productLikeFacade.getLikeProduct(1L);

            // assert
            assertThat(result.products())
                    .extracting(ProductLikeOutput.LikeProduct::productId)
                    .containsExactly(mine.getProductId());
        }

        @DisplayName("좋아요한 상품이 없으면, 빈 목록을 반환한다.")
        @Test
        void returnsEmpty_whenNoLikes() {
            // act
            ProductLikeOutput.GetLikeProducts result = productLikeFacade.getLikeProduct(1L);

            // assert
            assertThat(result.products()).isEmpty();
        }
    }

    private void runConcurrently(int threadCount, java.util.function.IntConsumer task) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threadCount);
        for (int i = 0; i < threadCount; i++) {
            int index = i;
            executor.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                    task.accept(index);
                } catch (Exception ignored) {
                } finally {
                    done.countDown();
                }
            });
        }
        ready.await();
        start.countDown();
        done.await(10, TimeUnit.SECONDS);
        executor.shutdown();
    }
}
