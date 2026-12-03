package com.loopers.infrastructure.like;

import com.loopers.domain.like.ProductLike;
import com.loopers.domain.like.ProductLikeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class ProductLikeRepositoryImpl implements ProductLikeRepository {

    private final ProductLikeJpaRepository productLikeJpaRepository;

    @Override
    public boolean existsByProductIdAndUserId(Long productId, Long userId) {
        return productLikeJpaRepository.existsByProductIdAndUserId(productId, userId);
    }

    @Override
    public ProductLike save(ProductLike productLike) {
        return productLikeJpaRepository.save(productLike);
    }

    @Override
    public int deleteByProductIdAndUserId(Long productId, Long userId) {
        return productLikeJpaRepository.deleteByProductIdAndUserId(productId, userId);
    }

    @Override
    public List<ProductLike> findByUserIdOrderByProductLikeIdDesc(Long userId) {
        return productLikeJpaRepository.findByUserIdOrderByProductLikeIdDesc(userId);
    }
}
