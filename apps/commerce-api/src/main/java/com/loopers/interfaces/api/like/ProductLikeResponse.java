package com.loopers.interfaces.api.like;

import com.loopers.application.like.ProductLikeOutput;
import com.loopers.domain.product.ProductStatus;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ProductLikeResponse {
    public record LikeProduct(
            Long productId,
            String name,
            Long brandId,
            Long price,
            ProductStatus status
    ) {
        public static LikeProduct from(ProductLikeOutput.LikeProduct output) {
            return new LikeProduct(
                    output.productId(),
                    output.name(),
                    output.brandId(),
                    output.price(),
                    output.status()
            );
        }
    }

    public record GetLikeProducts(
            List<LikeProduct> products
    ) {
        public static GetLikeProducts from(ProductLikeOutput.GetLikeProducts output) {
            return new GetLikeProducts(output.products().stream().map(LikeProduct::from).toList());
        }
    }
}
