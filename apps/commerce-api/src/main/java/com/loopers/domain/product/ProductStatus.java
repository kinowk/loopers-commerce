package com.loopers.domain.product;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum ProductStatus {
    ON_SALE("판매중"),
    STOPPED("판매중지");

    private final String description;
}
