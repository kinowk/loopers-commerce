package com.loopers.application.like;

import com.loopers.domain.like.ProductLikeCountService;
import com.loopers.domain.like.ProductLikeService;
import com.loopers.domain.product.ProductResult;
import com.loopers.domain.product.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductLikeFacade {

    private final ProductLikeService productLikeService;
    private final ProductLikeCountService productLikeCountService;
    private final ProductService productService;

    @Transactional
    public void like(Long productId, Long userId) {
        if (productLikeService.like(productId, userId)) {
            productLikeCountService.like(productId);
        }
    }

    @Transactional
    public void unlike(Long productId, Long userId) {
        if (productLikeService.unlike(productId, userId)) {
            productLikeCountService.unlike(productId);
        }
    }

    public ProductLikeOutput.GetLikeProducts getLikeProduct(Long userId) {
        List<Long> productIds = productLikeService.getLikedProductIds(userId);
        Map<Long, ProductResult.GetProduct> productMap = productService.getProducts(productIds).stream()
                .collect(Collectors.toMap(ProductResult.GetProduct::productId, Function.identity()));

        List<ProductResult.GetProduct> products = productIds.stream()
                .map(productMap::get)
                .filter(Objects::nonNull)
                .toList();
        return ProductLikeOutput.GetLikeProducts.from(products);
    }
}
