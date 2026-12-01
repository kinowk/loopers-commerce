package com.loopers.application.product;

import com.loopers.domain.product.ProductResult;
import com.loopers.domain.product.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductFacade {

    private final ProductService productService;

    public ProductOutput.GetProduct getProduct(Long productId) {
        ProductResult.GetProduct result = productService.getProduct(productId);
        return ProductOutput.GetProduct.from(result);
    }
}
