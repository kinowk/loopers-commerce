package com.loopers.application.like;

import com.loopers.domain.product.ProductResult;
import com.loopers.domain.product.ProductStatus;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ProductLikeOutput {
    public record LikeProduct(
            Long productId,
            String name,
            Long brandId,
            Long price,
            ProductStatus status
    ) {
        public static LikeProduct from(ProductResult.GetProduct result) {
            return new LikeProduct(
                    result.productId(),
                    result.name(),
                    result.brandId(),
                    result.price(),
                    result.status()
            );
        }
    }

    public record GetLikeProducts(
            List<LikeProduct> products
    ) {
        public static GetLikeProducts from(List<ProductResult.GetProduct> results) {
            return new GetLikeProducts(
                    results.stream()
                            .map(LikeProduct::from)
                            .toList()
            );
        }
    }
}
