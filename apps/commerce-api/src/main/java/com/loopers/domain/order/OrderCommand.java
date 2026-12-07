package com.loopers.domain.order;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class OrderCommand {
    public record Create(
            List<Item> items
    ) {
    }

    public record Item(
            Long productId,
            Long quantity
    ) {

    }
}
