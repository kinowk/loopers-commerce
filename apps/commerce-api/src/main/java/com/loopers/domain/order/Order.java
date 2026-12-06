package com.loopers.domain.order;

import com.loopers.domain.BaseTimeEntity;
import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "orders")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id", nullable = false, updatable = false)
    private Long orderId;

    @Column(name = "ref_user_id", nullable = false, updatable = false)
    private Long userId;

    @Column(name = "total_amount", nullable = false, updatable = false)
    private Long totalAmount;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private Order(Long userId, Long totalAmount, OrderStatus status) {
        validateUserId(userId);
        validateTotalAmount(totalAmount);
        validateStatus(status);

        this.userId = userId;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public static Order create(Long userId, Long totalAmount) {
        return new Order(userId, totalAmount, OrderStatus.CREATED);
    }
    public static Order of(Long userId, Long totalAmount, OrderStatus status) {
        return new Order(userId, totalAmount, status);
    }

    private void validateUserId(Long userId) {
        if (userId == null) {
            throw new CoreException(ErrorType.BAD_REQUEST);
        }
    }

    private void validateTotalAmount(Long totalAmount) {
        if (totalAmount == null || totalAmount < 0) {
            throw new CoreException(ErrorType.BAD_REQUEST, "주문 금액은 0원 미만 일 수 없습니다.");
        }
    }

    private void validateStatus(OrderStatus status) {
        if (status == null) {
            throw new CoreException(ErrorType.BAD_REQUEST);
        }
    }

    public void pay() {
        if (status != OrderStatus.CREATED) {
            throw new CoreException(ErrorType.BAD_REQUEST, "결제 대기 상태의 주문만 결제할 수 있습니다.");
        }
        status = OrderStatus.PAID;
    }

    public void cancel() {
        status = OrderStatus.CANCELED;
    }
}
