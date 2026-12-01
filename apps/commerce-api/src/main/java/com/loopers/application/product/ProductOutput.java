package com.loopers.application.product;

import com.loopers.domain.product.ProductResult;
import com.loopers.domain.product.ProductStatus;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ProductOutput {
    public record GetProduct(
            Long productId,
            String name,
            Long brandId,
            Long price,
            Long stock,
            ProductStatus status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        public static GetProduct from(ProductResult.GetProduct result) {
            return new GetProduct(
                    result.productId(),
                    result.name(),
                    result.brandId(),
                    result.price(),
                    result.stock(),
                    result.status(),
                    result.createdAt(),
                    result.updatedAt()
            );
        }
    }
}
