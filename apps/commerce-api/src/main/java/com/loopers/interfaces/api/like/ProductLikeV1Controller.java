package com.loopers.interfaces.api.like;

import com.loopers.application.like.ProductLikeFacade;
import com.loopers.application.like.ProductLikeOutput;
import com.loopers.interfaces.api.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/like/products")
public class ProductLikeV1Controller implements ProductLikeV1ApiSpec {

    private final ProductLikeFacade productLikeFacade;

    @Override
    @PostMapping("/{productId}")
    public ApiResponse<Void> like(@RequestHeader("X-USER-ID") Long userId, @PathVariable("productId") Long productId) {
        productLikeFacade.like(productId, userId);
        return ApiResponse.success(null);
    }

    @Override
    @DeleteMapping("/{productId}")
    public ApiResponse<Void> unlike(@RequestHeader("X-USER-ID") Long userId, @PathVariable("productId") Long productId) {
        productLikeFacade.unlike(productId, userId);
        return ApiResponse.success(null);
    }

    @Override
    @GetMapping
    public ApiResponse<ProductLikeResponse.GetLikeProducts> getLikeProduct(@RequestHeader("X-USER-ID") Long userId) {
        ProductLikeOutput.GetLikeProducts output = productLikeFacade.getLikeProduct(userId);
        ProductLikeResponse.GetLikeProducts response = ProductLikeResponse.GetLikeProducts.from(output);
        return ApiResponse.success(response);
    }
}
