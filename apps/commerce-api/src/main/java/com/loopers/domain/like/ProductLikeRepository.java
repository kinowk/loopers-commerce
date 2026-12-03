package com.loopers.domain.like;

import java.util.List;

public interface ProductLikeRepository {
    boolean existsByProductIdAndUserId(Long productId, Long userId);

    ProductLike save(ProductLike productLike);

    int deleteByProductIdAndUserId(Long productId, Long userId);

    List<ProductLike> findByUserIdOrderByProductLikeIdDesc(Long userId);
}
