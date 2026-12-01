package com.loopers.application.brand;

import com.loopers.domain.brand.BrandResult;
import com.loopers.domain.brand.BrandService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BrandFacade {

    private final BrandService brandService;

    public BrandOutput.GetBrand getBrand(Long brandId) {
        BrandResult.GetBrand result = brandService.findById(brandId);
        return BrandOutput.GetBrand.from(result);
    }
}
