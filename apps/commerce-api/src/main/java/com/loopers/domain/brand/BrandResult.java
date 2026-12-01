package com.loopers.domain.brand;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class BrandResult {
    public record GetBrand(
            Long brandId,
            String name,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        public static GetBrand from(Brand brand) {
            return new GetBrand(
                    brand.getBrandId(),
                    brand.getName(),
                    brand.getCreatedAt(),
                    brand.getUpdatedAt()
            );
        }
    }
}
