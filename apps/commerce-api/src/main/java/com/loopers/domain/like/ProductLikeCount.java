package com.loopers.domain.like;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "product_like_count")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductLikeCount {

    @Column(name = "ref_product_id", nullable = false, updatable = false)
    private Long productId;

    @Column(name = "like_count", nullable = false)
    private Long likeCount;
    
    public static ProductLikeCount of(Long productId, Long likeCount) {
        ProductLikeCount productLikeCount = new ProductLikeCount();
        productLikeCount.productId = productId;
        productLikeCount.likeCount = likeCount;
        return productLikeCount;
    }
}
