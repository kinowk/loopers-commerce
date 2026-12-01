package com.loopers.interfaces.api.brand;

import com.loopers.application.brand.BrandOutput;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class BrandResponse {
    public record GetBrand(
            Long brandId,
            String name,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        public static GetBrand from(BrandOutput.GetBrand output) {
            return new GetBrand(
                    output.brandId(),
                    output.name(),
                    output.createdAt(),
                    output.updatedAt()
            );
        }
    }
}
