package com.loopers.domain.payment;

import com.loopers.domain.BaseTimeEntity;
import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "payment")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Payment extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id", nullable = false, updatable = false)
    private Long paymentId;

    @Column(name = "ref_order_id", nullable = false, updatable = false)
    private Long orderId;

    @Column(name = "ref_user_id", nullable = false, updatable = false)
    private Long userId;

    @Column(name = "amount", nullable = false, updatable = false)
    private Long amount;

    @Column(name = "method", nullable = false)
    @Enumerated(EnumType.STRING)
    private PaymentMethod method;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    private Payment(Long orderId, Long userId, Long amount, PaymentMethod method, PaymentStatus status) {
        validateOrderId(orderId);
        validateUserId(userId);
        validateAmount(amount);
        validateMethod(method);
        validateStatus(status);

        this.orderId = orderId;
        this.userId = userId;
        this.amount = amount;
        this.method = method;
        this.status = status;
    }

    public static Payment of(Long orderId, Long userId, Long amount, PaymentMethod method) {
        return new Payment(orderId, userId, amount, method, PaymentStatus.READY);
    }

    public void success() {
        if (status != PaymentStatus.READY) {
            throw new CoreException(ErrorType.BAD_REQUEST, "결제 대기 상태만 완료할 수 있습니다.");
        }
        status = PaymentStatus.SUCCESS;
    }

    public void fail() {
        if (status != PaymentStatus.READY) {
            throw new CoreException(ErrorType.BAD_REQUEST, "결제 대기 상태만 실패할 수 있습니다.");
        }
        status = PaymentStatus.FAILED;
    }

    public void cancel() {
        if (status != PaymentStatus.SUCCESS) {
            throw new CoreException(ErrorType.BAD_REQUEST, "결제 성공 상태만 취소할 수 있습니다.");
        }
        status = PaymentStatus.CANCELED;
    }

    private void validateOrderId(Long orderId) {
        if (orderId == null) {
            throw new CoreException(ErrorType.BAD_REQUEST);
        }
    }

    private void validateUserId(Long userId) {
        if (userId == null) {
            throw new CoreException(ErrorType.BAD_REQUEST);
        }
    }

    private void validateAmount(Long amount) {
        if (amount == null || amount < 0) {
            throw new CoreException(ErrorType.BAD_REQUEST, "결제 금액은 0원 미만 일 수 없습니다.");
        }
    }

    private void validateMethod(PaymentMethod method) {
        if (method == null) {
            throw new CoreException(ErrorType.BAD_REQUEST);
        }
    }

    private void validateStatus(PaymentStatus status) {
        if (status == null) {
            throw new CoreException(ErrorType.BAD_REQUEST);
        }
    }
}
