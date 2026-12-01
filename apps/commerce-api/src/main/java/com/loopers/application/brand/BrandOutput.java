package com.loopers.application.brand;

import com.loopers.domain.brand.BrandResult;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class BrandOutput {
    public record GetBrand(
            Long brandId,
            String name,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        public static GetBrand from(BrandResult.GetBrand result) {
            return new GetBrand(
                    result.brandId(),
                    result.name(),
                    result.createdAt(),
                    result.updatedAt()
            );
        }
    }
}
