package com.loopers.application.order;

import com.loopers.domain.order.OrderCommand;
import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class OrderInput {
    public record Create(
            List<Item> items
    ) {
        public OrderCommand.Create toCommand() {
            if (items == null || items.isEmpty()) {
                throw new CoreException(ErrorType.BAD_REQUEST, "주문 상품이 비어 있습니다.");
            }
            return new OrderCommand.Create(
                    items.stream()
                            .map(Item::toCommand)
                            .toList()
            );
        }
    }

    public record Item(
            Long productId,
            Long quantity
    ) {
        public OrderCommand.Item toCommand() {
            return new OrderCommand.Item(productId, quantity);
        }
    }
}
