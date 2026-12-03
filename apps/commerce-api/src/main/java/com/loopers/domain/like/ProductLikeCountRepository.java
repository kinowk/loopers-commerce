package com.loopers.domain.like;

public interface ProductLikeCountRepository {
    int like(Long productId);

    int unlike(Long productId);
}
