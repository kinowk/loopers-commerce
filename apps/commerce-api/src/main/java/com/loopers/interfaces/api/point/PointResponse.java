package com.loopers.interfaces.api.point;

import com.loopers.application.point.PointOutput;
import com.loopers.domain.point.PointTransactionType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PointResponse {
    public record Charge(
            Long pointId,
            Long userId,
            Long balance,
            Long pointHistoryId,
            PointTransactionType type,
            Long amount,
            LocalDateTime createdAt
    ) {
        public static Charge from(PointOutput.Charge output) {
            return new Charge(
                    output.pointId(),
                    output.userId(),
                    output.balance(),
                    output.pointHistoryId(),
                    output.type(),
                    output.amount(),
                    output.createdAt()
            );
        }
    }

    public record GetPoint(
            Long pointId,
            Long userId,
            Long balance
    ) {
        public static GetPoint from(PointOutput.GetPoint output) {
            return new GetPoint(
                    output.pointId(),
                    output.userId(),
                    output.balance()
            );
        }
    }
}
