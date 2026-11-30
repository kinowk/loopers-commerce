package com.loopers.domain.product;

import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Entity
@Table(name = "product")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id", nullable = false, updatable = false)
    private Long productId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "ref_brand_id", nullable = false)
    private Long brandId;

    @Column(name = "price", nullable = false)
    private Long price;

    @Column(name = "stock", nullable = false)
    private Long stock;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private ProductStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    private Product(String name, Long brandId, Long price, Long stock, ProductStatus status) {
        validateName(name);
        validateBrandId(brandId);
        validatePrice(price);
        validateStock(stock);
        validateStatus(status);

        this.name = name;
        this.brandId = brandId;
        this.price = price;
        this.stock = stock;
        this.status = status;
    }

    public boolean isDeleted() {
        return this.deletedAt != null;
    }

    /**
     * 멱등하게 동작한다. 이미 삭제된 경우 최초 삭제 시각을 유지한다.
     */
    public void delete() {
        if (this.deletedAt == null) {
            this.deletedAt = LocalDateTime.now();
        }
    }

    @PrePersist
    private void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    private void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    private void validateName(String name) {
        if (!StringUtils.hasText(name)) {
            throw new CoreException(ErrorType.BAD_REQUEST);
        }
    }

    private void validateBrandId(Long brandId) {
        if (brandId == null) {
            throw new CoreException(ErrorType.BAD_REQUEST);
        }
    }

    private void validatePrice(Long price) {
        if (price == null || price <= 0) {
            throw new CoreException(ErrorType.BAD_REQUEST, "상품 가격은 0원 이하 일 수 없습니다.");
        }
    }

    private void validateStock(Long stock) {
        if (stock == null || stock < 0) {
            throw new CoreException(ErrorType.BAD_REQUEST, "재고는 0개 이상 입력해야 합니다.");
        }
    }

    private void validateStatus(ProductStatus status) {
        if (status == null) {
            throw new CoreException(ErrorType.BAD_REQUEST);
        }
    }

    public static Product of(String name, Long brandId, Long price, Long stock, ProductStatus status) {
        return new Product(name, brandId, price, stock, status);
    }
}
