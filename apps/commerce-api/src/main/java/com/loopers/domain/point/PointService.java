package com.loopers.domain.point;

import com.loopers.support.error.CoreException;
import com.loopers.support.error.ErrorType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PointService {

    private final PointRepository pointRepository;
    private final PointHistoryRepository pointHistoryRepository;

    public PointResult.Charge charge(Long userId, PointCommand.Charge command) {
        Point point = pointRepository.findByUserIdForUpdate(userId)
                .orElseThrow(() -> new CoreException(ErrorType.BAD_REQUEST, "포인트 정보를 찾을 수 없습니다."));
        point.charge(command.amount());

        PointHistory pointHistory = PointHistory.of(userId, PointTransactionType.CHARGE, command.amount());
        pointHistoryRepository.save(pointHistory);

        return PointResult.Charge.of(point, pointHistory);
    }

    public PointResult.GetPoint getPoint(Long userId) {
        Point point = pointRepository.findByUserId(userId)
                .orElseThrow(() -> new CoreException(ErrorType.BAD_REQUEST, "포인트 정보를 찾을 수 없습니다."));
        return PointResult.GetPoint.from(point);
    }

    public void createInit(Long userId) {
        Point point = Point.of(userId, 0L);
        pointRepository.save(point);
    }
}
