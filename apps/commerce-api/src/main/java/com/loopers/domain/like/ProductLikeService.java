package com.loopers.domain.like;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductLikeService {

    private final ProductLikeRepository productLikeRepository;

    public boolean like(Long productId, Long userId) {
        ProductLike productLike = ProductLike.of(productId, userId);
        if (productLikeRepository.existsByProductIdAndUserId(productId, userId)) {
            return false;
        }
        productLikeRepository.save(productLike);
        return true;
    }

    public boolean unlike(Long productId, Long userId) {
        return productLikeRepository.deleteByProductIdAndUserId(productId, userId) > 0;
    }

    public List<Long> getLikedProductIds(Long userId) {
        return productLikeRepository.findByUserIdOrderByProductLikeIdDesc(userId).stream()
                .map(ProductLike::getProductId)
                .toList();
    }
}
