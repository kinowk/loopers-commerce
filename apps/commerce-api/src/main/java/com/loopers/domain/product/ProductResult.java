package com.loopers.domain.product;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ProductResult {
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
        public static GetProduct from(Product product) {
            return new GetProduct(
                    product.getProductId(),
                    product.getName(),
                    product.getBrandId(),
                    product.getPrice(),
                    product.getStock(),
                    product.getStatus(),
                    product.getCreatedAt(),
                    product.getUpdatedAt()
            );
        }
    }
}
