package com.loopers.domain.point;

import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "point_history")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PointHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "point_history_id", nullable = false, updatable = false)
    private Long pointHistoryId;

    @Column(name = "ref_user_id", nullable = false, updatable = false)
    private Long userId;

    @Column(name = "type", nullable = false, updatable = false)
    @Enumerated(EnumType.STRING)
    private PointTransactionType type;

    @Column(name = "amount", nullable = false, updatable = false)
    private Long amount;

    @Column(name = "ref_order_id", updatable = false)
    private Long orderId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }

    private PointHistory(Long userId, PointTransactionType type, Long amount, Long orderId) {
        validateUserId(userId);
        validateType(type);
        validateAmount(amount);

        this.userId = userId;
        this.type = type;
        this.amount = amount;
        this.orderId = orderId;
    }

    private void validateUserId(Long userId) {
        if (userId == null) {
            throw new CoreException(ErrorType.BAD_REQUEST, "사용자 정보가 옳바르지 않습니다.");
        }
    }

    private void validateType(PointTransactionType type) {
        if (type == null) {
            throw new CoreException(ErrorType.BAD_REQUEST, "포인트 이력 타입이 없습니다.");
        }
    }

    private void validateAmount(Long amount) {
        if (amount == null || amount < 0) {
            throw new CoreException(ErrorType.BAD_REQUEST, "금액이 0원 미만 일 수 없습니다.");
        }
    }

    public static PointHistory of(Long userId, PointTransactionType type, Long amount) {
        return new PointHistory(userId, type, amount, null);
    }

    public static PointHistory of(Long userId, PointTransactionType type, Long amount, Long orderId) {
        return new PointHistory(userId, type, amount, orderId);
    }
}
