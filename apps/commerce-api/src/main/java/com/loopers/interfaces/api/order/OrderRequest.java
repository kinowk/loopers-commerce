package com.loopers.interfaces.api.order;

import com.loopers.application.order.OrderInput;
import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class OrderRequest {
    public record Create(
            List<Item> items
    ) {
        public OrderInput.Create toInput() {
            if (items == null || items.isEmpty()) {
                throw new CoreException(ErrorType.BAD_REQUEST, "주문 상품이 비어 있습니다.");
            }
            return new OrderInput.Create(
                    items.stream()
                    .map(Item::toInput)
                    .toList()
            );
        }
    }

    public record Item(
            Long productId,
            Long quantity
    ) {
        public OrderInput.Item toInput() {
            return new OrderInput.Item(productId, quantity);
        }
    }
}
