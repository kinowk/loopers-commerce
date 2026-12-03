package com.loopers.domain.like;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductLikeCountService {

    private final ProductLikeCountRepository productLikeCountRepository;

    public void like(Long productId) {
        productLikeCountRepository.like(productId);
    }

    public void unlike(Long productId) {
        productLikeCountRepository.unlike(productId);
    }
}
