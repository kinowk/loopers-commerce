package com.loopers.domain.point;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PointResult {
    public record Charge(
            Long pointId,
            Long userId,
            Long balance,
            Long pointHistoryId,
            PointTransactionType type,
            Long amount,
            LocalDateTime createdAt
    ) {
        public static Charge of(Point point, PointHistory pointHistory) {
            return new Charge(
                    point.getPointId(),
                    point.getUserId(),
                    point.getBalance(),
                    pointHistory.getPointHistoryId(),
                    pointHistory.getType(),
                    pointHistory.getAmount(),
                    pointHistory.getCreatedAt()
            );
        }
    }

    public record GetPoint(
            Long pointId,
            Long userId,
            Long balance
    ) {
        public static GetPoint from(Point point) {
            return new GetPoint(
                    point.getPointId(),
                    point.getUserId(),
                    point.getBalance()
            );
        }
    }
}
