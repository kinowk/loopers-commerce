package com.loopers.infrastructure.like;

import com.loopers.domain.like.ProductLikeCountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ProductLikeCountRepositoryImpl implements ProductLikeCountRepository {

    private final ProductLikeCountJpaRepository productLikeCountJpaRepository;

    @Override
    public int like(Long productId) {
        return productLikeCountJpaRepository.increase(productId);
    }

    @Override
    public int unlike(Long productId) {
        return productLikeCountJpaRepository.decrease(productId);
    }
}
