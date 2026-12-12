package com.loopers.application.point;

import com.loopers.domain.point.PointResult;
import com.loopers.domain.point.PointTransactionType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PointOutput {
    public record Charge(
            Long pointId,
            Long userId,
            Long balance,
            Long pointHistoryId,
            PointTransactionType type,
            Long amount,
            LocalDateTime createdAt
    ) {
        public static Charge from(PointResult.Charge result) {
            return new Charge(
                    result.pointId(),
                    result.userId(),
                    result.balance(),
                    result.pointHistoryId(),
                    result.type(),
                    result.amount(),
                    result.createdAt()
            );
        }
    }

    public record GetPoint(
            Long pointId,
            Long userId,
            Long balance
    ) {
        public static GetPoint from(PointResult.GetPoint result) {
            return new GetPoint(
                    result.pointId(),
                    result.userId(),
                    result.balance()
            );
        }
    }
}
