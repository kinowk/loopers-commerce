package com.loopers.domain.like;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "product_like_count",
        uniqueConstraints = @UniqueConstraint(name = "uk_product_like_count_product_id", columnNames = "ref_product_id")
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductLikeCount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_like_count_id", nullable = false, updatable = false)
    private Long productLikeCountId;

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
