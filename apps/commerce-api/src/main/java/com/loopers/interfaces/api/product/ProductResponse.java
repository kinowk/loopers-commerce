package com.loopers.interfaces.api.product;

import com.loopers.application.product.ProductOutput;
import com.loopers.domain.product.ProductStatus;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ProductResponse {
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
        public static GetProduct from(ProductOutput.GetProduct output) {
            return new GetProduct(
                    output.productId(),
                    output.name(),
                    output.brandId(),
                    output.price(),
                    output.stock(),
                    output.status(),
                    output.createdAt(),
                    output.updatedAt()
            );
        }
    }
}
