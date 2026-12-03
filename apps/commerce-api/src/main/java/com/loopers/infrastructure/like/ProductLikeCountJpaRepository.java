package com.loopers.infrastructure.like;

import com.loopers.domain.like.ProductLikeCount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductLikeCountJpaRepository extends JpaRepository<ProductLikeCount, Long> {

    Optional<ProductLikeCount> findByProductId(Long productId);

    @Query(
            nativeQuery = true,
            value = """
                    insert into product_like_count (ref_product_id, like_count)
                    values (:productId, 1)
                    on duplicate key update like_count = like_count + 1
                    """
    )
    @Modifying
    int increase(@Param("productId") Long productId);

    @Query(
            nativeQuery = true,
            value = """
                    update product_like_count
                    set like_count = like_count - 1
                    where ref_product_id = :productId
                      and like_count > 0
                    """
    )
    @Modifying
    int decrease(@Param("productId") Long productId);
}
