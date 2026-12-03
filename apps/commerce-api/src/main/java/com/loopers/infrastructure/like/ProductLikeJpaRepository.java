package com.loopers.infrastructure.like;

import com.loopers.domain.like.ProductLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductLikeJpaRepository extends JpaRepository<ProductLike, Long> {
    boolean existsByProductIdAndUserId(Long productId, Long userId);

    @Modifying
    @Query("delete from ProductLike pl where pl.productId = :productId and pl.userId = :userId")
    int deleteByProductIdAndUserId(@Param("productId") Long productId, @Param("userId") Long userId);

    List<ProductLike> findByUserIdOrderByProductLikeIdDesc(Long userId);
}
