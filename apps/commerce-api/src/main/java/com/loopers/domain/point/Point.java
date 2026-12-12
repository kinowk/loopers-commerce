package com.loopers.domain.point;

import com.loopers.domain.BaseTimeEntity;
import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "point",
        uniqueConstraints = @UniqueConstraint(name = "uk_point_user_id", columnNames = "ref_user_id")
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Point extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "point_id", nullable = false, updatable = false)
    private Long pointId;

    @Column(name = "ref_user_id", nullable = false, updatable = false)
    private Long userId;

    @Column(name = "balance", nullable = false)
    private Long balance;

    private Point(Long userId, Long balance) {
        validateUserId(userId);
        validateBalance(balance);

        this.userId = userId;
        this.balance = balance;
    }

    public static Point of(Long userId, Long balance) {
        return new Point(userId, balance);
    }

    public long charge(Long amount) {
        validateAmount(amount);

        if (balance > Long.MAX_VALUE - amount) {
            throw new CoreException(ErrorType.BAD_REQUEST, "포인트 한도를 초과할 수 없습니다.");
        }

        balance += amount;
        return balance;
    }

    public long deduct(Long amount) {
        validateAmount(amount);

        if (balance - amount < 0) {
            throw new CoreException(ErrorType.BAD_REQUEST, "포인트가 부족합니다.");
        }

        balance -= amount;
        return balance;
    }

    private void validateUserId(Long userId) {
        if (userId == null) {
            throw new CoreException(ErrorType.BAD_REQUEST, "사용자 정보가 옳바르지 않습니다.");
        }
    }

    private void validateAmount(Long amount) {
        if (amount == null || amount <= 0) {
            throw new CoreException(ErrorType.BAD_REQUEST, "충전/사용 금액은 0원 보다 커야 합니다.");
        }
    }

    private void validateBalance(Long balance) {
        if (balance == null || balance < 0) {
            throw new CoreException(ErrorType.BAD_REQUEST, "잔액은 0원 이상이어야 합니다.");
        }
    }
}
